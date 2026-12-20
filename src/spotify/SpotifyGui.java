package spotify;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SpotifyGui extends JFrame {

    private final String clientId;
    private final String clientSecret;
    private final String tosiaToken;
    private final String emilkaToken;
    private final String wojtekToken;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private JLabel titleLabel;
    private JTextArea statsArea;
    private String currentUserName;
    private String currentToken;

    public SpotifyGui(String clientId, String clientSecret,
                      String tosiaToken, String emilkaToken, String wojtekToken) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.tosiaToken = tosiaToken;
        this.emilkaToken = emilkaToken;
        this.wojtekToken = wojtekToken;

        setTitle("Spotify Stats — Projekt Java");
        setSize(520, 480);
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

        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        statsArea.setBackground(new Color(35, 35, 35));
        statsArea.setForeground(Color.WHITE);
        statsArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(statsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomButtons.setOpaque(false);

        JButton backBtn = new JButton("← Zmień użytkownika");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "SELECT"));

        JButton refreshBtn = new JButton("↻ Odśwież");
        refreshBtn.addActionListener(e -> loadAndShowStats());

        bottomButtons.add(backBtn);
        bottomButtons.add(refreshBtn);
        panel.add(bottomButtons, BorderLayout.SOUTH);

        return panel;
    }

    // Pobieranie danych i wyliczanie statystyk
    private void loadAndShowStats() {
        titleLabel.setText("Statystyki: " + currentUserName);
        statsArea.setText("Pobieranie danych ze Spotify...");
        cardLayout.show(mainPanel, "STATS");

        // Osobny wątek, żeby okno nie zawieszało się podczas zapytania do API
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

                StringBuilder sb = new StringBuilder();
                sb.append("Liczba odtworzeń : ").append(records.size()).append("\n");
                sb.append("Łączny czas      : ").append(minutes).append(" min ").append(seconds).append(" s\n");

                // Tutaj łatwo dopiszesz kolejne statystyki z StatsCalculator, np.:
                // sb.append("Najczęściej pomijany : ").append(calculator.whoSkipped(records)).append("\n");

                sb.append("\n--- Ostatnie utwory ---\n");
                for (PlaybackRecord r : records) {
                    sb.append("• ").append(r.artistName())
                            .append(" — ").append(r.trackName())
                            .append(" (").append(r.durationMs() / 1000).append(" s)\n");
                }

                SwingUtilities.invokeLater(() -> statsArea.setText(sb.toString()));

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        statsArea.setText("Błąd podczas pobierania danych:\n" + ex.getMessage())
                );
            }
        }).start();
    }
}

//do skopiowania: SwingUtilities.invokeLater(() ->
//                new SpotifyGui(clientId, clientSecret, tosia, emilka, wojtek).setVisible(true)
//        );

