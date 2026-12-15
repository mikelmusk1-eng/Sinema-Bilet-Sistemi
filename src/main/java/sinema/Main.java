package sinema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import sinema.dao.VeritabaniBaglantisi;
import sinema.ui.GirisEkrani;

public class Main {

    public static void main(String[] args) {
        try {
            VeritabaniBaglantisi.hazirla();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Veritabanı hazırlanamadı:\n" + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new GirisEkrani().setVisible(true));
    }
}
