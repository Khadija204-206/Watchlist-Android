package com.example.watchlist;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class MovieApiServiceTest {

    @Test
    public void parseItunesMoviesJson_extractsMoviesAndUpgradesPoster() throws Exception {
        String sample = "{"
                + "\"resultCount\": 2,"
                + "\"results\": ["
                + "  {\"kind\":\"song\",\"trackName\":\"Ignore Song\"},"
                + "  {"
                + "    \"kind\":\"feature-movie\","
                + "    \"trackName\":\"Interstellar\","
                + "    \"primaryGenreName\":\"Sci-Fi & Fantasy\","
                + "    \"releaseDate\":\"2014-11-07T08:00:00Z\","
                + "    \"longDescription\":\"Space exploration epic.\","
                + "    \"artworkUrl100\":\"https://example.com/poster/100x100bb.jpg\","
                + "    \"previewUrl\":\"https://example.com/trailer.m4v\""
                + "  }"
                + "]}";

        List<Media> movies = MovieApiService.parseItunesMoviesJson(sample, "Film", "À voir");
        assertEquals(1, movies.size());
        Media m = movies.get(0);
        assertEquals("Interstellar", m.getTitle());
        assertEquals("Film", m.getType());
        assertEquals("Sci-Fi", m.getGenre());
        assertEquals("2014-11-07", m.getReleaseDate());
        assertEquals("Space exploration epic.", m.getSynopsis());
        assertEquals("https://example.com/poster/500x500bb.jpg", m.getPosterUrl());
        assertEquals("https://example.com/trailer.m4v", m.getVideoUrl());
    }

    @Test
    public void parseTvMazeSearchJson_extractsSeriesAndStripsHtml() throws Exception {
        String sample = "[{"
                + "\"score\": 0.9,"
                + "\"show\": {"
                + "  \"name\": \"Breaking Bad\","
                + "  \"genres\": [\"Drama\", \"Crime\"],"
                + "  \"premiered\": \"2008-01-20\","
                + "  \"rating\": {\"average\": 9.2},"
                + "  \"image\": {\"medium\": \"https://static.tvmaze.com/poster.jpg\"},"
                + "  \"summary\": \"<p><b>Breaking Bad</b> follows Walter &amp; Jesse.</p>\""
                + "}}]";

        List<Media> series = MovieApiService.parseTvMazeSearchJson(sample, "Série", "À voir");
        assertEquals(1, series.size());
        Media s = series.get(0);
        assertEquals("Breaking Bad", s.getTitle());
        assertEquals("Série", s.getType());
        assertEquals("Drame", s.getGenre());
        assertEquals("2008-01-20", s.getReleaseDate());
        assertEquals(4.5f, s.getRating(), 0.01f);
        assertEquals("https://static.tvmaze.com/poster.jpg", s.getPosterUrl());
        assertEquals("Breaking Bad follows Walter & Jesse.", s.getSynopsis());
    }

    @Test
    public void parseGhibliMoviesJson_extractsMovies() throws Exception {
        String sample = "[{"
                + "\"title\": \"Spirited Away\","
                + "\"release_date\": \"2001\","
                + "\"rt_score\": \"97\","
                + "\"description\": \"Chihiro enters a spirit world.\","
                + "\"image\": \"https://example.com/spirited.jpg\""
                + "}]";

        List<Media> movies = MovieApiService.parseGhibliMoviesJson(sample, "Film", "À voir");
        assertEquals(1, movies.size());
        assertEquals("Spirited Away", movies.get(0).getTitle());
        assertEquals("2001-01-01", movies.get(0).getReleaseDate());
        assertEquals(5.0f, movies.get(0).getRating(), 0.01f);
        assertEquals("https://example.com/spirited.jpg", movies.get(0).getPosterUrl());
    }

    @Test
    public void mapGenreToAppGenre_mapsExpectedCategories() {
        assertEquals("Drame", MovieApiService.mapGenreToAppGenre("Drama"));
        assertEquals("Comédie", MovieApiService.mapGenreToAppGenre("Comedy"));
        assertEquals("Sci-Fi", MovieApiService.mapGenreToAppGenre("Science-Fiction"));
        assertEquals("Fantastique", MovieApiService.mapGenreToAppGenre("Fantasy"));
        assertEquals("Thriller", MovieApiService.mapGenreToAppGenre("Crime"));
        assertEquals("Action", MovieApiService.mapGenreToAppGenre("Action & Adventure"));
    }
}
