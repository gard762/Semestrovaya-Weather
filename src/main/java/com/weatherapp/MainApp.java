package com.weatherapp;

import com.weatherapp.controller.MainController;
import com.weatherapp.logging.UserActions;
import com.weatherapp.mock.MockCityService;
import com.weatherapp.mock.MockWeatherService;
import com.weatherapp.service.CityService;
import com.weatherapp.service.WeatherService;
import com.weatherapp.ui.AsyncRunner;
import com.weatherapp.ui.IconCache;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    private AsyncRunner async;

    @Override
    public void start(Stage stage) throws IOException {
        UserActions.log("Приложение запущено");

        // TODO(интеграция): заменить на AppContext.create(), см. коммит 9
        CityService cityService = new MockCityService();
        WeatherService weatherService = new MockWeatherService();

        async = new AsyncRunner();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        loader.setControllerFactory(type ->
                new MainController(cityService, weatherService, async, new IconCache()));
        Parent root = loader.load();

        Scene scene = new Scene(root, 820, 760);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        stage.setTitle("Погода");
        stage.setMinWidth(700);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();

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