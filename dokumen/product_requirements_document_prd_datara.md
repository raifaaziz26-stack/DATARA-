# PRD.md — Spesifikasi Kebutuhan Produk DATARA

Dokumen ini menjabarkan tujuan aplikasi, hak akses pengguna, prioritas fitur, serta ruang lingkup setiap halaman berdasarkan dokumen *Persiapan Pembuatan Aplikasi DATARA*.

---

## 1. Tujuan Aplikasi
1. Menyediakan tampilan ringkasan riwayat kesehatan pasien dalam satu aplikasi.
2. Membantu pasien meninjau riwayat kunjungan, pemeriksaan, dan informasi obat.
3. Membantu tenaga kesehatan melihat informasi yang relevan sesuai izin dan kewenangannya.
4. Menyiapkan rancangan teknis agar aplikasi dapat dikembangkan menuju interoperabilitas data kesehatan.

## 2. Pengguna dan Hak Akses

| Pengguna | Kebutuhan / Hak Akses | Batasan |
| :--- | :--- | :--- |
| **Pasien** | Melihat profil sendiri, riwayat kunjungan, ringkasan pemeriksaan, dan mengatur persetujuan berbagi data jika fitur tersedia. | Hanya mengakses data miliknya sendiri. |
| **Dokter / Tenaga Kesehatan** | Melihat informasi pasien yang ditangani dan memang diizinkan untuk kebutuhan pelayanan. | Akses dibatasi pada pasien yang ditangani & memiliki izin akses. |
| **Administrator** | Mengelola akun atau data operasional sesuai kewenangan. | **Tidak otomatis berhak membaca seluruh isi rekam medis.** |

## 3. Prioritas & Tahapan Fitur

### A. Wajib Tahap Awal (MVP Prototipe)
1. **Login Demonstrasi**
   * Digunakan khusus untuk alur prototipe.
   * Tidak menyimpan kata sandi dalam bentuk teks biasa.
   * *Catatan:* Autentikasi sungguhan wajib memakai backend yang aman sebelum mengelola akun asli.
2. **Dashboard Pasien**
   * Menampilkan ringkasan profil pasien dan kunjungan terbaru.
   * Wajib menampilkan penanda bahwa data merupakan data simulasi.
3. **Riwayat Medis**
   * Menampilkan daftar riwayat kunjungan dari data simulasi.
   * Dapat diklik untuk membuka detail pemeriksaan, catatan dokter, dan informasi obat.
4. **Profil Pengguna**
   * Menampilkan data profil contoh (nama, email, tanggal lahir, alamat, peran).

### B. Tahap Pengembangan
1. **Peran Pasien dan Tenaga Kesehatan**
   * Dashboard dan hak akses yang dibedakan sesuai peran pengguna.
   * Menambahkan halaman persetujuan akses data bagi pasien.
2. **Database Room**
   * Menyimpan data lokal untuk prototipe dan pengujian operasi CRUD.
3. **API Backend**
   * Mengambil data dari server yang dikelola dan diamankan (menggunakan HTTPS dan autentikasi yang sesuai).

### C. Tahap Lanjutan (Di Luar Cakupan Prototipe Awal)
1. **Integrasi SATUSEHAT**
   * Hanya dilakukan setelah registrasi, perolehan kredensial resmi, pemetaan HL7 FHIR, dan pemenuhan seluruh persyaratan integrasi resmi.

## 4. Struktur & Spesifikasi Halaman Aplikasi

### Halaman Wajib Tahap Awal
1. **Splash / Pembuka DATARA**
   * Menampilkan identitas/logo DATARA serta keterangan singkat bahwa aplikasi adalah sistem pendukung integrasi rekam medis (mode prototipe/simulasi).
   * Mengarahkan otomatis ke halaman Login (atau Dashboard jika sesi demonstrasi aktif).
2. **Login**
   * Form masuk untuk akun demonstrasi (pasien, dan opsi tenaga kesehatan pada tahap pengembangan).
   * Validasi input dasar di ViewModel tanpa menyimpan password *plain text*.
   * Menampilkan catatan jelas bahwa ini adalah **Login Demonstrasi**.
3. **Dashboard Pasien**
   * Menampilkan sapaan & ringkasan profil pasien.
   * Menampilkan banner/badge **Data Simulasi**.
   * Menampilkan kartu ringkasan kunjungan terbaru dan pintasan cepat ke Riwayat Medis serta Profil.
   * Menampilkan catatan singkat bahwa aplikasi bukan alat diagnosis otomatis.
4. **Riwayat Medis**
   * Daftar seluruh kunjungan medis (`MedicalVisit`) diurutkan dari yang terbaru, menampilkan tanggal, nama fasilitas (`Facility`), dan ringkasan kunjungan.
   * Memilih salah satu item akan menavigasi ke halaman Detail Kunjungan.
5. **Detail Kunjungan**
   * Menampilkan informasi lengkap kunjungan: fasilitas kesehatan, tanggal, ringkasan, keluhan, hasil pemeriksaan, catatan dokter (`MedicalRecord`), serta daftar obat lengkap dengan nama obat, dosis, dan instruksi (`Medication`).
6. **Profil Pasien**
   * Menampilkan data contoh pasien (`User` & `Patient`), informasi status prototipe, dan tombol keluar (*logout* sesi demonstrasi).

### Halaman Tahap Pengembangan
7. **Dashboard Tenaga Kesehatan**
   * Menampilkan daftar pasien yang ditangani dan telah memberikan izin akses untuk kebutuhan pelayanan.
8. **Halaman Persetujuan Akses Data**
   * Memungkinkan pasien mengatur persetujuan berbagi ringkasan data kesehatan kepada tenaga kesehatan atau fasilitas tertentu.