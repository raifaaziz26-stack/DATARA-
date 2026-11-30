# AGENTS.md — Panduan & Aturan AI Proyek DATARA

Dokumen ini adalah acuan wajib bagi AI (*coding assistant*) dan seluruh anggota tim sebelum membuat, mengubah, atau meninjau kode pada proyek **DATARA**. Seluruh aturan di sini merujuk langsung pada dokumen *Persiapan Pembuatan Aplikasi DATARA (Mobile Application Development | 2026)*.

---

## 1. Konteks & Posisi Proyek
* **Nama Proyek:** DATARA — Sistem Pendukung Integrasi Rekam Medis Elektronik (Android).
* **Gambaran Umum:** Aplikasi Android yang membantu pasien melihat ringkasan informasi kesehatan dari fasilitas kesehatan yang telah terhubung, serta membantu tenaga kesehatan mengakses informasi yang diperlukan sesuai kewenangan dan hak akses.
* **Posisi Aplikasi:** DATARA adalah **aplikasi pendukung**, **BUKAN pengganti SATUSEHAT** dan **BUKAN pengganti sistem rekam medis resmi**.
* **Status Tahap Awal:** Prototipe proyek mahasiswa menggunakan **data simulasi**. Integrasi ke layanan nasional hanya dilakukan melalui proses dan akses resmi.

## 2. Aturan Keamanan & Batasan Mutlak (WAJIB DIPATUHI AI)
Setiap kode, teks UI, skema data, maupun dokumentasi yang dihasilkan AI **WAJIB** mematuhi batasan berikut:
1. **Dilarang menggunakan data rekam medis asli** atau data pribadi nyata dalam prototipe, *dummy data*, maupun pengujian tanpa dasar izin dan pengamanan yang sesuai.
2. **Wajib memberi label simulasi** pada data yang ditampilkan di antarmuka agar pengguna mengetahui bahwa informasi tersebut adalah data demonstrasi/simulasi.
3. **Dilarang menyimpan kata sandi dalam bentuk teks biasa** (*plain text*). Autentikasi sungguhan wajib menggunakan backend yang aman.
4. **Terapkan hak akses berbasis peran (RBAC)** dan kebutuhan pelayanan (Administrator tidak otomatis berhak membaca seluruh isi rekam medis).
5. **Dilarang menaruh `client secret`, `private key`, API key sensitif, atau token rahasia** di dalam *source code* aplikasi Android.
6. **Gunakan HTTPS dan autentikasi yang sesuai** apabila aplikasi berkomunikasi dengan server/backend.
7. **Dilarang mengklaim aplikasi sudah terhubung dengan SATUSEHAT** (baik di teks UI, deskripsi, maupun komentar kode) sebelum integrasi resmi benar-benar dilakukan dan diuji.
8. **Bukan alat diagnosis otomatis:** Dilarang membuat fitur diagnosis otomatis atau pernyataan yang menggantikan keputusan tenaga kesehatan.

## 3. Spesifikasi Teknologi & Lingkungan (Tech Stack)
AI tidak boleh mengganti stack inti berikut tanpa instruksi eksplisit dari tim:
* **Bahasa Pemrograman:** Kotlin
* **UI Framework:** Jetpack Compose + Material 3
* **Arsitektur:** MVVM + Repository Pattern
* **State Management:** StateFlow
* **Navigasi:** Navigation Compose
* **Asynchronous:** Kotlin Coroutines
* **Penyimpanan Lokal:** Room (database lokal prototipe) & DataStore (khusus preferensi non-sensitif)
* **Rencana Interoperabilitas:** REST API / HL7 FHIR (hanya jika akses resmi tersedia)
* **Target Lingkungan:**
  * JDK 17
  * Android SDK Platform 35 & Android SDK Build-Tools yang sesuai
  * Android Studio versi stabil yang mendukung Android Gradle Plugin (AGP) pada `DATARA_Android_Starter`

## 4. Peta Dokumen Proyek
Sebelum menulis kode untuk suatu fitur, baca dokumen relevan berikut:
* `docs/PRD.md` — Tujuan aplikasi, peran pengguna, prioritas fitur, dan spesifikasi setiap halaman.
* `docs/DATA_SCHEMA.md` — Rancangan 6 entitas data awal, relasi Room, dan contoh data simulasi.
* `docs/ARCHITECTURE.md` — Struktur folder, pemisahan layer MVVM/Repository, dan pembagian tugas anggota tim.
* `docs/UI_SPEC.md` — Panduan Material 3, alur navigasi, komponen wajib, dan penanganan state UI.
* `docs/TASKS.md` — Urutan langkah pengembangan bertahap dan *checklist* sebelum demo.

## 5. Pembagian Tugas Kelompok (Usulan)
Saat menghasilkan kode, hormati batas tanggung jawab tiap anggota agar menghindari konflik *merge* di GitHub:
* **Agil Kurniawan:** UI Jetpack Compose, desain layar, integrasi navigasi.
* **Syarif Hidayatullah:** ViewModel, logika aplikasi, validasi, pengelolaan state.
* **Raifa Azis Fraditia Putra Hendrian:** Database Room, Repository, pengujian, dokumentasi.

## 6. Referensi Pengembangan Resmi
* Android Developers – Jetpack Compose: https://developer.android.com/compose
* Android Developers – Room: https://developer.android.com/training/data-storage/room
* SATUSEHAT Platform: https://satusehat.kemkes.go.id/platform
* *Catatan:* Dokumentasi dan persyaratan integrasi SATUSEHAT harus diperiksa kembali saat implementasi resmi dilakukan.