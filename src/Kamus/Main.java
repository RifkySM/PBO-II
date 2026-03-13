import Kamus.KamusDuaBahasa;

import javax.swing.SwingUtilities;

void main() {
    // Jalankan aplikasi Kamus 2 Bahasa
    SwingUtilities.invokeLater(new Runnable() {
        @Override
        public void run() {
            new KamusDuaBahasa();
        }
    });
}