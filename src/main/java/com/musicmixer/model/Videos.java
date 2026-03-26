package com.musicmixer.model;

import java.util.HashMap;
import org.apache.commons.collections4.queue.CircularFifoQueue;

import ai.onnxruntime.OrtException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
class Video {
    private String id;
    private String channelTitle;
    private String channelId;
    private String title;
    private String description;
    private String songId;
    private String simpleTitle;
    private String embedString;
    private List<String> simpleChannelTitles;
    private CircularFifoQueue<Integer> mostRecentPositions;
    private float[] embed;

    public Video() {}

    public Video(
        String argId, String argChannelTitle, String argChannelId, String argTitle, 
        String argDesc, int queueSize, List<String> argSimpleChannelTitles, 
        String argSimpleTitle, SimilaritySearcher embedder) throws OrtException 
        {
            id = argId;
            channelTitle = argChannelTitle;
            channelId = argChannelId;
            title = argTitle;
            description = argDesc;
            simpleChannelTitles = argSimpleChannelTitles;
            simpleTitle = argSimpleTitle;
            embedString = "title " + simpleTitle + " " + simpleTitle + " " + simpleTitle + " artist ";
            for (String title : simpleChannelTitles) {
              embedString += title + " ";
            }
            mostRecentPositions = new CircularFifoQueue<>(queueSize);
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

class Videos {
    private HashMap<String, Video> videoMap = new HashMap<>();

    public void processPlaylistElement(
        PlaylistElement element, List<String> simpleChannelTitles, Artists artists, 
        SimilaritySearcher embedder, Songs songs) throws OrtException {
            String videoId = element.getContentDetails().getVideoId();
            if (videoMap.containsKey(videoId)) {
                Video video = videoMap.get(videoId);
                // if (video.songId == null) {
                //     songs.processVideo(this, video);
                // }
                return;
            }
            PlaylistElement.Snippet snippet = element.getSnippet();
            String channelTitle = snippet.getVideoOwnerChannelTitle();
            String channelId = snippet.getVideoOwnerChannelId();
            String title = snippet.getTitle();
            String description = snippet.getDescription();
            String simpleTitle = StringProcessor.removeArtists(StringProcessor.simplify(title), artists);
            // float[] embed = embedder.embed(embedder.normalize(element));
            Video newVideo = new Video(videoId, channelTitle, channelId, title, description, 32, simpleChannelTitles, simpleTitle, embedder);
            videoMap.put(videoId, newVideo);
            songs.processVideo(this, newVideo);
    }

    public HashMap<String, Video> getVideoMap() {
        return videoMap;
    }

    public void updateRecentPositions(String videoId, int position, int maxPosition) {
        videoMap.get(videoId).queue((int) (((double) position / (double) maxPosition) * 100));
    }

}