package com.weatherapp;

import com.weatherapp.controller.MainController;
import com.weatherapp.exception.WeatherAppException;
import com.weatherapp.logging.UserActions;
import com.weatherapp.ui.AlertHelper;
import com.weatherapp.ui.AsyncRunner;
import com.weatherapp.ui.IconCache;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class MainApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(MainApp.class);

    private AsyncRunner async;

    @Override
    public void start(Stage stage) throws IOException {
        UserActions.log("Приложение запущено");

        // Собираем бэкенд: конфиг, БД, API-клиенты, сервисы
        AppContext context;
        try {
            context = AppContext.create();
        } catch (WeatherAppException e) {   // ConfigException / DatabaseException
            log.error("Не удалось запустить приложение", e);
            AlertHelper.error("Ошибка запуска", e.getMessage());
            Platform.exit();
            return;
        }

        async = new AsyncRunner();

        // Загружаем разметку и передаём контроллеру сервисы
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        loader.setControllerFactory(type -> new MainController(
                context.cityService(), context.weatherService(), async, new IconCache()));
        Parent root = loader.load();

        Scene scene = new Scene(root, 820, 760);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        stage.setTitle("Погода");
        stage.setMinWidth(700);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();

        // После показа окна подгружаем последний выбранный город из БД
        MainController controller = loader.getController();
        controller.start();
    }

    @Override
    public void stop() {
        if (async != null) {
            async.close();
        }
        UserActions.log("Приложение закрыто");
    }

    public static void main(String[] args) {
        launch(args);
    }
}