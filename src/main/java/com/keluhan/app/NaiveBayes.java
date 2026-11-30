package com.keluhan.app;

import java.sql.*;
import java.util.*;

public class NaiveBayes {
    private final PreprocessingTeks preprocessing = new PreprocessingTeks();

    public record Prediksi(String kategori, double probabilitas) {}

    private static class ModelKategori {
        int jumlahDokumen = 0;
        int totalKata = 0;
        Map<String, Integer> frekuensiKata = new HashMap<>();
    }

    public Prediksi klasifikasikan(String teks) throws SQLException {
        List<String> kataUji = preprocessing.proses(teks);
        if (kataUji.isEmpty()) throw new IllegalArgumentException("Keluhan tidak memiliki kata yang dapat diproses.");

        Map<String, ModelKategori> model = new LinkedHashMap<>();
        Set<String> kosakata = new HashSet<>();
        int totalDokumen = 0;

        String sql = "SELECT teks_keluhan, kategori FROM data_latih";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String kategori = rs.getString("kategori");
                List<String> token = preprocessing.proses(rs.getString("teks_keluhan"));
                ModelKategori mk = model.computeIfAbsent(kategori, k -> new ModelKategori());
                mk.jumlahDokumen++;
                totalDokumen++;
                for (String kata : token) {
                    kosakata.add(kata);
                    mk.frekuensiKata.merge(kata, 1, Integer::sum);
                    mk.totalKata++;
                }
            }
        }
        if (totalDokumen == 0 || model.isEmpty()) {
            throw new IllegalStateException("Data latihan masih kosong. Isi tabel data_latih terlebih dahulu.");
        }

        String kategoriTerbaik = null;
        double skorTerbaik = Double.NEGATIVE_INFINITY;
        Map<String, Double> skor = new LinkedHashMap<>();
        int ukuranKosakata = Math.max(kosakata.size(), 1);

        for (Map.Entry<String, ModelKategori> entry : model.entrySet()) {
            ModelKategori mk = entry.getValue();
            double logProb = Math.log((double) mk.jumlahDokumen / totalDokumen);
            for (String kata : kataUji) {
                int frekuensi = mk.frekuensiKata.getOrDefault(kata, 0);
                double peluang = (frekuensi + 1.0) / (mk.totalKata + ukuranKosakata);
                logProb += Math.log(peluang);
            }
            skor.put(entry.getKey(), logProb);
            if (logProb > skorTerbaik) {
                skorTerbaik = logProb;
                kategoriTerbaik = entry.getKey();
            }
        }

        // Softmax agar skor log dapat ditampilkan sebagai nilai persentase relatif.
        double jumlah = 0.0;
        for (double nilai : skor.values()) jumlah += Math.exp(nilai - skorTerbaik);
        double probabilitas = 1.0 / jumlah;
        return new Prediksi(kategoriTerbaik, probabilitas);
    }
}
