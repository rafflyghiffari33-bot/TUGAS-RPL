package com.keluhan.app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final JTextField namaField = new JTextField(24);
    private final JTextArea keluhanArea = new JTextArea(5, 24);
    private final JLabel hasilLabel = new JLabel("Belum ada hasil klasifikasi");
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"ID", "Tanggal", "Pelanggan", "Keluhan", "Kategori", "Probabilitas"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabel = new JTable(tableModel);
    private final NaiveBayes naiveBayes = new NaiveBayes();
    private final PreprocessingTeks preprocessing = new PreprocessingTeks();
    private final KeluhanDAO dao = new KeluhanDAO();

    public MainFrame() {
        setTitle("Klasifikasi Keluhan Pelanggan - Naive Bayes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JLabel judul = new JLabel("KLASIFIKASI KELUHAN PELANGGAN", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setBorder(BorderFactory.createEmptyBorder(18, 8, 8, 8));
        add(judul, BorderLayout.NORTH);

        JPanel input = new JPanel(new GridBagLayout());
        input.setBorder(BorderFactory.createTitledBorder("Input Keluhan"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; input.add(new JLabel("Nama pelanggan"), g);
        g.gridx = 1; input.add(namaField, g);
        g.gridx = 0; g.gridy = 1; g.anchor = GridBagConstraints.NORTH; input.add(new JLabel("Isi keluhan"), g);
        g.gridx = 1; g.fill = GridBagConstraints.BOTH; g.weightx = 1; g.weighty = 1;
        keluhanArea.setLineWrap(true); keluhanArea.setWrapStyleWord(true);
        input.add(new JScrollPane(keluhanArea), g);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton klasifikasi = new JButton("Klasifikasikan & Simpan");
        JButton muat = new JButton("Muat Ulang Data");
        JButton bersihkan = new JButton("Bersihkan Form");
        actions.add(klasifikasi); actions.add(muat); actions.add(bersihkan);
        hasilLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        hasilLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(input, BorderLayout.CENTER);
        JPanel bawahInput = new JPanel(new BorderLayout());
        bawahInput.add(actions, BorderLayout.NORTH);
        bawahInput.add(hasilLabel, BorderLayout.SOUTH);
        atas.add(bawahInput, BorderLayout.SOUTH);

        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        tabel.setRowHeight(25);
        JPanel riwayat = new JPanel(new BorderLayout());
        riwayat.setBorder(BorderFactory.createTitledBorder("Riwayat Hasil Klasifikasi"));
        riwayat.add(new JScrollPane(tabel), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, atas, riwayat);
        split.setResizeWeight(0.48);
        add(split, BorderLayout.CENTER);

        klasifikasi.addActionListener(e -> klasifikasikan());
        muat.addActionListener(e -> muatData());
        bersihkan.addActionListener(e -> {
            namaField.setText(""); keluhanArea.setText("");
            hasilLabel.setText("Belum ada hasil klasifikasi");
        });
        muatData();
    }

    private void klasifikasikan() {
        String nama = namaField.getText().trim();
        String teks = keluhanArea.getText().trim();
        if (nama.isEmpty() || teks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pelanggan dan isi keluhan wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            NaiveBayes.Prediksi prediksi = naiveBayes.klasifikasikan(teks);
            String bersih = preprocessing.prosesMenjadiTeks(teks);
            dao.simpan(nama, teks, bersih, prediksi.kategori(), prediksi.probabilitas());
            hasilLabel.setText(String.format("Hasil: %s | Probabilitas relatif: %.2f%%",
                    prediksi.kategori(), prediksi.probabilitas() * 100));
            muatData();
            JOptionPane.showMessageDialog(this, "Keluhan berhasil diklasifikasikan dan disimpan.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memproses",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatData() {
        try {
            tableModel.setRowCount(0);
            List<Object[]> data = dao.semua();
            for (Object[] row : data) tableModel.addRow(row);
        } catch (SQLException ex) {
            hasilLabel.setText("Database belum terhubung: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
