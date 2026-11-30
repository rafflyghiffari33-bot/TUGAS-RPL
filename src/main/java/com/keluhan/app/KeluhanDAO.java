package com.keluhan.app;

import java.sql.*;
import java.util.*;

public class KeluhanDAO {
    public void simpan(String nama, String teks, String teksBersih,
                       String kategori, double probabilitas) throws SQLException {
        String sql = "INSERT INTO keluhan(nama_pelanggan, teks_keluhan, teks_bersih, kategori_hasil, probabilitas, status) VALUES(?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, teks);
            ps.setString(3, teksBersih);
            ps.setString(4, kategori);
            ps.setDouble(5, probabilitas);
            ps.setString(6, "Sudah diklasifikasi");
            ps.executeUpdate();
        }
    }

    public List<Object[]> semua() throws SQLException {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT id, tanggal, nama_pelanggan, teks_keluhan, kategori_hasil, probabilitas FROM keluhan ORDER BY id DESC";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.add(new Object[]{
                    rs.getInt("id"), rs.getTimestamp("tanggal"),
                    rs.getString("nama_pelanggan"), rs.getString("teks_keluhan"),
                    rs.getString("kategori_hasil"),
                    String.format(Locale.US, "%.2f%%", rs.getDouble("probabilitas") * 100)
                });
            }
        }
        return data;
    }
}
