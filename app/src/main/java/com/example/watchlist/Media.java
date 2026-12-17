package com.example.watchlist;

/*
- Projet        : Watchlist - Application mobile de gestion des films et séries
- Fichier       : Media.java
- Description   : Modèle représentant un film ou une série dans la watchlist
- Responsable(s):
- - BARAOUZE Khadija
- - NOURI IMANE
 */
public class Media {
    private int id;
    private String title;
    private String type;        // "Film" ou "Série"
    private String genre;
    private String status;      // "À voir", "En cours", "Terminé"
    private float rating;
    private String releaseDate;
    private String reminderTime;
    private boolean favorite;
    private String synopsis;
    private String posterUrl;
    private String videoUrl;

    public Media(int id, String title, String type, String genre, String status,
                 float rating, String releaseDate, String reminderTime,
                 boolean favorite, String synopsis) {
        this(id, title, type, genre, status, rating, releaseDate, reminderTime,
                favorite, synopsis, "", "");
    }

    public Media(int id, String title, String type, String genre, String status,
                 float rating, String releaseDate, String reminderTime,
                 boolean favorite, String synopsis, String posterUrl, String videoUrl) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.genre = genre;
        this.status = status;
        this.rating = rating;
        this.releaseDate = releaseDate;
        this.reminderTime = reminderTime;
        this.favorite = favorite;
        this.synopsis = synopsis;
        this.posterUrl = posterUrl != null ? posterUrl : "";
        this.videoUrl = videoUrl != null ? videoUrl : "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public String getReminderTime() { return reminderTime; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl != null ? posterUrl : ""; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl != null ? videoUrl : ""; }
}