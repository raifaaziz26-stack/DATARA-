# DATA_SCHEMA.md — Rancangan Data Awal & Data Simulasi DATARA

Dokumen ini merinci 6 entitas data awal dari dokumen *Persiapan Pembuatan Aplikasi DATARA* ditambah entitas `DataConsent` untuk persetujuan akses data pada model data Kotlin dan database lokal **Room** (tahap prototipe, skema database versi 3).

> **Catatan Penting:** Skema ini adalah rancangan awal untuk data demonstrasi/simulasi. Skema final harus disesuaikan kembali dengan kebutuhan aplikasi, aturan akses, serta standar data yang digunakan (termasuk pemetaan HL7 FHIR apabila kelak memasuki tahap integrasi resmi).

---

## 1. Daftar Entitas & Atribut

### 1.1 `User`
Menyimpan data akun pengguna dan perannya.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `userId` | `String` | Primary Key | ID unik pengguna (misal: `"USR-001"`). |
| `nama` | `String` | - | Nama lengkap simulasi. |
| `email` | `String` | - | Email simulasi untuk login demonstrasi. |
| `role` | `String` | - | Peran: `"PASIEN"`, `"NAKES"`, atau `"ADMIN"`. |

*Catatan Keamanan:* Jangan menambahkan kolom kata sandi teks biasa (*plain text*) ke entitas Room.

### 1.2 `Patient`
Menyimpan informasi profil pasien yang terhubung ke akun `User`.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `patientId` | `String` | Primary Key | ID unik pasien (misal: `"PAT-001"`). |
| `userId` | `String` | Foreign Key → `User.userId` | Referensi akun pengguna. |
| `tanggalLahir` | `String` | - | Format ISO `"YYYY-MM-DD"`. |
| `alamat` | `String` | - | Alamat simulasi (fiktif). |

### 1.3 `Facility`
Menyimpan data fasilitas kesehatan yang terhubung (simulasi).
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `facilityId` | `String` | Primary Key | ID unik fasilitas (misal: `"FAC-001"`). |
| `namaFasilitas` | `String` | - | Nama klinik/puskesmas/RS simulasi. |
| `jenisFasilitas` | `String` | - | Misal: `"Puskesmas"`, `"Klinik Pratama"`, `"Rumah Sakit"`. |
| `lokasi` | `String` | - | Kota/alamat singkat fiktif. |

### 1.4 `MedicalVisit`
Menyimpan ringkasan tiap kunjungan pasien ke fasilitas kesehatan.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `visitId` | `String` | Primary Key | ID unik kunjungan (misal: `"VIS-001"`). |
| `patientId` | `String` | Foreign Key → `Patient.patientId` | Pasien yang berkunjung. |
| `facilityId` | `String` | Foreign Key → `Facility.facilityId` | Fasilitas tempat kunjungan. |
| `tanggal` | `String` | - | Tanggal kunjungan format `"YYYY-MM-DD"`. |
| `ringkasan` | `String` | - | Ringkasan singkat hasil kunjungan. |
| `createdByNakesId` | `String?` | - | ID tenaga kesehatan penginput kunjungan simulasi; `null` untuk data seeder. Hanya pembuat dengan consent aktif yang dapat mengubah/menghapus. |

### 1.5 `MedicalRecord`
Menyimpan detail pemeriksaan klinis dari suatu kunjungan.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `recordId` | `String` | Primary Key | ID unik catatan medis (misal: `"REC-001"`). |
| `visitId` | `String` | Foreign Key → `MedicalVisit.visitId` | Kunjungan terkait. |
| `keluhan` | `String` | - | Keluhan utama pasien (simulasi). |
| `hasilPemeriksaan` | `String` | - | Ringkasan hasil pemeriksaan fisik/penunjang (simulasi). |
| `catatanDokter` | `String` | - | Anjuran atau catatan dari tenaga kesehatan. |

### 1.6 `Medication`
Menyimpan daftar informasi obat yang terkait dengan catatan pemeriksaan.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `medicationId` | `String` | Primary Key | ID unik item obat (misal: `"MED-001"`). |
| `recordId` | `String` | Foreign Key → `MedicalRecord.recordId` | Catatan medis terkait. |
| `namaObat` | `String` | - | Nama obat contoh (simulasi). |
| `dosis` | `String` | - | Dosis obat (misal: `"500 mg"`). |
| `instruksi` | `String` | - | Aturan pakai (misal: `"3x sehari sesudah makan"`). |

### 1.7 `DataConsent`
Menyimpan status persetujuan pasien untuk berbagi ringkasan data simulasi kepada tenaga kesehatan pada fasilitas tertentu. Tabel Room: `data_consents`.
| Atribut | Tipe Kotlin (Usulan) | Kunci / Relasi | Keterangan |
| :--- | :--- | :--- | :--- |
| `consentId` | `String` | Primary Key | ID unik persetujuan (misal: `"CON-SIM-01"`). |
| `patientId` | `String` | Foreign Key → `Patient.patientId` | Pasien pemilik data yang memberi/mencabut izin. |
| `nakesId` | `String` | Foreign Key → `User.userId` (peran NAKES) | Tenaga kesehatan penerima izin. |
| `facilityId` | `String` | Foreign Key → `Facility.facilityId` | Fasilitas tempat data boleh diakses. |
| `granted` | `Boolean` | - | `true` = izin aktif, `false` = izin dicabut. |
| `updatedAt` | `String` | - | Tanggal pembaruan izin format `"YYYY-MM-DD"`. |

*Aturan RBAC:* izin berlaku per kombinasi pasien + tenaga kesehatan + fasilitas. Tenaga kesehatan hanya dapat melihat daftar pasien dengan izin aktif dan detail kunjungan yang fasilitasnya memiliki izin aktif. Hanya pasien pemilik yang dapat mengubah izinnya sendiri.

---

## 2. Diagram Relasi Ringkas
* `User` (1) ── (0..1) `Patient`
* `Patient` (1) ── (0..N) `MedicalVisit`
* `Facility` (1) ── (0..N) `MedicalVisit`
* `MedicalVisit` (1) ── (1..N) `MedicalRecord`
* `MedicalRecord` (1) ── (0..N) `Medication`
* `Patient` (1) ── (0..N) `DataConsent`
* `User` (tenaga kesehatan, 1) ── (0..N) `DataConsent`
* `Facility` (1) ── (0..N) `DataConsent`

Untuk kebutuhan tampilan UI (misalnya layar **Detail Kunjungan**), gunakan kelas relasi Room (`@Embedded` + `@Relation`) atau model agregat di Repository seperti `VisitDetail` yang menggabungkan `MedicalVisit`, `Facility`, `MedicalRecord`, dan `List<Medication>`.

---

## 3. Contoh Data Simulasi (100% Fiktif)
Gunakan data fiktif berikut sebagai *dummy data* awal atau *seeder* database Room. **Jangan menggantinya dengan data pasien asli.**

* **User & Patient (Simulasi):**
  * `userId`: `"USR-SIM-01"`, `nama`: `"Budi Santoso (Simulasi)"`, `email`: `"budi.simulasi@datara.demo"`, `role`: `"PASIEN"`
  * `patientId`: `"PAT-SIM-01"`, `userId`: `"USR-SIM-01"`, `tanggalLahir`: `"1998-05-14"`, `alamat`: `"Jl. Contoh Kesehatan No. 10, Kota Simulasi"`
  * *Akun Nakes (Tahap Pengembangan):* `userId`: `"USR-SIM-02"`, `nama`: `"dr. Sinta Pratiwi (Simulasi)"`, `email`: `"sinta.nakes@datara.demo"`, `role`: `"NAKES"`

* **Facility (Simulasi):**
  * `FAC-SIM-01` — Puskesmas Harapan Simulasi (`Puskesmas`, Kecamatan Contoh)
  * `FAC-SIM-02` — Klinik Pratama Nusantara Demo (`Klinik Pratama`, Kota Simulasi)

* **MedicalVisit, MedicalRecord & Medication (Simulasi):**
  1. **Kunjungan `VIS-SIM-01`** (`2026-02-10` di `FAC-SIM-01`)
     * *Ringkasan:* Pemeriksaan kontrol rutin dan keluhan flu ringan.
     * *Record (`REC-SIM-01`):* Keluhan demam ringan dan batuk 2 hari; hasil pemeriksaan suhu 37,6 °C dan tekanan darah 120/80 mmHg; catatan dokter: istirahat cukup, perbanyak cairan, kembali jika keluhan berlanjut lebih dari 3 hari.
     * *Medication (`MED-SIM-01`):* Paracetamol — `500 mg` — `"Bila demam, maksimal 3x sehari sesudah makan (Data Simulasi)"`.
  2. **Kunjungan `VIS-SIM-02`** (`2026-01-18` di `FAC-SIM-02`)
     * *Ringkasan:* Pemeriksaan tekanan darah berkala.
     * *Record (`REC-SIM-02`):* Keluhan tidak ada (kontrol rutin); hasil pemeriksaan tekanan darah 118/76 mmHg, nadi 74 bpm; catatan dokter: pertahankan pola makan seimbang dan aktivitas fisik teratur.
     * *Medication:* Tidak ada resep obat.

* **DataConsent (Simulasi):**
  1. `CON-SIM-01` — `PAT-SIM-01` → `USR-SIM-02` di `FAC-SIM-01` — `granted = true`, `updatedAt = "2026-02-10"`
  2. `CON-SIM-02` — `PAT-SIM-01` → `USR-SIM-02` di `FAC-SIM-02` — `granted = false`, `updatedAt = "2026-01-18"`

*Catatan implementasi:* data di atas di-seed ke Room lewat `DatabaseSeeder`; database versi 1 dimigrasikan ke versi 2 oleh `DataraMigrations.MIGRATION_1_2` (membuat tabel `data_consents` serta menambahkan akun Nakes dan 2 consent simulasi), lalu versi 2 dimigrasikan ke versi 3 oleh `DataraMigrations.MIGRATION_2_3` (menambah kolom nullable `createdByNakesId` pada `medical_visits`). Data kunjungan seeder memiliki `createdByNakesId = null` dan bersifat read-only; kunjungan yang ditambahkan Nakes menyimpan ID Nakes penginput serta dapat memiliki satu obat opsional.