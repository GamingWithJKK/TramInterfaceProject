package com.example.demo;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;



public class Utilities {
    public static void changeScene(ActionEvent event, String fxmlFile){
        System.out.println("Attempting to change scene to: " + fxmlFile);
        Parent root = null;
        try {
            FXMLLoader loader = new FXMLLoader(Utilities.class.getResource(fxmlFile));
            if (loader.getLocation() == null) {
                System.out.println("Error: FXML file not found!");
                return;
            }
            root = loader.load();
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
            System.out.println("Scene changed successfully!");
        } catch (IOException e){
            System.out.println("Error loading FXML:");
            e.printStackTrace();
        }
    }
}