# ARCHITECTURE.md — Arsitektur Teknis & Struktur Proyek DATARA

Dokumen ini menjadi panduan struktur kode di dalam proyek `DATARA_Android_Starter` agar arsitektur MVVM + Repository Pattern terjaga serta mendukung kerja paralel 3 anggota tim di GitHub.

---

## 1. Persiapan Perangkat & Lingkungan
Pastikan seluruh anggota tim menggunakan lingkungan yang seragam:
* Laptop/PC yang mampu menjalankan Android Studio.
* Android Studio versi stabil yang mendukung Android Gradle Plugin pada proyek starter.
* **JDK 17**.
* **Android SDK Platform 35** dan Android SDK Build-Tools yang sesuai.
* Emulator Android atau perangkat HP Android fisik untuk pengujian.
* Git dan akun GitHub kelompok untuk manajemen *source code*.
* Koneksi internet untuk Gradle Sync dan pengunduhan dependensi.

## 2. Arsitektur Aplikasi (MVVM + Repository Pattern)
Alur data bersifat satu arah (*Unidirectional Data Flow*):

    [UI Jetpack Compose]  <-- mengamati StateFlow --  [ViewModel]
            |                                             ^
      kirim Event/Aksi                           panggil Coroutines
            v                                             |
       [ViewModel]  ------- memanggil ------->      [Repository]
                                                         |
                                     +-------------------+-------------------+
                                     v                                       v
                            [Room Local DB]                         [DataStore Prefs]
                         (data simulasi/CRUD)                    (preferensi non-sensitif)
                                     |
                      (Tahap Pengembangan/Lanjutan)
                                     v
                          [Remote API / HL7 FHIR]

### Aturan Pemisahan Layer
1. **UI Layer (Jetpack Compose):**
   * Hanya bertugas menampilkan `UiState` dari ViewModel dan meneruskan aksi pengguna (*callbacks/events*).
   * **Dilarang** mengakses Room DAO atau Repository secara langsung dari Composable.
2. **ViewModel Layer:**
   * Mengekspos state melalui `StateFlow` (immutable `StateFlow` ke UI, `MutableStateFlow` internal).
   * Menjalankan operasi asinkron menggunakan `viewModelScope` (Kotlin Coroutines).
   * Melakukan validasi input dan pemetaan status UI (*Loading, Success, Empty, Error*).
3. **Data Layer (Repository, Room, DataStore):**
   * Menyediakan antarmuka (*interface*) Repository agar sumber data mudah diganti dari *dummy data* → **Room** → **API Backend** tanpa mengubah UI/ViewModel.
   * **DataStore** hanya menyimpan preferensi non-sensitif (misalnya tema tampilan atau ID sesi demonstrasi sementara — **bukan** password atau rahasia).

## 3. Struktur Package Proyek (Usulan)
Semua kode berada di bawah package utama aplikasi (sesuaikan dengan *applicationId* di `DATARA_Android_Starter`, misal `com.datara.app`):

    app/src/main/java/com/datara/app/
    ├── MainActivity.kt
    ├── ui/
    │   ├── theme/                 # Tema Material 3 (Color, Type, Theme)
    │   ├── components/            # Komponen reusable (SimulationBanner, VisitCard, dll.)
    │   ├── navigation/            # NavGraph & definisi Route (Navigation Compose)
    │   └── screens/
    │       ├── splash/            # SplashScreen.kt
    │       ├── login/             # LoginScreen.kt
    │       ├── dashboard/         # PatientDashboardScreen.kt, NakesDashboardScreen.kt
    │       ├── history/           # MedicalHistoryScreen.kt
    │       ├── visitdetail/       # VisitDetailScreen.kt
    │       ├── profile/           # ProfileScreen.kt
    │       └── consent/           # DataConsentScreen.kt (tahap pengembangan)
    ├── viewmodel/                 # LoginViewModel, DashboardViewModel, HistoryViewModel, dll.
    └── data/
        ├── model/                 # Model domain / UI & data simulasi awal
        ├── local/
        │   ├── entity/            # Entity Room (User, Patient, Facility, MedicalVisit, MedicalRecord, Medication)
        │   ├── dao/               # Interface DAO untuk operasi CRUD Room
        │   ├── DataraDatabase.kt  # Kelas RoomDatabase + seeder data simulasi
        │   └── UserPreferences.kt # DataStore (preferensi non-sensitif)
        ├── repository/            # Interface & implementasi DataraRepository
        └── remote/                # (Disiapkan untuk tahap API Backend / HL7 FHIR di masa depan)

## 4. Pemetaan Tanggung Jawab Tim & File
Untuk meminimalkan konflik Git saat *vibe coding*:
* **Agil Kurniawan** *(UI Jetpack Compose, desain layar, integrasi navigasi)*:
  * Fokus pada folder `ui/theme/`, `ui/components/`, `ui/navigation/`, dan `ui/screens/`.
* **Syarif Hidayatullah** *(ViewModel, logika aplikasi, validasi, pengelolaan state)*:
  * Fokus pada folder `viewmodel/` dan definisi `UiState` / validasi peran akses.
* **Raifa Azis Fraditia Putra Hendrian** *(Database Room, Repository, pengujian, dokumentasi)*:
  * Fokus pada folder `data/model/`, `data/local/`, `data/repository/`, unit test, serta pembaruan dokumen di `docs/`.

## 5. Aturan Kolaborasi Git & Integrasi
* Gunakan branch terpisah per fitur/anggota (misal: `feat/ui-dashboard`, `feat/viewmodel-auth`, `feat/room-database`).
* Pastikan proyek lolos **Gradle Sync** dan berjalan di emulator/HP sebelum melakukan *Pull Request* ke branch utama (`main`).
* Jangan pernah melakukan *commit* file kredensial, `local.properties` dengan path sensitif, atau token rahasia.