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
        for (PlaybackRecord r : records) {
            boolean fromAlbum = "album".equalsIgnoreCase(r.contextType());
            result.append(r.trackName())
                    .append(" (")
                    .append(r.artistName())
                    .append(") -> ")
                    .append(fromAlbum ? "Tak (z albumu)" : "Nie")
                    .append("\n");
        }
        return result.toString();
    }



}