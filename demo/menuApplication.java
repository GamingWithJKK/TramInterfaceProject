package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public class menuApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Initialize data model
        DataModel dataModel = DataModel.getInstance();
        dataModel.loadData("C:/CSIA/JavaFX/Python/route_data.json");

        // Start data monitoring thing
        startDataMonitor();

        FXMLLoader fxmlLoader = new FXMLLoader(menuApplication.class.getResource("menu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setScene(scene);
        stage.show();}
    private void startDataMonitor() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                DataModel.getInstance().loadData("C:/CSIA/JavaFX/Python/route_data.json");
            }
        }, 0, 5000);  // check every 5 seconds
    }
    public static void main(String[] args) {
        launch();
    }
}