package UtsTahuBulat;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

public class TahuBulatPOS extends Application {

    // Menu items and prices
    private static final String[] MENU_NAMES = {
            "Tahu Bulat Original", "Tahu Bulat Pedas", "Tahu Bulat Keju",
            "Tahu Bulat Balado", "Tahu Bulat BBQ"
    };
    private static final int[] MENU_PRICES = {
            1000, 1500, 2000, 1500, 2000
    };

    private final Spinner<Integer>[] qtySpinners = new Spinner[MENU_NAMES.length];
    private Label totalLabel;
    private TextArea receiptArea;
    private TextField customerNameField;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private MediaPlayer mediaPlayer;
    private Label songLabel;
    private Label timeLabel;
    private Slider volumeSlider;
    private Button playPauseBtn;

    @Override
    public void start(Stage stage) {
        // Root layout
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f4f8;");

        // ===== HEADER =====
        VBox header = new VBox(4);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: linear-gradient(to right, #ff6b35, #f7c548); "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);");

        Label titleLabel = new Label("TAHU BULAT");
        titleLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Self Service POS");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.web("#fff8e7"));

        header.getChildren().addAll(titleLabel, subtitleLabel);

        // ===== MAIN CONTENT =====
        HBox content = new HBox(20);
        content.setPadding(new Insets(20, 30, 20, 30));
        VBox.setVgrow(content, Priority.ALWAYS);

        // --- Left: Order Form ---
        VBox orderForm = new VBox(16);
        orderForm.setPadding(new Insets(20));
        orderForm.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        HBox.setHgrow(orderForm, Priority.ALWAYS);

        Label orderTitle = new Label("Pesanan");
        orderTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        orderTitle.setTextFill(Color.web("#333"));

        // Customer name
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label("Nama:");
        nameLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        nameLabel.setMinWidth(60);
        customerNameField = new TextField();
        customerNameField.setPromptText("Nama pelanggan");
        customerNameField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: #ddd; -fx-padding: 8;");
        HBox.setHgrow(customerNameField, Priority.ALWAYS);
        nameRow.getChildren().addAll(nameLabel, customerNameField);

        Separator sep = new Separator();

        // Menu grid header
        HBox menuHeader = new HBox();
        menuHeader.setAlignment(Pos.CENTER_LEFT);
        Label hItem = new Label("Menu");
        hItem.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hItem.setTextFill(Color.web("#888"));
        hItem.setMinWidth(180);
        Label hPrice = new Label("Harga");
        hPrice.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hPrice.setTextFill(Color.web("#888"));
        hPrice.setMinWidth(100);
        Label hQty = new Label("Jumlah");
        hQty.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hQty.setTextFill(Color.web("#888"));
        menuHeader.getChildren().addAll(hItem, hPrice, hQty);

        orderForm.getChildren().addAll(orderTitle, nameRow, sep, menuHeader);

        // Menu rows
        for (int i = 0; i < MENU_NAMES.length; i++) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 0, 6, 0));

            if (i % 2 == 0) {
                row.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 6;");
            }

            Label itemName = new Label(MENU_NAMES[i]);
            itemName.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            itemName.setMinWidth(180);

            Label itemPrice = new Label(currencyFormat.format(MENU_PRICES[i]));
            itemPrice.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            itemPrice.setTextFill(Color.web("#555"));
            itemPrice.setMinWidth(100);

            Spinner<Integer> spinner = new Spinner<>(0, 99, 0);
            spinner.setPrefWidth(80);
            spinner.setEditable(true);
            spinner.setStyle("-fx-background-radius: 8;");
            spinner.valueProperty().addListener((obs, o, n) -> updateTotal());
            qtySpinners[i] = spinner;

            row.getChildren().addAll(itemName, itemPrice, spinner);
            orderForm.getChildren().add(row);
        }

        // Total display
        HBox totalRow = new HBox(10);
        totalRow.setAlignment(Pos.CENTER_RIGHT);
        totalRow.setPadding(new Insets(12, 0, 0, 0));
        Label totalText = new Label("Total:");
        totalText.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        totalLabel = new Label("Rp0");
        totalLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 22));
        totalLabel.setTextFill(Color.web("#ff6b35"));
        totalRow.getChildren().addAll(totalText, totalLabel);
        orderForm.getChildren().add(totalRow);

        // Buttons
        HBox buttonRow = new HBox(12);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.setPadding(new Insets(10, 0, 0, 0));

        Button bayarBtn = new Button("Bayar");
        bayarBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        bayarBtn.setPrefWidth(140);
        bayarBtn.setPrefHeight(40);
        bayarBtn.setStyle("-fx-background-color: #ff6b35; -fx-text-fill: white; "
                + "-fx-background-radius: 10; -fx-cursor: hand;");
        bayarBtn.setOnAction(e -> processPayment());

        Button resetBtn = new Button("Reset");
        resetBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        resetBtn.setPrefWidth(140);
        resetBtn.setPrefHeight(40);
        resetBtn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #555; "
                + "-fx-background-radius: 10; -fx-cursor: hand;");
        resetBtn.setOnAction(e -> resetForm());

        buttonRow.getChildren().addAll(bayarBtn, resetBtn);
        orderForm.getChildren().add(buttonRow);

        // --- Right: Receipt ---
        VBox receiptBox = new VBox(10);
        receiptBox.setPadding(new Insets(20));
        receiptBox.setPrefWidth(280);
        receiptBox.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");

        Label receiptTitle = new Label("Struk");
        receiptTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        receiptTitle.setTextFill(Color.web("#333"));

        receiptArea = new TextArea();
        receiptArea.setEditable(false);
        receiptArea.setWrapText(true);
        receiptArea.setFont(Font.font("Monospaced", FontWeight.NORMAL, 12));
        receiptArea.setStyle("-fx-background-color: #fffef5; -fx-border-color: #eee; "
                + "-fx-border-radius: 8; -fx-background-radius: 8;");
        receiptArea.setText("Belum ada transaksi.");
        VBox.setVgrow(receiptArea, Priority.ALWAYS);

        receiptBox.getChildren().addAll(receiptTitle, receiptArea);

        content.getChildren().addAll(orderForm, receiptBox);

        // ===== MUSIC PLAYER =====
        HBox musicBar = new HBox(12);
        musicBar.setPadding(new Insets(10, 30, 10, 30));
        musicBar.setAlignment(Pos.CENTER_LEFT);
        musicBar.setStyle("-fx-background-color: #2b2b2b; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 6, 0, 0, -2);");

        Label musicIcon = new Label("♪");
        musicIcon.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        musicIcon.setTextFill(Color.web("#f7c548"));

        Button openBtn = new Button("Buka MP3");
        openBtn.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 11));
        openBtn.setStyle("-fx-background-color: #444; -fx-text-fill: #ddd; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        openBtn.setOnAction(e -> openMusicFile(stage));

        playPauseBtn = new Button("▶");
        playPauseBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        playPauseBtn.setPrefWidth(36);
        playPauseBtn.setStyle("-fx-background-color: #ff6b35; -fx-text-fill: white; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        playPauseBtn.setOnAction(e -> togglePlayPause());
        playPauseBtn.setDisable(true);

        Button stopBtn = new Button("■");
        stopBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        stopBtn.setPrefWidth(36);
        stopBtn.setStyle("-fx-background-color: #555; -fx-text-fill: #ddd; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        stopBtn.setOnAction(e -> stopMusic());

        songLabel = new Label("Tidak ada lagu");
        songLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        songLabel.setTextFill(Color.web("#ccc"));
        songLabel.setMaxWidth(200);

        timeLabel = new Label("");
        timeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        timeLabel.setTextFill(Color.web("#888"));
        timeLabel.setMinWidth(70);

        Label volIcon = new Label("🔊");
        volIcon.setFont(Font.font("Arial", FontWeight.NORMAL, 13));

        volumeSlider = new Slider(0, 1, 0.5);
        volumeSlider.setPrefWidth(100);
        volumeSlider.setStyle("-fx-control-inner-background: #555;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        musicBar.getChildren().addAll(musicIcon, openBtn, playPauseBtn, stopBtn,
                songLabel, timeLabel, spacer, volIcon, volumeSlider);

        // ===== FOOTER =====
        HBox footer = new HBox();
        footer.setPadding(new Insets(10, 30, 10, 30));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: #333;");
        Label footerLabel = new Label("Tahu Bulat POS - Digoreng Dadakan, Limaribu Limaribu!");
        footerLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        footerLabel.setTextFill(Color.web("#aaa"));
        footer.getChildren().add(footerLabel);

        // Volume slider binding
        volumeSlider.valueProperty().addListener((obs, o, n) -> {
            if (mediaPlayer != null) mediaPlayer.setVolume(n.doubleValue());
        });

        root.getChildren().addAll(header, content, musicBar, footer);

        // Auto-play default music
        loadDefaultMusic();

        Scene scene = new Scene(root, 750, 620);
        stage.setTitle("Tahu Bulat POS - Self Service");
        stage.setScene(scene);
        stage.setMinWidth(650);
        stage.setMinHeight(550);
        stage.show();
    }

    private void updateTotal() {
        int total = 0;
        for (int i = 0; i < MENU_NAMES.length; i++) {
            total += qtySpinners[i].getValue() * MENU_PRICES[i];
        }
        totalLabel.setText(currencyFormat.format(total));
    }

    private void processPayment() {
        String name = customerNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Masukkan nama pelanggan!");
            return;
        }

        int total = 0;
        StringBuilder items = new StringBuilder();
        for (int i = 0; i < MENU_NAMES.length; i++) {
            int qty = qtySpinners[i].getValue();
            if (qty > 0) {
                int subtotal = qty * MENU_PRICES[i];
                total += subtotal;
                items.append(String.format("  %-18s x%d %s%n", MENU_NAMES[i], qty, currencyFormat.format(subtotal)));
            }
        }

        if (total == 0) {
            showAlert("Pilih minimal 1 item!");
            return;
        }

        String receipt = String.format(
                "================================%n"
                        + "      TAHU BULAT POS%n"
                        + "   Self Service Cashier%n"
                        + "================================%n"
                        + "Pelanggan: %s%n"
                        + "--------------------------------%n"
                        + "%s"
                        + "--------------------------------%n"
                        + "TOTAL: %s%n"
                        + "================================%n"
                        + "  Terima kasih, %s!%n"
                        + "    Selamat menikmati!%n"
                        + "================================%n",
                name, items, currencyFormat.format(total), name
        );

        receiptArea.setText(receipt);

        Alert alert = new Alert(Alert.AlertType.INFORMATION );
        alert.setTitle("Pembayaran Berhasil");
        alert.setHeaderText(null);
        alert.setContentText("Pembayaran " + currencyFormat.format(total) + " berhasil!\nTerima kasih, " + name + "!");
        alert.showAndWait();
    }

    private void resetForm() {
        customerNameField.clear();
        for (Spinner<Integer> spinner : qtySpinners) {
            spinner.getValueFactory().setValue(0);
        }
        totalLabel.setText("Rp0");
        receiptArea.setText("Belum ada transaksi.");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void openMusicFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File MP3");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            loadAndPlayMusic(file.toURI().toString(), file.getName());
        }
    }

    private void loadDefaultMusic() {
        // Load default MP3 from src/UtsTahuBulat/
        String path = System.getProperty("user.dir") + "/src/UtsTahuBulat/01._Main_Theme.mp3";
        File file = new File(path);
        if (file.exists()) {
            loadAndPlayMusic(file.toURI().toString(), file.getName());
        }
    }

    private void loadAndPlayMusic(String uri, String name) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
        try {
            Media media = new Media(uri);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(volumeSlider.getValue());
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);

            mediaPlayer.currentTimeProperty().addListener((obs, o, n) -> {
                Duration total = mediaPlayer.getTotalDuration();
                if (total != null && !total.isUnknown()) {
                    timeLabel.setText(formatTime(n) + " / " + formatTime(total));
                } else {
                    timeLabel.setText(formatTime(n));
                }
            });

            mediaPlayer.setOnError(() ->
                    songLabel.setText("Error: " + mediaPlayer.getError().getMessage()));

            songLabel.setText(name);
            playPauseBtn.setDisable(false);
            mediaPlayer.play();
            playPauseBtn.setText("⏸");
        } catch (Exception e) {
            songLabel.setText("Gagal memuat: " + e.getMessage());
        }
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
            playPauseBtn.setText("▶");
        } else {
            mediaPlayer.play();
            playPauseBtn.setText("⏸");
        }
    }

    private void stopMusic() {
        if (mediaPlayer == null) return;
        mediaPlayer.stop();
        playPauseBtn.setText("▶");
        timeLabel.setText("");
    }

    private String formatTime(Duration d) {
        int minutes = (int) d.toMinutes();
        int seconds = (int) (d.toSeconds() % 60);
        return String.format("%d:%02d", minutes, seconds);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
