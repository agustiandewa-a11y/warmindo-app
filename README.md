# Warmindo App

Aplikasi desktop untuk mencatat pesanan dan stok di warmindo. Kami membuat aplikasi ini karena pesanan di warmindo biasanya cuma diingat karyawan, jadi sering lupa dan harus tanya ulang ke pelanggan. Stoknya juga masih dikurangi manual.

Di aplikasi ini, pesanan dicatat beserta topingnya, dan stok langsung berkurang waktu pesanan disimpan.

Project UAS mata kuliah Pemrograman Berorientasi Objek, ITBSS.

## Kelompok

- Agustian Dewa (ketua): database, login, kelola akun karyawan
- Willy: kelola menu dan toping, lihat stok
- Kevin Cristian Hermas: menu utama, catat pesanan, rincian pesanan

## Yang bisa dilakukan

Karyawan bisa login, mencatat pesanan, dan melihat rincian pesanan.

Owner bisa melakukan semua yang dilakukan karyawan, ditambah mengelola menu dan toping, melihat stok, dan mengelola akun karyawan.

## Cara menjalankan

Yang perlu disiapkan: Java, Laragon (MySQL), dan VS Code dengan Extension Pack for Java.

1. Clone repo ini
   ```
   git clone https://github.com/agustiandewa-a11y/warmindo-app.git
   ```
2. Buka Laragon, klik Start All
3. Buka Terminal Laragon, masuk ke folder `warmindo-app`, lalu jalankan
   ```
   mysql -u root -e "CREATE DATABASE warmindo"
   mysql -u root warmindo < database/warmindo.sql
   ```
4. Buka folder `warmindo-app` di VS Code
5. Jalankan `src/App.java`

Kalau MySQL di laptop memakai password, ubah dulu di `src/dao/Koneksi.java`.

## Akun untuk login

- Owner: `wili01`, password `123`
- Karyawan: `kevin02`, password `456`

## Cara pakai

**Mencatat pesanan:** buka Catat Pesanan, pilih menu, isi jumlah, centang toping kalau ada, lalu klik Tambah ke Pesanan. Kalau sudah semua, klik Simpan Pesanan. Nomor pesanannya muncul otomatis.

**Melihat pesanan:** buka Lihat Rincian Pesanan, lalu klik pesanan di Daftar Pesanan. Pesanan lama yang tidak ada di daftar bisa dicari dengan mengetik nomornya (contoh: P1), lalu klik Cari.

**Mengatur menu dan stok (owner):** buka Kelola Menu dan Toping. Form di kiri untuk menu baru, bagian bawah untuk tambah stok, ubah harga, atau hapus menu. Menu yang sudah pernah dipesan tidak bisa dihapus.

**Melihat stok (owner):** buka Lihat Stok.

**Mengatur akun karyawan (owner):** buka Kelola Akun Karyawan, isi nama, username, dan password, lalu klik Simpan. Untuk menghapus, klik akunnya di tabel lalu klik Hapus Akun. Karyawan yang sudah pernah mencatat pesanan tidak bisa dihapus.