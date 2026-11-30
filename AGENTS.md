# AGENTS.md

Panduan kerja untuk agen AI di repo DATARA. Baca ini sebelum mengubah kode.

## Ringkasan & posisi proyek
- DATARA = prototipe Android untuk menampilkan ringkasan rekam medis elektronik (profil, riwayat kunjungan, detail, persetujuan berbagi data).
- Ini **aplikasi pendukung**, **bukan** pengganti SATUSEHAT atau sistem rekam medis resmi. Belum terintegrasi ke layanan nasional.
- Semua data di aplikasi adalah **simulasi/demonstrasi**; login juga demonstrasi.

## Kondisi kode saat ini (jangan berasumsi lebih)
- `MainActivity.kt` hanya memasang `DataraTheme` + `DataraApp`.
- Navigation Compose sudah dipakai: rute di `ui/navigation/Routes.kt`, bottom navigation di `ui/navigation/MainShell.kt`, dan alur splash → login → main → detail di `ui/DataraApp.kt`.
- Layar ada di `ui/screens/` (splash, login, dashboard, history, visitdetail, profile); komponen reusable di `ui/components/`; tema di `ui/theme/`.
- Model 6 entitas + agregat ada di `data/model/Models.kt`; data simulasi terpusat di `data/sample/SampleData.kt` (bukan lagi `sampleVisits` di `MainActivity`).
- **Belum ada implementasi** ViewModel, Repository, Room, atau DataStore; dependensinya sudah ditambahkan di Gradle, tetapi kode fiturnya belum dibuat. Jangan menganggap folder `viewmodel/`, `data/local/`, `data/repository/` sudah ada.
- Sudah ada unit test (`app/src/test`) dan instrumented test (`app/src/androidTest`), serta CI `.github/workflows/android.yml`.
- Struktur package di `dokumen/arsitektur_struktur_folder_kolaborasi_tim.md` adalah **target**; folder `ui/` dan `data/` sudah sebagian nyata, `viewmodel/` belum.

## Build & jalankan
- Gunakan Gradle wrapper: `.\gradlew.bat :app:assembleDebug` (PowerShell) atau `./gradlew :app:assembleDebug` (bash).
- Wrapper memakai Gradle 8.10, cocok dengan AGP 8.7.3 (butuh Gradle >= 8.9).
- JDK 17 wajib. `compileSdk`/`targetSdk` 35, `minSdk` 24, package/applicationId `com.datara.app`.
- Versi library ditulis inline di `build.gradle.kts` dan `app/build.gradle.kts`; **tidak ada** version catalog (`libs.versions.toml`).
- Build butuh Android SDK 35. Path SDK ada di `local.properties` (spesifik mesin) — **jangan di-commit** dan jangan hardcode path SDK di kode.
- Unit test: `.\gradlew.bat :app:testDebugUnitTest`. Instrumented test butuh emulator/perangkat: `:app:connectedDebugAndroidTest` (runner `AndroidJUnitRunner` sudah diset).
- CI menjalankan `:app:assembleDebug :app:testDebugUnitTest` di `.github/workflows/android.yml`.
- Dependensi arsitektur sudah tersedia: Navigation Compose 2.8.5, Room 2.6.1 (via KSP `2.0.21-1.0.28`), DataStore 1.1.1, Coroutines 1.9.0. `room-testing` tersedia untuk instrumented test.
- Skema Room diekspor ke `app/schemas/` (via `room.schemaLocation`); file skema yang dihasilkan harus di-commit, jangan dihapus.
- Ikon launcher: adaptive icon di `res/mipmap-anydpi-v26/` + PNG fallback `res/mipmap-*/`; manifest memakai `@string/app_name` dan `@style/Theme.Datara`.
- Release signing membaca `keystore.properties` di root (gitignored; berisi `storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Tanpa file itu, release build tidak di-sign. **Jangan commit** `keystore.properties`, `*.jks`, atau `*.keystore`.

## Peta dokumen (`dokumen/`, bukan `docs/`)
Dokumen memakai nama file Indonesia. Referensi di dalam dokumen ke `docs/PRD.md`, `docs/DATA_SCHEMA.md`, `docs/ARCHITECTURE.md`, `docs/UI_SPEC.md`, `docs/TASKS.md` sudah usang — padanannya:
- `dokumen/aturan_ai_konteks_proyek_datara.md` — aturan wajib proyek/AI (baca pertama).
- `dokumen/product_requirements_document_prd_datara.md` — tujuan, peran, spesifikasi halaman.
- `dokumen/rancangan_skema_data_data_simulasi.md` — 6 entitas data awal (User, Patient, Facility, MedicalVisit, MedicalRecord, Medication).
- `dokumen/arsitektur_struktur_folder_kolaborasi_tim.md` — target MVVM + Repository + Room, pembagian tugas.
- `dokumen/panduan_ui_navigasi_jetpack_compose.md` — pedoman Material 3, alur navigasi, state UI.
- `dokumen/rencana_pengerjaan_bertahap_checklist_demo.md` — urutan fase dan checklist demo.

Baca dokumen yang relevan sebelum mengimplementasikan fitur (skema untuk model, UI spec untuk layar).

## Aturan keras proyek
- Jangan memakai data rekam medis atau data pribadi nyata; beri label **data simulasi** pada data yang tampil di UI.
- Jangan menyimpan kata sandi plaintext; jangan menaruh client secret, private key, API key, atau token di source Android.
- Jangan mengklaim integrasi SATUSEHAT (mis. "Terhubung ke SATUSEHAT") sebelum integrasi resmi benar-benar ada.
- Jangan membuat fitur diagnosis otomatis atau pernyataan yang menggantikan keputusan tenaga kesehatan.
- Terapkan RBAC; peran Administrator **tidak otomatis** berhak membaca isi rekam medis.
- Jangan mengganti stack inti (Kotlin, Jetpack Compose, Material 3, JDK 17, SDK 35) tanpa instruksi eksplisit.

## Konvensi
- Teks UI berbahasa Indonesia ("Masuk", "Riwayat", "Profil"); pertahankan konsistensi untuk copy baru.
- Data demo saat ini terpusat di `data/sample/SampleData.kt`; pindahkan ke layer Repository/Room saat menambah data, jangan menumbuhkan data inline di layar.
- **DI manual**: buat ViewModel/Repository lewat constructor atau factory manual; jangan menambahkan Hilt/Koin tanpa instruksi eksplisit.
- Dokumentasi dan komentar ditulis dalam bahasa Indonesia sesuai gaya repo.
