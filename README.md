# DATARA Android Starter

Prototipe aplikasi Android DATARA untuk menampilkan ringkasan rekam medis elektronik **simulasi** (bukan pengganti SATUSEHAT atau sistem rekam medis resmi).

## Fitur demo
- Splash dan login demonstrasi dengan dua peran simulasi:
  - Pasien: `budi.simulasi@datara.demo` (tombol cepat tersedia)
  - Tenaga kesehatan: `sinta.nakes@datara.demo` (tombol cepat tersedia)
  - Kata sandi demonstrasi: `demo`
- Dashboard pasien dan ringkasan riwayat kesehatan
- Daftar riwayat medis simulasi dan detail kunjungan
- Halaman **Persetujuan Akses Data** untuk mengatur izin berbagi data per fasilitas/tenaga kesehatan
- Dashboard tenaga kesehatan yang hanya menampilkan pasien dengan persetujuan aktif
- RBAC simulasi: pasien hanya melihat datanya sendiri, tenaga kesehatan hanya melihat data yang diizinkan, peran lain mendapat akses terbatas
- Profil pengguna dan tombol keluar; sesi disimpan sebagai ID pengguna simulasi di DataStore
- Data lokal disimpan di Room (versi skema 2) dengan seeder data simulasi dan migrasi dari versi 1

## Teknologi
- Kotlin, Jetpack Compose, Material 3
- MVVM dengan ViewModel + StateFlow, Repository, Room, DataStore, Navigation Compose
- DI manual lewat `AppContainer`
- Unit test JUnit + instrumented test AndroidX/Compose

## Cara membuka & build
1. Buka folder `DATARA_Android_Starter` di Android Studio dengan JDK 17 dan Android SDK 35.
2. Tunggu Gradle Sync selesai.
3. Jalankan aplikasi pada emulator atau perangkat Android.

Build dan test dari terminal (PowerShell):
```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```
Instrumented test membutuhkan emulator/perangkat:
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Catatan penting
Aplikasi ini adalah prototipe dengan **data simulasi/fiktif** dan login demonstrasi; belum terhubung ke SATUSEHAT maupun layanan rekam medis lain. Jangan memasukkan data kesehatan pribadi sungguhan.

Untuk integrasi SATUSEHAT diperlukan proses resmi, kredensial/API yang sah, pemetaan standar HL7 FHIR, persetujuan dan kontrol akses, serta pengamanan data kesehatan. Jangan menyimpan client secret atau token API di aplikasi Android.

Panduan pengembangan agen AI ada di `AGENTS.md`; dokumen perencanaan ada di folder `dokumen/`.
