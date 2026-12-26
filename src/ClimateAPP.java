
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicScrollBarUI;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Main application class
public class ClimateAPP extends JFrame {

    // =====================================================
    // SECTION 1: THEME COLORS
    // =====================================================

    Color DARK_BLUE = new Color(15, 23, 42);
    Color CARD_BLUE = new Color(30, 41, 59);
    Color ACCENT_BLUE = new Color(59, 130, 246);
    Color SOFT_WHITE = new Color(235, 242, 255);
    Color MUTED_TEXT = new Color(180, 195, 215);

    // =====================================================
    // SECTION 2: APPLICATION VARIABLES
    // =====================================================

    JLabel cityLabel;
    JLabel temperatureLabel;
    JLabel conditionLabel;
    JLabel humidityLabel;
    JLabel windLabel;
    JLabel iconLabel;

    JLabel backgroundLabel;

    JTextField locationInput = new JTextField(15);
    JButton searchButton = new JButton("Search");

    HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    // =====================================================
    // SECTION 3: APPLICATION WINDOW
    // =====================================================

    public ClimateAPP() {

        setTitle("Climate App");
        setSize(390, 844);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        backgroundLabel = new JLabel();
        backgroundLabel.setLayout(new BorderLayout());

        setContentPane(backgroundLabel);

        // =================================================
        // SECTION 4: MODERN SEARCH CONTROLS
        // =================================================

        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(false);
        searchPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 12, 12, 12)
        );

        // Search field
        locationInput.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );
        locationInput.setForeground(Color.WHITE);
        locationInput.setBackground(CARD_BLUE);
        locationInput.setCaretColor(Color.WHITE);
        locationInput.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(71, 85, 105), 1
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12
                        )
                )
        );
        locationInput.setPreferredSize(new Dimension(220, 42));

        // Search button
        searchButton.setBackground(ACCENT_BLUE);
        searchButton.setForeground(Color.WHITE);
        searchButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);
        searchButton.setOpaque(false);
        searchButton.setContentAreaFilled(false);
        searchButton.setBorder(
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        );
        searchButton.setPreferredSize(new Dimension(110, 42));

        searchButton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                JButton button = (JButton) c;

                g2.setColor(button.getModel().isPressed()
                        ? new Color(29, 78, 216)
                        : ACCENT_BLUE);

                g2.fillRoundRect(
                        0, 0, c.getWidth(), c.getHeight(), 18, 18
                );

                g2.dispose();

                super.paint(g, c);
            }
        });

        searchPanel.add(locationInput);
        searchPanel.add(searchButton);

        backgroundLabel.add(searchPanel, BorderLayout.NORTH);

        // =================================================
        // SECTION 5: WEATHER DISPLAY
        // =================================================

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 5, 5));
        panel.setOpaque(false);

        cityLabel = new JLabel(
                "Detecting location...",
                SwingConstants.CENTER
        );

        temperatureLabel = new JLabel(
                "-- °C",
                SwingConstants.CENTER
        );

        conditionLabel = new JLabel(
                "Waiting for weather...",
                SwingConstants.CENTER
        );

        humidityLabel = new JLabel(
                "Humidity: --%",
                SwingConstants.CENTER
        );

        windLabel = new JLabel(
                "Wind: -- km/h",
                SwingConstants.CENTER
        );

        iconLabel = new JLabel(
                "🌤️",
                SwingConstants.CENTER
        );

        iconLabel.setFont(
                new Font("Segoe UI Emoji", Font.PLAIN, 65)
        );
        iconLabel.setForeground(Color.WHITE);

        cityLabel.setForeground(SOFT_WHITE);
        temperatureLabel.setForeground(SOFT_WHITE);
        conditionLabel.setForeground(SOFT_WHITE);
        humidityLabel.setForeground(SOFT_WHITE);
        windLabel.setForeground(SOFT_WHITE);

        cityLabel.setFont(
                new Font("Arial", Font.BOLD, 24)
        );

        temperatureLabel.setFont(
                new Font("Arial", Font.BOLD, 42)
        );

        conditionLabel.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        humidityLabel.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        windLabel.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        panel.add(cityLabel);
        panel.add(iconLabel);
        panel.add(temperatureLabel);
        panel.add(conditionLabel);
        panel.add(humidityLabel);
        panel.add(windLabel);

        backgroundLabel.add(panel, BorderLayout.CENTER);

        // =================================================
        // SECTION 6: SEARCH BUTTON ACTION
        // =================================================

        searchButton.addActionListener(e -> {

            String location = locationInput.getText().trim();

            if (!location.isEmpty()) {

                conditionLabel.setText("Searching...");

                new Thread(() -> searchLocation(location)).start();
            }
        });

        setVisible(true);

        // Automatically detect location
        new Thread(() -> detectLocation()).start();
    }

    // =====================================================
    // SECTION 7: AUTOMATIC LOCATION DETECTION
    // =====================================================

    private void detectLocation() {

        try {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://ipwho.is/"))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new Exception("Location server error");
            }

            String json = response.body();

            String city = getJsonValue(json, "city");
            String country = getJsonValue(json, "country");

            double latitude = getJsonNumber(json, "latitude");
            double longitude = getJsonNumber(json, "longitude");

            if (city == null || country == null) {
                throw new Exception("Location not found");
            }

            SwingUtilities.invokeLater(() -> {

                cityLabel.setText(city + ", " + country);
                conditionLabel.setText("Getting weather...");
            });

            getWeather(latitude, longitude);

        } catch (Exception e) {

            SwingUtilities.invokeLater(() -> {

                cityLabel.setText("Location unavailable");
                conditionLabel.setText("Could not detect location");
            });

            e.printStackTrace();
        }
    }

    // =====================================================
    // SECTION 8: SEARCH FOR A CITY
    // =====================================================

    private void searchLocation(String location) {

        try {

            String encodedLocation = URLEncoder.encode(
                    location,
                    StandardCharsets.UTF_8
            );

            String url =
                    "https://geocoding-api.open-meteo.com/v1/search?name="
                    + encodedLocation
                    + "&count=100&language=en&format=json";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new Exception("Geocoding server error");
            }

            String json = response.body();

            int resultsStart = json.indexOf("\"results\"");

            if (resultsStart == -1) {
                throw new Exception("Location not found");
            }

            int arrayStart = json.indexOf("[", resultsStart);
            String resultsJson = json.substring(arrayStart);

            Pattern pattern = Pattern.compile("\\{[^{}]*\\}");
            Matcher matcher = pattern.matcher(resultsJson);

            ArrayList<LocationOption> locations = new ArrayList<>();

            while (matcher.find()) {

                String object = matcher.group();

                String name = getJsonValue(object, "name");
                String country = getJsonValue(object, "country");
                String admin1 = getJsonValue(object, "admin1");

                double latitude = getJsonNumber(object, "latitude");
                double longitude = getJsonNumber(object, "longitude");

                if (name != null && country != null) {

                    locations.add(new LocationOption(
                            name,
                            country,
                            admin1,
                            latitude,
                            longitude
                    ));
                }
            }

            if (locations.isEmpty()) {
                throw new Exception("No matching locations found");
            }

            SwingUtilities.invokeLater(
                    () -> showLocationPicker(locations)
            );

        } catch (Exception e) {

            SwingUtilities.invokeLater(() -> {
                conditionLabel.setText("Location not found");
            });

            e.printStackTrace();
        }
    }

    // =====================================================
    // SECTION 9: MODERN LOCATION PICKER
    // =====================================================

    private void showLocationPicker(ArrayList<LocationOption> locations) {

        JDialog dialog = new JDialog(this, true);

        dialog.setUndecorated(true);
        dialog.setSize(360, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 15));
        main.setBackground(DARK_BLUE);
        main.setBorder(
                BorderFactory.createEmptyBorder(22, 20, 20, 20)
        );

        JLabel title = new JLabel("Choose location");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel subtitle = new JLabel(
                "Select a city to see its weather"
        );
        subtitle.setForeground(MUTED_TEXT);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        main.add(header, BorderLayout.NORTH);

        DefaultListModel<LocationOption> model =
                new DefaultListModel<>();

        for (LocationOption option : locations) {
            model.addElement(option);
        }

        JList<LocationOption> list = new JList<>(model);

        list.setBackground(CARD_BLUE);
        list.setForeground(Color.WHITE);
        list.setFont(new Font("Arial", Font.PLAIN, 14));
        list.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        list.setFixedCellHeight(48);
        list.setSelectionBackground(ACCENT_BLUE);
        list.setSelectionForeground(Color.WHITE);
        list.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        list.setCellRenderer(new DefaultListCellRenderer() {

            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focused) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, focused
                );

                label.setBorder(
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)
                );

                label.setFont(
                        new Font("Arial", Font.BOLD, 13)
                );

                if (!selected) {
                    label.setBackground(CARD_BLUE);
                    label.setForeground(Color.WHITE);
                }

                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(list);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getViewport().setBackground(CARD_BLUE);

        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setPreferredSize(new Dimension(7, 0));
        verticalBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(96, 115, 145);
                trackColor = CARD_BLUE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent c,
                    java.awt.Rectangle bounds) {

                if (bounds.isEmpty()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(thumbColor);
                g2.fillRoundRect(
                        bounds.x + 1,
                        bounds.y + 2,
                        bounds.width - 2,
                        bounds.height - 4,
                        10,
                        10
                );

                g2.dispose();
            }
        });

        main.add(scrollPane, BorderLayout.CENTER);

        JButton cancelButton = new JButton("Cancel");
        JButton selectButton = new JButton("Select location");

        stylePickerButton(cancelButton, new Color(51, 65, 85));
        stylePickerButton(selectButton, ACCENT_BLUE);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(selectButton);

        main.add(buttons, BorderLayout.SOUTH);

        cancelButton.addActionListener(e -> dialog.dispose());

        selectButton.addActionListener(e -> {

            LocationOption selected = list.getSelectedValue();

            if (selected != null) {

                cityLabel.setText(
                        selected.name + ", " + selected.country
                );

                conditionLabel.setText("Getting weather...");

                new Thread(() -> getWeather(
                        selected.latitude,
                        selected.longitude
                )).start();

                dialog.dispose();
            }
        });

        list.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                if (e.getClickCount() == 2) {
                    selectButton.doClick();
                }
            }
        });

        dialog.add(main);
        dialog.setVisible(true);
    }

    // =====================================================
    // SECTION 10: LOCATION PICKER BUTTON STYLE
    // =====================================================

    private void stylePickerButton(JButton button, Color color) {

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {

            @Override
            public void paint(Graphics g, JComponent c) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                JButton b = (JButton) c;

                Color fill = b.getModel().isPressed()
                        ? color.darker()
                        : color;

                g2.setColor(fill);
                g2.fillRoundRect(
                        0, 0, c.getWidth(), c.getHeight(), 18, 18
                );

                g2.dispose();

                super.paint(g, c);
            }
        });

        button.setPreferredSize(new Dimension(140, 42));
    }

    // =====================================================
    // SECTION 11: GET WEATHER INFORMATION
    // =====================================================

    private void getWeather(double latitude, double longitude) {

        try {

            String url = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=%.6f&longitude=%.6f"
                    + "&current=temperature_2m,relative_humidity_2m,"
                    + "apparent_temperature,weather_code,wind_speed_10m,is_day"
                    + "&temperature_unit=celsius"
                    + "&wind_speed_unit=kmh"
                    + "&timezone=auto",
                    latitude,
                    longitude
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new Exception("Weather server error");
            }

            String json = response.body();

            double temperature =
                    getJsonNumber(json, "temperature_2m");

            double humidity =
                    getJsonNumber(json, "relative_humidity_2m");

            double feelsLike =
                    getJsonNumber(json, "apparent_temperature");

            double wind =
                    getJsonNumber(json, "wind_speed_10m");

            int code = (int) getJsonNumber(json, "weather_code");
            int isDay = (int) getJsonNumber(json, "is_day");

            String condition = getWeatherCondition(code);
            String weatherIcon = getWeatherIcon(code);

            SwingUtilities.invokeLater(() -> {

                updateWeatherBackground(code, isDay);

                iconLabel.setText(weatherIcon);

                temperatureLabel.setText(
                        String.format(Locale.US, "%.1f °C", temperature)
                );

                conditionLabel.setText(
                        condition + " | Feels like "
                        + String.format(Locale.US, "%.1f °C", feelsLike)
                );

                humidityLabel.setText(
                        "Humidity: " + Math.round(humidity) + "%"
                );

                windLabel.setText(
                        String.format(Locale.US, "Wind: %.1f km/h", wind)
                );
            });

        } catch (Exception e) {

            SwingUtilities.invokeLater(() -> {
                conditionLabel.setText("Weather unavailable");
            });

            e.printStackTrace();
        }
    }

    // =====================================================
    // SECTION 12: WEATHER CONDITIONS
    // =====================================================

    private String getWeatherCondition(int code) {

        switch (code) {

            case 0: return "Clear sky";
            case 1:
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45:
            case 48: return "Foggy";
            case 51:
            case 53:
            case 55: return "Drizzle";
            case 56:
            case 57: return "Freezing drizzle";
            case 61:
            case 63:
            case 65: return "Rain";
            case 66:
            case 67: return "Freezing rain";
            case 71:
            case 73:
            case 75:
            case 77: return "Snow";
            case 80:
            case 81:
            case 82: return "Rain showers";
            case 85:
            case 86: return "Snow showers";
            case 95:
            case 96:
            case 99: return "Thunderstorm";
            default: return "Unknown weather";
        }
    }

    // =====================================================
    // SECTION 13: WEATHER ICONS
    // =====================================================

    private String getWeatherIcon(int code) {

        switch (code) {

            case 0: return "☀️";
            case 1:
            case 2: return "🌤️";
            case 3: return "☁️";
            case 45:
            case 48: return "🌫️";
            case 51:
            case 53:
            case 55:
            case 56:
            case 57: return "🌦️";
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
            case 80:
            case 81:
            case 82: return "🌧️";
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86: return "❄️";
            case 95:
            case 96:
            case 99: return "⛈️";
            default: return "🌡️";
        }
    }

    // =====================================================
    // SECTION 14: WEATHER BACKGROUND IMAGES
    // =====================================================

    private void setWeatherBackground(String imageName) {

        ImageIcon original = new ImageIcon(imageName);

        if (original.getIconWidth() <= 0) {
            System.out.println("Could not find image: " + imageName);
            return;
        }

        Image scaled = original.getImage().getScaledInstance(
                getWidth(),
                getHeight(),
                Image.SCALE_SMOOTH
        );

        backgroundLabel.setIcon(new ImageIcon(scaled));
    }

    private void updateWeatherBackground(int code, int isDay) {

        if (isDay == 0) {
            setWeatherBackground("night.jpg");
        }

        else if (code == 0) {
            setWeatherBackground("sunny.jpg");
        }

        else if (code == 1 || code == 2) {
            setWeatherBackground("partly_cloudy.jpg");
        }

        else if (code == 3) {
            setWeatherBackground("cloudy.jpg");
        }

        else if (code == 45 || code == 48) {
            setWeatherBackground("foggy.jpg");
        }

        else if (code >= 51 && code <= 57) {
            setWeatherBackground("drizzle.jpg");
        }

        else if ((code >= 61 && code <= 67)
                || (code >= 80 && code <= 82)) {
            setWeatherBackground("rainy.jpg");
        }

        else if ((code >= 71 && code <= 77)
                || code == 85 || code == 86) {
            setWeatherBackground("snowy.jpg");
        }

        else if (code >= 95) {
            setWeatherBackground("storm.jpg");
        }

        else {
            setWeatherBackground("cloudy.jpg");
        }

        backgroundLabel.repaint();
    }

    // =====================================================
    // SECTION 15: READ TEXT FROM JSON
    // =====================================================

    private String getJsonValue(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + key + "\"\\s*:\\s*\"([^\"]*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return null;
    }

    // =====================================================
    // SECTION 16: READ NUMBERS FROM JSON
    // =====================================================

    private double getJsonNumber(String json, String key) {

        Pattern pattern = Pattern.compile(
                "\"" + key + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)"
        );

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }

        throw new IllegalArgumentException(
                "Missing number: " + key
        );
    }

    // =====================================================
    // SECTION 17: LOCATION OPTION
    // =====================================================

    private static class LocationOption {

        String name;
        String country;
        String admin1;
        double latitude;
        double longitude;

        LocationOption(
                String name,
                String country,
                String admin1,
                double latitude,
                double longitude) {

            this.name = name;
            this.country = country;
            this.admin1 = admin1;
            this.latitude = latitude;
            this.longitude = longitude;
        }

        @Override
        public String toString() {

            String result = name;

            if (admin1 != null) {
                result += ", " + admin1;
            }

            if (country != null) {
                result += ", " + country;
            }

            return result;
        }
    }

    // =====================================================
    // SECTION 18: START APPLICATION
    // =====================================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ClimateAPP();
        });
    }
}
