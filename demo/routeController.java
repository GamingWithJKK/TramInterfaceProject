package com.example.demo;

import javafx.fxml.FXML;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.util.Timer;
import java.util.TimerTask;

public class routeController {
    @FXML
    private TreeView<String> routeTree;
    private static final String JSON_PATH = "C:/CSIA/JavaFX/Python/route_data.json";

    private void loadData() {
        try (FileReader reader = new FileReader(JSON_PATH)) {
            JSONTokener tokener = new JSONTokener(reader);
            JSONObject data = new JSONObject(tokener);
            JSONObject routes = data.getJSONObject("routes");
            TreeItem<String> root = new TreeItem<>("Routes");
            routeTree.setRoot(root);
            routes.keys().forEachRemaining(key -> {
                JSONObject route = routes.getJSONObject(key);
                TreeItem<String> routeItem = new TreeItem<>(key);
                routeItem.getChildren().add(new TreeItem<>("Description: " + route.getString("description")));
                routeItem.getChildren().add(new TreeItem<>("Departure: " + route.getString("departure")));
                routeItem.getChildren().add(new TreeItem<>("Terminus: " + route.getString("terminus")));
                root.getChildren().add(routeItem);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void initialize() {loadData();setupAutoRefresh();}
    private void setupAutoRefresh() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    routeTree.getRoot().getChildren().clear();
                    loadData();
                });
            }
        }, 0, 5000);}
}

