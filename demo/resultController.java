package com.example.demo;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Callback;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class resultController {
    public Label routeLabel;
    public void updateLabel(String newData) {
        routeLabel.setText(newData);
    }
    @FXML
    private TableView<RouteData> routeTable;
    @FXML
    public TableColumn<RouteData, String> LineNo;
    @FXML
    public TableColumn<RouteData, String> route;
    @FXML
    public TableColumn<RouteData, String> DT;
    @FXML
    public TableColumn<RouteData, String> AT;
    @FXML
    private TextField searchField;
    @FXML
    public TableColumn<RouteData, String> VoiceMessAP;
    @FXML
    public TableColumn<RouteData, String> VoiceMessAS;
    @FXML
    private TableView<EmergencySound> EmergencyTable;
    @FXML
    private TableColumn<EmergencySound, String> EmergencyColumn;
    @FXML
    private TableColumn<EmergencySound, String> EmergencyVM;
    private final ObservableList<EmergencySound> emergencySounds = FXCollections.<EmergencySound>observableArrayList();
    private ObservableList<RouteData> data = FXCollections.observableArrayList();
    private StationBST stationTree = new StationBST(); // Binary search tree for stations
    @FXML
    public Button back2;
    @FXML
    public Button search;
    @FXML
    public Button filter;
    @FXML
    protected void handleBack2Button(ActionEvent event) throws IOException {
        Utilities.changeScene(event, "browse.fxml");
    }
    // Binary Search Tree Implementation
    public class StationBST {
        private class Node {
            String station;
            Node left, right;
            Node(String station) {
                this.station = station;
                left = right = null;}}
        private Node root;
        public void insert(String station) {
            root = insertRecursive(root, station);
        }
        private Node insertRecursive(Node root, String station) {
            if (root == null) {return new Node(station);}
            if (station.compareTo(root.station) < 0) {root.left = insertRecursive(root.left, station);}
            else if (station.compareTo(root.station) > 0) {root.right = insertRecursive(root.right, station);}
            return root;}

        public boolean search(String station) {
            return searchRecursive(root, station);
        }
        private boolean searchRecursive(Node root, String station) {
            if (root == null) {return false;}
            if (station.equals(root.station)) {return true;}
            return station.compareTo(root.station) < 0
                    ? searchRecursive(root.left, station)
                    : searchRecursive(root.right, station);
        }
    }
    public static class RouteData {
        private final String routeId;
        private final String stationPair;
        private final String departureTime;
        private final String arrivalTime;
        private final String voiceMessAP;
        private final String voiceMessAS;
        public RouteData(String routeId, String stationPair, String departureTime, String arrivalTime, String voiceMessAP, String voiceMessAS) {
            this.routeId = routeId;
            this.stationPair = stationPair;
            this.departureTime = departureTime;
            this.arrivalTime = arrivalTime;
            this.voiceMessAP = voiceMessAP;
            this.voiceMessAS = voiceMessAS;
        }
        public String getRouteId() {
            return routeId;
        }

        public String getStationPair() {
            return stationPair;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }

        public String getVoiceMessAP() {
            return voiceMessAP;
        }

        public String getVoiceMessAS() {
            return voiceMessAS;
        }
    }
    public class EmergencySound {
        private String fileName;
        private String filePath;

        public EmergencySound(String fileName, String filePath) {
            this.fileName = fileName;
            this.filePath = filePath;
        }

        public String getFileName() {
            return fileName;
        }

        public String getFilePath() {
            return filePath;
        }
    }

    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(new Date());
    }
    private String calculateFutureTime(double travelTimeInSeconds) {
        long currentTimeMillis = System.currentTimeMillis();
        long futureTimeMillis = currentTimeMillis + (long) (travelTimeInSeconds * 1000); // Add travel time in milliseconds

        // Format the time to a readable format (HH:mm:ss)
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        Date resultDate = new Date(futureTimeMillis);
        return sdf.format(resultDate);
    }
    private String calculateArrivalTime(String lastDepartureTime, double travelTimeInSeconds, int stopDurationInSeconds) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        long lastDepartureMillis = 0;
        try {
            lastDepartureMillis = sdf.parse(lastDepartureTime).getTime();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Calculate the new arrival time (previous departure + travel time + stop duration)
        long newArrivalMillis = lastDepartureMillis + (long) (travelTimeInSeconds * 1000) + (long) (stopDurationInSeconds * 1000);

        // Format the arrival time to a readable format
        return sdf.format(new Date(newArrivalMillis));
    }
    @FXML
    public void initialize() {
        emergencySounds.add(new EmergencySound("Skip Current Station", "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Generic (Active)/UnableToStop.mp3"));
        emergencySounds.add(new EmergencySound("Train Terminating Disembark", "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Generic (Active)/TrnTermDisembark.mp3"));
        emergencySounds.add(new EmergencySound("Inspection", "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Generic (Active)/SmartRider.mp3"));
        emergencySounds.add(new EmergencySound("Delay (Technical Fault)", "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Generic (Active)/TunnelDelay_Improved.mp3"));
        emergencySounds.add(new EmergencySound("Emergency (Evacuate)", "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Generic (Active)/TunnelEmergency_Improved.mp3"));

        EmergencyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getFileName()));

        // Set the button in the EmergencyVM column
        EmergencyVM.setCellFactory(new Callback<TableColumn<EmergencySound, String>, TableCell<EmergencySound, String>>() {
            @Override
            public TableCell<EmergencySound, String> call(TableColumn<EmergencySound, String> param) {
                return new TableCell<EmergencySound, String>() {
                    private final Button playButton = new Button("Play");

                    {
                        playButton.setOnAction(event -> {
                            EmergencySound sound = getTableView().getItems().get(getIndex());
                            playSound(sound.getFilePath());
                        });
                    }

                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(playButton);
                        }
                    }
                };
            }
        });

        EmergencyTable.setItems(emergencySounds);
        VoiceMessAP.setCellFactory(param -> new TableCell<RouteData, String>() {
            private final Button playButton = new Button("Play Voice Message");

            {
                playButton.setOnAction(event -> {
                    RouteData routeData = getTableView().getItems().get(getIndex());
                    String audioFilePath = routeData.getVoiceMessAP();
                    playSound(audioFilePath);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(playButton);
                }
            }
        });

        // Set up the button for VoiceMessAS column
        VoiceMessAS.setCellFactory(param -> new TableCell<RouteData, String>() {
            private final Button playButton = new Button("Play Voice Message");

            {
                playButton.setOnAction(event -> {
                    RouteData routeData = getTableView().getItems().get(getIndex());
                    String audioFilePath = routeData.getVoiceMessAS();
                    playSound(audioFilePath);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(playButton);
                }
            }
        });
    }

    private void playSound(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            Media media = new Media(file.toURI().toString());
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        } else {
            // Show error popup if no selection is made
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Input Error");
            alert.setHeaderText("Missing Information");
            alert.setContentText("Please store correct audio.");
            alert.showAndWait();
        }
    }
    // Update data in table
    public void setRouteCriteria(String departure, String terminus) {
        String routeText = departure + " - " + terminus;
        updateLabel(routeText);  // Update the label with the new data
        JSONObject routes = DataModel.getInstance().getRouteData().getJSONObject("routes");
        boolean dataExists = false;  // Flag to track if any route data is found
        String storeCurrentAT = null;
        String currentTime = getCurrentTime(); // Get initial current time for comparison

        for (String routeId : routes.keySet()) {
            JSONObject route = routes.getJSONObject(routeId);
            int counter = 1;
            if (route.optString("departure").equals(departure) && route.optString("terminus").equals(terminus)) {
                JSONArray stations = route.getJSONArray("stations");
                JSONObject travelTimes = route.getJSONObject("travel_times");
                List<String> stationPairs = new ArrayList<>();

                String lastDepartureTime = calculateFutureTime(0); // Starting from current time
                String arrivalTime = lastDepartureTime;

                // Split stations into pairs (e.g., "Station 1 → Station 2")
                for (int i = 0; i < stations.length() - 1; i++) {
                    String station1 = stations.getString(i);
                    String station2 = stations.getString(i + 1);
                    String pair = station1 + " → " + station2;
                    stationPairs.add(pair);

                    double travelTime = travelTimes.optDouble(station1 + "-" + station2, 0.0);

                    String departureTime;
                    if (i == 0) {
                        departureTime = lastDepartureTime;
                    } else {
                        // For subsequent segments, DT = AT of the previous row + 30 seconds
                        departureTime = calculateArrivalTime(storeCurrentAT, 0, 30);
                    }

                    // Calculate the new arrival time for this segment
                    arrivalTime = calculateArrivalTime(departureTime, travelTime, 0);
                    storeCurrentAT = arrivalTime;

                    String voiceMessAS = "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Route Related/" + route.optJSONObject("AtStationVoiceMessage").optString(String.valueOf(counter)) + ".mp3";
                    String voiceMessAP = "C:/CSIA/JavaFX/perth_map_export-master/PTA audio recording/Route Related/" + route.optJSONObject("ApproachStationVoiceMessage").optString(String.valueOf(counter)) + ".mp3";
                    counter++;

                    RouteData routeData = new RouteData(routeId, pair, departureTime, arrivalTime, voiceMessAP, voiceMessAS);
                    data.add(routeData);
                    dataExists = true; // Set flag to true since data was found

                    // Set lastDepartureTime for the next segment
                    lastDepartureTime = departureTime;
                }
            }
        }

        if (!dataExists) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Input Error");
            alert.setHeaderText("Information formatting error");
            alert.setContentText("Please excel file");
            alert.showAndWait();
        }
        for (RouteData route : data) {
            String[] stations = route.getStationPair().split(" → ");
            for (String station : stations) {
                stationTree.insert(station);
            }
        }
        LineNo.setCellValueFactory(new PropertyValueFactory<>("routeId"));
        route.setCellValueFactory(new PropertyValueFactory<>("stationPair"));
        DT.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        AT.setCellValueFactory(new PropertyValueFactory<>("arrivalTime"));
        VoiceMessAP.setCellValueFactory(new PropertyValueFactory<>("voiceMessAP"));
        VoiceMessAS.setCellValueFactory(new PropertyValueFactory<>("voiceMessAS"));

        routeTable.setItems(data);
    }
    @FXML
    private void handleSearch() {
        String searchInput = searchField.getText().trim();
        if (searchInput.isEmpty()) {
            routeTable.setItems(data);
            return;
        }

        // Search in BST
        if (stationTree.search(searchInput)) {
            ObservableList<RouteData> filteredData = FXCollections.observableArrayList();
            for (RouteData route : data) {
                if (route.getStationPair().contains(searchInput)) {
                    filteredData.add(route);
                }
            }
            routeTable.setItems(filteredData);
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Search Result");
            alert.setHeaderText(null);
            alert.setContentText("Station not found!");
            alert.showAndWait();
        }
    }
}
