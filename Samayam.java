import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.sound.sampled.*;

public class Samayam extends JFrame {
    private JLabel timeLabel, dateLabel, zoneLabel, greetingLabel;
    private JButton toggleFormatButton, themeButton, alarmButton, worldClockButton, resetButton, stopwatchButton;
    private boolean is24HourFormat = false;
    private boolean isDarkTheme = false;
    private final SimpleDateFormat timeFormat12 = new SimpleDateFormat("hh:mm:ss a");
    private final SimpleDateFormat timeFormat24 = new SimpleDateFormat("HH:mm:ss");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy");
    private JPanel mainPanel, buttonPanel;
    private Set<String> alarms = new HashSet<>();
    private javax.swing.Timer clockTimer;
    private final String configFile = "config.txt";

    public Samayam() {
        setTitle("Samayam - Interactive Clock Dashboard");
        setSize(700, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false); 
        loadThemeFromFile();
        initUI();
        startClock();
        setVisible(true);
    }

    private void initUI() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Consolas", Font.BOLD, 60));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        greetingLabel = new JLabel();
        greetingLabel.setFont(new Font("SansSerif", Font.ITALIC, 20));
        greetingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        zoneLabel = new JLabel("Time Zone: " + TimeZone.getDefault().getID());
        zoneLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        zoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        toggleFormatButton = new JButton("Switch to 24-Hour Format");
        themeButton = new JButton("Dark Mode");
        alarmButton = new JButton("Set Alarm");
        worldClockButton = new JButton("World Clock");
        resetButton = new JButton("Reset Theme");
        stopwatchButton = new JButton("Stopwatch");

        customizeButton(toggleFormatButton, new Color(52, 152, 219));
        customizeButton(themeButton, new Color(155, 89, 182));
        customizeButton(alarmButton, new Color(46, 204, 113));
        customizeButton(worldClockButton, new Color(230, 126, 34));
        customizeButton(resetButton, new Color(231, 76, 60));
        customizeButton(stopwatchButton, new Color(241, 196, 15));

        toggleFormatButton.addActionListener(e -> toggleTimeFormat());
        themeButton.addActionListener(e -> toggleTheme());
        resetButton.addActionListener(e -> resetTheme());
        alarmButton.addActionListener(e -> setAlarmDialog());
        worldClockButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "World Clock feature coming soon!"));
        stopwatchButton.addActionListener(e -> openStopwatch());

        buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(toggleFormatButton);
        buttonPanel.add(themeButton);
        buttonPanel.add(alarmButton);
        buttonPanel.add(worldClockButton);
        buttonPanel.add(stopwatchButton);
        buttonPanel.add(resetButton);

        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(timeLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(dateLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(greetingLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(zoneLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(buttonPanel);
        mainPanel.add(Box.createVerticalGlue());

        applyTheme();
        add(mainPanel);
    }

    private void customizeButton(JButton button, Color color) {
        button.setFocusPainted(false);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
    }

    private void startClock() {
        clockTimer = new javax.swing.Timer(1000, e -> updateDisplay());
        clockTimer.start();
        updateDisplay();
    }

    private void updateDisplay() {
        Date now = new Date();
        String time = is24HourFormat ? timeFormat24.format(now) : timeFormat12.format(now);
        String date = dateFormat.format(now);

        timeLabel.setText(time);
        dateLabel.setText(date);

        int hour = Integer.parseInt(new SimpleDateFormat("HH").format(now));
        if (hour < 12) {
            greetingLabel.setText("Good Morning ☀️");
        } else if (hour < 17) {
            greetingLabel.setText("Good Afternoon 🌤️");
        } else {
            greetingLabel.setText("Good Evening 🌙");
        }

        if (alarms.contains(time)) {
            playAlarmSound();
            JOptionPane.showMessageDialog(this, "⏰ Alarm for " + time + "!", "Alarm", JOptionPane.INFORMATION_MESSAGE);
            alarms.remove(time);
        }
    }

    private void setAlarmDialog() {
        String input = JOptionPane.showInputDialog(this, "Enter alarm time (hh:mm:ss AM/PM or HH:mm:ss):");
        if (input != null && !input.trim().isEmpty()) {
            alarms.add(input.trim());
        }
    }

    private void playAlarmSound() {
        try {
            Toolkit.getDefaultToolkit().beep();
        } catch (Exception ex) {
            System.out.println("Error playing sound: " + ex.getMessage());
        }
    }

    private void openStopwatch() {
        JDialog stopwatchDialog = new JDialog(this, "Stopwatch", false);
        stopwatchDialog.setSize(300, 200);
        stopwatchDialog.setLayout(new BorderLayout());

        JLabel stopwatchLabel = new JLabel("00:00:00", SwingConstants.CENTER);
        stopwatchLabel.setFont(new Font("Courier New", Font.BOLD, 40));

        JPanel controls = new JPanel();
        JButton start = new JButton("Start"), stop = new JButton("Stop"), reset = new JButton("Reset");
        controls.add(start); controls.add(stop); controls.add(reset);

        stopwatchDialog.add(stopwatchLabel, BorderLayout.CENTER);
        stopwatchDialog.add(controls, BorderLayout.SOUTH);

        final javax.swing.Timer swTimer = new javax.swing.Timer(1000, null);
        final int[] seconds = {0};

        swTimer.addActionListener(e -> {
            seconds[0]++;
            int h = seconds[0] / 3600, m = (seconds[0] % 3600) / 60, s = seconds[0] % 60;
            stopwatchLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
        });

        start.addActionListener(e -> swTimer.start());
        stop.addActionListener(e -> swTimer.stop());
        reset.addActionListener(e -> {
            swTimer.stop();
            seconds[0] = 0;
            stopwatchLabel.setText("00:00:00");
        });

        stopwatchDialog.setLocationRelativeTo(this);
        stopwatchDialog.setVisible(true);
    }

    private void toggleTimeFormat() {
        is24HourFormat = !is24HourFormat;
        toggleFormatButton.setText(
            is24HourFormat ? "Switch to 12-Hour Format" : "Switch to 24-Hour Format"
        );
        updateDisplay();
    }

    private void toggleTheme() {
        isDarkTheme = true;
        saveThemeToFile();
        applyTheme();
    }

    private void resetTheme() {
        isDarkTheme = false;
        saveThemeToFile();
        applyTheme();
    }

    private void applyTheme() {
        if (isDarkTheme) {
            mainPanel.setBackground(new Color(30, 30, 30));
            timeLabel.setForeground(Color.WHITE);
            dateLabel.setForeground(Color.LIGHT_GRAY);
            greetingLabel.setForeground(new Color(135, 206, 250));
            zoneLabel.setForeground(Color.GRAY);
            themeButton.setText("Light Mode");
        } else {
            mainPanel.setBackground(new Color(245, 255, 250));
            timeLabel.setForeground(new Color(44, 62, 80)); 
            dateLabel.setForeground(new Color(52, 73, 94));
            greetingLabel.setForeground(new Color(41, 128, 185));
            zoneLabel.setForeground(new Color(127, 140, 141));
            themeButton.setText("Dark Mode");
        }
    }

    private void saveThemeToFile() {
        try (FileWriter writer = new FileWriter(configFile)) {
            writer.write(isDarkTheme ? "dark" : "light");
        } catch (IOException e) {
            System.out.println("Could not save config: " + e.getMessage());
        }
    }

    private void loadThemeFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
            String theme = reader.readLine();
            isDarkTheme = "dark".equalsIgnoreCase(theme);
        } catch (IOException e) {
            isDarkTheme = false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Samayam::new);
    }
}
