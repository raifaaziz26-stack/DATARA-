# STARTER_NOTES.md — Catatan Konteks `DATARA_Android_Starter`

Isi dokumen ini setelah kalian mengekstrak `DATARA_Android_Starter.zip` agar AI mengetahui versi *library*, *package name*, dan struktur file asli proyek sebelum melakukan modifikasi kode.

---

## 1. Informasi Proyek (Isi Setelah Ekstrak Starter)
* **Nama Proyek:** `DATARA_Android_Starter`
* **Package Name / Application ID:** *(isi sesuai `app/build.gradle.kts`, misal `com.example.datara`)*
* **Versi Android Gradle Plugin (AGP):** *(isi sesuai `libs.versions.toml` atau `build.gradle.kts`)*
* **Versi Kotlin:** *(isi sesuai proyek starter)*
* **Compile SDK / Target SDK:** `35` (Android SDK Platform 35)
* **Min SDK:** *(isi sesuai proyek starter)*
* **JDK:** `17`

## 2. Daftar Dependensi yang Sudah Terpasang
Catat dependensi yang sudah ada di starter dan tandai mana yang perlu ditambahkan sesuai `AGENTS.md`:
- [ ] Jetpack Compose + Material 3
- [ ] Navigation Compose
- [ ] Lifecycle ViewModel Compose & StateFlow
- [ ] Kotlin Coroutines
- [ ] Room (`room-runtime`, `room-ktx`, `ksp` / compiler)
- [ ] DataStore Preferences

## 3. Catatan File Bawaan Starter
Tuliskan daftar file layar/dummy bawaan yang ada di `DATARA_Android_Starter` sebelum diubah:
* Halaman Login bawaan: *(isi path file)*
* Halaman Dashboard bawaan: *(isi path file)*
* Halaman Riwayat & Detail bawaan: *(isi path file)*
* Halaman Profil bawaan: *(isi path file)*
* Data contoh bawaan: *(isi path file)*

> **Tips Vibe Coding:** Setelah mengisi bagian di atas dengan info asli dari `build.gradle.kts` proyek starter-mu, AI tidak akan menebak-nebak *package name* atau merusak versi Gradle saat menambahkan Room dan ViewModel.