package com.keluhan.app;

import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

public class PreprocessingTeks {
    private static final Set<String> STOPWORDS = Set.of(
        "yang","dan","di","ke","dari","ini","itu","saya","aku","kami","untuk",
        "dengan","pada","karena","sudah","belum","tidak","ada","nya","atau",
        "agar","saat","ketika","dalam","oleh","sebuah","sangat","lebih","paling",
        "jadi","juga","akan","telah","bisa","dapat","mohon","tolong"
    );

    public List<String> proses(String teks) {
        if (teks == null || teks.isBlank()) return List.of();
        String normal = Normalizer.normalize(teks.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        normal = Pattern.compile("[^a-z0-9\\s]").matcher(normal).replaceAll(" ");
        normal = normal.replaceAll("\\d+", " ").replaceAll("\\s+", " ").trim();
        if (normal.isEmpty()) return List.of();
        List<String> hasil = new ArrayList<>();
        for (String kata : normal.split(" ")) {
            if (kata.length() > 1 && !STOPWORDS.contains(kata)) hasil.add(kata);
        }
        return hasil;
    }

    public String prosesMenjadiTeks(String teks) {
        return String.join(" ", proses(teks));
    }
}
