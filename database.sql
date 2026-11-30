CREATE DATABASE IF NOT EXISTS db_keluhan_pelanggan
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_keluhan_pelanggan;

CREATE TABLE IF NOT EXISTS data_latih (
 id INT AUTO_INCREMENT PRIMARY KEY,
 teks_keluhan TEXT NOT NULL,
 kategori VARCHAR(60) NOT NULL
);

CREATE TABLE IF NOT EXISTS keluhan (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nama_pelanggan VARCHAR(120) NOT NULL,
 tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 teks_keluhan TEXT NOT NULL,
 teks_bersih TEXT,
 kategori_hasil VARCHAR(60),
 probabilitas DOUBLE,
 status VARCHAR(30) NOT NULL DEFAULT 'Belum diklasifikasi'
);

-- Data latihan contoh. Tambahkan data yang sudah diberi kategori agar model lebih baik.
INSERT INTO data_latih (teks_keluhan, kategori) VALUES
('barang yang saya terima rusak dan tidak bisa digunakan', 'Produk'),
('produk cacat layar retak dan tombol tidak berfungsi', 'Produk'),
('kualitas barang buruk tidak sesuai deskripsi', 'Produk'),
('barang tidak lengkap dan kemasan pecah', 'Produk'),
('produk cepat rusak setelah dipakai', 'Produk'),
('pelayanan customer service sangat lambat', 'Pelayanan'),
('pegawai tidak ramah dan tidak membantu', 'Pelayanan'),
('saya kecewa dengan respon petugas', 'Pelayanan'),
('admin sulit dihubungi dan tidak menjawab pertanyaan', 'Pelayanan'),
('proses komplain ditangani dengan buruk', 'Pelayanan'),
('pesanan belum sampai padahal sudah lama', 'Pengiriman'),
('paket terlambat diterima dari jadwal', 'Pengiriman'),
('kurir tidak mengantar barang ke alamat', 'Pengiriman'),
('status pengiriman tidak berubah', 'Pengiriman'),
('barang dikirim ke alamat yang salah', 'Pengiriman');

-- Akun aplikasi tidak memakai login khusus pada versi awal ini.
-- Kelola akses MySQL melalui akun database lokal masing-masing.
