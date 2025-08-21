package com.example.demo;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import java.io.IOException;

public class menuController {
    @FXML
    protected void handleStartButton(ActionEvent event) throws IOException {
        Utilities.changeScene(event, "browse.fxml");}
}
