# TASKS.md — Rencana Pengerjaan Bertahap (Vibe Coding) & Checklist Demo

Gunakan dokumen ini sebagai panduan urutan *prompt* saat melakukan *vibe coding*. Kerjakan satu tahap sampai selesai dan dapat dijalankan (*build & run*) sebelum lanjut ke tahap berikutnya. Urutan ini mengikuti **Langkah Memulai Pembuatan** dan **Checklist Sebelum Demo** dari dokumen *Persiapan Pembuatan Aplikasi DATARA*.

---

## Fase 1: Setup & Verifikasi Proyek Starter
- [ ] Unduh dan ekstrak file `DATARA_Android_Starter.zip`.
- [ ] Buka Android Studio, pilih **Open**, lalu pilih folder `DATARA_Android_Starter`.
- [ ] Tunggu proses **Gradle Sync** selesai (unduh JDK 17 / Android SDK Platform 35 jika diminta).
- [ ] Jalankan proyek awal pada emulator Android atau HP fisik untuk memastikan aplikasi dapat berjalan.
- [ ] Periksa halaman bawaan: Login, Dashboard, Riwayat, Detail Kunjungan, dan Profil.
- [ ] Inisialisasi Git dan unggah repositori awal ke GitHub kelompok.

## Fase 2: Model Data & Penyempurnaan UI Tahap Awal
*(Fokus utama: Agil di UI/Navigasi & Raifa di Model Data)*
- [ ] Ganti data contoh bawaan starter dengan 6 model data yang disepakati kelompok (`User`, `Patient`, `Facility`, `MedicalVisit`, `MedicalRecord`, `Medication`) sesuai `docs/DATA_SCHEMA.md`.
- [ ] Pastikan seluruh halaman wajib tahap awal (Splash, Login demonstrasi, Dashboard pasien, Riwayat medis, Detail kunjungan, Profil pasien) terhubung dengan **Navigation Compose**.
- [ ] Pastikan setiap layar data menampilkan label **Data Simulasi** dan tidak ada data pribadi/medis nyata.

## Fase 3: Pemisahan Arsitektur (ViewModel & Repository)
*(Fokus utama: Syarif di ViewModel/State & Raifa di Repository)*
- [ ] Buat interface & implementasi `Repository` untuk menyuplai data simulasi ke aplikasi.
- [ ] Tambahkan `ViewModel` untuk setiap fitur utama dan pindahkan seluruh pengelolaan *state* dari UI ke ViewModel menggunakan `StateFlow` dan `Coroutines`.
- [ ] Tambahkan validasi input login demonstrasi serta penanganan state *Loading / Empty / Error*.

## Fase 4: Penyimpanan Lokal (Room & DataStore) + Pengujian
*(Fokus utama: Raifa di Room/Testing & Syarif di Integrasi State)*
- [ ] Implementasikan 6 Entity Room, DAO, `DataraDatabase`, dan *pre-populate* data simulasi fiktif.
- [ ] Hubungkan `Repository` ke Room DAO dan uji operasi CRUD lokal.
- [ ] Gunakan **DataStore** hanya untuk preferensi non-sensitif (misal status sesi demonstrasi).
- [ ] Jalankan pengujian dasar (unit test / pengujian alur di emulator) dan dokumentasikan hasil pengerjaan.

## Fase 5: Tahap Pengembangan (Setelah MVP Tahap Awal Stabil)
- [ ] Tambahkan pembedaan peran **Pasien** dan **Tenaga Kesehatan** (Dashboard Tenaga Kesehatan + pembatasan hak akses sesuai izin).
- [ ] Tambahkan **Halaman Persetujuan Akses Data** untuk pasien.
- [ ] Rancang integrasi **API Backend** yang aman (HTTPS + autentikasi backend sungguhan sebelum mengelola akun asli).
- [ ] *Tahap Lanjutan:* Rencanakan integrasi **SATUSEHAT (HL7 FHIR)** **hanya setelah** registrasi, kredensial resmi, dan persyaratan integrasi dipenuhi.

---

## Panduan Singkat Prompting untuk Vibe Coding
Saat meminta AI membuat kode, sertakan konteks file yang relevan. Contoh pola:
1. *"Baca `AGENTS.md` dan `docs/DATA_SCHEMA.md`. Buatkan Entity Room dan DAO untuk 6 entitas awal beserta seeder data simulasi fiktif."*
2. *"Baca `AGENTS.md` dan `docs/ARCHITECTURE.md`. Buatkan `HistoryViewModel` menggunakan `StateFlow` dan `Coroutines` yang mengambil daftar kunjungan dari `DataraRepository`."*
3. *"Baca `AGENTS.md` dan `docs/UI_SPEC.md`. Buatkan `VisitDetailScreen` dengan Jetpack Compose Material 3 lengkap dengan `SimulationBanner` serta state Loading, Empty, dan Error."*

---

## Checklist Sebelum Demo (WAJIB DIPENUHI)
- [ ] Proyek dapat dibuka di Android Studio.
- [ ] Gradle Sync berhasil.
- [ ] Aplikasi dapat dijalankan pada emulator/HP.
- [ ] Navigasi antarhalaman berjalan.
- [ ] Data yang tampil diberi label sebagai data simulasi.
- [ ] Tidak ada data pribadi atau rekam medis nyata.
- [ ] Screenshot setiap halaman sudah disiapkan.
- [ ] Source code tersimpan di GitHub kelompok.