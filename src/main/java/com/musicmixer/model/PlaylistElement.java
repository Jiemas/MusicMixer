package com.musicmixer.model;
import com.google.api.services.youtube.model.PlaylistItem;
import com.google.api.services.youtube.model.PlaylistItemContentDetails;
import com.google.api.services.youtube.model.PlaylistItemSnippet;
import com.google.api.services.youtube.model.Thumbnail;
import com.google.api.services.youtube.model.ThumbnailDetails;

public class PlaylistElement {

    public ContentDetails contentDetails;
    public String etag;
    public String id;
    public String kind;
    public Snippet snippet;

    public static class ContentDetails {
        public String videoId;
        public TimeInfo videoPublishedAt;

        public String getVideoId() {
          return videoId;
        }
    }

    public static class Snippet {
        public String channelId;
        public String channelTitle;
        public String description;
        public String playlistId;
        public Long position;
        public TimeInfo publishedAt;
        public ResourceId resourceId;
        public Thumbnails thumbnails;
        public String title;
        public String videoOwnerChannelTitle;
        public String videoOwnerChannelId;

        public String getChannelId() {
            return channelId;
        }

        public String getChannelTitle() {
            return channelTitle;
        }

        public String getDescription() {
            return description;
        }

        public String getTitle() {
            return title;
        }

        public String getVideoOwnerChannelTitle() {
            return videoOwnerChannelTitle;
        }
        public String getVideoOwnerChannelId() {
            return videoOwnerChannelId;
        }
        public Thumbnails getThumbnails() {
            return thumbnails;
        }
    }

    public static class ResourceId {
        public String kind;
        public String videoId;
    }

    public static class Thumbnails {
        public ThumbnailInfo defaultThumbnail;
        public ThumbnailInfo high;
        public ThumbnailInfo medium;
        public ThumbnailInfo standard;

        public ThumbnailInfo getHigh() {
            return high;
        }
        public ThumbnailInfo getDefaultThumbnail() {
            return defaultThumbnail;
        }
    }

    public static class ThumbnailInfo {
        private Long height;
        private Long width;
        private String url;

        public Long getHeight() {
            return height;
        }
        public Long getWidth() {
            return width;
        }
        public String getUrl() {
            return url;
        }
    
    }

    public static class TimeInfo {
        public long value;
        public boolean dateOnly;
        public int timeZoneShift;
    }

    public ContentDetails getContentDetails() {
      return contentDetails;
    }

    public Snippet getSnippet() {
        return snippet;
    }

    public static PlaylistElement map(PlaylistItem apiItem) {
        if (apiItem == null) return null;

        PlaylistElement itemJson = new PlaylistElement();

        // -------------------
        // ContentDetails
        // -------------------
        PlaylistItemContentDetails contentDetails = apiItem.getContentDetails();
        if (contentDetails != null) {
            PlaylistElement.ContentDetails cd = new PlaylistElement.ContentDetails();
            cd.videoId = contentDetails.getVideoId();
            if (contentDetails.getVideoPublishedAt() != null) {
                PlaylistElement.TimeInfo ti = new PlaylistElement.TimeInfo();
                ti.value = contentDetails.getVideoPublishedAt().getValue();
                // ti.dateOnly = contentDetails.getVideoPublishedAt().getDateOnly();
                ti.timeZoneShift = contentDetails.getVideoPublishedAt().getTimeZoneShift();
                cd.videoPublishedAt = ti;
            }
            itemJson.contentDetails = cd;
        }

        // -------------------
        // Other metadata
        // -------------------
        itemJson.etag = apiItem.getEtag();
        itemJson.id = apiItem.getId();
        itemJson.kind = apiItem.getKind();

        // -------------------
        // Snippet
        // -------------------
        if (apiItem.getSnippet() != null) {
            PlaylistElement.Snippet sn = new PlaylistElement.Snippet();
            sn.channelId = apiItem.getSnippet().getChannelId();
            sn.channelTitle = apiItem.getSnippet().getChannelTitle();
            sn.description = apiItem.getSnippet().getDescription();
            sn.playlistId = apiItem.getSnippet().getPlaylistId();
            sn.position = apiItem.getSnippet().getPosition();

            if (apiItem.getSnippet().getPublishedAt() != null) {
                PlaylistElement.TimeInfo ti = new PlaylistElement.TimeInfo();
                ti.value = apiItem.getSnippet().getPublishedAt().getValue();
                // ti.dateOnly = apiItem.getSnippet().getPublishedAt().getDateOnly();
                ti.timeZoneShift = apiItem.getSnippet().getPublishedAt().getTimeZoneShift();
                sn.publishedAt = ti;
            }

            // ResourceId
            com.google.api.services.youtube.model.ResourceId rid = apiItem.getSnippet().getResourceId();
            if (rid != null) {
                ResourceId rj = new PlaylistElement.ResourceId();
                rj.kind = rid.getKind();
                rj.videoId = rid.getVideoId();
                sn.resourceId = rj;
            }

            // Thumbnails
            ThumbnailDetails thumbs = apiItem.getSnippet().getThumbnails();
            if (thumbs != null) {
                PlaylistElement.Thumbnails tj = new PlaylistElement.Thumbnails();
                tj.defaultThumbnail = mapThumbnail(thumbs.getDefault());
                tj.high = mapThumbnail(thumbs.getHigh());
                tj.medium = mapThumbnail(thumbs.getMedium());
                tj.standard = mapThumbnail(thumbs.getStandard());
                sn.thumbnails = tj;
            }

            sn.title = apiItem.getSnippet().getTitle();

            PlaylistItemSnippet snippet = apiItem.getSnippet();
            Object ownerTitle = snippet.get("videoOwnerChannelTitle");
            Object ownerId = snippet.get("videoOwnerChannelId");

            if (ownerTitle != null) sn.videoOwnerChannelTitle = ownerTitle.toString();
            if (ownerId != null) sn.videoOwnerChannelId = ownerId.toString();

            itemJson.snippet = sn;
        }

        return itemJson;
    }

    private static PlaylistElement.ThumbnailInfo mapThumbnail(Thumbnail t) {
        if (t == null) return null;
        PlaylistElement.ThumbnailInfo ti = new PlaylistElement.ThumbnailInfo();
        ti.height = t.getHeight() != null ? t.getHeight() : 0;
        ti.width = t.getWidth() != null ? t.getWidth() : 0;
        ti.url = t.getUrl();
        return ti;
    }
}