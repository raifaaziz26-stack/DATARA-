# AGENTS.md

Panduan kerja untuk agen AI di repo DATARA. Baca ini sebelum mengubah kode.

## Ringkasan & posisi proyek
- DATARA = prototipe Android untuk menampilkan ringkasan rekam medis elektronik (profil, riwayat kunjungan, detail, persetujuan berbagi data, registrasi pasien simulasi, dashboard tenaga kesehatan, tambah/ubah/hapus kunjungan, serta pencatatan pemeriksaan oleh tenaga kesehatan).
- Ini **aplikasi pendukung**, **bukan** pengganti SATUSEHAT atau sistem rekam medis resmi. Belum terintegrasi ke layanan nasional.
- Semua data di aplikasi adalah **simulasi/demonstrasi**; login juga demonstrasi. Tidak ada backend/API atau integrasi SATUSEHAT.

## Arsitektur & kondisi kode saat ini (jangan berasumsi lebih)
- `MainActivity.kt` memasang `DataraTheme` + `DataraApp`, dan mengambil `AppContainer` dari `(application as DataraApplication).container`.
- DI manual: `DataraApplication` (manifest `android:name=".DataraApplication"`) membuat `di/AppContainer.kt`; container menyediakan `DataraRepository` → `RoomDataraRepository(database)` dan `SessionPreferences(context)`; jangan menambah DI framework.
- MVVM sudah nyata: 12 ViewModel di `viewmodel/` (Login, Register, Dashboard, MedicalHistory, VisitDetail, Profile, Session, Consent, NakesDashboard, VisitForm, NakesVisits, Examination), masing-masing punya `Companion.factory(...)`. Dibuat per-composable via `viewModel(factory = XxxViewModel.factory(...))`.
- State UI: `ui/state/UiState.kt` = `Loading | Success | Empty | Error` dipakai layar daftar/detail/form kunjungan bersama `LoadingState`/`ErrorState`/`EmptyState` di `ui/components/`. Layar form Login/Register/Examination memakai state khusus (`LoginUiState`, `RegisterUiState`, `ExaminationUiState`) dengan pola `isSubmitting`/`error`/`isSuccess`.
- Layar di `ui/screens/` hanya menerima ViewModel + callback; **jangan** akses `SampleData` langsung dari UI. Data lewat `data/repository/DataraRepository.kt` (agregat `DashboardData`, `ProfileData` dengan `patient` nullable, `ConsentItem`, `ConsentedPatientSummary`, `NakesDashboardData`, model input `VisitInput`/`MedicationInput`, serta operasi `registerPatient` dan `addMedicalRecord`).
- App memakai `RoomDataraRepository`; unit test memakai `InMemoryDataraRepository` sebagai implementasi kedua `DataraRepository`. Setiap perubahan perilaku/RBAC/validasi repository harus diterapkan di keduanya.
- Room lokal sudah aktif: 7 entitas di `data/local/entity/Entities.kt` (6 entitas awal + `DataConsentEntity` untuk tabel `data_consents`), DAO di `data/local/dao/`, `DataraDatabase` versi **4**, `DataraMigrations.MIGRATION_1_2` (membuat tabel + seed Nakes/consent untuk DB lama), `MIGRATION_2_3` (menambah kolom nullable `createdByNakesId` di `medical_visits`), dan `MIGRATION_3_4` (menambah kolom nullable `alergi` & `kondisiKhusus` di `patients`), `DatabaseSeeder` untuk DB baru.
- Skema Room diekspor ke `app/schemas/com.datara.app.data.local.DataraDatabase/` (`1.json`, `2.json`, `3.json`, `4.json`); file skema yang dihasilkan harus di-commit, jangan dihapus. `androidTest` memakai folder `schemas` sebagai assets untuk `MigrationTest`.
- Data simulasi ada di `data/sample/SampleData.kt`: 2 user (`USR-SIM-01` pasien, `USR-SIM-02` Nakes), 1 patient (dengan `alergi` & `kondisiKhusus`), 2 fasilitas, 2 kunjungan, 1 record per kunjungan, 1 medication, 2 `DataConsent` (`CON-SIM-01` granted, `CON-SIM-02` revoked). Kunjungan hasil seeder memiliki `createdByNakesId = null`; kunjungan yang ditambahkan Nakes menyimpan `createdByNakesId = userId` penginput dan bisa memiliki satu obat opsional.
- RBAC ditegakkan di repository (`RoomDataraRepository` dan `InMemoryDataraRepository`):
  - `PASIEN` hanya dapat membaca dashboard/riwayat/detail/profil/persetujuan miliknya sendiri dan mengubah consent miliknya.
  - `NAKES` hanya melihat pasien/fasilitas dengan consent `granted`; detail kunjungan mensyaratkan consent aktif untuk kombinasi `nakesId` + `patientId` + `facilityId`.
  - `NAKES` dapat menambah kunjungan simulasi hanya untuk pasien/fasilitas dengan consent aktif; ubah/hapus hanya untuk kunjungan dengan `createdByNakesId` miliknya sendiri dan consent masih aktif. Data seeder read-only.
  - `NAKES` dapat mencatat pemeriksaan baru lewat `addMedicalRecord` hanya dengan consent aktif; ini membuat kunjungan bertanggal hari ini (`yyyy-MM-dd`) dan `createdByNakesId` = nakes tersebut, tanpa melewati `VisitInputValidator`.
  - `ADMIN`/peran lain tidak mendapat data rekam medis; `MainShell` menampilkan layar akses terbatas.
- Registrasi pasien dari layar login membuat user `PASIEN` + patient baru, lalu otomatis memberi consent `granted` ke `USR-SIM-02` di `FAC-SIM-01` bila keduanya ada. Validasi hanya field wajib, email mengandung `@` dan `.`, serta password ≥4 karakter; password tidak disimpan.
- Validasi input kunjungan (add/edit) terpusat di `data/validation/VisitInputValidator.kt`: tanggal `yyyy-MM-dd` valid dan bukan masa depan, field wajib diisi beserta batas panjang, obat opsional harus lengkap semua atau kosong semua. Validasi dipakai ViewModel dan repository. Registrasi dan `addMedicalRecord` punya validasi terpisah di repository/ViewModel — ubah keduanya bila aturan berubah.
- Sesi memakai DataStore `SessionPreferences` yang hanya menyimpan `demo_user_id` (non-sensitif), bukan status boolean lama atau kata sandi. `SessionViewModel` menghasilkan `Loading | LoggedOut | LoggedIn(user)` dengan memvalidasi user lewat repository.
- Navigation Compose: rute di `ui/navigation/Routes.kt` (termasuk `REGISTER`, `NAKES_DASHBOARD`, `CONSENT`, `NAKES_VISITS`, `ADD_VISIT`, `EDIT_VISIT`, `EXAMINATION`), bottom nav role-aware di `ui/navigation/MainShell.kt`, alur splash (cek sesi) → login/register atau main → consent/detail/form/pemeriksaan di `ui/DataraApp.kt`.
- Tanggal diformat lewat `ui/util/DateFormatter.kt` (`formatTanggal`, locale `id-ID`) di UI; repository/validator memakai `SimpleDateFormat("yyyy-MM-dd", Locale.US)` untuk tanggal update consent dan validasi input kunjungan.
- Test: unit di `app/src/test` (`SampleDataTest`, `EntityMappersTest`, `InMemoryDataraRepositoryTest`, `LoginViewModelTest`, `RegisterViewModelTest`, `NakesDashboardViewModelTest`, `ConsentViewModelTest`, `VisitFormViewModelTest`, `VisitDetailViewModelTest`, `NakesVisitsViewModelTest`, `ExaminationViewModelTest`); instrumented/Compose di `app/src/androidTest` (`LoginSmokeTest`, `RoomDataraRepositoryTest`, `MigrationTest`); CI `.github/workflows/android.yml`.

## Build & jalankan
- Gradle wrapper: `.\gradlew.bat :app:assembleDebug` (PowerShell) atau `./gradlew :app:assembleDebug` (bash).
- Wrapper Gradle 8.10, cocok dengan AGP 8.7.3 (butuh Gradle >= 8.9).
- JDK 17 wajib. `compileSdk`/`targetSdk` 35, `minSdk` 24, package/applicationId `com.datara.app`.
- Versi library inline di `build.gradle.kts` dan `app/build.gradle.kts`; **tidak ada** version catalog (`libs.versions.toml`).
- Build butuh Android SDK 35. Path SDK ada di `local.properties` (spesifik mesin) — **jangan di-commit** dan jangan hardcode path SDK di kode.
- Unit test: `.\gradlew.bat :app:testDebugUnitTest`; satu kelas: `.\gradlew.bat :app:testDebugUnitTest --tests "com.datara.app.SampleDataTest"`.
- Instrumented test butuh emulator/perangkat: `:app:connectedDebugAndroidTest` (runner `AndroidJUnitRunner`); `:app:assembleDebugAndroidTest` bisa dijalankan tanpa perangkat untuk cek kompilasi.
- CI hanya menjalankan `:app:assembleDebug :app:testDebugUnitTest` (tanpa emulator/androidTest). Tidak ada langkah lint/format/typecheck terpisah.
- Dependensi arsitektur: Navigation Compose 2.8.5, Room 2.6.1 (KSP `2.0.21-1.0.28`), DataStore 1.1.1, Coroutines 1.9.0, `room-testing` untuk instrumented test.
- Release signing membaca `keystore.properties` di root (gitignored). Tanpa file itu release tidak di-sign. **Jangan commit** `keystore.properties`, `*.jks`, `*.keystore`.

## Login demo
- Login simulasi hanya memeriksa email terdaftar dan panjang kata sandi ≥4 karakter (tidak ada verifikasi/pengimpanan kata sandi); tombol demo mengisi kata sandi `demo`. Konstanta di `LoginViewModel`.
- Akun pasien: `budi.simulasi@datara.demo` (peran `PASIEN`).
- Akun tenaga kesehatan: `sinta.nakes@datara.demo` (peran `NAKES`).
- Halaman login punya tombol cepat untuk kedua akun simulasi dan tautan daftar akun pasien baru; sesi tersimpan sebagai ID user di DataStore.

## Peta dokumen (`dokumen/`, bukan `docs/`)
Dokumen memakai nama file Indonesia. Referensi di dalam dokumen ke `docs/PRD.md`, `docs/DATA_SCHEMA.md`, `docs/ARCHITECTURE.md`, `docs/UI_SPEC.md`, `docs/TASKS.md` sudah usang — padanannya:
- `dokumen/aturan_ai_konteks_proyek_datara.md` — aturan wajib proyek/AI (baca pertama).
- `dokumen/product_requirements_document_prd_datara.md` — tujuan, peran, spesifikasi halaman.
- `dokumen/rancangan_skema_data_data_simulasi.md` — 6 entitas data awal + `DataConsent` untuk consent akses data.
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
- Tambah data lewat layer Repository/Room, bukan data inline di layar; jangan memanggil `SampleData` dari UI.
- **DI manual**: buat ViewModel/Repository lewat constructor/factory manual; jangan menambahkan Hilt/Koin tanpa instruksi eksplisit.
- Untuk test, injeksikan `InMemoryDataraRepository(delayMillis = 0)` agar tidak menunggu delay simulasi.
- Perubahan skema Room wajib menaikkan versi database, menambah migration (jangan `fallbackToDestructiveMigration`), memperbarui seeder, dan menjaga file `app/schemas/`.
- Dokumentasi dan komentar ditulis dalam bahasa Indonesia sesuai gaya repo.
