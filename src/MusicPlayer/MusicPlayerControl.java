package MusicPlayer;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;

public class MusicPlayerControl {

    private MediaPlayer mediaPlayer;
    private final Label songLabel;
    private final Label timeLabel;
    private final Slider volumeSlider;
    private final Button playPauseBtn;
    private final HBox bar;

    public MusicPlayerControl() {
        bar = new HBox(12);
        bar.setPadding(new javafx.geometry.Insets(10, 30, 10, 30));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: #2b2b2b; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 6, 0, 0, -2);");

        Label musicIcon = new Label("\u266A");
        musicIcon.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        musicIcon.setTextFill(Color.web("#f7c548"));

        Button openBtn = new Button("Buka MP3");
        openBtn.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 11));
        openBtn.setStyle("-fx-background-color: #444; -fx-text-fill: #ddd; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        openBtn.setOnAction(e -> openMusicFile(getStage()));

        playPauseBtn = new Button("\u25B6");
        playPauseBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        playPauseBtn.setPrefWidth(36);
        playPauseBtn.setStyle("-fx-background-color: #ff6b35; -fx-text-fill: white; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        playPauseBtn.setOnAction(e -> togglePlayPause());
        playPauseBtn.setDisable(true);

        Button stopBtn = new Button("\u25A0");
        stopBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        stopBtn.setPrefWidth(36);
        stopBtn.setStyle("-fx-background-color: #555; -fx-text-fill: #ddd; "
                + "-fx-background-radius: 6; -fx-cursor: hand;");
        stopBtn.setOnAction(e -> stop());

        songLabel = new Label("Tidak ada lagu");
        songLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        songLabel.setTextFill(Color.web("#ccc"));
        songLabel.setMaxWidth(200);

        timeLabel = new Label("");
        timeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        timeLabel.setTextFill(Color.web("#888"));
        timeLabel.setMinWidth(70);

        Label volIcon = new Label("\uD83D\uDD0A");
        volIcon.setFont(Font.font("Arial", FontWeight.NORMAL, 13));

        volumeSlider = new Slider(0, 1, 0.5);
        volumeSlider.setPrefWidth(100);
        volumeSlider.setStyle("-fx-control-inner-background: #555;");
        volumeSlider.valueProperty().addListener((obs, o, n) -> {
            if (mediaPlayer != null) mediaPlayer.setVolume(n.doubleValue());
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(musicIcon, openBtn, playPauseBtn, stopBtn,
                songLabel, timeLabel, spacer, volIcon, volumeSlider);
    }

    public HBox getView() {
        return bar;
    }

    public void loadFile(String uri, String name) {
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
            playPauseBtn.setText("\u23F8");
        } catch (Exception e) {
            System.out.println("[MusicPlayer] Error: " + e.getMessage());
            e.printStackTrace();
            songLabel.setText("Gagal memuat: " + e.getMessage());
        }
    }

    public void loadDefaultMusic(String path) {
        File file = new File(path);
        System.out.println("[MusicPlayer] Loading: " + path + " | exists: " + file.exists());
        if (file.exists()) {
            loadFile(file.toURI().toString(), file.getName());
        }
    }

    public void togglePlayPause() {
        if (mediaPlayer == null) return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
            playPauseBtn.setText("\u25B6");
        } else {
            mediaPlayer.play();
            playPauseBtn.setText("\u23F8");
        }
    }

    public void stop() {
        if (mediaPlayer == null) return;
        mediaPlayer.stop();
        playPauseBtn.setText("\u25B6");
        timeLabel.setText("");
    }

    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
    }

    private void openMusicFile(Stage stage) {
        if (stage == null) return;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File MP3");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            loadFile(file.toURI().toString(), file.getName());
        }
    }

    private Stage getStage() {
        return (Stage) bar.getScene().getWindow();
    }

    private String formatTime(Duration d) {
        int minutes = (int) d.toMinutes();
        int seconds = (int) (d.toSeconds() % 60);
        return String.format("%d:%02d", minutes, seconds);
    }
}
