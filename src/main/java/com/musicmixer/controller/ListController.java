package com.musicmixer.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.Node;

import java.util.List;
import java.io.IOException;
import java.util.ArrayList;


import com.musicmixer.model.ApiExample;
import com.musicmixer.model.Video;
import com.musicmixer.model.Videos;



public class ListController {

    @FXML
    private ListView<Video> mixView;

    public void initialize() throws IOException {
        mixView.setCellFactory(listView -> new ListCell<Video>() {
        @Override
            protected void updateItem(Video video, boolean empty) {
                super.updateItem(video, empty);

                if (empty || video == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    try {
                        FXMLLoader loader = new FXMLLoader(
                            getClass().getResource("/UI/listElement.fxml")
                        );

                        Node node = loader.load();
                        ListElementController controller = loader.getController();
                        controller.setData(video);

                        setGraphic(node);

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });


        Videos testVideos = ApiExample.loadObjFromJsonFile("testVideos11.json", Videos.class);
        List<Video> listVideos = new ArrayList<>(testVideos.getVideoMap().values());

        ObservableList<Video> videos = FXCollections.observableArrayList(
            listVideos
        );

        mixView.setItems(videos);
    }

}