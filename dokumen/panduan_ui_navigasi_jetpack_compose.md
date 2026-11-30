# UI_SPEC.md — Panduan Antarmuka & Navigasi DATARA

Dokumen ini menjadi pedoman desain antarmuka menggunakan **Jetpack Compose + Material 3** dan **Navigation Compose** agar seluruh halaman konsisten, bersih, serta mematuhi seluruh batasan proyek.

---

## 1. Prinsip Desain & Identitas Visual
* **Sistem Desain:** Material 3 (*Material You*) dengan hierarki tipografi yang jelas dan kontras tinggi agar mudah dibaca pasien maupun tenaga kesehatan.
* **Nuansa Warna (Usulan):** Palet medis yang tenang dan profesional (misalnya biru kesehatan / teal sebagai warna *primary*, permukaan terang bersih untuk keterbacaan informasi medis).
* **Kejelasan Status Prototipe:**
  * Wajib menyediakan komponen reusable `SimulationBadge` atau `SimulationBanner` dengan teks jelas seperti: **"Mode Prototipe • Data Simulasi"**.
  * Wajib menyertakan catatan/disclaimer singkat di layar relevan bahwa **DATARA adalah aplikasi pendukung dan bukan alat diagnosis otomatis**.
  * Dilarang menampilkan lencana "Terhubung ke SATUSEHAT" pada tahap prototipe.

## 2. Alur Navigasi (Navigation Compose)

    Splash
      │
      ▼
    Login (Demonstrasi)
      │
      ├── [Role: Pasien] ──► Dashboard Pasien ◄──► Riwayat Medis ──► Detail Kunjungan
      │                             ▲                     ▲
      │                             └─────► Profil Pasien ┘
      │                                        │
      │                                 (Tahap Pengembangan)
      │                                        ▼
      │                             Persetujuan Akses Data
      │
      └── [Role: Nakes - Tahap Pengembangan] ──► Dashboard Tenaga Kesehatan

* **Navigasi Utama Pasien:** Menggunakan `NavigationBar` (Bottom Navigation) Material 3 untuk berpindah cepat antar 3 menu inti tahap awal: **Dashboard**, **Riwayat**, dan **Profil**.
* **Halaman Detail:** `VisitDetail` menerima argumen `visitId` dan dilengkapi `TopAppBar` dengan tombol kembali (*back navigation*).

## 3. Elemen Kunci per Halaman

1. **Splash Screen:** Logo/nama DATARA, subjudul *"Sistem Pendukung Integrasi Rekam Medis Elektronik"*, dan indikator muat singkat.
2. **Login Screen:** Judul *"Masuk (Mode Demonstrasi)"*, input email, tombol masuk cepat akun simulasi pasien (memudahkan demo tanpa menyimpan password *plain text*), dan penjelasan singkat status prototipe.
3. **Dashboard Pasien:**
   * `SimulationBanner` di bagian atas.
   * Kartu ringkasan identitas pasien (nama, tanggal lahir).
   * Kartu "Kunjungan Terbaru" (tanggal, fasilitas, ringkasan, tombol *"Lihat Detail"*).
   * Aksi cepat menuju daftar riwayat medis lengkap.
   * Disclaimer singkat: bukan pengganti keputusan tenaga kesehatan / bukan alat diagnosis.
4. **Riwayat Medis:**
   * `SimulationBanner`.
   * Daftar (`LazyColumn`) kartu kunjungan menampilkan tanggal, `namaFasilitas`, `jenisFasilitas`, dan `ringkasan`.
5. **Detail Kunjungan:**
   * Seksi Informasi Kunjungan (tanggal, fasilitas, lokasi, ringkasan).
   * Seksi Hasil Pemeriksaan (`keluhan`, `hasilPemeriksaan`, `catatanDokter`).
   * Seksi Informasi Obat (daftar kartu/baris `namaObat`, `dosis`, `instruksi`, atau pesan informatif jika tidak ada resep obat).
6. **Profil Pasien:**
   * Data profil contoh (`nama`, `email`, `role`, `tanggalLahir`, `alamat`).
   * Informasi bahwa data yang ditampilkan bersifat simulasi.
   * Tombol keluar (*Logout*) kembali ke halaman Login.

## 4. Penanganan Kondisi UI (Wajib di Setiap Layar Data)
Setiap layar yang mengambil data dari `ViewModel` melalui `StateFlow` wajib menangani 4 kondisi:
* **Loading:** Indikator progres (`CircularProgressIndicator`) yang rapi.
* **Success:** Konten utama beserta label data simulasi.
* **Empty:** Pesan ramah saat daftar riwayat/obat kosong (misal: *"Belum ada data kunjungan simulasi."*).
* **Error:** Pesan kesalahan yang aman (tidak membocorkan *stack trace*) dengan tombol *"Coba Lagi"*.