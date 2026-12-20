package spotify;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SpotifyClient {

    private static final String RECENTLY_PLAYED_URL =
            "https://api.spotify.com/v1/me/player/recently-played?limit=10";
    private static final String TOKEN_URL =
            "https://accounts.spotify.com/api/token";
    private static final String ARTIST_URL =
            "https://api.spotify.com/v1/artists/";

    private final HttpClient httpClient;
    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;

    private String accessToken;

    public SpotifyClient(String clientId, String clientSecret, String refreshToken) {
        this.httpClient = HttpClient.newHttpClient();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
    }

    public String fetchRecentlyPlayedJson() throws IOException, InterruptedException {
        if (accessToken == null || accessToken.isBlank()) {
            refreshAccessToken();
        }

        HttpResponse<String> response = sendRecentlyPlayedRequest();

        // Jeśli token właśnie wygasł (401), odświeżamy go i ponawiamy zapytanie jeden raz
        if (response.statusCode() == 401) {
            refreshAccessToken();
            response = sendRecentlyPlayedRequest();
        }

        if (response.statusCode() == 204) {
            return "";
        }
        if (response.statusCode() != 200) {
            throw new IOException("Błąd Spotify API, kod HTTP: " + response.statusCode()
                    + " | Treść: " + response.body());
        }

        return response.body();
    }

    private HttpResponse<String> sendRecentlyPlayedRequest() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(RECENTLY_PLAYED_URL))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public void refreshAccessToken() throws IOException, InterruptedException {
        String formBody = "grant_type=refresh_token"
                + "&refresh_token=" + encode(refreshToken)
                + "&client_id=" + encode(clientId)
                + "&client_secret=" + encode(clientSecret);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Nie udało się odświeżyć tokena, kod HTTP: "
                    + response.statusCode() + " | Treść: " + response.body());
        }

        String newToken = extractJsonValue(response.body(), "access_token");
        if (newToken == null || newToken.isBlank()) {
            throw new IOException("Brak pola access_token w odpowiedzi: " + response.body());
        }

        this.accessToken = newToken;
    }

    public List<PlaybackRecord> parseRecentlyPlayed(String json) {
        List<PlaybackRecord> records = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return records;
        }

        int searchFrom = 0;
        while (true) {
            int trackIndex = json.indexOf("\"track\"", searchFrom);
            if (trackIndex == -1) {
                break;
            }

            int playedAtIndex = json.indexOf("\"played_at\"", trackIndex);
            if (playedAtIndex == -1) {
                break;
            }

            int artistsIndex = json.indexOf("\"artists\"", trackIndex);
            int durationIndex = json.indexOf("\"duration_ms\"", trackIndex);

            String artistId = extractJsonValueFrom(json, "id", artistsIndex);
            String artistName = extractJsonValueFrom(json, "name", artistsIndex);
            String trackId = extractJsonValueFrom(json, "id", durationIndex);
            String trackName = extractJsonValueFrom(json, "name", durationIndex);
            long durationMs = extractJsonLongFrom(json, "duration_ms", trackIndex);
            String playedAtStr = extractJsonValueFrom(json, "played_at", playedAtIndex);

            // Wyciągamy contextType ("album", "playlist", "artist" albo "")
            int nextTrackIndex = json.indexOf("\"track\"", playedAtIndex + 10);
            String contextType = extractContextType(json, playedAtIndex, nextTrackIndex);

            Instant playedAt = Instant.parse(playedAtStr);

            String genre;
            try {
                genre = fetchArtistGenres(artistId);
            } catch (Exception e) {
                genre = "Nieznany gatunek";
            }

            records.add(new PlaybackRecord(
                    trackId, trackName, artistId, artistName,
                    durationMs, playedAt, false, contextType, genre
            ));


            searchFrom = playedAtIndex + 10;
        }

        return records;
    }

    public PlaybackRecord parseCurrentlyPlaying(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        int itemIndex = json.indexOf("\"item\"");
        if (itemIndex == -1) {
            return null;
        }

        int artistsIndex = json.indexOf("\"artists\"", itemIndex);
        int durationIndex = json.indexOf("\"duration_ms\"", itemIndex);

        if (artistsIndex == -1 || durationIndex == -1) {
            return null;
        }

        String artistId = extractJsonValueFrom(json, "id", artistsIndex);
        String artistName = extractJsonValueFrom(json, "name", artistsIndex);
        String trackId = extractJsonValueFrom(json, "id", durationIndex);
        String trackName = extractJsonValueFrom(json, "name", durationIndex);
        long durationMs = extractJsonLongFrom(json, "duration_ms", itemIndex);

        // W currently-playing pole "context" jest na początku odpowiedzi (przed "item")
        String contextType = extractContextType(json, 0, itemIndex);

        String genre;
        try {
            genre = fetchArtistGenres(artistId);
        } catch (Exception e) {
            genre = "Nieznany gatunek";
        }

        return new PlaybackRecord(
                trackId, trackName, artistId, artistName,
                durationMs, Instant.now(), false, contextType, genre
        );

    }

    private String extractContextType(String json, int fromIndex, int toIndex) {
        int contextIndex = json.indexOf("\"context\"", fromIndex);
        if (contextIndex == -1 || (toIndex != -1 && contextIndex > toIndex)) {
            return "";
        }

        int colonIndex = json.indexOf(':', contextIndex + 9);
        if (colonIndex == -1) {
            return "";
        }

        // Jeśli wartość to null (np. puszczone z wyszukiwarki, bez albumu/playlisty)
        int nextChar = colonIndex + 1;
        while (nextChar < json.length() && Character.isWhitespace(json.charAt(nextChar))) {
            nextChar++;
        }
        if (nextChar < json.length() && json.charAt(nextChar) == 'n') {
            return "";
        }

        // Jeśli to obiekt, szukamy w nim pola "type" (np. "album", "playlist", "artist")
        int typeIndex = json.indexOf("\"type\"", nextChar);
        if (typeIndex == -1 || (toIndex != -1 && typeIndex > toIndex)) {
            return "";
        }

        return extractJsonValueFrom(json, "type", typeIndex);
    }

    private String extractJsonValue(String json, String key) {
        return extractJsonValueFrom(json, key, 0);
    }

    private String extractJsonValueFrom(String json, String key, int fromIndex) {
        if (fromIndex == -1) {
            return "";
        }
        int keyIndex = json.indexOf("\"" + key + "\"", fromIndex);
        if (keyIndex == -1) {
            return "";
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length() + 2);
        if (colonIndex == -1) {
            return "";
        }
        int quoteStart = json.indexOf('"', colonIndex + 1);
        if (quoteStart == -1) {
            return "";
        }
        int quoteEnd = json.indexOf('"', quoteStart + 1);
        if (quoteEnd == -1) {
            return "";
        }
        return json.substring(quoteStart + 1, quoteEnd);
    }

    private long extractJsonLongFrom(String json, String key, int fromIndex) {
        if (fromIndex == -1) {
            return 0L;
        }
        int keyIndex = json.indexOf("\"" + key + "\"", fromIndex);
        if (keyIndex == -1) {
            return 0L;
        }
        int colonIndex = json.indexOf(':', keyIndex + key.length() + 2);
        if (colonIndex == -1) {
            return 0L;
        }
        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        if (start == end) {
            return 0L;
        }
        return Long.parseLong(json.substring(start, end));
    }

    private static final String CURRENTLY_PLAYING_URL =
            "https://api.spotify.com/v1/me/player/currently-playing";

    public String fetchCurrentlyPlayingJson() throws IOException, InterruptedException {
        if (accessToken == null || accessToken.isBlank()) {
            refreshAccessToken();
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CURRENTLY_PLAYING_URL))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            refreshAccessToken();
            request = HttpRequest.newBuilder()
                    .uri(URI.create(CURRENTLY_PLAYING_URL))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        if (response.statusCode() == 204) {
            return ""; // nic teraz nie gra
        }
        if (response.statusCode() != 200) {
            throw new IOException("Błąd Spotify API, kod HTTP: " + response.statusCode()
                    + " | Treść: " + response.body());
        }

        return response.body();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public String fetchArtistGenres(String artistId) throws IOException, InterruptedException {
        if (artistId == null || artistId.isBlank()) {
            return "Nieznany gatunek";
        }
        if (accessToken == null || accessToken.isBlank()) {
            refreshAccessToken();
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ARTIST_URL + artistId))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            refreshAccessToken();
            request = HttpRequest.newBuilder()
                    .uri(URI.create(ARTIST_URL + artistId))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        if (response.statusCode() != 200) {
            throw new IOException("Błąd pobierania artysty, kod HTTP: " + response.statusCode());
        }


        return extractGenres(response.body());
    }

    private String extractGenres(String json) {
        int genresIndex = json.indexOf("\"genres\"");
        if (genresIndex == -1) {
            return "Nieznany gatunek";
        }
        int bracketStart = json.indexOf('[', genresIndex);
        int bracketEnd = json.indexOf(']', bracketStart);
        if (bracketStart == -1 || bracketEnd == -1) {
            return "Nieznany gatunek";
        }

        String insideBrackets = json.substring(bracketStart + 1, bracketEnd).trim();
        if (insideBrackets.isEmpty()) {
            return "Nieznany gatunek";
        }



        // Zamienia np. "pop","dance pop" na: pop, dance pop
        return insideBrackets.replace("\"", "").replace(",", ", ");
    }

}