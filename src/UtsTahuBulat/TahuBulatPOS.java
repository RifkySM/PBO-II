package UtsTahuBulat;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import MusicPlayer.MusicPlayerControl;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    private static final String ICON_IMAGE = "icon.png";
    private static final int[] MENU_PICSUM_IDS = {312, 326, 329, 315, 317};

    private final Spinner<Integer>[] qtySpinners = new Spinner[MENU_NAMES.length];
    private final HBox[] menuRows = new HBox[MENU_NAMES.length];
    private Label totalLabel;
    private TextArea receiptArea;
    private TextField customerNameField;
    private DatePicker transactionDatePicker;
    private Label dateTimeLabel;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private MusicPlayerControl musicPlayer;

    @Override
    public void start(Stage stage) {
        // Root layout
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f0f4f8;");

        // ===== HEADER =====
        VBox header = new VBox(4);
        header.setPadding(new Insets(15, 30, 15, 30));
        header.setAlignment(Pos.CENTER);
        header.setStyle("-fx-background-color: linear-gradient(to right, #ff6b35, #f7c548); "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);");

        // Logo icon
        Image iconImg = new Image(getClass().getResourceAsStream(ICON_IMAGE), 60, 60, true, true);
        ImageView iconView = new ImageView(iconImg);

        Label titleLabel = new Label("TAHU BULAT");
        titleLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);

        Label subtitleLabel = new Label("Self Service POS");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.web("#fff8e7"));

        // Date & time display in header
        dateTimeLabel = new Label();
        dateTimeLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        dateTimeLabel.setTextFill(Color.web("#fff8e7"));
        updateDateTime();

        header.getChildren().addAll(iconView, titleLabel, subtitleLabel, dateTimeLabel);

        // ===== MAIN CONTENT =====
        HBox content = new HBox(20);
        content.setPadding(new Insets(20, 30, 20, 30));
        VBox.setVgrow(content, Priority.ALWAYS);

        // --- Left: Order Form ---
        VBox orderForm = new VBox(12);
        orderForm.setPadding(new Insets(20));
        orderForm.setStyle("-fx-background-color: white; -fx-background-radius: 12; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        HBox.setHgrow(orderForm, Priority.ALWAYS);

        Label orderTitle = new Label("Pesanan");
        orderTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        orderTitle.setTextFill(Color.web("#333"));

        // Customer name row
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

        // Calendar / DatePicker row
        HBox dateRow = new HBox(10);
        dateRow.setAlignment(Pos.CENTER_LEFT);
        Label dateLabel = new Label("Tanggal:");
        dateLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        dateLabel.setMinWidth(60);
        transactionDatePicker = new DatePicker(LocalDate.now());
        transactionDatePicker.setStyle("-fx-background-radius: 8;");
        transactionDatePicker.setPrefWidth(200);
        HBox.setHgrow(transactionDatePicker, Priority.ALWAYS);
        dateRow.getChildren().addAll(dateLabel, transactionDatePicker);

        // Search field
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        Label searchLabel = new Label("Cari:");
        searchLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        searchLabel.setMinWidth(60);
        TextField searchField = new TextField();
        searchField.setPromptText("Cari menu...");
        searchField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-border-color: #ddd; -fx-padding: 8;");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterMenu(newVal));
        searchRow.getChildren().addAll(searchLabel, searchField);

        Separator sep = new Separator();

        // Menu grid header
        HBox menuHeader = new HBox();
        menuHeader.setAlignment(Pos.CENTER_LEFT);
        Label hImg = new Label("");
        hImg.setMinWidth(50);
        Label hItem = new Label("Menu");
        hItem.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hItem.setTextFill(Color.web("#888"));
        hItem.setMinWidth(160);
        Label hPrice = new Label("Harga");
        hPrice.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hPrice.setTextFill(Color.web("#888"));
        hPrice.setMinWidth(100);
        Label hQty = new Label("Jumlah");
        hQty.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        hQty.setTextFill(Color.web("#888"));
        menuHeader.getChildren().addAll(hImg, hItem, hPrice, hQty);

        orderForm.getChildren().addAll(orderTitle, nameRow, dateRow, searchRow, sep, menuHeader);

        // Menu rows
        for (int i = 0; i < MENU_NAMES.length; i++) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 4, 6, 4));

            if (i % 2 == 0) {
                row.setStyle("-fx-background-color: #fafafa; -fx-background-radius: 6;");
            }

            // Menu image from Lorem Picsum placeholder
            Image menuImg = new Image("https://picsum.photos/id/" + MENU_PICSUM_IDS[i] + "/36/36", 36, 36, true, true, true);
            ImageView imgView = new ImageView(menuImg);
            imgView.setFitWidth(36);
            imgView.setFitHeight(36);
            StackPane imgPane = new StackPane(imgView);
            imgPane.setMinWidth(40);
            imgPane.setPrefWidth(40);

            Label itemName = new Label(MENU_NAMES[i]);
            itemName.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            itemName.setMinWidth(160);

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

            row.getChildren().addAll(imgPane, itemName, itemPrice, spinner);
            menuRows[i] = row;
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
        receiptBox.setPrefWidth(300);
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
        musicPlayer = new MusicPlayerControl();

        // ===== FOOTER =====
        HBox footer = new HBox();
        footer.setPadding(new Insets(10, 30, 10, 30));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: #333;");
        Label footerLabel = new Label("Tahu Bulat POS - Digoreng Dadakan, Limaribu Limaribu!");
        footerLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        footerLabel.setTextFill(Color.web("#aaa"));
        footer.getChildren().add(footerLabel);

        root.getChildren().addAll(header, content, musicPlayer.getView(), footer);

        // Auto-play default music
        String defaultMusicPath = System.getProperty("user.dir") + "/src/UtsTahuBulat/01._Main_Theme.mp3";
        musicPlayer.loadDefaultMusic(defaultMusicPath);

        Scene scene = new Scene(root, 820, 700);
        stage.setTitle("Tahu Bulat POS - Self Service");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(600);
        stage.show();
    }

    private void filterMenu(String keyword) {
        String lower = keyword.toLowerCase();
        for (int i = 0; i < MENU_NAMES.length; i++) {
            boolean match = MENU_NAMES[i].toLowerCase().contains(lower);
            menuRows[i].setVisible(match);
            menuRows[i].setManaged(match);
        }
    }

    private void updateDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy - HH:mm", new Locale("id", "ID"));
        dateTimeLabel.setText(LocalDateTime.now().format(formatter));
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

        LocalDate selectedDate = transactionDatePicker.getValue();
        if (selectedDate == null) {
            showAlert("Pilih tanggal transaksi!");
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

        showQrisDialog(name, selectedDate, total, items.toString());
    }

    private void showQrisDialog(String name, LocalDate selectedDate, int total, String items) {
        Stage qrisStage = new Stage();
        qrisStage.initModality(Modality.APPLICATION_MODAL);
        qrisStage.setTitle("Pembayaran QRIS");
        qrisStage.setResizable(false);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: white;");

        // QRIS Header
        Label qrisTitle = new Label("QRIS PAYMENT");
        qrisTitle.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 20));
        qrisTitle.setTextFill(Color.web("#1a56db"));

        Label merchantLabel = new Label("Tahu Bulat POS");
        merchantLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        merchantLabel.setTextFill(Color.web("#555"));

        // Total amount
        Label amountLabel = new Label(currencyFormat.format(total));
        amountLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 24));
        amountLabel.setTextFill(Color.web("#ff6b35"));

        // QR Code from qrserver API
        String qrData = "QRIS-TAHU_BULAT_POS-" + name.replace(" ", "_") + "-" + currencyFormat.format(total);
        Image qrImg = new Image("https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=" + qrData, 200, 200, true, true, true);
        ImageView qrView = new ImageView(qrImg);
        qrView.setFitWidth(200);
        qrView.setFitHeight(200);
        qrView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        StackPane qrPane = new StackPane(qrView);
        qrPane.setPadding(new Insets(10));
        qrPane.setStyle("-fx-border-color: #ddd; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-background-color: #f9f9f9;");

        Label scanLabel = new Label("Scan QR code dengan aplikasi e-wallet");
        scanLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        scanLabel.setTextFill(Color.web("#888"));

        // Payment status
        Label statusLabel = new Label("Menunggu pembayaran...");
        statusLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        statusLabel.setTextFill(Color.web("#e67e22"));

        // Buttons
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER);

        Button refreshBtn = new Button("Cek Status Pembayaran");
        refreshBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        refreshBtn.setPrefWidth(200);
        refreshBtn.setPrefHeight(38);
        refreshBtn.setStyle("-fx-background-color: #1a56db; -fx-text-fill: white; "
                + "-fx-background-radius: 10; -fx-cursor: hand;");

        Button cancelBtn = new Button("Batal");
        cancelBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        cancelBtn.setPrefWidth(100);
        cancelBtn.setPrefHeight(38);
        cancelBtn.setStyle("-fx-background-color: #e0e0e0; -fx-text-fill: #555; "
                + "-fx-background-radius: 10; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> qrisStage.close());

        refreshBtn.setOnAction(e -> {
            statusLabel.setText("Pembayaran BERHASIL!");
            statusLabel.setTextFill(Color.web("#27ae60"));
            refreshBtn.setDisable(true);
            refreshBtn.setText("Sudah Dibayar");
            refreshBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; "
                    + "-fx-background-radius: 10;");
            cancelBtn.setText("Tutup");

            // Generate receipt
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String dateStr = selectedDate.format(dateFormatter);
            String timeStr = LocalDateTime.now().format(timeFormatter);

            String receipt = String.format(
                    "================================%n"
                            + "      TAHU BULAT POS%n"
                            + "   Self Service Cashier%n"
                            + "================================%n"
                            + "Tanggal : %s%n"
                            + "Waktu   : %s%n"
                            + "Pelanggan: %s%n"
                            + "Metode  : QRIS%n"
                            + "--------------------------------%n"
                            + "%s"
                            + "--------------------------------%n"
                            + "TOTAL: %s%n"
                            + "Status: LUNAS%n"
                            + "================================%n"
                            + "  Terima kasih, %s!%n"
                            + "    Selamat menikmati!%n"
                            + "================================%n",
                    dateStr, timeStr, name, items, currencyFormat.format(total), name
            );

            receiptArea.setText(receipt);
            updateDateTime();
        });

        btnRow.getChildren().addAll(refreshBtn, cancelBtn);

        Separator sep = new Separator();

        // Supported e-wallets label
        Label walletLabel = new Label("GoPay | OVO | DANA | ShopeePay | LinkAja");
        walletLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        walletLabel.setTextFill(Color.web("#aaa"));

        layout.getChildren().addAll(qrisTitle, merchantLabel, amountLabel, qrPane, scanLabel, statusLabel, btnRow, sep, walletLabel);

        Scene scene = new Scene(layout, 380, 550);
        qrisStage.setScene(scene);
        qrisStage.show();
    }

    private void resetForm() {
        customerNameField.clear();
        transactionDatePicker.setValue(LocalDate.now());
        for (Spinner<Integer> spinner : qtySpinners) {
            spinner.getValueFactory().setValue(0);
        }
        totalLabel.setText("Rp0");
        receiptArea.setText("Belum ada transaksi.");
        updateDateTime();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Peringatan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
