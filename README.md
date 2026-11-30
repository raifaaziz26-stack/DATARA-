# DATARA Android Starter

Prototipe awal aplikasi DATARA untuk Android Studio.

## Fitur demo
- Login demonstrasi (belum memakai autentikasi sungguhan)
- Dashboard pasien
- Ringkasan riwayat kesehatan
- Daftar riwayat medis simulasi
- Detail kunjungan
- Profil pengguna dan tombol keluar

## Teknologi
- Kotlin
- Jetpack Compose
- Material 3
- Struktur awal yang mudah dikembangkan ke MVVM, Repository, Room, DataStore, dan API.

## Cara membuka
1. Ekstrak ZIP ini.
2. Buka Android Studio.
3. Pilih **Open** lalu pilih folder `DATARA_Android_Starter`.
4. Tunggu Gradle Sync selesai.
5. Jalankan aplikasi pada emulator atau perangkat Android.

Gunakan JDK 17 dan Android SDK 35. Android Studio mungkin meminta mengunduh komponen SDK/Gradle yang belum tersedia.

## Catatan penting
Aplikasi ini masih prototipe UI dengan data contoh lokal. Belum terhubung ke SATUSEHAT, belum mengambil rekam medis asli, dan login belum aman untuk penggunaan nyata.
Jangan memasukkan data kesehatan pribadi sungguhan ke prototipe ini.

Untuk integrasi SATUSEHAT diperlukan proses resmi, kredensial/API yang sah, pemetaan standar HL7 FHIR, persetujuan dan kontrol akses, serta pengamanan data kesehatan. Jangan menyimpan client secret atau token API di aplikasi Android.
