package com.musicmixer.controller;

import javafx.fxml.FXML;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Rectangle2D;
import com.musicmixer.model.Video;
import com.musicmixer.model.PlaylistElement;

public class ListElementController {

    @FXML
    private ImageView thumbnail;

    @FXML
    private Label titleLabel;

    @FXML
    private Label artistLabel;

    public void setData(Video video) {
        PlaylistElement.ThumbnailInfo thumbnailInfo = video.getThumbnailInfo();

        Image thumbnailImage = new Image(thumbnailInfo.getUrl(), true);
        Rectangle2D viewportRect = new Rectangle2D(0, 45, thumbnailInfo.getWidth(), thumbnailInfo.getHeight() - 91);
        thumbnail.setImage(thumbnailImage);
        thumbnail.setViewport(viewportRect);
        thumbnail.setSmooth(true);
        
        thumbnail.setCache(true);
        titleLabel.setText(video.getTitle());
        artistLabel.setText(video.getChannelTitle());
    }
}