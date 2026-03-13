package Kamus;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class KamusDuaBahasa extends JFrame {
    // Components
    private JTextField inputField;
    private JTextArea outputArea;
    private JButton translateButton;
    private JButton clearButton;
    private JComboBox<String> directionComboBox;

    // Dictionary data structures
    private Map<String, String> indonesiaToEnglish;
    private Map<String, String> englishToIndonesia;

    public KamusDuaBahasa() {
        // Initialize dictionaries
        initializeDictionaries();

        // Set up the frame
        setTitle("Kamus 2 Bahasa - Indonesia & English");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create UI components
        createComponents();

        // Add action listeners
        addActionListeners();

        setVisible(true);
    }

    private void initializeDictionaries() {
        indonesiaToEnglish = new HashMap<>();
        englishToIndonesia = new HashMap<>();

        // Populate Indonesian to English dictionary
        indonesiaToEnglish.put("rumah", "house");
        indonesiaToEnglish.put("mobil", "car");
        indonesiaToEnglish.put("buku", "book");
        indonesiaToEnglish.put("komputer", "computer");
        indonesiaToEnglish.put("sekolah", "school");
        indonesiaToEnglish.put("guru", "teacher");
        indonesiaToEnglish.put("siswa", "student");
        indonesiaToEnglish.put("meja", "table");
        indonesiaToEnglish.put("kursi", "chair");
        indonesiaToEnglish.put("pintu", "door");
        indonesiaToEnglish.put("jendela", "window");
        indonesiaToEnglish.put("air", "water");
        indonesiaToEnglish.put("makanan", "food");
        indonesiaToEnglish.put("minuman", "drink");
        indonesiaToEnglish.put("pagi", "morning");
        indonesiaToEnglish.put("siang", "afternoon");
        indonesiaToEnglish.put("malam", "night");
        indonesiaToEnglish.put("hari", "day");
        indonesiaToEnglish.put("minggu", "week");
        indonesiaToEnglish.put("bulan", "month");
        indonesiaToEnglish.put("tahun", "year");
        indonesiaToEnglish.put("merah", "red");
        indonesiaToEnglish.put("biru", "blue");
        indonesiaToEnglish.put("hijau", "green");
        indonesiaToEnglish.put("kuning", "yellow");
        indonesiaToEnglish.put("hitam", "black");
        indonesiaToEnglish.put("putih", "white");
        indonesiaToEnglish.put("anjing", "dog");
        indonesiaToEnglish.put("kucing", "cat");
        indonesiaToEnglish.put("burung", "bird");
        indonesiaToEnglish.put("ikan", "fish");
        indonesiaToEnglish.put("satu", "one");
        indonesiaToEnglish.put("dua", "two");
        indonesiaToEnglish.put("tiga", "three");
        indonesiaToEnglish.put("empat", "four");
        indonesiaToEnglish.put("lima", "five");
        indonesiaToEnglish.put("enam", "six");
        indonesiaToEnglish.put("tujuh", "seven");
        indonesiaToEnglish.put("delapan", "eight");
        indonesiaToEnglish.put("sembilan", "nine");
        indonesiaToEnglish.put("sepuluh", "ten");

        // Populate English to Indonesian dictionary (reverse mapping)
        for (Map.Entry<String, String> entry : indonesiaToEnglish.entrySet()) {
            englishToIndonesia.put(entry.getValue(), entry.getKey());
        }
    }

    private void createComponents() {
        // Top panel with title
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(52, 152, 219));
        JLabel titleLabel = new JLabel("KAMUS 2 BAHASA");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center panel with input/output
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Direction selection
        JPanel directionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel directionLabel = new JLabel("Arah Terjemahan:");
        directionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        String[] directions = {"Indonesia → English", "English → Indonesia"};
        directionComboBox = new JComboBox<>(directions);
        directionComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        directionPanel.add(directionLabel);
        directionPanel.add(directionComboBox);
        centerPanel.add(directionPanel);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel inputLabel = new JLabel("Masukkan Kata:");
        inputLabel.setFont(new Font("Arial", Font.BOLD, 14));
        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 16));
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputPanel.add(inputField, BorderLayout.CENTER);
        centerPanel.add(inputPanel);

        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Output panel
        JPanel outputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel outputLabel = new JLabel("Hasil Terjemahan:");
        outputLabel.setFont(new Font("Arial", Font.BOLD, 14));
        outputArea = new JTextArea(10, 40);
        outputArea.setFont(new Font("Arial", Font.PLAIN, 16));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setBackground(new Color(236, 240, 241));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        outputPanel.add(outputLabel, BorderLayout.NORTH);
        outputPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(outputPanel);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom panel with buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(236, 240, 241));

        translateButton = new JButton("Terjemahkan");
        translateButton.setFont(new Font("Arial", Font.BOLD, 14));
        translateButton.setBackground(new Color(46, 204, 113));
        translateButton.setForeground(Color.WHITE);
        translateButton.setFocusPainted(false);
        translateButton.setPreferredSize(new Dimension(150, 40));

        clearButton = new JButton("Hapus");
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        clearButton.setBackground(new Color(231, 76, 60));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.setPreferredSize(new Dimension(150, 40));

        buttonPanel.add(translateButton);
        buttonPanel.add(clearButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addActionListeners() {
        // Translate button action
        translateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                translateWord();
            }
        });

        // Clear button action
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inputField.setText("");
                outputArea.setText("");
                inputField.requestFocus();
            }
        });

        // Enter key in input field
        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    translateWord();
                }
            }
        });
    }

    private void translateWord() {
        String inputWord = inputField.getText().trim().toLowerCase();

        if (inputWord.isEmpty()) {
            outputArea.setText("Silakan masukkan kata yang ingin diterjemahkan!");
            return;
        }

        String direction = (String) directionComboBox.getSelectedItem();
        String translation;

        if (direction.equals("Indonesia → English")) {
            translation = indonesiaToEnglish.get(inputWord);
            if (translation != null) {
                outputArea.setText("Kata: " + inputWord + "\n\n" +
                                 "Terjemahan: " + translation + "\n\n" +
                                 "Arah: Indonesia → English");
            } else {
                outputArea.setText("Kata '" + inputWord + "' tidak ditemukan dalam kamus!\n\n" +
                                 "Silakan coba kata lain atau periksa ejaan Anda.");
            }
        } else {
            translation = englishToIndonesia.get(inputWord);
            if (translation != null) {
                outputArea.setText("Word: " + inputWord + "\n\n" +
                                 "Translation: " + translation + "\n\n" +
                                 "Direction: English → Indonesia");
            } else {
                outputArea.setText("Word '" + inputWord + "' not found in dictionary!\n\n" +
                                 "Please try another word or check your spelling.");
            }
        }
    }

    public static void main(String[] args) {
        // Use SwingUtilities to ensure thread safety
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new KamusDuaBahasa();
            }
        });
    }
}
