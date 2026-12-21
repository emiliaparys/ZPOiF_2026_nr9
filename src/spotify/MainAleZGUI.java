package spotify;

import javax.swing.*;
import java.io.FileInputStream;
import java.util.Properties;

public class MainAleZGUI {
    static void main() throws Exception {
        Properties config = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            config.load(fis);
        }

        String clientId = config.getProperty("SPOTIFY_CLIENT_ID");
        String clientSecret = config.getProperty("SPOTIFY_CLIENT_SECRET");
        String tosia = config.getProperty("TOKEN_TOSIA");
        String emilka = config.getProperty("TOKEN_EMILKA");
        String wojtek = config.getProperty("TOKEN_WOJTEK");
        SwingUtilities.invokeLater(() ->
                new SpotifyGui(clientId, clientSecret, tosia, emilka, wojtek).setVisible(true)
        );
    }
}
