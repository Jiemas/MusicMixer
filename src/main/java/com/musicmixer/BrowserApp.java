package com.musicmixer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
// import javafx.scene.control.Button;
// import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.scene.Parent;

// import javafx.scene.image.Image;
// import javafx.scene.image.ImageView;

import java.io.IOException;
import java.net.URL;

import com.musicmixer.controller.MainViewController;

public class BrowserApp extends Application {

    // private AppController controller = new AppController();

    @Override
    public void start(Stage stage) throws IOException {
        // Button generateBtn = new Button("Generate Playlist");
        // Button playBtn = new Button("Play");

        // generateBtn.setOnAction(e -> {
        //     controller.generatePlaylist();
        // });

        // playBtn.setOnAction(e -> {
        //     try {
        //         controller.playPlaylist(controller.generatePlaylist());
        //     } catch (Exception ex) {
        //         ex.printStackTrace();
        //     }
        // });



        // String imageUrl = "https://i.ytimg.com/vi/x3rDLizb4sI/hqdefault.jpg";

        // // Create an Image object from the URL
        // Image image = new Image(imageUrl);

        // // Create an ImageView to display the image
        // ImageView imageView = new ImageView(image);

        // VBox root = new VBox(10, generateBtn, playBtn, imageView);

        // stage.setScene(new Scene(root, 300, 200));
        // stage.setTitle("Music Mixer");
        // stage.show();


        URL location = getClass().getResource("/UI/main.fxml");
        FXMLLoader loader = new FXMLLoader(location);

        MainViewController controller = loader.getController();

        Parent root = loader.load();

        stage.setScene(new Scene(root));
        stage.setTitle("Music Mixer");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}