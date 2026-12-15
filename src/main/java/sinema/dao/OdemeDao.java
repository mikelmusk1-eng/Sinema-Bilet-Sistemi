package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import sinema.model.Odeme;
import sinema.model.Seans;

public class OdemeDao {
    public void ekle(Connection baglanti, Odeme odeme) throws SQLException {
        String sql = "INSERT INTO odeme(bilet_id, tutar, yontem, tarih) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, odeme.getBiletId());
            ps.setDouble(2, odeme.getTutar());
            ps.setString(3, odeme.getYontem());
            ps.setString(4, odeme.getTarih().format(Seans.BICIM));
            ps.executeUpdate();
            try (ResultSet anahtar = ps.getGeneratedKeys()) {
                if (anahtar.next()) {
                    odeme.setId(anahtar.getInt(1));
                }
            }
        }
    }

    public Map<String, Double> yontemeGoreToplam() throws SQLException {
        Map<String, Double> sonuc = new LinkedHashMap<>();
        String sql = "SELECT o.yontem, SUM(o.tutar) FROM odeme o"
                + " JOIN bilet b ON b.id = o.bilet_id"
                + " WHERE b.iptal_mi = 0 GROUP BY o.yontem";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sonuc.put(rs.getString(1), rs.getDouble(2));
            }
        }
        return sonuc;
    }
}
