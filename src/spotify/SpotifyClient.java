package spotify;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class SpotifyClient {

    private static final String RECENTLY_PLAYED_URL =
            "https://api.spotify.com/v1/me/player/recently-played?limit=10";

    private final HttpClient httpClient;

    public SpotifyClient() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public String fetchRecentlyPlayedJson(String accessToken) throws IOException, InterruptedException {
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalArgumentException("Brak tokena dostępowego (accessToken).");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(RECENTLY_PLAYED_URL))
                .header("Authorization", "Bearer " + accessToken.trim())
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 401) {
            throw new IOException("Błąd autoryzacji (401) — sprawdź, czy token jest ważny.");
        }
        if (response.statusCode() == 204) {
            return "";
        }
        if (response.statusCode() != 200) {
            throw new IOException("Błąd Spotify API, kod HTTP: " + response.statusCode());
        }

        return response.body();
    }
}
