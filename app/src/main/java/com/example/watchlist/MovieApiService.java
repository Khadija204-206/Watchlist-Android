package com.example.watchlist;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * REST API client for fetching real-time movie and series metadata, posters, and trailers
 * from iTunes Movies API, Studio Ghibli API, and TVMaze API (no API key required),
 * with optional OMDb API support.
 */
public class MovieApiService {

    public static final String FILTER_ALL = "ALL";
    public static final String FILTER_MOVIE = "MOVIE";
    public static final String FILTER_SERIES = "SERIES";

    // Optional: paste an OMDb API key (https://www.omdbapi.com/apikey.aspx) to enrich movie searches
    private static final String OMDB_API_KEY = "";

    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 10000;

    public interface ApiListCallback {
        void onSuccess(List<Media> results);
        void onError(String message);
    }

    public interface SingleMatchCallback {
        void onFound(Media media);
        void onNotFound();
        void onError(String message);
    }

    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final String movieLabel;
    private final String seriesLabel;
    private final String defaultStatus;

    public MovieApiService(Context context) {
        Context app = context.getApplicationContext();
        this.movieLabel = app.getString(R.string.type_movie);
        this.seriesLabel = app.getString(R.string.type_series);
        this.defaultStatus = app.getString(R.string.status_to_watch);
    }

    public void fetchPopularMedia(String filterType, ApiListCallback callback) {
        executor.execute(() -> {
            List<Media> combined = new ArrayList<>();
            Exception lastError = null;

            if (FILTER_ALL.equals(filterType) || FILTER_MOVIE.equals(filterType)) {
                try {
                    String itunesJson = httpGet("https://itunes.apple.com/search?term=batman&limit=25");
                    combined.addAll(parseItunesMoviesJson(itunesJson, movieLabel, defaultStatus));
                } catch (Exception e) {
                    lastError = e;
                }
                try {
                    String ghibliJson = httpGet("https://ghibliapi.vercel.app/films?limit=10");
                    combined.addAll(parseGhibliMoviesJson(ghibliJson, movieLabel, defaultStatus));
                } catch (Exception e) {
                    lastError = e;
                }
            }

            if (FILTER_ALL.equals(filterType) || FILTER_SERIES.equals(filterType)) {
                try {
                    String tvMazeJson = httpGet("https://api.tvmaze.com/shows?page=0");
                    combined.addAll(parseTvMazeShowsJson(tvMazeJson, seriesLabel, defaultStatus, 15));
                } catch (Exception e) {
                    lastError = e;
                }
            }

            List<Media> deduped = deduplicateByTitleAndType(combined);
            Exception finalError = lastError;
            mainHandler.post(() -> {
                if (deduped.isEmpty() && finalError != null) {
                    callback.onError(finalError.getMessage() != null
                            ? finalError.getMessage() : "Erreur réseau");
                } else {
                    callback.onSuccess(deduped);
                }
            });
        });
    }

    public void searchMedia(String query, String filterType, ApiListCallback callback) {
        String trimmed = query != null ? query.trim() : "";
        if (trimmed.isEmpty()) {
            fetchPopularMedia(filterType, callback);
            return;
        }

        executor.execute(() -> {
            List<Media> combined = new ArrayList<>();
            Exception lastError = null;
            String encoded = urlEncode(trimmed);

            if (FILTER_ALL.equals(filterType) || FILTER_MOVIE.equals(filterType)) {
                try {
                    String itunesJson = httpGet("https://itunes.apple.com/search?term=" + encoded + "&limit=50");
                    combined.addAll(parseItunesMoviesJson(itunesJson, movieLabel, defaultStatus));
                } catch (Exception e) {
                    lastError = e;
                }

                if (!OMDB_API_KEY.isEmpty()) {
                    try {
                        String omdbJson = httpGet("https://www.omdbapi.com/?apikey=" + OMDB_API_KEY
                                + "&s=" + encoded + "&type=movie");
                        combined.addAll(parseOmdbSearchJson(omdbJson, movieLabel, defaultStatus));
                    } catch (Exception e) {
                        lastError = e;
                    }
                }
            }

            if (FILTER_ALL.equals(filterType) || FILTER_SERIES.equals(filterType)) {
                try {
                    String tvMazeJson = httpGet("https://api.tvmaze.com/search/shows?q=" + encoded);
                    combined.addAll(parseTvMazeSearchJson(tvMazeJson, seriesLabel, defaultStatus));
                } catch (Exception e) {
                    lastError = e;
                }
            }

            List<Media> deduped = deduplicateByTitleAndType(combined);
            Exception finalError = lastError;
            mainHandler.post(() -> {
                if (deduped.isEmpty() && finalError != null) {
                    callback.onError(finalError.getMessage() != null
                            ? finalError.getMessage() : "Erreur réseau");
                } else {
                    callback.onSuccess(deduped);
                }
            });
        });
    }

    public void lookupBestMatch(String title, boolean isSeries, SingleMatchCallback callback) {
        String filter = isSeries ? FILTER_SERIES : FILTER_MOVIE;
        searchMedia(title, filter, new ApiListCallback() {
            @Override
            public void onSuccess(List<Media> results) {
                if (results.isEmpty()) {
                    callback.onNotFound();
                } else {
                    callback.onFound(results.get(0));
                }
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    private static String httpGet(String urlString) throws IOException {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "WatchlistAndroid/1.0");

            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? conn.getInputStream() : conn.getErrorStream();
            if (stream == null) {
                throw new IOException("HTTP " + code);
            }
            String body = readStream(stream);
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + ": " + body);
            }
            return body;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String readStream(InputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return value.replace(" ", "%20");
        }
    }

    // ==================== PURE JSON PARSERS ====================

    public static List<Media> parseItunesMoviesJson(String json, String movieLabel, String defaultStatus)
            throws JSONException {
        List<Media> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        JSONObject root = new JSONObject(json);
        JSONArray results = root.optJSONArray("results");
        if (results == null) {
            return list;
        }
        for (int i = 0; i < results.length(); i++) {
            JSONObject obj = results.optJSONObject(i);
            if (obj == null) continue;
            if (!"feature-movie".equals(obj.optString("kind"))) {
                continue;
            }
            String title = obj.optString("trackName", "").trim();
            if (title.isEmpty()) continue;

            String genre = mapGenreToAppGenre(obj.optString("primaryGenreName", "Action"));
            String releaseRaw = obj.optString("releaseDate", "");
            String releaseDate = releaseRaw.length() >= 10 ? releaseRaw.substring(0, 10) : "2024-01-01";
            String synopsis = obj.optString("longDescription",
                    obj.optString("shortDescription", "Synopsis non disponible."));
            String artwork = obj.optString("artworkUrl100", "");
            if (!artwork.isEmpty()) {
                artwork = artwork.replace("100x100bb", "500x500bb");
            }
            String previewUrl = obj.optString("previewUrl", "");

            list.add(new Media(
                    0,
                    title,
                    movieLabel,
                    genre,
                    defaultStatus,
                    4.0f,
                    releaseDate,
                    "20:00",
                    false,
                    synopsis,
                    artwork,
                    previewUrl
            ));
        }
        return list;
    }

    public static List<Media> parseGhibliMoviesJson(String json, String movieLabel, String defaultStatus)
            throws JSONException {
        List<Media> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String title = obj.optString("title", "").trim();
            if (title.isEmpty()) continue;

            String year = obj.optString("release_date", "2000");
            String releaseDate = year.length() == 4 ? year + "-01-01" : year;
            float rtScore = (float) obj.optDouble("rt_score", 80.0);
            float rating = Math.max(0.5f, Math.min(5.0f, Math.round((rtScore / 20.0f) * 2.0f) / 2.0f));
            String synopsis = obj.optString("description", "");
            String posterUrl = obj.optString("image", "");

            list.add(new Media(
                    0,
                    title,
                    movieLabel,
                    "Fantastique",
                    defaultStatus,
                    rating,
                    releaseDate,
                    "20:00",
                    false,
                    synopsis,
                    posterUrl,
                    ""
            ));
        }
        return list;
    }

    public static List<Media> parseTvMazeSearchJson(String json, String seriesLabel, String defaultStatus)
            throws JSONException {
        List<Media> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject wrapper = arr.optJSONObject(i);
            if (wrapper == null) continue;
            JSONObject show = wrapper.optJSONObject("show");
            if (show != null) {
                Media media = parseTvMazeShowObject(show, seriesLabel, defaultStatus);
                if (media != null) {
                    list.add(media);
                }
            }
        }
        return list;
    }

    public static List<Media> parseTvMazeShowsJson(String json, String seriesLabel, String defaultStatus, int limit)
            throws JSONException {
        List<Media> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        JSONArray arr = new JSONArray(json);
        int max = Math.min(limit, arr.length());
        for (int i = 0; i < max; i++) {
            JSONObject show = arr.optJSONObject(i);
            if (show == null) continue;
            Media media = parseTvMazeShowObject(show, seriesLabel, defaultStatus);
            if (media != null) {
                list.add(media);
            }
        }
        return list;
    }

    private static Media parseTvMazeShowObject(JSONObject show, String seriesLabel, String defaultStatus) {
        String title = show.optString("name", "").trim();
        if (title.isEmpty()) return null;

        JSONArray genres = show.optJSONArray("genres");
        String rawGenre = (genres != null && genres.length() > 0) ? genres.optString(0, "Drame") : "Drame";
        String genre = mapGenreToAppGenre(rawGenre);

        String premiered = show.optString("premiered", "");
        if (premiered.isEmpty() || "null".equals(premiered)) {
            premiered = "2020-01-01";
        }

        float rating = 3.5f;
        JSONObject ratingObj = show.optJSONObject("rating");
        if (ratingObj != null && !ratingObj.isNull("average")) {
            double avg10 = ratingObj.optDouble("average", 7.0);
            rating = Math.max(0.5f, Math.min(5.0f, Math.round((avg10 / 2.0) * 2.0f) / 2.0f));
        }

        String posterUrl = "";
        JSONObject imageObj = show.optJSONObject("image");
        if (imageObj != null) {
            posterUrl = imageObj.optString("medium", imageObj.optString("original", ""));
        }

        String summary = stripHtml(show.optString("summary", ""));
        if (summary.isEmpty()) {
            summary = "Synopsis non disponible.";
        }

        return new Media(
                0,
                title,
                seriesLabel,
                genre,
                defaultStatus,
                rating,
                premiered,
                "21:00",
                false,
                summary,
                posterUrl,
                ""
        );
    }

    public static List<Media> parseOmdbSearchJson(String json, String movieLabel, String defaultStatus)
            throws JSONException {
        List<Media> list = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        JSONObject root = new JSONObject(json);
        if (!"True".equalsIgnoreCase(root.optString("Response"))) {
            return list;
        }
        JSONArray arr = root.optJSONArray("Search");
        if (arr == null) return list;

        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String title = obj.optString("Title", "").trim();
            if (title.isEmpty()) continue;
            String year = obj.optString("Year", "2024").replaceAll("[^0-9]", "");
            String releaseDate = year.length() >= 4 ? year.substring(0, 4) + "-01-01" : "2024-01-01";
            String poster = obj.optString("Poster", "");
            if ("N/A".equalsIgnoreCase(poster)) poster = "";

            list.add(new Media(
                    0,
                    title,
                    movieLabel,
                    "Action",
                    defaultStatus,
                    4.0f,
                    releaseDate,
                    "20:00",
                    false,
                    "Film importé depuis OMDb.",
                    poster,
                    ""
            ));
        }
        return list;
    }

    public static String stripHtml(String html) {
        if (html == null || html.isEmpty() || "null".equals(html)) {
            return "";
        }
        return html.replaceAll("<[^>]*>", "")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&apos;", "'")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static String mapGenreToAppGenre(String rawGenre) {
        if (rawGenre == null || rawGenre.trim().isEmpty()) {
            return "Action";
        }
        String g = rawGenre.toLowerCase(Locale.ROOT);
        if (g.contains("sci-fi") || g.contains("science-fiction") || g.contains("science fiction")) {
            return "Sci-Fi";
        }
        if (g.contains("fantasy") || g.contains("fantastique") || g.contains("supernatural")) {
            return "Fantastique";
        }
        if (g.contains("comedy") || g.contains("comédie") || g.contains("family") || g.contains("animation")) {
            return "Comédie";
        }
        if (g.contains("thriller") || g.contains("crime") || g.contains("mystery") || g.contains("horror")) {
            return "Thriller";
        }
        if (g.contains("drama") || g.contains("drame") || g.contains("romance") || g.contains("documentary")) {
            return "Drame";
        }
        return "Action";
    }

    private static List<Media> deduplicateByTitleAndType(List<Media> input) {
        Map<String, Media> map = new LinkedHashMap<>();
        for (Media m : input) {
            String key = (m.getTitle().toLowerCase(Locale.ROOT) + "|" + m.getType());
            if (!map.containsKey(key)) {
                map.put(key, m);
            }
        }
        return new ArrayList<>(map.values());
    }
}
