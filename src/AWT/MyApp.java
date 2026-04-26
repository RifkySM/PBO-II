package AWT;

import java.awt.*;
import java.awt.event.*;

// Aplikasi AWT sederhana dengan komponen interaktif
public class MyApp extends Frame implements ActionListener {

  // Deklarasi komponen
  private Button btnClick;
  private Label lblStatus;
  private TextField txtInput;
  private int clickCount = 0;

  // Constructor
  public MyApp() {
    setTitle("AWT Demo");
    setSize(900, 700);
    setLayout(new BorderLayout());

    // Panel atas untuk komponen interaktif
    Panel topPanel = new Panel();
    topPanel.setLayout(new FlowLayout());

    // Set font lebih besar untuk komponen
    Font componentFont = new Font("Arial", Font.PLAIN, 16);

    Label lblInput = new Label("Input:");
    lblInput.setFont(componentFont);
    txtInput = new TextField(25);
    txtInput.setFont(componentFont);
    btnClick = new Button("Klik Saya!");
    btnClick.setFont(componentFont);
    lblStatus = new Label("Status: Belum ada aksi");
    lblStatus.setFont(componentFont);

    topPanel.add(lblInput);
    topPanel.add(txtInput);
    topPanel.add(btnClick);
    topPanel.add(lblStatus);

    add(topPanel, BorderLayout.NORTH);

    // Panel tengah untuk area gambar
    Panel centerPanel = new Panel() {
      @Override
      public void paint(Graphics g) {
        super.paint(g);
        drawGraphics(g);
      }
    };
    centerPanel.setBackground(Color.WHITE);
    add(centerPanel, BorderLayout.CENTER);

    // Event handling untuk button
    btnClick.addActionListener(this);

    // Window closing handler
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        System.exit(0);
      }
    });

    setVisible(true);
  }

  // Method untuk menggambar grafis
  private void drawGraphics(Graphics g) {
    // Set font lebih besar
    g.setFont(new Font("Arial", Font.BOLD, 32));

    // Gambar text biru
    g.setColor(Color.BLUE);
    g.drawString("Hello, AWT!", 80, 80);

    // Gambar rectangle cyan
    g.setColor(new Color(0, 180, 216));
    g.fillRect(80, 120, 200, 100);

    // Gambar oval merah
    g.setColor(Color.RED);
    g.drawOval(350, 120, 150, 150);

    // Gambar garis hijau
    g.setColor(Color.GREEN);
    g.drawLine(80, 320, 500, 320);
  }

  // Event handler untuk button click
  @Override
  public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnClick) {
      clickCount++;
      String input = txtInput.getText();
      if (input.isEmpty()) {
        lblStatus.setText("Status: Diklik " + clickCount + " kali");
      } else {
        lblStatus.setText("Status: " + input + " (klik: " + clickCount + ")");
      }
    }
  }

  // Main method
  public static void main(String[] args) {
    new MyApp();
  }
}