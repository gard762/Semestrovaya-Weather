package com.weatherapp.controller;

import com.weatherapp.exception.CityNotFoundException;
import com.weatherapp.exception.WeatherAppException;
import com.weatherapp.logging.UserActions;
import com.weatherapp.model.City;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.model.WeatherReport;
import com.weatherapp.service.CityService;
import com.weatherapp.service.WeatherService;
import com.weatherapp.ui.AlertHelper;
import com.weatherapp.ui.AsyncRunner;
import com.weatherapp.ui.DayCardFactory;
import com.weatherapp.ui.IconCache;
import com.weatherapp.ui.WeatherFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import com.weatherapp.model.City;               // уже есть
import javafx.animation.PauseTransition;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;
import java.util.List;

public class MainController {
    private static final Duration SUGGEST_DELAY = Duration.millis(400);
    private static final int MIN_QUERY_LENGTH = 2;
    private static final int MAX_SUGGESTIONS = 5;

    private final ContextMenu suggestionsMenu = new ContextMenu();
    private final PauseTransition debounce = new PauseTransition(SUGGEST_DELAY);
    private boolean suppressSuggest;   // true, когда текст меняем программно
    private long suggestRequestId;     // устаревшие ответы подсказок игнорируем

    private static final Logger log = LoggerFactory.getLogger(MainController.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final CityService cityService;
    private final WeatherService weatherService;
    private final AsyncRunner async;
    private final IconCache icons;

    private long loadRequestId;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private ProgressIndicator progress;
    @FXML private Label placeholderLabel;
    @FXML private Label statusLabel;
    @FXML private VBox contentBox;
    @FXML private Label cityLabel;
    @FXML private ImageView iconView;
    @FXML private Label tempLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label feelsLikeLabel;
    @FXML private Label minMaxLabel;
    @FXML private Label humidityLabel;
    @FXML private Label pressureLabel;
    @FXML private Label windLabel;
    @FXML private Label cloudsLabel;
    @FXML private Label precipitationLabel;
    @FXML private HBox forecastBox;

    public MainController(CityService cityService, WeatherService weatherService,
                          AsyncRunner async, IconCache icons) {
        this.cityService = cityService;
        this.weatherService = weatherService;
        this.async = async;
        this.icons = icons;
    }

    @FXML
    private void initialize() {
        placeholderLabel.visibleProperty().bind(contentBox.visibleProperty().not());
        searchField.setOnAction(event -> onSearch());
        searchButton.setOnAction(event -> onSearch());
        suggestionsMenu.getStyleClass().add("suggestions");
        debounce.setOnFinished(event -> requestSuggestions(searchField.getText()));
        searchField.textProperty().addListener((obs, oldText, newText) -> onTextChanged(newText));
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                hideSuggestions();
            }
        });
    }

    /** Вызывается из MainApp после показа окна: подгружает последний город из БД. */
    public void start() {
        setBusy(true);
        async.run(cityService::getLastCity,
                last -> {
                    setBusy(false);
                    last.ifPresentOrElse(
                            city -> {
                                UserActions.log("Загрузка последнего города: {}", city.displayName());
                                loadCity(city, false);
                            },
                            () -> UserActions.log("Сохранённого города нет, ждём ввода"));
                },
                error -> {
                    setBusy(false);
                    handleError(error);
                });
    }

    // ---------- действия пользователя ----------

    private void onSearch() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        hideSuggestions();
        if (query.isEmpty()) {
            showStatus("Введите название города");
            return;
        }
        UserActions.log("Поиск города: '{}'", query);
        runLoading(() -> loadAndSave(cityService.findFirst(query)));
    }

    private void loadCity(City city, boolean persist) {
        runLoading(() -> persist ? loadAndSave(city) : load(city));
    }


    private Loaded load(City city) {
        return new Loaded(city, weatherService.getReport(city));
    }

    private Loaded loadAndSave(City city) {
        Loaded loaded = load(city);
        cityService.select(city);
        return loaded;
    }

    private void runLoading(Callable<Loaded> job) {
        long id = ++loadRequestId;
        setBusy(true);
        async.run(job,
                loaded -> {
                    if (id != loadRequestId) {
                        return;
                    }
                    setBusy(false);
                    render(loaded);
                },
                error -> {
                    if (id != loadRequestId) {
                        return;
                    }
                    setBusy(false);
                    handleError(error);
                });
    }


    private void render(Loaded loaded) {
        City city = loaded.city();
        WeatherReport report = loaded.report();
        CurrentWeather w = report.current();

        setSearchText(city.displayName());
        cityLabel.setText(city.displayName());
        iconView.setImage(icons.get(w.iconCode()));
        tempLabel.setText(WeatherFormatter.temp(w.temp()));
        descriptionLabel.setText(WeatherFormatter.capitalize(w.description()));
        feelsLikeLabel.setText("Ощущается как " + WeatherFormatter.temp(w.feelsLike()));
        minMaxLabel.setText("Сегодня: мин " + WeatherFormatter.temp(report.todayMin())
                + "  •  макс " + WeatherFormatter.temp(report.todayMax()));
        humidityLabel.setText(WeatherFormatter.percent(w.humidity()));
        pressureLabel.setText(WeatherFormatter.pressure(w.pressure()));
        windLabel.setText(WeatherFormatter.wind(w.windSpeed(), w.windDeg()));
        cloudsLabel.setText(WeatherFormatter.percent(w.clouds()));
        precipitationLabel.setText(WeatherFormatter.precipitation(w.precipitationMm()));

        forecastBox.getChildren().setAll(
                report.nextDays().stream().map(day -> DayCardFactory.create(day, icons)).toList());

        contentBox.setVisible(true);
        showStatus("Обновлено в " + LocalTime.now().format(TIME));
        UserActions.log("Показан прогноз для {}", city.displayName());
    }

    private void setSearchText(String text) {
        suppressSuggest = true;
        try {
            searchField.setText(text);
            searchField.positionCaret(text.length());
        } finally {
            suppressSuggest = false;
        }
    }

    private void setBusy(boolean busy) {
        progress.setVisible(busy);
        searchButton.setDisable(busy);
        contentBox.setOpacity(busy ? 0.5 : 1.0);
    }

    private void showStatus(String text) {
        statusLabel.setText(text);
    }


    private void handleError(Throwable error) {
        if (error instanceof CityNotFoundException) {
            log.error("Город не найден: {}", error.getMessage());
            showStatus("");
            AlertHelper.warning("Город не найден", error.getMessage());
        } else if (error instanceof WeatherAppException) {
            log.error("Ошибка приложения", error);
            showStatus("");
            AlertHelper.error("Не удалось получить данные", error.getMessage());
        } else {
            log.error("Непредвиденная ошибка", error);
            showStatus("");
            AlertHelper.error("Непредвиденная ошибка", "Подробности записаны в logs/error.log");
        }
    }

    // ---------- подсказки ----------

    private void onTextChanged(String text) {
        if (suppressSuggest) {
            return;
        }
        debounce.stop();                       // каждое нажатие сбрасывает таймер
        String query = text == null ? "" : text.trim();
        if (query.length() < MIN_QUERY_LENGTH) {
            hideSuggestions();
            return;
        }
        debounce.playFromStart();              // запрос уйдёт, только когда пользователь «замолчал»
    }

    private void requestSuggestions(String text) {
        String query = text.trim();
        long id = ++suggestRequestId;
        UserActions.log("Запрос подсказок для '{}'", query);
        async.run(() -> cityService.suggest(query),
                cities -> {
                    if (id == suggestRequestId) {
                        showSuggestions(cities);
                    }
                },
                error -> {
                    if (id == suggestRequestId) {
                        // Alert на каждое нажатие раздражал бы: ошибку пишем в файл и в строку статуса
                        log.error("Не удалось получить подсказки для '{}'", query, error);
                        showStatus("Не удалось получить подсказки: " + error.getMessage());
                    }
                });
    }

    private void showSuggestions(List<City> cities) {
        if (cities.isEmpty()) {
            MenuItem none = new MenuItem("Ничего не найдено");
            none.setDisable(true);
            suggestionsMenu.getItems().setAll(none);
        } else {
            List<MenuItem> items = cities.stream()
                    .limit(MAX_SUGGESTIONS)
                    .map(city -> {
                        MenuItem item = new MenuItem(city.displayName());
                        item.setOnAction(event -> onSuggestionChosen(city));
                        return item;
                    })
                    .toList();
            suggestionsMenu.getItems().setAll(items);
        }
        if (!suggestionsMenu.isShowing()) {
            suggestionsMenu.show(searchField, Side.BOTTOM, 0, 0);
        }
    }

    private void onSuggestionChosen(City city) {
        hideSuggestions();
        setSearchText(city.displayName());
        UserActions.log("Выбран город из подсказок: {}", city.displayName());
        loadCity(city, true);
    }

    private void hideSuggestions() {
        debounce.stop();
        suggestRequestId++;                    // отменяем ответы, которые ещё в пути
        suggestionsMenu.hide();
    }

    private record Loaded(City city, WeatherReport report) {
    }
}