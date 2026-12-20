package spotify;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsCalculator {

    public long totalDurationMs(List<PlaybackRecord> records) {
        long sum = 0L;
        for (PlaybackRecord r : records) {
            sum += r.durationMs();
        }
        return sum;
    }

    public boolean isSkipped(){
        //sprawdza czy piosenka zostala pominieta
        return false;
    }

    public String howNiche(){
        //decyduje jak niszowy jest artysta
        return null;
    }

    public String whoSkipped(){
        //kogo najczesciej skipujesz
        return null;
    }


    //jakiego gatunka jaka piosenka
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