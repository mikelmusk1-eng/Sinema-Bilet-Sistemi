package sinema.ui;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class Yardimci {

    private Yardimci() {
    }

    public static DefaultTableModel tabloModeli(String... kolonlar) {
        return new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int kolon) {
                return false;
            }
        };
    }

    // İş kuralı hataları kullanıcıya olduğu gibi, diğerleri (SQL vb.) genel mesajla gösterilir.
    public static void hataGoster(Component ebeveyn, Exception e) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            JOptionPane.showMessageDialog(ebeveyn, e.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        } else {
            e.printStackTrace();
            JOptionPane.showMessageDialog(ebeveyn, "Beklenmeyen hata: " + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void bilgi(Component ebeveyn, String mesaj) {
        JOptionPane.showMessageDialog(ebeveyn, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean onayla(Component ebeveyn, String soru) {
        return JOptionPane.showConfirmDialog(ebeveyn, soru, "Onay",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static int sayiOku(JTextField alan, String alanAdi) {
        try {
            return Integer.parseInt(alan.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(alanAdi + " bir tam sayı olmalı.");
        }
    }

    public static String para(double tutar) {
        return String.format("%.2f TL", tutar);
    }
}
