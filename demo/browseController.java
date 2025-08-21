package com.example.demo;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

import javafx.stage.Stage;
import org.json.JSONObject;
import javafx.application.Platform;
import java.util.*;

public class browseController implements DataModel.DataUpdateListener{
    @FXML
    public Button back;
    @FXML
    private TableView<Notification> NotificationTableView;
    @FXML
    private TableColumn<Notification, String> NotificationTable;
    public Button DeleteButton;
    private ObservableList<Notification> notifications = FXCollections.observableArrayList();
    private Map<String, HashSet<String>> departureToTerminusMap = new HashMap<>();
    @FXML
    public ComboBox<String> drop_down_box_1;
    @FXML
    public ComboBox<String> drop_down_box_2;
    @FXML
    public Button browse;

    public class Notification {
        private final SimpleStringProperty description;

        public Notification(String description) {
            this.description = new SimpleStringProperty(description);
        }

        public String getDescription() { return description.get(); }
        public void setDescription(String value) { description.set(value); }
        public StringProperty descriptionProperty() { return description; }}
    private void deleteSelectedItem() {
        Notification selected = NotificationTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            notifications.remove(selected);
        }
    }
    // adding notification/testing data
    public void addTestData() {
        notifications.add(new Notification("Speed limit at Beckenham temporarily reduced to 20 km/h due to construction"));
        notifications.add(new Notification("Tram 42 is delayed by 10 minutes ahead of you. Expect minor delays"));
        notifications.add(new Notification("Temporary human traffic due to Justin Bieber Concert at Queens Park. Skip Stop"));
        notifications.add(new Notification("Track maintenance in progress at Perth Stadium. Expect noise and minor delays"));
        notifications.add(new Notification("High winds forecasted along Burswood. Reduce speed and maintain caution"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
        notifications.add(new Notification("******************************************************"));
    }
    @FXML
    protected void handleBackButton(ActionEvent event) throws IOException {
        Utilities.changeScene(event, "menu.fxml");
    }
    @Override
    public void onDataUpdated() {
        // automated when data updates
        refreshDropdown();}

    public void initialize() {
        NotificationTable.setCellValueFactory(cellData -> cellData.getValue().descriptionProperty());
        addTestData();
        NotificationTableView.setItems(notifications);
        DeleteButton.setOnAction(event -> deleteSelectedItem());
        DataModel.getInstance().addListener(this);
        refreshDropdown();
    }

    private void refreshDropdown() {
        JSONObject routesID = DataModel.getInstance().getRouteData().getJSONObject("routes");
        // preserve the current selections before updating
        String currentDeparture = drop_down_box_1.getValue();
        String currentTerminus = drop_down_box_2.getValue();
        Map<String, HashSet<String>> tempDepartureToTerminusMap = new HashMap<>();
        HashSet<String> uniqueDepartures = new HashSet<>();

        Iterator<String> keys = routesID.keys();
        while (keys.hasNext()) {
            String routeId = keys.next();
            JSONObject routeInfo = routesID.getJSONObject(routeId);

            String departure = routeInfo.optString("departure", "Unknown");
            String terminus = routeInfo.optString("terminus", "Unknown");

            uniqueDepartures.add(departure);
            tempDepartureToTerminusMap.putIfAbsent(departure, new HashSet<>());
            tempDepartureToTerminusMap.get(departure).add(terminus);
        }

        // run UI update safely on JavaFX
        Platform.runLater(() -> {
            drop_down_box_1.getItems().setAll(uniqueDepartures);
            departureToTerminusMap.clear();
            departureToTerminusMap.putAll(tempDepartureToTerminusMap);

            // restore previous selections
            if (currentDeparture != null && uniqueDepartures.contains(currentDeparture)) {
                drop_down_box_1.setValue(currentDeparture);
                updateTerminusDropdown();  // Ensuring terminus updates accordingly
            }
        });

        drop_down_box_1.setOnAction(event -> updateTerminusDropdown());
    }
    private void updateTerminusDropdown() {
        String selectedDeparture = drop_down_box_1.getValue();

        if (selectedDeparture != null && departureToTerminusMap.containsKey(selectedDeparture)) {
            Set<String> terminusList = departureToTerminusMap.get(selectedDeparture);

            // Preserve current terminus selection
            String currentTerminus = drop_down_box_2.getValue();

            Platform.runLater(() -> {
                drop_down_box_2.getItems().setAll(terminusList);

                // Restore terminus selection if still valid
                if (currentTerminus != null && terminusList.contains(currentTerminus)) {
                    drop_down_box_2.setValue(currentTerminus);
                }
            });
        }
    }
    @FXML
    protected void handleBrowseButton(ActionEvent event) throws IOException {
        String selectedDeparture = drop_down_box_1.getValue();
        String selectedTerminus = drop_down_box_2.getValue();

        if (selectedDeparture != null && selectedTerminus != null) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("result.fxml"));
            Parent root = loader.load();

            resultController controller = loader.getController();
            controller.setRouteCriteria(selectedDeparture, selectedTerminus);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } else {
            // shows error popup if no selection is made
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Input Error");
            alert.setHeaderText("Missing Information");
            alert.setContentText("Please select both departure and terminus.");
            alert.showAndWait();
        }
    }
    public void shutdown() {
        DataModel.getInstance().removeListener(this);
    }
}
