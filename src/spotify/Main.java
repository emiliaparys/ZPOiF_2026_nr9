package spotify;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        String clientId = "30a23bd7b2844bc8b370a2774ba5fef7";
        String clientSecret = "06f4a06ee4e34ac2a5ff6cc919fb3431";
        String refreshToken = "AQBM28Q70uA2AleUW0OY8-mhngnyQESZlb6VRlwHJu9j1xkfjJGG4QXzZj64Gjrg2Ev9Egti2T0X1jyXoYrxsBYmVOk5CRD4mrZlyHD6kEBCFkBKJBvEjlNYEFrhwIdQN-Y";

        SpotifyClient client = new SpotifyClient(clientId, clientSecret, refreshToken);
        String json = client.fetchRecentlyPlayedJson();

        List<PlaybackRecord> records = client.parseRecentlyPlayed(json);

        StatsCalculator calculator = new StatsCalculator();

        System.out.println("Pobrano utworów: " + records.size());
        for (PlaybackRecord r : records) {
            System.out.println("- " + r.artistName() + " — " + r.trackName()
                    + " (" + (r.durationMs() / 1000) + " s) | " + r.playedAt());
        }

        String currentJson = client.fetchCurrentlyPlayingJson();
        PlaybackRecord current = client.parseCurrentlyPlaying(currentJson);

        if (current != null) {
            System.out.println("Teraz gra: " + current.artistName() + " — " + current.trackName()
                    + " (" + (current.durationMs() / 1000) + " s)\n");
        } else {
            System.out.println("W tej chwili nic nie gra w Spotify.\n");
        }

        long totalMs = calculator.totalDurationMs(records);
        System.out.println("Łączny czas słuchania: " + (totalMs / 1000) + " s\n");

        String albumInfo = calculator.inAlbum(records);
        System.out.println("Czy piosenki były słuchane w ramach albumu:\n" + albumInfo);

        String genres = calculator.whatGenre(records);
        System.out.println("Gatunki przesłuchanych utworów:\n" + genres);
    }
}