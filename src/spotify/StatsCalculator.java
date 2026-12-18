package spotify;

import java.util.List;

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

    public String whatGenre(){
        return null;
        //jakiego gatunka jaka piosenka
    }

    public boolean inAlbum(){
        //czy piosenka była przesłuchana w ramach albumu?
        return false;
    }

}