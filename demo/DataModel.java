package com.example.demo;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
public class DataModel {
    private static DataModel instance;
    private JSONObject routeData;
    private final List<DataUpdateListener> listeners = new ArrayList<>();
    private DataModel() {}
    public static synchronized DataModel getInstance() {
        if (instance == null) {instance = new DataModel();}
        return instance;}
    public void loadData(String jsonPath) {
        try (FileReader reader = new FileReader(jsonPath)) {
            this.routeData = new JSONObject(new JSONTokener(reader));
            notifyListeners();  // Notifies the inspector when data is updated
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public JSONObject getRouteData() {return routeData;}
    public void addListener(DataUpdateListener listener) {listeners.add(listener);}
    public void removeListener(DataUpdateListener listener) {listeners.remove(listener);}
    private void notifyListeners() {
        for (DataUpdateListener listener : listeners) {
            listener.onDataUpdated();}}
    public interface DataUpdateListener { void onDataUpdated();}
}
