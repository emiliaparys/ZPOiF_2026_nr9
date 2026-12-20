package spotify;

import java.time.Duration;
import java.util.*;

public class StatsCalculator {

    public long totalDurationMs(List<PlaybackRecord> records) {
        long sum = 0L;
        for (PlaybackRecord r : records) {
            sum += r.durationMs();
        }
        return sum;
    }

    //czy odtworzony utwór został pominięty
    public boolean isSkipped(PlaybackRecord earlier, PlaybackRecord later){
        if (earlier == null) {
            return false;
        }
        if (earlier.skipped()) {
            return true;
        }
        if (later == null || earlier.playedAt() == null || later.playedAt() == null) {
            return false;
        }

        long elapsedMs = Duration.between(earlier.playedAt(), later.playedAt()).toMillis();
        if (elapsedMs < 0) {
            return false;
        }

        long thresholdMs = (long) (earlier.durationMs() * 0.8);
        return elapsedMs < thresholdMs;
    }

    //jak popularnych słuchamy wykonawców
    public String howPopular(List<PlaybackRecord> records, Map<String, Integer> artistPopularity){
        if (records == null || records.isEmpty()) {
            return "Brak danych o odtworzeniach.";
        }

        Set<String> seenArtists = new LinkedHashSet<>();
        StringBuilder result = new StringBuilder();

        for (PlaybackRecord r : records) {
            if (r.artistID() == null || r.artistID().isBlank() || !seenArtists.add(r.artistID())) {
                continue;
            }

            Integer popularity = (artistPopularity != null) ? artistPopularity.get(r.artistID()) : null;
            String label;
            if (popularity == null || popularity < 0) {
                label = "brak danych";
            } else if (popularity < 5_000) {
                label = "mega undergroundowy (" + popularity + " obserwujących)";
            } else if (popularity < 30_000) {
                label = "dość niszowy (" + popularity + " obserwujących)";
            } else if (popularity < 300_000) {
                label = "popularny (" + popularity + " obserwujących)";
            } else {
                label = "mainstream (" + popularity + " obserwujących)";
            }

            result.append(r.artistName())
                    .append(" -> ")
                    .append(label)
                    .append("\n");
        }

        return result.toString();
    }

    //kogo najczęściej pomijamy
    public String whoSkipped(List<PlaybackRecord> records) {
        if (records == null || records.size() < 2) {
            return "Za mało danych, aby określić pominięcia.";
        }

        Map<String, Integer> skipCounts = new HashMap<>();

        for (int i = 0; i < records.size() - 1; i++) {
            PlaybackRecord later = records.get(i);
            PlaybackRecord earlier = records.get(i + 1);

            if (isSkipped(earlier, later)) {
                String artist = (earlier.artistName() == null || earlier.artistName().isBlank())
                        ? "Nieznany artysta"
                        : earlier.artistName();
                skipCounts.put(artist, skipCounts.getOrDefault(artist, 0) + 1);
            }
        }

        if (skipCounts.isEmpty()) {
            return "Nie wykryto żadnych pominiętych utworów.";
        }

        String mostSkippedArtist = null;
        int maxSkips = 0;
        for (Map.Entry<String, Integer> entry : skipCounts.entrySet()) {
            if (entry.getValue() > maxSkips) {
                maxSkips = entry.getValue();
                mostSkippedArtist = entry.getKey();
            }
        }

        return mostSkippedArtist + " (pominięto: " + maxSkips + " razy)";
    }


    //jakiego gatunku jest piosenka
    public String whatGenre(List<PlaybackRecord> records) {
        if (records == null || records.isEmpty()) {
            return "Brak danych o odtworzeniach.";
        }

        StringBuilder result = new StringBuilder();
        for (PlaybackRecord r : records) {
            String genre = (r.genre() == null || r.genre().isBlank())
                    ? "Nieznany gatunek"
                    : r.genre();

            result.append(r.trackName())
                    .append(" (")
                    .append(r.artistName())
                    .append(") -> ")
                    .append(genre)
                    .append("\n");
        }
        return result.toString();
    }

    //czy piosenka była przesłuchana w ramach albumu
    public String inAlbum(List<PlaybackRecord> records) {
        if (records == null || records.isEmpty()) {
            return "Brak danych o odtworzeniach.";
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < records.size(); i++) {
            PlaybackRecord current = records.get(i);
            String currentAlbum = current.albumId();
            int streak = 0;

            if (currentAlbum != null && !currentAlbum.isBlank()) {
                streak = 1;

                // Zliczanie sąsiednich utworów z tego samego albumu przed bieżącym
                int left = i - 1;
                while (left >= 0 && currentAlbum.equals(records.get(left).albumId())) {
                    streak++;
                    left--;
                }

                // Zliczanie sąsiednich utworów z tego samego albumu po bieżącym
                int right = i + 1;
                while (right < records.size() && currentAlbum.equals(records.get(right).albumId())) {
                    streak++;
                    right++;
                }
            }

            boolean inAlbumSequence = streak >= 3;

            result.append(current.trackName())
                    .append(" (")
                    .append(current.artistName())
                    .append(") -> ")
                    .append(inAlbumSequence ? "Tak" : "Nie")
                    .append("\n");
        }
        return result.toString();
    }



}