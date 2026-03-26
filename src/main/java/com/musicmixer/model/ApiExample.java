package com.musicmixer.model;

/**
 * Sample Java code for youtube.playlists.list
 * See instructions for running these code samples locally:
 * https://developers.google.com/explorer-help/code-samples#java
 */

// import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;

import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.YouTubeRequestInitializer;
import com.google.api.services.youtube.model.PlaylistItem;
import com.google.api.services.youtube.model.PlaylistItemListResponse;
// import com.google.api.services.youtube.model.PlaylistListResponse;

import ai.onnxruntime.OrtException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class ApiExample {
    private static final String CLIENT_SECRETS= "client_secret.json";
    private static final Collection<String> SCOPES =
        Arrays.asList("https://www.googleapis.com/auth/youtube.readonly");

    private static final String APPLICATION_NAME = "API code samples";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

    /**
     * Create an authorized Credential object.
     *
     * @return an authorized Credential object.
     * @throws IOException
     */
    public static Credential authorize(final NetHttpTransport httpTransport) throws IOException {
        // Load client secrets.
        InputStream in = ApiExample.class.getResourceAsStream(CLIENT_SECRETS);
        GoogleClientSecrets clientSecrets =
          GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
        // Build flow and trigger user authorization request.
        GoogleAuthorizationCodeFlow flow =
            new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets, SCOPES)
            .build();
        Credential credential =
            new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
        return credential;
    }

    /**
     * Build and return an authorized API client service.
     *
     * @return an authorized API client service
     * @throws GeneralSecurityException, IOException
     */
    public static YouTube getService() throws GeneralSecurityException, IOException {
        final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        Credential credential = authorize(httpTransport);
        return new YouTube.Builder(httpTransport, JSON_FACTORY, credential)
            .setApplicationName(APPLICATION_NAME)
            .build();
    }

    /**
     * Build and return an unauthorized API client service.
     *
     * @return an unauthorized API client service
     * @throws GeneralSecurityException, IOException
     */
    public static YouTube getServiceUnauthorized() throws GeneralSecurityException, IOException {
final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        
        // TODO REMEMBER TO MOVE THIS, JUST FOR TESTING PURPOSES!!!!
        String myApiKey = "AIzaSyBmcgwzy-WdAiAEl2e_2dF9sR4zVsvhdRA"; 

        // 1. Pass a blank initializer (request -> {}) instead of a Credential
        return new YouTube.Builder(httpTransport, JSON_FACTORY, request -> {})
            .setApplicationName(APPLICATION_NAME)
            // 2. Automatically attach the API key to every outgoing request
            .setYouTubeRequestInitializer(new YouTubeRequestInitializer(myApiKey))
            .build();
    }

    private static List<PlaylistElement> convertPlaylistItemsToElements(List<PlaylistItem> playlist) {
        List<PlaylistElement> newPlaylist = new ArrayList<>();
        for (PlaylistItem item : playlist) {
            newPlaylist.add(PlaylistElement.map(item));
        }
        return newPlaylist;

    }

    /**
     * Returns list of PlaylistItem elements in playlist identified by playlistId
     * 
     * @param youtubeService the client service used to ping the Youtube API
     * @param playlistId the id to identify the playlist to get videos from
     * @throws GeneralSecurityException
     * @throws IOException
     * @throws GoogleJsonResponseException
     */
    public static List<PlaylistElement> getPlaylistItems(YouTube youtubeService, String playlistId) throws GeneralSecurityException, IOException, GoogleJsonResponseException {
        String nextPageToken = null;
        List<PlaylistElement> playlistVideos = new ArrayList<PlaylistElement>();
        do {
            YouTube.PlaylistItems.List request =
                    youtubeService.playlistItems().list("snippet,contentDetails");

            request.setPlaylistId(playlistId);
            request.setMaxResults(50L);
            request.setPageToken(nextPageToken);

            PlaylistItemListResponse response = request.execute();
            playlistVideos.addAll(convertPlaylistItemsToElements(response.getItems()));
            nextPageToken = response.getNextPageToken();

        } while (nextPageToken != null);
        return playlistVideos;
    }

    private static <T> T loadObjFromJsonFile(String fileName, Class<T> clazz) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(new File(fileName), clazz);
    }
    private static <T> T loadObjFromJsonFile(String fileName, TypeReference<T> typeRef) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            File file = new File(fileName);
            return objectMapper.readValue(file, typeRef);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static <T> void saveObjToJsonFile(String fileName, T obj) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        String objString = mapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(obj);

        Path file = Paths.get(fileName);
        Files.writeString(file, objString);
    }

    /**
     * Call function to create API service object. Define and
     * execute API request. Print API response.
     *
     * @throws GeneralSecurityException, IOException, GoogleJsonResponseException
     */
    public static void main(String[] args)
        throws GeneralSecurityException, IOException, GoogleJsonResponseException, OrtException {
        List<List<PlaylistElement>> playlists = new ArrayList<>();

        YouTube youtubeService = getService();
        // YouTube youtubeService = getServiceUnauthorized();
        String[] playlistIds = {"RD2aK1K2EgaRQ"};
        // String[] addedArtists = {"kasane teto", "jungkook", "sena", "gumi"};
        for (String playlistId : playlistIds) {
            playlists.add(getPlaylistItems(youtubeService, playlistId));
        }
        Mixes testMixes = new Mixes();
        Videos testVideos = new Videos();
        Artists testArtists = new Artists();
        SimilaritySearcher testEmbedder = new SimilaritySearcher();
        Songs testSongs = new Songs();
        for (int i = 0; i < playlists.size(); i++) {
            // List<PlaylistElement> testPlaylist = loadObjFromJsonFile("testPlaylist6-" + i + ".json", new TypeReference<List<PlaylistElement>>() {});
            testMixes.processPlaylist(playlists.get(i), playlistIds[i], testVideos, testArtists, testEmbedder, testSongs);
        }
        PlaylistGenerator testGenerator = new PlaylistGenerator();
        HashMap<String, Integer> blacklistedArtists = new HashMap<>(Map.of("UCe82o8G7z0bFXI2U092nteA", 1));
        HashMap<String, Integer> blacklistedSongs = new HashMap<>(Map.of("f807f88d-f566-4c3c-8ce5-0eebf0725132", 1));
        List<String> blacklistedWords = new ArrayList<>(Arrays.asList("roblox", "forsaken", "stetson"));
        testGenerator.setbalancedFlag(false);
        testGenerator.setRandomizedFlag(true);
        testGenerator.setArtistBlacklistFlag(true);
        testGenerator.setSongBlacklistFlag(true);
        testGenerator.setWordBlacklistFlag(true);
        testGenerator.setBlacklistedArtists(blacklistedArtists);
        testGenerator.setBlacklistedSongs(blacklistedSongs);
        testGenerator.setBlacklistedWords(blacklistedWords);

        saveObjToJsonFile("testGenPlaylist6.json", testGenerator.generate(testMixes, testVideos, testSongs, playlistIds[0]));




        // Mixes testMixes = loadObjFromJsonFile("testMixes4.json", Mixes.class);
        // Videos testVideos = loadObjFromJsonFile("testVideos10.json", Videos.class);
        // Songs testSongs = loadObjFromJsonFile("testSongs5.json", Songs.class);
        // PlaylistGenerator testGenerator = new PlaylistGenerator();
        // saveObjToJsonFile("testGenPlaylist1.json", testGenerator.generate(testMixes, testVideos, testSongs, "RD-eDYT_20YhM"));

        // ProcessBuilder pb = new ProcessBuilder("node", "player.js");
        // pb.inheritIO();
        // pb.start();

        // for (Song song : testSongs.getSongMap().values()) {
        //     if (song.getVideoIds().size() > 1) {
        //         for (String id : song.getVideoIds()) {
        //             Video video = testVideos.getVideoMap().get(id);
        //             System.out.println(video.getTitle());
        //         }
        //         System.out.println();
        //     }
        // }

        // Mixes testMixes = new Mixes();
        // Videos testVideos = new Videos();
        // Artists testArtists = new Artists();
        // SimilaritySearcher testEmbedder = new SimilaritySearcher();
        // Songs testSongs = new Songs();
        // for (int i = 0; i < 4; i++) {
        //     List<PlaylistElement> testPlaylist = loadObjFromJsonFile("testPlaylist6-" + i + ".json", new TypeReference<List<PlaylistElement>>() {});
        //     testMixes.processPlaylist(testPlaylist, playlistIds[i], testVideos, testArtists, testEmbedder, testSongs);
        // }
        // saveObjToJsonFile("testArtists5.json", artists);

        

        // saveObjToJsonFile("testMixes4.json", testMixes);
        // saveObjToJsonFile("testVideos10.json", testVideos);
        // saveObjToJsonFile("testSongs5.json", testSongs);
        // saveObjToJsonFile("testArtists6.json", testArtists);

    }
}
// Mix database that stores the order of videos
// Video database that stores all seen videos, their frequency in the mixes, and maybe order
// Song database that stores all unique songs and videos covering the song