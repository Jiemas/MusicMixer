package com.musicmixer.model;

import org.apache.commons.collections4.queue.CircularFifoQueue;

import ai.onnxruntime.OrtException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.musicmixer.model.PlaylistElement.ThumbnailInfo;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Video {
    private String id;
    private String channelTitle;
    private String channelId;
    private String title;
    private String description;
    private String songId;
    private String simpleTitle;
    private String embedString;
    private ThumbnailInfo thumbnailInfo;
    private List<String> simpleChannelTitles;
    private CircularFifoQueue<Integer> mostRecentPositions;
    private float[] embed;

    private int queueSize = 32;

    public Video() {}

    public Video(PlaylistElement element, SimilaritySearcher embedder, 
        List<String> argSimpleChannelTitles, Artists artists) throws OrtException {
            PlaylistElement.Snippet snippet = element.getSnippet();
            id = element.getContentDetails().getVideoId();

            channelTitle = snippet.getVideoOwnerChannelTitle();
            channelId = snippet.getVideoOwnerChannelId();
            title = snippet.getTitle();
            description = snippet.getDescription();
            mostRecentPositions = new CircularFifoQueue<>(queueSize);
            thumbnailInfo = snippet.getThumbnails().getHigh();
            simpleChannelTitles = argSimpleChannelTitles;
            simpleTitle = StringProcessor.removeArtists(StringProcessor.simplify(title), artists);
            embedString = "title " + simpleTitle + " " + simpleTitle + " " + simpleTitle + " artist ";
            for (String title : simpleChannelTitles) {
                embedString += title + " ";
            }
            embed = embedder.embed(embedString);
    }

    public void queue(Integer x) {
        mostRecentPositions.add(x);
    }

    public void setSongId(String id) {
        songId = id;
    }

    public String getId() {
        return id;
    }
    public String getChannelTitle() {
        return channelTitle;
    }
    public String getChannelId() {
        return channelId;
    }    
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getSongId() {
        return songId;
    }
    public CircularFifoQueue<Integer> getMostRecentPositions() {
        return mostRecentPositions;
    }
    public List<String> getSimpleChannelTitles() {
      return simpleChannelTitles;
    }
    public String getSimpleTitle() {
      return simpleTitle;
    }
    public String getEmbedString() {
      return embedString;
    }
    public float[] getEmbed() {
      return embed;
    }
    public ThumbnailInfo getThumbnailInfo() {
        return thumbnailInfo;
    }
    public double compare(Video video) {
        return SimilaritySearcher.cosine(embed, video.getEmbed());
    }
    public double calculateAveragePosition() {
        return mostRecentPositions.stream()
            .mapToInt(Integer::intValue) // Convert Integer objects to primitive int values
            .average()                   // Calculate the average, returns OptionalDouble
            .orElse(0.0);
    }

}