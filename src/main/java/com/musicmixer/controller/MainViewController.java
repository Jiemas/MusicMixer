package com.musicmixer.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

public class MainViewController {

    @FXML
    private BorderPane rootPane;

    private void setCenter(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/UI/" + fxml)
            );
            Parent view = loader.load();

            rootPane.setCenter(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onHomeClicked() {
        setCenter("home.fxml");
    }

    @FXML
    private void onMixClicked() {
        setCenter("list.fxml");
    }

}