package com.musicmixer;

import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;


public class MainViewController {

    // private AppController appController;

    // public void setAppController(AppController appController) {
    //     this.appController = appController;
    // }

    // @FXML
    // private Button generateButton;

    // @FXML
    // private Button playButton;

    // @FXML
    // private ListView<String> playlistView;

    // @FXML
    // private void onGenerateClicked() {
    //     Playlist playlist = appController.generatePlaylist();
    //     playlistView.getItems().setAll(playlist.getVideoIds());
    // }

    // @FXML
    // private void onPlayClicked() {
    //     Playlist playlist = new Playlist();
    //     playlist.setVideoIds(playlistView.getItems());

    //     new Thread(() -> appController.playPlaylist(playlist)).start();
    // }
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