package spotify;

import java.util.List;
import java.util.Scanner;

public class Main {
    static void main() throws Exception {
        String clientId = "30a23bd7b2844bc8b370a2774ba5fef7";
        String clientSecret = "06f4a06ee4e34ac2a5ff6cc919fb3431";
        String tosia = "AQBR_hWATvLpz3C7eH897F1_ekhRrZ9R5RhjJSP7MOf84rnd_ARWyr9zfirEGa9hIwqH3GuZGVslEZxh-jE6wOZ2Wy1kZdcH4odkH-RJri5Fwjv6_x_tTgmVdVWGLX1lBuI";
        String emilka = "AQC2ey3DBhLGCJAv1NcZp63au18-2ntE_bBkAOX6u7XFLPnw_PfLlz-Ak6EzeLw5N_x5XYdf4ECxThl6aOfytRmkzc0HEU1ta2k8kLiFhdh-CWrRoudgw57DSHRPKUe_duM";
        String wojtek = "AQBM28Q70uA2AleUW0OY8-mhngnyQESZlb6VRlwHJu9j1xkfjJGG4QXzZj64Gjrg2Ev9Egti2T0X1jyXoYrxsBYmVOk5CRD4mrZlyHD6kEBCFkBKJBvEjlNYEFrhwIdQN-Y";

        Scanner scanner = new Scanner(System.in);
        System.out.println("Kto używa programu?");
        System.out.println("1 - Tosia");
        System.out.println("2 - Emilka");
        System.out.println("3 - Wojtek");
        System.out.print("Wpisz imię lub numer: ");

        String choice = scanner.nextLine().trim().toLowerCase();

        String refreshToken = switch (choice) {
            case "1", "tosia" -> tosia;
            case "2", "emilka" -> emilka;
            case "3", "wojtek" -> wojtek;
            default -> {
                System.out.println("Nie rozpoznano użytkownika — domyślnie wybieram Tosię.");
                yield tosia;
            }
        };

        SpotifyClient client = new SpotifyClient(clientId, clientSecret, refreshToken);
        String json = client.fetchRecentlyPlayedJson();

        List<PlaybackRecord> records = client.parseRecentlyPlayed(json);

        StatsCalculator calculator = new StatsCalculator();

        String currentJson = client.fetchCurrentlyPlayingJson();
        PlaybackRecord current = client.parseCurrentlyPlaying(currentJson);

        System.out.println("Pobrano utworów: " + records.size());
        if (current != null) {
            System.out.println("Teraz gra: " + current.artistName() + " — " + current.trackName()
                    + " (" + (current.durationMs() / 1000) + " s)\n");
        } else {
            System.out.println("W tej chwili nic nie gra w Spotify.\n");
        }
        for (PlaybackRecord r : records) {
            System.out.println("- " + r.artistName() + " — " + r.trackName()
                    + " (" + (r.durationMs() / 1000) + " s) | " + r.playedAt());
        }





        long totalMs = calculator.totalDurationMs(records);
        System.out.println("Łączny czas słuchania: " + (totalMs / 1000) + " s\n");

        String albumInfo = calculator.inAlbum(records);
        System.out.println("Czy piosenki były słuchane w ramach albumu:\n" + albumInfo);

        String genres = calculator.whatGenre(records);
        System.out.println("Gatunki przesłuchanych utworów:\n" + genres);
    }
}