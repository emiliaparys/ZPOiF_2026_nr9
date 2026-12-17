package spotify;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        String token = args.length > 0 ? args[0] : System.getenv("SPOTIFY_ACCESS_TOKEN");
        SpotifyClient client = new SpotifyClient();
        String rawJson = client.fetchRecentlyPlayedJson(token);

        System.out.println("Surowa odpowiedź ze Spotify:");
        System.out.println(rawJson);


        List<PlaybackRecord> records = new ArrayList<>();
        records.add(new PlaybackRecord("test-id", "Przykładowy utwór", "art-id", "Przykładowy artysta", 195_000L, Instant.now(), false));

        StatsCalculator calculator = new StatsCalculator();
        System.out.println("Liczba rekordów: " + records.size());
        System.out.println("Łączny czas (ms): " + calculator.totalDurationMs(records));
    }
}