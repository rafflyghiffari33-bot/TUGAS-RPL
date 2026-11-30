# Klasifikasi Keluhan Pelanggan Menggunakan Algoritma Naive Bayes

Project desktop Java Swing + MySQL. Struktur dibuat sebagai project Maven agar mudah dibuka di NetBeans.

## Kebutuhan
- JDK 17 atau lebih baru
- Apache NetBeans yang mendukung Maven
- MySQL Server (misalnya melalui Laragon)
- Maven (biasanya sudah terintegrasi di NetBeans)

## Cara menjalankan
1. Jalankan MySQL.
2. Buka phpMyAdmin atau MySQL client.
3. Import file `database.sql`. File ini membuat database `db_keluhan_pelanggan`, tabel `data_latih` dan `keluhan`, serta data latihan contoh.
4. Buka `DBConnection.java`, sesuaikan `USER` dan `PASSWORD` dengan konfigurasi MySQL lokal.
5. Di NetBeans pilih **File > Open Project**, lalu pilih folder `Klasifikasi_Keluhan_Naive_Bayes`.
6. Tunggu Maven mengunduh MySQL Connector/J.
7. Jalankan `MainFrame.java` (Run File) atau jalankan project.

## Cara mencoba
- Masukkan nama pelanggan.
- Masukkan keluhan, misalnya: "barang saya rusak dan kemasan pecah".
- Klik **Klasifikasikan & Simpan**.
- Hasil kategori dan riwayat klasifikasi akan tampil pada tabel.

## Struktur class
- `DBConnection`: koneksi JDBC ke MySQL.
- `PreprocessingTeks`: case folding, cleaning, tokenizing, dan stopword removal sederhana.
- `NaiveBayes`: klasifikasi Multinomial Naive Bayes dengan Laplace smoothing.
- `KeluhanDAO`: penyimpanan dan pembacaan data keluhan.
- `MainFrame`: antarmuka desktop Swing.

## Catatan akademik
- Kategori Produk, Pelayanan, dan Pengiriman serta 15 data latihan pada SQL adalah data CONTOH agar aplikasi bisa diuji. Ganti/tambah dengan data penelitian atau data tugas yang sebenarnya.
- Kualitas klasifikasi sangat bergantung pada jumlah dan keseimbangan data latih yang sudah diberi label.
- Probabilitas yang ditampilkan adalah probabilitas relatif hasil normalisasi skor kelas untuk teks masukan, bukan jaminan tingkat akurasi model.
- Preprocessing stopword masih sederhana dan dapat dikembangkan sesuai kebutuhan dosen/pedoman tugas.
- Versi awal ini belum menyediakan autentikasi admin, CRUD data latih, ekspor PDF, maupun evaluasi akurasi otomatis.
