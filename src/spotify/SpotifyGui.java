package spotify;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpotifyGui extends JFrame {

    private final String clientId;
    private final String clientSecret;
    private final String tosiaToken;
    private final String emilkaToken;
    private final String wojtekToken;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);
    private JTextArea tracksArea;
    private JLabel titleLabel;
    private JTextArea statsArea;

    private String currentUserName;
    private String currentToken;
    private javax.swing.Timer loadingTimer;
    private volatile boolean isLoading = false;

    public SpotifyGui(String clientId, String clientSecret,
                      String tosiaToken, String emilkaToken, String wojtekToken) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.tosiaToken = tosiaToken;
        this.emilkaToken = emilkaToken;
        this.wojtekToken = wojtekToken;

        setTitle("Spotify Stats — Projekt Java");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createSelectionPanel(), "SELECT");
        mainPanel.add(createStatsPanel(), "STATS");

        add(mainPanel);
        cardLayout.show(mainPanel, "SELECT");
    }


    // Ekran 1: Wybór użytkownika
    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(new Color(24, 24, 24));
        panel.setBorder(new EmptyBorder(40, 50, 40, 50));

        JLabel header = new JLabel("Kto używa programu?", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        header.setForeground(new Color(30, 215, 96)); // kolor Spotify
        panel.add(header, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 12, 12));
        buttonsPanel.setOpaque(false);

        buttonsPanel.add(createUserButton("Tosia", tosiaToken));
        buttonsPanel.add(createUserButton("Emilka", emilkaToken));
        buttonsPanel.add(createUserButton("Wojtek", wojtekToken));

        panel.add(buttonsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JButton createUserButton(String name, String token) {
        JButton btn = new JButton(name);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            this.currentUserName = name;
            this.currentToken = token;
            loadAndShowStats();
        });
        return btn;
    }

    // Ekran 2: Spis statystyk
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(new Color(24, 24, 24));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        titleLabel = new JLabel("Statystyki", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 215, 96));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setOpaque(false);

        // --- LEWY PANEL: Lista piosenek ---
        tracksArea = new JTextArea();
        tracksArea.setEditable(false);
        tracksArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        tracksArea.setBackground(new Color(35, 35, 35));
        tracksArea.setForeground(Color.WHITE);
        tracksArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane tracksScroll = new JScrollPane(tracksArea);
        tracksScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                "Ostatnie utwory",
                0, 0,
                new Font("SansSerif", Font.BOLD, 13),
                new Color(30, 215, 96)
        ));
        tracksScroll.setOpaque(false);

        // --- PRAWY PANEL: Statystyki ---
        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setLineWrap(true);
        statsArea.setWrapStyleWord(true);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        statsArea.setBackground(new Color(35, 35, 35));
        statsArea.setForeground(Color.WHITE);
        statsArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                "Statystyki",
                0, 0,
                new Font("SansSerif", Font.BOLD, 13),
                new Color(30, 215, 96)
        ));
        statsScroll.setOpaque(false);

        contentPanel.add(tracksScroll);
        contentPanel.add(statsScroll);
        panel.add(contentPanel, BorderLayout.CENTER);

        // Przyciski na dole
        JPanel bottomButtons = getJPanel();
        panel.add(bottomButtons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel getJPanel() {
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomButtons.setOpaque(false);

        JButton backBtn = new JButton("← Zmień użytkownika");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "SELECT"));
        backBtn.addActionListener(e -> {
            isLoading = false;
            if (loadingTimer != null) {
                loadingTimer.stop();
            }
            cardLayout.show(mainPanel, "SELECT");
        });

        JButton refreshBtn = new JButton("↻ Odśwież");
        refreshBtn.addActionListener(e -> loadAndShowStats());

        bottomButtons.add(backBtn);
        bottomButtons.add(refreshBtn);
        return bottomButtons;
    }

    // Pobieranie danych i wyliczanie statystyk
    private void loadAndShowStats() {
        titleLabel.setText("Statystyki: " + currentUserName);
        tracksArea.setText("Pobieranie listy utworów.");
        statsArea.setText("Wyliczanie statystyk.");
        cardLayout.show(mainPanel, "STATS");

        if (loadingTimer != null && loadingTimer.isRunning()) {
            loadingTimer.stop();
        }

        isLoading = true;
        final int[] dots = {2}; // startujemy od 2, bo 1 kropkę ustawiliśmy wyżej
        loadingTimer = new javax.swing.Timer(400, e -> {
            if (!isLoading) {
                ((javax.swing.Timer) e.getSource()).stop();
                return;
            }
            String suffix = ".".repeat(dots[0]);
            tracksArea.setText("Pobieranie listy utworów" + suffix);
            statsArea.setText("Wyliczanie statystyk" + suffix);
            dots[0] = (dots[0] % 3) + 1;
        });
        loadingTimer.start();

        new Thread(() -> {
            try {
                SpotifyClient client = new SpotifyClient(clientId, clientSecret, currentToken);
                String json = client.fetchRecentlyPlayedJson();
                List<PlaybackRecord> records = client.parseRecentlyPlayed(json);


                StatsCalculator calculator = new StatsCalculator();
                long totalMs = calculator.totalDurationMs(records);
                long totalSeconds = totalMs / 1000;
                long minutes = totalSeconds / 60;
                long seconds = totalSeconds % 60;
                Map<String, Integer> artistPopularity = new HashMap<>();
                for (PlaybackRecord r : records) {
                    String artistId = r.artistID();
                    if (artistId != null && !artistId.isBlank() && !artistPopularity.containsKey(artistId)) {
                        int fans = client.fetchArtistPopularity(r.artistName());
                        artistPopularity.put(artistId, fans);
                    }
                }

                // 1. Tekst do LEWEGO panelu (lista utworów)
                StringBuilder tracksSb = new StringBuilder();
                int lp = 1;
                for (PlaybackRecord r : records) {
                    tracksSb.append(lp++).append(". ")
                            .append(r.artistName()).append(" — ")
                            .append(r.trackName())
                            .append(" (").append(r.durationMs() / 1000).append(" s)\n");
                }

                // 2. Tekst do PRAWEGO panelu (statystyki)
                StringBuilder statsSb = new StringBuilder();
                statsSb.append("Liczba odtworzeń : ").append(records.size()).append("\n");
                statsSb.append("Łączny czas : ").append(minutes).append(" min ").append(seconds).append(" s\n\n");
                statsSb.append("Ranga niszowości:\n")
                        .append(calculator.userNicheRank(records, artistPopularity)).append("\n");
                statsSb.append("\nTop gatunek: ").append(calculator.topGenre(records)).append("\n");
                statsSb.append("\nTop artysta: ").append(calculator.topArtist(records)).append("\n");
                statsSb.append("\nSłuchane w albumie: ").append(calculator.albumListeningPercent(records)).append("\n");
                String currentJson = client.fetchCurrentlyPlayingJson();
                PlaybackRecord current = client.parseCurrentlyPlaying(currentJson);
                if (current != null) {
                    statsSb.append("\nTeraz gra: ").append(current.artistName()).append(" — ").append(current.trackName()).append("\n");
                } else {
                    statsSb.append("W tej chwili nic nie gra w Spotify.\n");
                }


                SwingUtilities.invokeLater(() -> {
                    tracksArea.setText(tracksSb.toString());
                    tracksArea.setCaretPosition(0);
                    statsArea.setText(statsSb.toString());
                    statsArea.setCaretPosition(0);
                });
                SwingUtilities.invokeLater(() -> {
                    isLoading = false;
                    if (loadingTimer != null) {
                        loadingTimer.stop();
                    }
                    tracksArea.setText(tracksSb.toString());
                    tracksArea.setCaretPosition(0);
                    statsArea.setText(statsSb.toString());
                    statsArea.setCaretPosition(0);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    isLoading = false;
                    if (loadingTimer != null) {
                        loadingTimer.stop();
                    }
                    tracksArea.setText("Błąd.");
                    statsArea.setText("Błąd podczas pobierania danych:\n" + ex.getMessage());
                });
            }
        }).start();
    }
}


