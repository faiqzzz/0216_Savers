# Software Requirement Specification Document

**Project Name:** Savers  
**Author:** Ridho Faiq Ahmad  

| Field | Value |
| --- | --- |
| **Document ID** | SOFTWARE REQUIREMENT SPECIFICATION-v0.3 |
| **Version Number** | 0.3 |
| **Issue Date** | 05 Desember 2026 |
| **Classification** | Public |

---

## Copyright Notice

© 2026 Ridho Faiq Ahmad. Hak cipta dilindungi.  
All Rights Reserved

Dokumen ini disusun untuk keperluan akademik pada mata kuliah Pengembangan Aplikasi Mobile. Dokumen boleh digunakan untuk peninjauan dan penilaian proyek Savers. Penggunaan atau penyebaran di luar keperluan tersebut harus mencantumkan nama penulis dan sumber dokumen.

Informasi dalam dokumen ini menjelaskan kebutuhan proyek pada versi dan tanggal yang tercantum. Isi dapat berubah melalui revisi SRS selama pengerjaan proyek. Dokumen ini bukan kontrak dan tidak menjamin bahwa fitur yang dijelaskan telah diimplementasikan.

---

## Revision History

| Date | Version | Description | Author(s) |
| --- | --- | --- | --- |
| 21 November 2026 | 0.1 | Draft awal struktur SRS, Bab 1, dan Bab 2 | Ridho Faiq Ahmad |
| 25 November 2026 | 0.2 | Penyesuaian peran `STANDARD` & `PRO`, 5 fitur CRUDS penuh, field dinamis `JSONB`, serta penyusunan Bab 3–6 dan Appendix A (commit Week 2) | Ridho Faiq Ahmad |
| 05 Desember 2026 | 0.3 | Revisi menyeluruh selaras Pedoman PAM 2026 & Template SRS: pembaruan Master Use Case Diagram UML 2.5 (aktor `Pengguna`/`STANDARD`/`PRO`, `Logout <<extend>> Kelola Profil`, tanpa mekanisme internal), penambahan Bab 2.9 Use Case Specification (`UC-01`–`UC-13`), pemisahan 36 Activity Diagram per operasi beresolusi tinggi, pembaruan ERD Chen (7 Strong Entities, 11 relasi planar di halaman landscape) & RAT PostgreSQL 16 (`TIMESTAMPTZ`, `bcrypt` vs `SHA-256`, `ON DELETE RESTRICT/CASCADE`), 14 tabel kamus data & contoh data UUID v4 valid, matriks rekonsiliasi saldo 5 kondisi & validasi tipe kategori–transaksi (`FR-TRX-1`/`3`), pencabutan tertunda salinan `refresh_token` terenkripsi AES-256-GCM via `WorkManager`, NFR terukur (Bab 5), bibliografi lengkap Bab 1.5, pemetaan 6 entitas `JSONB` (Bab 6.4), `Reviewed By (Academic Reviewer)`, serta indeks Appendix B & Appendix C | Ridho Faiq Ahmad |

| Reviewed By (Academic Reviewer) | Signature | Date |
| --- | --- | --- |
| | | |
| | | |
| | | |
| | | |
| | | |

Tanda tangan reviewer menyatakan bahwa dokumen ini telah ditinjau dan direkomendasikan untuk diterima.

---

## Sign Off

| Prepared By | Acknowledged By |
| --- | --- |
| Ridho Faiq Ahmad | *(Diisi saat peninjauan)* |
| Title: Mahasiswa | Title: Pembimbing / Reviewer |
| Universitas Muhammadiyah Yogyakarta | Universitas Muhammadiyah Yogyakarta |
| Date: 05 Desember 2026 | Date: *(Diisi saat peninjauan)* |

| Accepted By | Accepted By |
| --- | --- |
| *(Diisi saat persetujuan)* | *(Opsional / Asisten Pengampu)* |
| Title: Dosen Pengampu | Title: Asisten Pengampu |
| Universitas Muhammadiyah Yogyakarta | Universitas Muhammadiyah Yogyakarta |
| Date: *(Diisi saat persetujuan)* | Date: *(Diisi saat persetujuan)* |

---

## 1 Introduction

### 1.1 Purpose
SRS ini menetapkan kebutuhan fungsional, antarmuka eksternal, keamanan, integritas data, dan atribut kualitas perangkat lunak **Savers** (rilis versi 0.3) sebagai acuan tunggal bagi mahasiswa, asisten dosen, reviewer, pengembang, penguji, dan dosen pengampu pada mata kuliah Pengembangan Aplikasi Mobile 2026. Setiap kebutuhan diberi ID stabil agar dapat dilacak langsung ke spesifikasi use case, diagram analisis, model basis data, dan pedoman proyek akhir.

### 1.2 Document Conventions
Istilah “harus/wajib” menyatakan kebutuhan normatif. ID unik memakai awalan `UC` untuk spesifikasi use case, `FR` untuk kebutuhan fungsional, `NFR` untuk kebutuhan nonfungsional, `IR` untuk antarmuka eksternal, dan `DBR` untuk kebutuhan/integritas basis data. Prioritas kebutuhan rilis perangkat lunak dikelompokkan sebagai berikut:
* **Must:** Wajib dipenuhi untuk memenuhi ruang lingkup rilis fungsional **Savers** (mencakup fitur inti aplikasi sekaligus persyaratan minimum Pedoman 2026).
* **Should:** Penting untuk peningkatan kualitas/pengalaman pengguna, tetapi masih dapat ditunda tanpa menggagalkan alur inti rilis.
* **Could:** Fitur tambahan opsional yang dapat diimplementasikan apabila waktu memungkinkan.

Kebutuhan detail tanpa label khusus mewarisi prioritas induknya (**Must**). Keterlacakan khusus antara persyaratan minimum mata kuliah (*Pedoman 2026*) dan kebutuhan Savers dipetakan secara terpisah pada **Subbab 6.4 (Matriks Keterlacakan)**.

### 1.3 Intended Audience and Reading Suggestions
* **Mahasiswa / Pengembang:** Membaca Bab 1–2 untuk memahami lingkup, batasan, Use Case Diagram, dan Use Case Specification; Bab 3 untuk mengimplementasikan perilaku tiap fitur beserta Flowchart dan 36 Activity Diagram; Bab 4–6 untuk integrasi antarmuka, NFR, ERD Chen, RAT, dan Kamus Data.
* **Dosen Pengampu / Asisten / Reviewer:** Memeriksa kesesuaian dengan Pedoman 2026 melalui Bab 2.8–2.9, Bab 3, Bab 6 (ERD, RAT, Kamus Data, dan Matriks Keterlacakan pada Bab 6.4), serta Appendix A–C.

### 1.4 Project Scope
**Savers** adalah aplikasi mobile Android berbahasa Indonesia yang dibangun 100% dengan **Jetpack Compose** untuk membantu pengguna merencanakan target tabungan, mencatat setoran dan transaksi umum, mengelola kategori, mengatur rencana setoran berkala (`PRO`), mengelola anggaran bulanan (`PRO`), memantau ringkasan finansial, serta menyimpan, membaca kembali, dan menghapus berkas laporan PDF/CSV secara lokal. Backend mandiri menyediakan REST API JSON dan PostgreSQL cloud menyimpan data persisten dengan dukungan field dinamis (`JSONB`). Aplikasi menyediakan cache dashboard terakhir secara baca-saja saat offline yang dienkripsi menggunakan **AES-256-GCM dengan kunci dari Android Keystore**. Seluruh operasi mutasi data bisnis pada backend dan sinkronisasi data memerlukan koneksi internet; sedangkan operasi lokal yang telah ditentukan—seperti logout offline (beserta pencatatan antrean `pending_revocations`) serta pembacaan dan penghapusan arsip file laporan lokal—tetap dapat dilakukan tanpa koneksi internet.

* **Dalam lingkup:** Autentikasi (Register, Login, Logout, JWT Access Token + Refresh Token dengan rotasi token), otorisasi berbasis peran (`STANDARD` dan `PRO` + simulasi perubahan paket di Profil), manajemen kategori (CRUDS), manajemen target tabungan (CRUDS + status otomatis), manajemen transaksi & setoran (CRUDS + rekonsiliasi saldo atomik), manajemen rencana setoran berkala (CRUDS - `PRO`), manajemen anggaran bulanan (CRUDS - `PRO`), dashboard ringkasan finansial, simpan/baca/hapus file laporan lokal PDF/CSV, cache offline terenkripsi AES-256-GCM, validasi kepemilikan pada seluruh operasi CRUD/Search, dan penanganan error.
* **Di luar lingkup versi ini:** Integrasi rekening bank / *open banking*, payment gateway pembayaran otomatis, sinkronisasi mutasi bank, fitur investasi, nasihat finansial profesional, fitur ubah alamat email, serta pencatatan setoran atau pemotongan saldo otomatis oleh sistem.

### 1.5 References
Daftar referensi resmi berikut mencantumkan judul, penulis/organisasi penerbit, versi, tanggal terbit, serta sumber/lokasi akses (termasuk URL resmi dan tanggal akses untuk sumber daring) guna memungkinkan pembaca menelusuri setiap acuan secara langsung:

1. **PEDOMAN PROJECT AKHIR PENGEMBANGAN APLIKASI MOBILE 2026.** Penulis/Penerbit: Tim Dosen Pengampu Mata Kuliah Pengembangan Aplikasi Mobile, Program Studi Teknologi Informasi, Fakultas Teknik, Universitas Muhammadiyah Yogyakarta (UMY). Versi: Edisi Tahun Akademik 2026 (6 halaman). Tanggal: 2026. Sumber/Lokasi: Dokumen resmi mata kuliah pada portal pembelajaran MyKlass UMY (`https://myklass.umy.ac.id/`, diakses 05 Desember 2026).
2. **Software Requirement Specification Document Template.** Penulis/Penerbit: Tim Dosen Pengampu Mata Kuliah Pengembangan Aplikasi Mobile, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta (diadaptasi dari format IEEE 830 / Wiegers SRS Template). Versi: 0.1 (13 halaman). Tanggal: 01 Desember 2025. Sumber/Lokasi: Portal pembelajaran MyKlass UMY (`https://myklass.umy.ac.id/`, diakses 05 Desember 2026).
3. **ISO/IEC/IEEE 29148:2018 — Systems and Software Engineering — Life Cycle Processes — Requirements Engineering.** Penulis/Penerbit: International Organization for Standardization (ISO), International Electrotechnical Commission (IEC), dan Institute of Electrical and Electronics Engineers (IEEE). Versi: Edisi ke-2 (29148:2018). Tanggal: November 2018. Sumber/Lokasi: `https://www.iso.org/standard/72089.html` (diakses 05 Desember 2026).
4. **OMG Unified Modeling Language (OMG UML) Specification.** Penulis/Penerbit: Object Management Group (OMG). Versi: 2.5.1. Tanggal: Desember 2017. Sumber/Lokasi: `https://www.omg.org/spec/UML/2.5.1/` (diakses 05 Desember 2026).
5. **Android Developers Documentation — Jetpack Compose & Navigation Compose.** Penulis/Penerbit: Google LLC (Android Open Source Project). Versi: Jetpack Compose BOM 2025.02.00 & Navigation Compose 2.8.8 (Min API 26, Target API 35). Tanggal: Diperbarui berkala 2026. Sumber/Lokasi: `https://developer.android.com/compose` dan `https://developer.android.com/develop/ui/compose/navigation` (diakses 05 Desember 2026).
6. **Android Developers Documentation — Guide to App Architecture (MVVM), Jetpack DataStore, Android Keystore System, FileProvider, dan MediaStore.** Penulis/Penerbit: Google LLC (Android Open Source Project). Versi: AndroidX Lifecycle 2.8.7, DataStore 1.1.2, Android Keystore & FileProvider (Min API 26, Target API 35). Tanggal: Diperbarui berkala 2026. Sumber/Lokasi: `https://developer.android.com/topic/architecture`, `https://developer.android.com/topic/libraries/architecture/datastore`, `https://developer.android.com/privacy-and-security/keystore`, dan `https://developer.android.com/reference/androidx/core/content/FileProvider` (diakses 05 Desember 2026).
7. **PostgreSQL Documentation — Data Types (`UUID`, `TIMESTAMPTZ`, `JSONB`), Constraints (`ON DELETE RESTRICT/CASCADE`), dan Transactions.** Penulis/Penerbit: The PostgreSQL Global Development Group. Versi: PostgreSQL 16 (Cloud Managed). Tanggal: 2025–2026. Sumber/Lokasi: `https://www.postgresql.org/docs/current/` (diakses 05 Desember 2026).
8. **Node.js API Documentation & Express.js Web Framework Documentation.** Penulis/Penerbit: OpenJS Foundation (Node.js & Express.js). Versi: Node.js v22.20.0 LTS & Express 4.21.2. Tanggal: 2025–2026. Sumber/Lokasi: `https://nodejs.org/docs/latest-v22.x/api/` dan `https://expressjs.com/` (diakses 05 Desember 2026).
9. **RFC 7519 — JSON Web Token (JWT).** Penulis/Penerbit: M. Jones, J. Bradley, N. Sakimura — Internet Engineering Task Force (IETF). Versi: RFC 7519 (Proposed Standard). Tanggal: Mei 2015. Sumber/Lokasi: `https://datatracker.ietf.org/doc/html/rfc7519` (diakses 05 Desember 2026).
10. **NIST SP 800-38D (AES-GCM), FIPS 180-4 (SHA-256), dan OWASP Password Storage Cheat Sheet (`bcrypt`).** Penulis/Penerbit: National Institute of Standards and Technology (NIST) & OWASP Foundation. Versi: SP 800-38D (2007), FIPS 180-4 (2015), OWASP Cheat Sheet Series (2026). Tanggal: 2007–2026. Sumber/Lokasi: `https://csrc.nist.gov/pubs/sp/800/38/d/final`, `https://csrc.nist.gov/pubs/fips/180-4/upd1/final`, dan `https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html` (diakses 05 Desember 2026).
11. **Repository Proyek Savers (`0216_Savers`) — Kode Sumber, Dokumentasi SRS, dan Prototipe UI/UX.** Penulis/Penerbit: Ridho Faiq Ahmad (Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta). Versi: Rilis SRS v0.3 & Prototipe Material You v1.0. Tanggal: 05 Desember 2026. Sumber/Lokasi: `https://github.com/faiqzzz/0216_Savers` (diakses 05 Desember 2026).

### 1.6 Acronyms and Abbreviations
| Istilah | Kepanjangan / Arti |
| --- | --- |
| SRS | Software Requirement Specification |
| API | Application Programming Interface |
| CRUDS | Create, Read, Update, Delete, Search |
| JWT | JSON Web Token |
| RBAC | Role-Based Access Control |
| REST | Representational State Transfer |
| MVVM | Model-View-ViewModel |
| ERD | Entity Relationship Diagram |
| RAT | Relasi Antar Tabel |
| SAF | Storage Access Framework |
| UUID | Universally Unique Identifier (RFC 4122) |
| UI / UX | User Interface / User Experience |

---

## 2 Overall Description

### 2.1 Product Perspective
Savers adalah aplikasi klien-server mandiri yang terdiri atas tiga komponen internal utama:
1. **Klien Android (`Savers App`):** Dibangun menggunakan Kotlin, Jetpack Compose Material 3 (Material You Light & Dark Mode), Jetpack Navigation Compose, dan MVVM (`StateFlow`). Klien berkomunikasi dengan server melalui HTTPS/JSON, menyimpan token dan cache JSON privat yang dienkripsi AES-256-GCM (kunci Android Keystore) di Jetpack DataStore / penyimpanan privat, serta menulis dan membaca berkas laporan PDF/CSV di penyimpanan lokal tanpa menggunakan Room/SQLite.
2. **Komponen Internal Backend (`Backend Savers`):** Layanan REST API berbasis Node.js/Express (bukan aktor manusia) yang memverifikasi signature JWT, menegakkan RBAC (`STANDARD`/`PRO`), melakukan validasi kepemilikan resource pada seluruh operasi akses data (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `Search`), menjalankan transaksi SQL atomik, menerapkan *rate limiting*, serta mengembalikan respons JSON dan kode status HTTP standar.
3. **Basis Data Persisten (`PostgreSQL Cloud`):** Menyimpan 7 tabel relasional dengan tipe `UUID`, `TIMESTAMPTZ`, dan `JSONB` serta menegakkan integritas referensial (`PK`, `FK`, `UNIQUE`, `CHECK`, `ON DELETE RESTRICT/CASCADE`).

### 2.2 Product Features
1. Registrasi akun, login, logout, dan mekanisme internal perpanjangan sesi otomatis dengan rotasi *refresh token*.
2. Otorisasi berbasis peran (`STANDARD` dan `PRO`) dengan *Role-based UI*, simulasi perubahan paket pada halaman Profil, serta validasi hak akses di backend.
3. Dashboard ringkasan finansial dengan rumus perhitungan konsisten yang memisahkan akumulasi tabungan dari pemasukan/pengeluaran umum, disertai fallback cache offline terenkripsi.
4. Manajemen profil pengguna (lihat & ubah nama serta preferensi dinamis `JSONB`; alamat email bersifat *read-only*).
5. Manajemen kategori bawaan (*read-only*) dan kategori pribadi dengan operasi CRUDS penuh dan field dinamis `metadata`.
6. Manajemen target tabungan dengan operasi CRUDS penuh, batas 3 target `ACTIVE` pada `STANDARD` (berlaku pada Create maupun re-aktivasi `PAUSED → ACTIVE`), perubahan status otomatis saat target tercapai, pembatasan hapus bila memiliki setoran, dan field dinamis `custom_fields`.
7. Manajemen transaksi (`DEPOSIT`, `INCOME`, `EXPENSE`) dengan operasi CRUDS penuh, rekonsiliasi saldo atomik (termasuk perpindahan setoran antar target), dan field dinamis `extra_attributes`.
8. Manajemen rencana setoran berkala (`PRO`) dengan operasi CRUDS penuh, pengingat notifikasi lokal (tanpa pencatatan otomatis), dan field dinamis `schedule_config`.
9. Manajemen anggaran bulanan (`PRO`) dengan operasi CRUDS penuh, perhitungan realisasi pengeluaran, dan ambang peringatan dinamis `alert_rules`.
10. Ekspor laporan ke CSV (`STANDARD` & `PRO`) dan PDF (`PRO`) pada penyimpanan lokal privat aplikasi, serta pengelolaan arsip file lokal (baca/preview in-app dan hapus).

### 2.3 User Classes and Characteristics
| Kelas Pengguna (Aktor) | Karakteristik dan Hak Akses |
| --- | --- |
| **Pengguna** *(Aktor Umum)* | Pengguna yang berinteraksi dengan layar autentikasi awal untuk melakukan **Register Akun** (bagi pengguna baru yang belum memiliki peran akun) atau **Login** (bagi pengguna yang telah terdaftar). |
| **Pengguna `STANDARD`** *(Mewarisi Pengguna)* | Pengguna terautentikasi tingkat dasar; dapat melihat Dashboard dasar (+ cache offline), mengelola Profil (termasuk Simulasi Paket & aksi `Logout`), Kategori pribadi (CRUDS), Target Tabungan (maks. 3 target `ACTIVE`, CRUDS), Transaksi & Setoran (CRUDS), Kelola Arsip File Lokal (Baca & Hapus), serta Ekspor Laporan CSV. Fitur eksklusif `PRO` tampil terkunci di UI. |
| **Pengguna `PRO`** *(Mewarisi Pengguna `STANDARD`)* | Pengguna terautentikasi tingkat lanjut; mewarisi seluruh hak akses `Pengguna STANDARD` tanpa batas jumlah target aktif, ditambah akses penuh ke Ekspor Laporan PDF, Rencana Setoran Berkala (CRUDS), Anggaran Bulanan (CRUDS), serta analitik Dashboard lanjutan. |
| **Reviewer / Dosen** *(Non-Aktor Aplikasi)* | Peninjau akademik yang memeriksa kesesuaian SRS, desain UI/UX, demo aplikasi, dan wawancara teknis; bukan merupakan aktor di dalam aplikasi. |

*(Catatan: `Backend Savers` merupakan komponen internal sistem sebagaimana dijelaskan pada Bab 2.1, sehingga tidak digambarkan sebagai aktor pada Use Case Diagram.)*

### 2.4 Operating Environment
| Komponen | Spesifikasi |
| --- | --- |
| **Perangkat Klien** | Smartphone Android (minimum Android 8.0 / API Level 26). |
| **Aplikasi Android** | Kotlin, Jetpack Compose Material 3 (Material You Light & Dark Mode); tanpa layout XML atau View tradisional. |
| **Navigasi** | **Jetpack Navigation Compose** (`NavHost` dengan `AuthGraph` dan `MainGraph`). |
| **Arsitektur** | MVVM; UI state melalui `StateFlow` / `MutableStateFlow` pada `ViewModel`. |
| **Backend** | REST API JSON dengan Node.js / Express. |
| **Database** | PostgreSQL Cloud (mendukung `UUID`, `TIMESTAMPTZ`, `JSONB`, dan SQL Transaction). |
| **Jaringan** | HTTPS/TLS; seluruh operasi mutasi data bisnis pada backend serta operasi Read/Search modul CRUDS dan sinkronisasi data memerlukan koneksi internet. Operasi lokal yang ditentukan (cache Dashboard baca-saja, logout offline + `pending_revocations`, serta baca & hapus arsip file laporan lokal) tetap dapat berjalan tanpa koneksi internet. |
| **Penyimpanan Lokal** | Direktori internal privat aplikasi (`Context.filesDir/reports/`), `FileProvider` / `MediaStore` untuk salinan ke `Downloads`, serta Jetpack DataStore + enkripsi AES-256-GCM (Android Keystore) untuk token & cache offline; tanpa Room/SQLite. |

### 2.5 Design and Implementation Constraints
Batasan desain dan implementasi wajib berdasarkan Pedoman Project Akhir 2026 (terpisah dari kebutuhan nonfungsional pada Bab 5):
1. **UI 100% Jetpack Compose:** Seluruh antarmuka wajib dibangun menggunakan Jetpack Compose Material 3; XML layout dan View tradisional dilarang keras (pelanggaran bernilai 0).
2. **Navigasi Tunggal:** Navigasi multi-halaman hanya menggunakan **Jetpack Navigation Compose**.
3. **Arsitektur MVVM:** State dan logika presentasi wajib dipisahkan dari Composable melalui `ViewModel` dan `StateFlow`.
4. **Basis Data & Larangan Room:** Database server menggunakan PostgreSQL Cloud (memenuhi syarat minimal MySQL); **Room Database dan SQLite dilarang** digunakan.
5. **REST API JSON:** Seluruh pertukaran data klien-server menggunakan REST API berformat JSON melalui HTTPS.
6. **Bahasa & Mata Uang:** Antarmuka aplikasi berbahasa Indonesia dengan format mata uang Rupiah (IDR).
7. **Kepatuhan GitHub & Keselarasan SRS:** Repository `0216_Savers` wajib memiliki minimal 30 commit bertahap, pembaruan progres mingguan pada `README.md`, dan implementasi yang 100% selaras dengan dokumen SRS ini.

### 2.6 User Documentation
1. `README.md` pada repository GitHub `0216_Savers` yang memuat deskripsi proyek, arsitektur, panduan menjalankan backend & aplikasi Android, serta tabel log progres mingguan.
2. Panduan penggunaan akun *seed* demo (`standard@savers.app` dan `pro@savers.app`) serta fitur Simulasi Perubahan Paket di halaman Profil untuk pengujian dan demonstrasi.

### 2.7 Assumptions and Dependencies
1. Proyek dikerjakan secara individu, tema `Savers` dinyatakan unik, dan pendaftaran tema melalui G'Form MyKlass pada pertemuan ke-8 tetap dipenuhi.
2. Pengujian *Authorization* (`STANDARD` vs `PRO`) memanfaatkan akun *seed* dan fitur Simulasi Perubahan Paket (`STANDARD` ↔ `PRO`) yang memperbarui kolom `role` di PostgreSQL dan menerbitkan JWT baru (tanpa integrasi payment gateway).
3. Alamat email ditetapkan sebagai identitas akun permanen (`read-only`) dan tidak menyediakan fitur ubah email pada versi ini.
4. Rencana setoran berkala hanya menjadwalkan pengingat lokal Android; pencatatan saldo hanya terjadi setelah konfirmasi eksplisit pengguna.
5. Nama repository `0216_Savers` mengikuti format `4NIMBelakang_NamaProject`.

### 2.8 Use Case Diagram
![Gambar 2.1 Use Case Diagram Utama Savers (Standar UML 2.5 — Revisi v0.3)](diagrams/use_case_savers.png)

**Penjelasan Struktur Use Case Diagram (Standar UML 2.5):**
* **Hierarki Aktor yang Tepat:**
  * **`Pengguna`** (aktor umum) menangani aktivitas autentikasi awal: **`Register Akun`** dan **`Login`** secara mandiri (karena calon pengguna yang melakukan registrasi belum berstatus `STANDARD`).
  * **`Pengguna STANDARD`** (mewarisi `Pengguna`) menangani seluruh 7 *base use case* dasar setelah autentikasi (*Lihat Dashboard*, *Kelola Profil*, *Kelola Kategori*, *Kelola Target Tabungan*, *Kelola Transaksi & Setoran*, *Kelola Arsip File Lokal*, *Ekspor Laporan CSV*).
  * **`Pengguna PRO`** (mewarisi `Pengguna STANDARD`) memperoleh akses tambahan pada zona **Fitur Eksklusif Pengguna PRO** (*Ekspor Laporan PDF*, *Kelola Rencana Setoran Berkala*, *Kelola Anggaran Bulanan*).
* **Pemodelan Relasi `Logout` (`<<extend>>` pada `Kelola Profil`):** Sesuai arahan peninjauan akademik dan standar UML 2.5, `Register Akun` dan `Login` tetap dipisahkan secara tegas, sedangkan **`Logout` dimodelkan sebagai *extension use case* yang memperluas *base use case* `Kelola Profil`** (`Logout - - ▸ Kelola Profil` dengan panah `<<extend>>` mengarah dari `Logout` menuju `Kelola Profil`). Pemodelan ini mencerminkan alur interaksi nyata pada aplikasi Savers, di mana pengguna membuka halaman **Profil** lalu secara opsional memilih aksi **Keluar** (*Extension Point: Aksi Keluar Akun*), sehingga tidak mengaitkan `Logout` secara keliru ke `Login`.
* **Pemisahan Mekanisme Internal:** *Verifikasi Sesi JWT*, *Verifikasi Role PRO*, *Auto Refresh Token*, dan *Rekonsiliasi Saldo Target Atomik* tidak digambarkan sebagai use case tersendiri karena merupakan mekanisme keamanan, otorisasi, dan integritas transaksional internal backend (didokumentasikan pada Bab 3.1, Bab 3.5, dan Bab 5.3), bukan tujuan interaksi langsung pengguna.
* **Relasi `<<include>>` (Wajib):** `Ekspor Laporan CSV` dan `Ekspor Laporan PDF` wajib meng-`<<include>>` **`Buat Snapshot Laporan`**.
* **Relasi `<<extend>>` (Opsional / Kondisional):**
  * `Baca Cache Offline` → `Lihat Dashboard` (saat perangkat offline).
  * `Simulasi Perubahan Paket (STANDARD ↔ PRO)` → `Kelola Profil` (opsional saat pengguna mengubah paket simulasi).
  * `Logout` → `Kelola Profil` (opsional saat pengguna memilih aksi Keluar pada halaman Profil).
  * `Penolakan Operasi saat Batas 3 Target Tercapai` → `Kelola Target Tabungan` (terpicu secara kondisional hanya ketika pengguna `STANDARD` melakukan Create target atau re-aktivasi `PAUSED → ACTIVE` saat batas 3 target `ACTIVE` telah tercapai).
  * `Catat Setoran dari Jadwal (Konfirmasi Manual)` → `Kelola Rencana Setoran Berkala` (opsional, tetap memerlukan konfirmasi transaksi).
  * `Tampilkan Peringatan Ambang Anggaran` → `Kelola Anggaran Bulanan` (saat realisasi mencapai ambang `alert_rules`).

### 2.9 Use Case Specification

#### Tabel 2.1 — Spesifikasi `UC-01` Register Akun
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-01` |
| **Use Case Name** | Register Akun |
| **Actor** | Pengguna (aktor umum) |
| **Preconditions** | Perangkat terhubung internet dan layanan backend Savers tersedia. |
| **Main Flow** | 1. Pengguna membuka layar Register. 2. Pengguna mengisi nama lengkap, email, kata sandi (≥8 karakter), dan konfirmasi kata sandi. 3. Aplikasi memvalidasi input dan mengirim `POST /api/auth/register`. 4. Backend memverifikasi keunikan email, melakukan hash kata sandi dengan `bcrypt`, menyimpan akun dengan role default `STANDARD`, dan menerbitkan pasangan token. 5. Aplikasi mengenkripsi (AES-256-GCM) serta menyimpan token ke DataStore dan mengarahkan ke Dashboard. |
| **Alternative Flow** | A1. Format email tidak valid, kata sandi < 8 karakter, atau **konfirmasi kata sandi tidak cocok dengan kata sandi** → pesan validasi *inline* muncul pada form tanpa mengirim request (dan ditolak `400`/`422` bila dikirim langsung ke API). A2. Email sudah terdaftar → backend mengembalikan `409 Conflict` dan aplikasi menampilkan notifikasi error. |
| **Postconditions** | Akun baru tersimpan pada tabel `users` (role `STANDARD`), hash `SHA-256` refresh token tersimpan pada `refresh_tokens`, dan pengguna masuk ke sesi aktif. |
| **Business Rules** | Role default akun baru adalah `STANDARD`; email bersifat unik dan `read-only` setelah terdaftar. |

#### Tabel 2.2 — Spesifikasi `UC-02` Login
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-02` |
| **Use Case Name** | Login |
| **Actor** | Pengguna (aktor umum yang telah memiliki akun terdaftar) |
| **Preconditions** | Pengguna memiliki akun aktif di sistem dan perangkat terhubung internet. |
| **Main Flow** | 1. Pengguna membuka layar Login dan memasukkan email serta kata sandi. 2. Aplikasi mengirim `POST /api/auth/login`. 3. Backend memverifikasi hash `bcrypt` kata sandi dan status `is_active`. 4. Backend menerbitkan `access_token` (JWT, TTL 15 menit) dan `refresh_token` (TTL 7 hari, hash `SHA-256` disimpan di DB). 5. Aplikasi mengenkripsi dan menyimpan token ke DataStore lalu merender UI sesuai role (`STANDARD`/`PRO`). |
| **Alternative Flow** | A1. Kredensial salah atau akun nonaktif → backend mengembalikan `401 Unauthorized`. A2. Percobaan melampaui batas rate limit → backend mengembalikan `429 Too Many Requests`. |
| **Postconditions** | Sesi autentikasi aktif terbentuk dan token tersimpan aman pada perangkat. |
| **Business Rules** | Payload JWT memuat `user_id` dan `role`; kata sandi tidak pernah disimpan atau dikirim kembali dalam bentuk plaintext. |

#### Tabel 2.3 — Spesifikasi `UC-03` Logout
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-03` |
| **Use Case Name** | Logout |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dan berada pada halaman Profil (`UC-05`, *Extension Point: Aksi Keluar Akun*). |
| **Main Flow** | 1. Pengguna menekan tombol Keluar pada halaman Profil. 2. Aplikasi menampilkan dialog konfirmasi. 3. Setelah dikonfirmasi, aplikasi mengirim `POST /api/auth/logout` membawa nilai `refresh_token` asli. 4. Backend mencocokkan hash `SHA-256`-nya dan menandai `revoked_at = NOW()` pada `refresh_tokens`. 5. Aplikasi menghapus `access_token`, `refresh_token`, dan cache sesi aktif lokal lalu mengarahkan ke layar Login. |
| **Alternative Flow** | A1. Pengguna membatalkan dialog konfirmasi → tetap berada di halaman Profil dan sesi tetap aktif. A2. Perangkat offline / koneksi gagal saat logout → aplikasi langsung menghapus token & cache dari sesi aktif lokal lalu mengarahkan ke layar Login, sementara salinan sementara `refresh_token` asli disimpan terenkripsi (AES-256-GCM) di `pending_revocations` untuk dicabut otomatis melalui `WorkManager` (`NetworkType.CONNECTED`, *exponential backoff*) sesuai aturan penghentian pada `FR-AUTH-4`. |
| **Postconditions** | Sesi aktif lokal langsung terhapus; token di server tercabut seketika saat online atau dicabut tertunda begitu koneksi pulih, diikuti penghapusan permanen antrean `pending_revocations`. |
| **Business Rules** | Refresh token yang telah dicabut (`revoked_at IS NOT NULL`) tidak dapat dipakai kembali; salinan sementara pada `pending_revocations` hanya digunakan untuk permintaan pencabutan ke server. |

#### Tabel 2.4 — Spesifikasi `UC-04` Lihat Dashboard
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-04` |
| **Use Case Name** | Lihat Dashboard |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif. |
| **Main Flow** | 1. Pengguna membuka tab Beranda. 2. Aplikasi mengirim `GET /api/dashboard`. 3. Backend menghitung Total Tabungan Terkumpul (`Σ saving_targets.current_amount`), Pemasukan Umum, Pengeluaran Umum, Arus Kas Bersih, dan Target Prioritas (ditambah Ringkasan Anggaran & Pengingat Berkala untuk `PRO`). 4. Aplikasi mengenkripsi snapshot cache JSON (AES-256-GCM) ke penyimpanan privat dan merender UI sesuai role. |
| **Alternative Flow** | A1 (`<<extend>>` Baca Cache Offline). Perangkat offline → aplikasi mendekripsi dan membaca cache JSON terakhir lalu menampilkan banner *Mode Offline (Baca-Saja)*. A2. Offline tanpa cache → menampilkan empty state offline. |
| **Postconditions** | Ringkasan finansial tampil sesuai role dan cache offline terenkripsi diperbarui (saat online). |
| **Business Rules** | Total tabungan pada Dashboard wajib selalu identik dengan `Σ saving_targets.current_amount` dan `Σ amount` transaksi `DEPOSIT`, terpisah dari pemasukan/pengeluaran umum. |

#### Tabel 2.5 — Spesifikasi `UC-05` Kelola Profil & Simulasi Perubahan Paket
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-05` |
| **Use Case Name** | Kelola Profil (& Simulasi Perubahan Paket) |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif. Koneksi internet diperlukan untuk mengambil dan memperbarui data profil serta melakukan simulasi perubahan paket; aksi `Logout` (`UC-03`) tetap dapat dilakukan dalam kondisi offline. |
| **Main Flow** | 1. Pengguna membuka tab Profil (`GET /api/profile` saat online). 2. Pengguna mengubah nama (`name`) atau field dinamis `preferences` (`JSONB`) lalu menekan Simpan (`PATCH /api/profile`). 3. Backend memvalidasi dan menyimpan perubahan pada tabel `users`. 4. Aplikasi memperbarui tampilan profil. |
| **Alternative Flow** | A1 (`<<extend>>` Simulasi Perubahan Paket). Pengguna menekan tombol *Simulasi Upgrade ke PRO / Kembali ke STANDARD* (saat online) → aplikasi mengirim `POST /api/auth/switch-plan` → backend mengubah `users.role`, mencabut token lama, dan menerbitkan pasangan JWT baru → UI Compose langsung membuka/mengunci fitur `PRO` tanpa logout. A2 (`<<extend>>` Logout → `UC-03`). Pengguna menekan tombol *Keluar* pada halaman Profil (*Extension Point: Aksi Keluar Akun*, baik online maupun offline) dan mengonfirmasi dialog → alur diperluas ke `UC-03`. A3. Perangkat offline saat membuka Profil → identitas sesi lokal tetap ditampilkan dengan indikator offline, tombol Simpan Profil & Simulasi Paket dinonaktifkan sementara, namun tombol **Keluar (`Logout`)** tetap aktif. |
| **Postconditions** | Data profil/preferensi atau peran akun (`STANDARD` ↔ `PRO`) tersimpan persisten di PostgreSQL (saat online), atau sesi berakhir melalui `UC-03` apabila pengguna memilih Logout. |
| **Business Rules** | Alamat `email` bersifat *read-only* dan tidak dapat diubah; perubahan role wajib diproses backend dan menerbitkan JWT baru. |

#### Tabel 2.6 — Spesifikasi `UC-06` Kelola Kategori (CRUDS)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-06` |
| **Use Case Name** | Kelola Kategori (CRUDS) |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dan perangkat terhubung internet (seluruh operasi Read, Search, Create, Update, dan Delete kategori membutuhkan REST API tanpa cache lokal). |
| **Main Flow** | 1. Pengguna membuka halaman Kategori (`GET /api/categories`). 2. Pengguna dapat mencari/memfilter (`?q=&type=`), menambah kategori pribadi (`POST`), mengubah kategori pribadi (`PUT`), atau menghapus kategori pribadi (`DELETE`) beserta metadata dinamis `JSONB`. |
| **Alternative Flow** | A1. Mencoba ubah/hapus kategori bawaan (`user_id IS NULL`) atau kategori milik user lain → backend menolak `403 Forbidden`. A2. Menghapus kategori yang masih direferensikan oleh transaksi, target, atau anggaran **apa pun** → backend menolak `409 Conflict` (`ON DELETE RESTRICT`). A3. Perangkat offline saat Read/Search → aplikasi menampilkan *offline state* beserta tombol *Coba Lagi*. |
| **Postconditions** | Data kategori pribadi tersinkronisasi pada tabel `categories`. |
| **Business Rules** | Kategori bawaan bersifat baca-saja untuk semua akun; validasi ownership berlaku pada seluruh akses Read/Update/Delete/Search. |

#### Tabel 2.7 — Spesifikasi `UC-07` Kelola Target Tabungan (CRUDS)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-07` |
| **Use Case Name** | Kelola Target Tabungan (CRUDS) |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif, perangkat terhubung internet (untuk seluruh operasi Read, Search, Create, Update, dan Delete), serta tersedia kategori bertipe `SAVING`. |
| **Main Flow** | 1. Pengguna membuka tab Target (`GET /api/targets`). 2. Pengguna melakukan Search/Filter (`?q=&status=&category_id=`), Create target baru + `custom_fields` (`POST`), Update judul/nominal/tenggat/status/`custom_fields` (`PUT`), atau Delete target (`DELETE`). |
| **Alternative Flow** | A1 (`<<extend>>` Penolakan Operasi saat Batas 3 Target Tercapai). Akun `STANDARD` mencoba **Create target baru** ATAU **mengaktifkan kembali target dari `PAUSED` menjadi `ACTIVE`** ketika jumlah target berstatus `ACTIVE` (setelah penguncian baris `users` `FOR UPDATE`) sudah mencapai 3 → backend menolak `403 Forbidden` dan UI menampilkan dialog informasi upgrade `PRO`. A2. Mencoba menghapus target yang masih memiliki transaksi `DEPOSIT` → backend menolak `409 Conflict` (`ON DELETE RESTRICT`) dan menyarankan status `PAUSED`. A3. Menghapus target yang **tidak memiliki** transaksi `DEPOSIT` → berhasil dihapus dan seluruh `recurring_plans` terkait ikut terhapus (`ON DELETE CASCADE`). A4. Perangkat offline saat Read/Search → tampil *offline state* informatif. |
| **Postconditions** | Data target tabungan tersimpan pada `saving_targets` dengan status dan progres konsisten tanpa celah pelanggaran batas target aktif. |
| **Business Rules** | Saldo awal `current_amount = 0.00` dan bersifat *read-only* terhadap input form; hanya target berstatus `ACTIVE` yang dapat menerima setoran `DEPOSIT` baru/masuk; saat saldo mencapai `target_amount` status otomatis menjadi `COMPLETED`, sedangkan jika saldo target `COMPLETED` turun di bawah `target_amount` status **otomatis menjadi `PAUSED`** (sehingga re-aktivasi ke `ACTIVE` wajib melewati validasi batas 3 target aktif `STANDARD`). |

#### Tabel 2.8 — Spesifikasi `UC-08` Kelola Transaksi & Setoran (CRUDS)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-08` |
| **Use Case Name** | Kelola Transaksi & Setoran (CRUDS) |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif, perangkat terhubung internet (untuk seluruh operasi Read, Search, Create, Update, dan Delete), serta tersedia kategori valid (dan target berstatus `ACTIVE` bila mencatat/memindahkan `DEPOSIT` masuk). |
| **Main Flow** | 1. Pengguna membuka tab Transaksi (`GET /api/transactions`). 2. Pengguna melakukan Search/Filter (`?q=&type=&from=&to=`), Create transaksi (`POST`), Update transaksi (`PUT`), atau Delete transaksi (`DELETE`) beserta `extra_attributes` (`JSONB`). 3. Untuk transaksi `DEPOSIT`, backend secara internal menjalankan SQL Transaction atomik (`BEGIN ... SELECT FOR UPDATE ... COMMIT`) untuk merekonsiliasi `saving_targets.current_amount` dan mengevaluasi status target (`FR-TGT-6`); bila gagal dilakukan `ROLLBACK` penuh. |
| **Alternative Flow** | A1. Mencoba mengakses atau mereferensikan `id`, `category_id`, atau `target_id` milik pengguna lain → ditolak `403 Forbidden` / `404 Not Found`. A2. Tipe kategori (`categories.type`) tidak selaras dengan tipe transaksi (`transactions.type`) baik pada Create maupun Update → ditolak `400 Bad Request` / `422 Unprocessable Entity`. A3. Mencoba mencatat `DEPOSIT` baru atau memindahkan `DEPOSIT` masuk ke target yang berstatus `PAUSED` atau `COMPLETED` → ditolak `409 Conflict` / `422 Unprocessable Entity`. A4. Perangkat offline saat Read/Search → tampil *offline state* informatif. |
| **Postconditions** | Transaksi tercatat di `transactions`, `saving_targets.current_amount` konsisten 100% dengan akumulasi `DEPOSIT`, dan target `COMPLETED` yang saldonya turun di bawah `target_amount` otomatis berubah menjadi `PAUSED`. |
| **Business Rules** | Nominal wajib > 0; `DEPOSIT` wajib memiliki `target_id` milik sendiri (dan berstatus `ACTIVE` untuk setoran masuk); `INCOME`/`EXPENSE` wajib memiliki `target_id = NULL`; tipe kategori wajib selaras (`DEPOSIT ↔ SAVING`, `INCOME ↔ INCOME`, `EXPENSE ↔ EXPENSE`). |

#### Tabel 2.9 — Spesifikasi `UC-09` Kelola Arsip File Lokal (Baca & Hapus)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-09` |
| **Use Case Name** | Kelola Arsip File Lokal (Baca & Hapus) |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif; direktori privat `Context.filesDir/reports/` tersedia. |
| **Main Flow** | 1. Pengguna membuka daftar Arsip File Tersimpan di halaman Laporan. 2. Aplikasi memindai berkas PDF/CSV di penyimpanan lokal privat dan menampilkan nama, ukuran, dan waktu pembuatan. 3. Pengguna menekan **Baca** untuk preview in-app (tabel CSV / `PdfRenderer` PDF), atau **Hapus** (dengan konfirmasi) untuk menghapus berkas. |
| **Alternative Flow** | A1. Belum ada berkas tersimpan → tampil empty state. A2. Berkas rusak/tidak valid → tampil pesan error informatif tanpa crash. |
| **Postconditions** | Isi berkas ditampilkan in-app atau berkas terhapus dari penyimpanan lokal. |
| **Business Rules** | Pembacaan arsip lama dapat dilakukan kapan saja (termasuk offline) tanpa harus mengekspor ulang. |

#### Tabel 2.10 — Spesifikasi `UC-10` Ekspor Laporan CSV
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-10` |
| **Use Case Name** | Ekspor Laporan CSV |
| **Actor** | Pengguna `STANDARD`, Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dan perangkat terhubung internet. |
| **Main Flow** | 1. Pengguna memilih rentang tanggal dan menekan **Ekspor CSV**. 2. Aplikasi mengambil snapshot laporan (`GET /api/reports/summary?from=&to=`). 3. Pada `Dispatchers.IO`, aplikasi memformat data ke `.csv` dan menyimpannya ke `Context.filesDir/reports/`. 4. Daftar arsip lokal diperbarui. |
| **Alternative Flow** | A1. Rentang tanggal tidak valid (`from > to`) → validasi form menolak sebelum request. A2. Pengguna memilih bagikan/salin ke `Downloads` → menggunakan `FileProvider` atau `MediaStore`/SAF. |
| **Postconditions** | Berkas `.csv` tersimpan di penyimpanan lokal privat dan langsung tersedia pada Arsip File Lokal. |
| **Business Rules** | Tersedia untuk seluruh peran (`STANDARD` & `PRO`); tidak memerlukan izin storage legacy Android. |

#### Tabel 2.11 — Spesifikasi `UC-11` Ekspor Laporan PDF (`PRO`)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-11` |
| **Use Case Name** | Ekspor Laporan PDF (`PRO`) |
| **Actor** | Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dengan role `PRO` dan perangkat terhubung internet. |
| **Main Flow** | 1. Pengguna `PRO` memilih rentang tanggal dan menekan **Ekspor PDF**. 2. Backend memverifikasi role `PRO` lalu mengirim snapshot laporan. 3. Aplikasi merender dokumen `.pdf` menggunakan `PdfDocument` pada `Dispatchers.IO` dan menyimpannya ke `Context.filesDir/reports/`. |
| **Alternative Flow** | A1. Akun `STANDARD` menekan tombol PDF → UI menampilkan dialog kunci `PRO`; pemanggilan langsung ke endpoint PDF ditolak `403 Forbidden`. |
| **Postconditions** | Berkas `.pdf` tersimpan lokal dan dapat dibaca ulang via `UC-09` atau dibagikan via `FileProvider`. |
| **Business Rules** | Eksklusif untuk pengguna ber-role `PRO`. |

#### Tabel 2.12 — Spesifikasi `UC-12` Kelola Rencana Setoran Berkala (`PRO`)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-12` |
| **Use Case Name** | Kelola Rencana Setoran Berkala (`PRO`) |
| **Actor** | Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dengan role `PRO`, perangkat terhubung internet (untuk seluruh operasi Read/Search/C/U/D), dan tersedia minimal 1 target tabungan milik sendiri. |
| **Main Flow** | 1. Pengguna `PRO` membuka tab Perencanaan → Rencana Berkala. 2. Pengguna melakukan CRUDS jadwal setoran rutin (`DAILY`/`WEEKLY`/`MONTHLY`) beserta `schedule_config` (`JSONB`) melalui `/api/recurring-plans`. 3. Aplikasi menjadwalkan pengingat notifikasi lokal Android pada jam pengingat terdefinisi (default `08:00` zona waktu lokal perangkat / `Asia/Jakarta`). |
| **Alternative Flow** | A1 (`<<extend>>` Catat Setoran dari Jadwal). Pengguna menekan *Catat Setoran* pada kartu jadwal → aplikasi membuka form Transaksi `DEPOSIT` yang terisi awal (nominal & target); **transaksi dan penambahan saldo hanya terjadi setelah pengguna mengonfirmasi Simpan Transaksi secara eksplisit**, lalu `next_run_date` dimajukan ke periode berikutnya. A2. Jadwal terlewat (`next_run_date < CURRENT_DATE`) → tampil indikator *Jadwal Terlewat* tanpa notifikasi beruntun dan `next_run_date` dimajukan ke jadwal valid pertama `>= CURRENT_DATE` saat diperbarui. A3. Akun `STANDARD` → UI terkunci `PRO` & backend `403 Forbidden`. |
| **Postconditions** | Jadwal tersimpan di `recurring_plans` dan pengingat lokal disinkronkan. |
| **Business Rules** | Pengingat lokal tidak pernah menambah saldo target secara otomatis; `target_id` wajib milik pengguna yang sama. |

#### Tabel 2.13 — Spesifikasi `UC-13` Kelola Anggaran Bulanan (`PRO`)
| Komponen | Isi |
| --- | --- |
| **Use Case ID** | `UC-13` |
| **Use Case Name** | Kelola Anggaran Bulanan (`PRO`) |
| **Actor** | Pengguna `PRO` |
| **Preconditions** | Pengguna memiliki sesi autentikasi aktif dengan role `PRO`, perangkat terhubung internet (untuk seluruh operasi Read/Search/C/U/D), dan tersedia kategori bertipe `EXPENSE`. |
| **Main Flow** | 1. Pengguna `PRO` membuka tab Perencanaan → Anggaran Bulanan. 2. Pengguna melakukan CRUDS batas anggaran pengeluaran per kategori & periode bulan/tahun beserta `alert_rules` (`{"warning_percent":80,"critical_percent":100}`) melalui `/api/budgets`. 3. Backend memvalidasi `0 <= warning_percent < critical_percent <= 100` serta menghitung realisasi pengeluaran bulan terkait dan status peringatan. |
| **Alternative Flow** | A1 (`<<extend>>` Tampilkan Peringatan Ambang Anggaran). Persentase pemakaian mencapai `warning_percent` atau `critical_percent` → UI menampilkan indikator peringatan. A2. Duplikasi kategori pada bulan & tahun sama → backend menolak `409 Conflict`. A3. Nilai `alert_rules` di luar `0–100` atau `warning_percent >= critical_percent` → ditolak `400`/`422`. A4. Akun `STANDARD` → UI terkunci `PRO` & backend `403 Forbidden`. |
| **Postconditions** | Anggaran tersimpan pada `monthly_budgets` dan progres realisasi tampil akurat. |
| **Business Rules** | Hanya berlaku untuk kategori bertipe `EXPENSE`; kombinasi `(user_id, category_id, period_month, period_year)` wajib unik; struktur `alert_rules` wajib memakai kunci `warning_percent` dan `critical_percent`. |

---

## 3 System Features

### 3.1 Autentikasi, Sesi JWT & Otorisasi Peran
#### 3.1.1 Description and Priority
Mengelola registrasi akun, login, logout, mekanisme internal perpanjangan sesi otomatis dengan **rotasi refresh token**, serta pembedaan hak akses berbasis peran (`STANDARD` dan `PRO`) termasuk simulasi perubahan paket secara instan.  
**Prioritas:** Must (High — Benefit: 9, Penalty: 9, Cost: 5, Risk: 4).

#### 3.1.2 Stimulus/Response Sequences
1. Pengguna mengisi form Register dan menekan Daftar → Sistem memvalidasi input, membuat akun role default `STANDARD` (kata sandi di-hash `bcrypt`), menyimpan hash `SHA-256` refresh token, dan mengarahkan ke Dashboard.
2. Pengguna mengisi form Login → Sistem memverifikasi `bcrypt`, menerbitkan JWT `access_token` (15 menit) & `refresh_token` (7 hari), mengenkripsi serta menyimpannya ke DataStore (AES-256-GCM + Android Keystore), lalu merender UI sesuai role.
3. *(Mekanisme Internal Autentikasi)* Saat API mengembalikan `401 Unauthorized` akibat `access_token` kedaluwarsa → *OkHttp Authenticator* memanggil `POST /api/auth/refresh`; backend mencocokkan hash `SHA-256` refresh token, mencabut token lama (`revoked_at = NOW()`), menerbitkan pasangan token baru (*Refresh Token Rotation*), lalu mengulang request awal secara otomatis.
4. Pengguna menekan Logout pada halaman Profil → Bila online, backend mencocokkan hash `SHA-256` dari `refresh_token` yang dikirim lalu menandai `revoked_at = NOW()` dan aplikasi menghapus sesi aktif lokal; bila offline, token dihapus seketika dari sesi aktif lokal sementara salinan sementara nilai `refresh_token` asli disimpan terenkripsi (AES-256-GCM) pada antrean `pending_revocations` untuk dikirim otomatis oleh `WorkManager` ke `POST /api/auth/logout` saat perangkat kembali online, lalu dihapus permanen dari antrean.
5. Pengguna menekan Simulasi Perubahan Paket (`STANDARD` ↔ `PRO`) di Profil → Backend memperbarui `users.role`, mencabut token lama, dan menerbitkan JWT baru sehingga UI Compose langsung berubah tanpa logout.

#### 3.1.3 Functional Requirements
* **FR-AUTH-1 (Register & Penerbitan Sesi Awal):** Sistem harus menyediakan registrasi akun dengan validasi format email, kata sandi minimal 8 karakter, **kecocokan konfirmasi kata sandi (`password == confirm_password`)**, keunikan email (`409 Conflict`), hashing kata sandi menggunakan **`bcrypt` (cost factor 12)**, dan penetapan role default `STANDARD`. Setelah akun berhasil dibuat, **backend langsung menerbitkan pasangan `access_token` (JWT, TTL 15 menit) dan `refresh_token` kriptografis 256-bit (TTL 7 hari, disimpan sebagai hash `SHA-256` di `refresh_tokens`)** sehingga pengguna langsung masuk ke sesi aktif pada Dashboard (selaras dengan `UC-01`).
* **FR-AUTH-2 (Login):** Sistem harus memverifikasi hash `bcrypt` dan status `is_active`, lalu menerbitkan `access_token` (JWT, TTL 15 menit) serta `refresh_token` kriptografis 256-bit (TTL 7 hari) yang disimpan pada `refresh_tokens` dalam bentuk hash **`SHA-256`**.
* **FR-AUTH-3 (Mekanisme Internal & Rotasi Refresh Token):** Sistem harus menyediakan endpoint `POST /api/auth/refresh` dengan kebijakan **Refresh Token Rotation**: setiap pembaruan yang berhasil wajib mencabut token lama (`revoked_at = NOW()`) dan menerbitkan pasangan token baru. Apabila refresh token yang sudah dicabut digunakan kembali (*replay attack detection*), backend menerapkan **kebijakan keamanan *fail-closed* yang disengaja untuk mencabut seluruh sesi aktif pengguna tersebut di semua perangkat** (`UPDATE refresh_tokens SET revoked_at = NOW() WHERE user_id = $1 AND revoked_at IS NULL`) dan mengembalikan `401 Unauthorized` guna memutus potensi pembajakan akun.
* **FR-AUTH-4 (Logout Online, Logout Offline, Kebijakan Retry & Pencabutan Tertunda):**
  * **Saat Online:** Aplikasi mengirim `POST /api/auth/logout` membawa nilai `refresh_token` asli, backend menghitung hash `SHA-256`-nya dan langsung menandai `revoked_at = NOW()` pada baris `refresh_tokens` terkait, lalu aplikasi menghapus `access_token`, `refresh_token`, dan cache sesi aktif lokal.
  * **Saat Offline (Penanganan Risiko & *Deferred Revocation*):** Logout saat offline **langsung mengakhiri sesi aktif pengguna pada perangkat** (menghapus `access_token`, `refresh_token`, dan cache sesi aktif dari penyimpanan sesi aktif serta mengarahkan pengguna ke layar Login). Agar pencabutan tetap kompatibel dengan kontrak `POST /api/auth/logout` (yang membutuhkan nilai `refresh_token` asli untuk dicocokkan terhadap `refresh_tokens.token_hash` di server), aplikasi menyimpan **salinan sementara nilai `refresh_token` asli (bukan sekadar hash `SHA-256`)** yang dienkripsi menggunakan **AES-256-GCM (kunci Android Keystore)** di dalam antrean terisolasi **`pending_revocations`**, lalu menjadwalkan **`WorkManager` (`NetworkType.CONNECTED`, `BackoffPolicy.EXPONENTIAL` dengan jeda awal 30 detik)**. Salinan pada `pending_revocations` dilarang digunakan untuk memulihkan sesi aktif.
  * **Perilaku Kegagalan Berulang & *Terminal Cleanup* `WorkManager`:** Apabila pengiriman `POST /api/auth/logout` oleh `WorkManager` gagal akibat gangguan sementara (koneksi terputus kembali, timeout, atau respons server `5xx` / `429`), worker mengembalikan `Result.retry()` agar dijadwalkan ulang secara bertahap oleh Android. Untuk mencegah antrean abadi (*infinite retry*), entri pada `pending_revocations` **wajib segera dihapus permanen** dan worker mengembalikan `Result.success()` apabila salah satu kondisi akhir berikut terpenuhi: (1) server merespons `200 OK` (berhasil dicabut), (2) server merespons `400` / `401` / `404` (token sudah tercabut sebelumnya atau tidak lagi dikenal server), atau (3) waktu saat ini telah melewati `expires_at` (7 hari sejak penerbitan sehingga token otomatis kedaluwarsa dan tidak berlaku lagi di sisi server).
  * **Risiko Residual:** Sebelum perangkat kembali online (atau bila aplikasi langsung dihapus saat offline), risiko akses tidak sah dibatasi oleh TTL singkat `access_token` (15 menit), batas `expires_at` refresh token (7 hari), serta kebijakan *Refresh Token Rotation* & *fail-closed replay detection* (`FR-AUTH-3`).
* **FR-AUTH-5 (RBAC):** Sistem menerapkan RBAC untuk role `STANDARD` dan `PRO` baik pada tampilan Jetpack Compose (*Role-based UI*) maupun middleware otorisasi backend (`403 Forbidden`).
* **FR-AUTH-6 (Simulasi Perubahan Paket):** Endpoint `POST /api/auth/switch-plan` mengubah `users.role` (`STANDARD` ↔ `PRO`) di PostgreSQL, mencabut refresh token lama, dan menerbitkan pasangan JWT baru.

#### 3.1.4 Flowchart & Activity Diagram per Operasi
![Gambar 3.1.1 Flowchart Autentikasi, Sesi JWT & Otorisasi](diagrams/flow_3_1_auth.png)

![Gambar 3.1.2 Activity Diagram Registrasi Akun](diagrams/act_3_1_1_registrasi.png)

![Gambar 3.1.3 Activity Diagram Login & Penerbitan JWT](diagrams/act_3_1_2_login.png)

![Gambar 3.1.4 Activity Diagram Mekanisme Internal Auto Refresh & Rotasi Token](diagrams/act_3_1_3_refresh_token.png)

![Gambar 3.1.5 Activity Diagram Logout & Pencabutan Token](diagrams/act_3_1_4_logout.png)

![Gambar 3.1.6 Activity Diagram Simulasi Perubahan Paket (STANDARD <-> PRO)](diagrams/act_3_1_5_switch_plan.png)

---

### 3.2 Dashboard Ringkasan Finansial & Profil Pengguna
#### 3.2.1 Description and Priority
Menampilkan ringkasan finansial yang konsisten dengan transaksi `DEPOSIT` dan target tabungan, status anggaran (`PRO`), fallback cache offline terenkripsi, serta pengelolaan profil dan preferensi dinamis (`JSONB`).  
**Prioritas:** Must (High — Benefit: 8, Penalty: 7, Cost: 4, Risk: 3).

#### 3.2.2 Stimulus/Response Sequences
1. Pengguna membuka tab Dashboard → Sistem mengambil ringkasan dari API dan menyimpannya ke cache JSON lokal terenkripsi (AES-256-GCM + Android Keystore); bila offline, menampilkan cache terakhir dengan banner *Mode Offline (Baca-Saja)*.
2. Pengguna membuka tab Profil → Sistem menampilkan nama, email (*read-only*), role aktif, dan preferensi dinamis.
3. Pengguna mengubah nama atau `preferences` dan menekan Simpan → Sistem memvalidasi dan memperbarui data pada `users`.

#### 3.2.3 Functional Requirements
* **FR-DASH-1 (Rumus Perhitungan & Konsistensi Saldo Dashboard):** Sistem wajib menghitung metrik dashboard dengan rumus eksak berikut dan menjamin kesamaan 100% antara `saving_targets.current_amount`, total transaksi `DEPOSIT`, dan total tabungan Dashboard:
  * **Total Tabungan Terkumpul** = `Σ saving_targets.current_amount` milik pengguna (dijamin sama dengan `Σ amount` seluruh transaksi bertipe `DEPOSIT` milik pengguna melalui invarian `DBR-BAL-1`).
  * **Total Pemasukan Umum (Bulan Berjalan)** = `Σ amount` transaksi bertipe `INCOME` pada bulan & tahun berjalan.
  * **Total Pengeluaran Umum (Bulan Berjalan)** = `Σ amount` transaksi bertipe `EXPENSE` pada bulan & tahun berjalan.
  * **Arus Kas Bersih Umum** = `Total Pemasukan Umum - Total Pengeluaran Umum`.
  * **Persentase Progres Target** = `min(100%, (current_amount / target_amount) × 100%)`.
* **FR-DASH-2 (Role-Based Dashboard):** Menampilkan ringkasan anggaran bulanan & pengingat berkala khusus bagi role `PRO`, sedangkan role `STANDARD` melihat kartu informasi fitur terkunci `PRO`.
* **FR-PROF-1 (Read Profil):** Pengguna dapat melihat nama, email, role aktif, dan `preferences` (`JSONB`) miliknya.
* **FR-PROF-2 (Update Profil — Email Read-Only):** Pengguna hanya dapat mengubah `name` dan `preferences` (`JSONB`). **Alamat `email` bersifat tetap (*read-only*) dan tidak dapat diubah** melalui API profil.

#### 3.2.4 Flowchart & Activity Diagram per Operasi
![Gambar 3.2.1 Flowchart Dashboard & Profil Pengguna](diagrams/flow_3_2_dashboard_profil.png)

![Gambar 3.2.2 Activity Diagram Lihat Dashboard & Fallback Cache Offline](diagrams/act_3_2_1_dashboard.png)

![Gambar 3.2.3 Activity Diagram Lihat Profil Pengguna](diagrams/act_3_2_2_profil_read.png)

![Gambar 3.2.4 Activity Diagram Update Profil & Preferensi Dinamis](diagrams/act_3_2_3_profil_update.png)

---

### 3.3 Manajemen Kategori (CRUDS)
#### 3.3.1 Description and Priority
Mengelola kategori bawaan sistem (baca-saja) dan kategori pribadi milik pengguna dengan operasi CRUDS penuh serta field dinamis `metadata`.  
**Prioritas:** Must (High — Benefit: 8, Penalty: 8, Cost: 4, Risk: 3).

#### 3.3.2 Stimulus/Response Sequences
1. Pengguna menambah kategori pribadi baru (nama, tipe, ikon, warna, `metadata` `JSONB`) → Sistem memvalidasi dan menyimpan ke PostgreSQL.
2. Pengguna melihat daftar kategori bawaan & pribadi, atau mencari/memfilter berdasarkan nama dan tipe.
3. Pengguna mengubah atau menghapus kategori pribadi → Backend memverifikasi kepemilikan dan integritas referensial (`ON DELETE RESTRICT`).

#### 3.3.3 Functional Requirements
* **FR-CAT-1 (Create):** Pengguna dapat membuat kategori pribadi dengan nama, tipe (`INCOME`, `EXPENSE`, `SAVING`), ikon, warna, dan `metadata` (`JSONB`).
* **FR-CAT-2 (Read — Online API):** Sistem menampilkan kategori bawaan (`user_id IS NULL`) dan kategori pribadi milik `req.user.id` saja melalui koneksi internet (menampilkan *offline state* saat offline karena tanpa cache lokal).
* **FR-CAT-3 (Update):** Pengguna hanya dapat memperbarui kategori miliknya sendiri; percobaan mengubah kategori bawaan atau milik pengguna lain ditolak `403 Forbidden`.
* **FR-CAT-4 (Delete — Selaras `ON DELETE RESTRICT`):** Penghapusan kategori pribadi **wajib ditolak (`409 Conflict`) apabila masih direferensikan oleh transaksi, target tabungan, maupun anggaran bulanan apa pun** (baik aktif, selesai, maupun dijeda), selaras 100% dengan constraint `ON DELETE RESTRICT`.
* **FR-CAT-5 (Search — Online API):** Pengguna dapat mencari kategori melalui koneksi internet berdasarkan nama (`ILIKE`) dan memfilter berdasarkan tipe kategori dalam cakupan kategori bawaan dan miliknya sendiri.

#### 3.3.4 Flowchart & Activity Diagram per Operasi (Create, Read, Update, Delete, Search)
![Gambar 3.3.1 Flowchart Manajemen Kategori (CRUDS)](diagrams/flow_3_3_kategori.png)

![Gambar 3.3.2 Activity Diagram Create Kategori Pribadi](diagrams/act_3_3_1_kategori_create.png)

![Gambar 3.3.3 Activity Diagram Read Daftar Kategori](diagrams/act_3_3_2_kategori_read.png)

![Gambar 3.3.4 Activity Diagram Update Kategori Pribadi](diagrams/act_3_3_3_kategori_update.png)

![Gambar 3.3.5 Activity Diagram Delete Kategori Pribadi](diagrams/act_3_3_4_kategori_delete.png)

![Gambar 3.3.6 Activity Diagram Search & Filter Kategori](diagrams/act_3_3_5_kategori_search.png)

---

### 3.4 Manajemen Target Tabungan (CRUDS)
#### 3.4.1 Description and Priority
Merencanakan dan memantau tujuan tabungan beserta nominal target, akumulasi saldo setoran (*read-only* terhadap edit manual), tenggat waktu, status otomatis, dan field dinamis `custom_fields` (`JSONB`).  
**Prioritas:** Must (High — Benefit: 9, Penalty: 9, Cost: 5, Risk: 4).

#### 3.4.2 Stimulus/Response Sequences
1. Pengguna membuat target tabungan + `custom_fields` → Backend memvalidasi nominal > 0, kepemilikan `category_id`, dan batas maks. 3 target `ACTIVE` bagi `STANDARD`.
2. Pengguna melihat progres, mengubah detail (termasuk aktivasi ulang `PAUSED → ACTIVE` yang juga mengecek batas 3 target `STANDARD`), mencari/memfilter, atau menghapus target.

#### 3.4.3 Functional Requirements
* **FR-TGT-1 (Create — Saldo Awal Wajib Nol & Kunci Konkurensi Batas 3 Target):** Pengguna dapat membuat target tabungan dengan validasi `target_amount > 0`, `category_id` milik sendiri atau bawaan bertipe `SAVING`, tenggat valid, dan `custom_fields` (`JSONB`). **Saldo awal `current_amount` wajib selalu ditetapkan sebesar `0.00` (`DEFAULT 0`) oleh server** (input saldo awal manual ditolak/diabaikan; dana awal wajib dicatat sebagai transaksi `DEPOSIT` melalui `FR-TRX-1`). Role `STANDARD` dibatasi maksimal **3 target berstatus `ACTIVE`** (role `PRO` tanpa batas). Untuk mencegah dua permintaan bersamaan (*race condition*) melampaui batas tersebut, pemeriksaan dan penyimpanan target baru wajib berjalan dalam SQL Transaction yang **mengunci baris pengguna pada tabel `users` (`SELECT id, role FROM users WHERE id = $1 FOR UPDATE`)** sebelum menghitung jumlah target `ACTIVE` saat ini (`403 Forbidden` bila sudah mencapai 3).
* **FR-TGT-2 (Read — Online API):** Menampilkan daftar dan detail target milik `req.user.id` melalui koneksi internet lengkap dengan persentase progres, sisa nominal (`max(0, target_amount - current_amount)`), dan `custom_fields` (tanpa cache lokal; menampilkan *offline state* saat offline).
* **FR-TGT-3 (Update — Kunci Konkurensi Re-aktivasi & Read-Only `current_amount`):** Pengguna dapat mengubah `title`, `target_amount` (> 0), `deadline`, `status` (`ACTIVE`/`PAUSED`), dan `custom_fields`.
  * **Invarian Saldo:** Kolom `current_amount` **bersifat *read-only* dan tidak dapat diubah secara langsung oleh pengguna** melalui endpoint update target (selalu diabaikan/ditolak jika dikirim); saldo hanya berubah melalui transaksi `DEPOSIT`.
  * **Validasi & Kunci Konkurensi Re-aktivasi (`STANDARD`):** Apabila pengguna `STANDARD` mengubah status target dari **`PAUSED` menjadi `ACTIVE`**, backend wajib menjalankan SQL Transaction dengan **penguncian baris `users` (`SELECT ... FOR UPDATE`)** dan menghitung jumlah target berstatus `ACTIVE` saat ini; apabila jumlahnya sudah mencapai 3, backend wajib menolak re-aktivasi dengan **`403 Forbidden`** sehingga batas 3 target `ACTIVE` tidak dapat dilewati oleh permintaan paralel.
* **FR-TGT-4 (Delete — Integritas `RESTRICT` & `CASCADE` Terdokumentasi):**
  * Target **yang masih memiliki satu atau lebih transaksi `DEPOSIT`** wajib ditolak penghapusannya (`409 Conflict`, selaras dengan `transactions.target_id ON DELETE RESTRICT`); pengguna diarahkan mengubah statusnya menjadi `PAUSED`.
  * Target **yang belum memiliki transaksi `DEPOSIT`** diperbolehkan dihapus, dan seluruh `recurring_plans` yang merujuk pada target tersebut **secara disengaja ikut terhapus otomatis (`ON DELETE CASCADE`)** agar tidak menyisakan jadwal pengingat yatim.
* **FR-TGT-5 (Search — Online API):** Pengguna dapat mencari target miliknya melalui koneksi internet berdasarkan judul dan memfilter berdasarkan status atau kategori.
* **FR-TGT-6 (Aturan Tegas Transisi Status Target & Penerimaan `DEPOSIT` Tanpa Celah Pelanggaran Batas `STANDARD`):**
  * **Saldo Mencapai Target (`current_amount >= target_amount`):** Saat pencatatan `DEPOSIT` baru (`FR-TRX-1`), penambahan/perpindahan `DEPOSIT` masuk (`FR-TRX-3`), atau penurunan `target_amount` (`FR-TGT-3`) menyebabkan `current_amount >= target_amount`, status target otomatis berubah menjadi **`COMPLETED`**.
  * **Saldo Target `COMPLETED` Turun di Bawah Target (`COMPLETED → PAUSED`):** Apabila penghapusan transaksi `DEPOSIT` (`FR-TRX-4`), penurunan nominal `DEPOSIT`, perubahan tipe `DEPOSIT → INCOME/EXPENSE`, perpindahan `DEPOSIT` keluar (`FR-TRX-3`), atau kenaikan `target_amount` (`FR-TGT-3`) menyebabkan `current_amount < target_amount` pada target yang sebelumnya berstatus **`COMPLETED`**, sistem **wajib mengubah status target tersebut secara otomatis menjadi `PAUSED` (bukan `ACTIVE`)** di dalam transaksi SQL yang sama. Dengan demikian, target tidak pernah kembali menjadi `ACTIVE` secara otomatis tanpa validasi; apabila pengguna ingin mengaktifkannya kembali (`PAUSED → ACTIVE`), pengguna melakukan re-aktivasi melalui `FR-TGT-3` yang wajib melewati pemeriksaan batas maksimal 3 target `ACTIVE` bagi akun `STANDARD`.
  * **Aturan Penerimaan Transaksi `DEPOSIT` Berdasarkan Status Target:** Hanya target berstatus **`ACTIVE`** yang diizinkan menerima transaksi `DEPOSIT` baru (`FR-TRX-1`) maupun perpindahan `DEPOSIT` masuk (`FR-TRX-3`); percobaan menyetor ke target berstatus **`PAUSED`** atau **`COMPLETED`** ditolak (`409 Conflict` / `422 Unprocessable Entity`). Sebaliknya, pengurangan atau penghapusan transaksi `DEPOSIT` lama yang sudah tercatat pada target `PAUSED` atau `COMPLETED` tetap diizinkan demi akurasi koreksi riwayat transaksi.

#### 3.4.4 Flowchart & Activity Diagram per Operasi (Create, Read, Update, Delete, Search)
![Gambar 3.4.1 Flowchart Manajemen Target Tabungan (CRUDS)](diagrams/flow_3_4_target.png)

![Gambar 3.4.2 Activity Diagram Create Target Tabungan](diagrams/act_3_4_1_target_create.png)

![Gambar 3.4.3 Activity Diagram Read Daftar & Detail Target Tabungan](diagrams/act_3_4_2_target_read.png)

![Gambar 3.4.4 Activity Diagram Update Target Tabungan](diagrams/act_3_4_3_target_update.png)

![Gambar 3.4.5 Activity Diagram Delete Target Tabungan](diagrams/act_3_4_4_target_delete.png)

![Gambar 3.4.6 Activity Diagram Search & Filter Target Tabungan](diagrams/act_3_4_5_target_search.png)

---

### 3.5 Manajemen Transaksi & Setoran (CRUDS)
#### 3.5.1 Description and Priority
Mencatat dan mengelola seluruh arus kas pengguna (`DEPOSIT`, `INCOME`, `EXPENSE`) dengan operasi CRUDS penuh, validasi kepemilikan pada semua operasi, rekonsiliasi saldo target secara atomik, dan field dinamis `extra_attributes`.  
**Prioritas:** Must (High — Benefit: 9, Penalty: 9, Cost: 6, Risk: 5).

#### 3.5.2 Stimulus/Response Sequences
1. Pengguna mencatat transaksi baru + `extra_attributes` → Backend memvalidasi kepemilikan `category_id` & `target_id`, kesesuaian `categories.type` dengan `transactions.type`, menyimpan secara atomik (`BEGIN ... COMMIT`), dan menambah `current_amount` + mengevaluasi status target bila bertipe `DEPOSIT`.
2. Pengguna mengubah transaksi (termasuk mengubah tipe, mengganti kategori, atau memindahkan `DEPOSIT` dari Target A ke Target B) atau menghapus transaksi → Backend memvalidasi ulang kepemilikan & kesesuaian tipe kategori lalu merekonsiliasi saldo target terkait dalam satu SQL Transaction atomik (`ROLLBACK` penuh bila gagal).
3. Pengguna mencari transaksi miliknya berdasarkan catatan, tipe, kategori, atau rentang tanggal.

#### 3.5.3 Functional Requirements
* **FR-TRX-1 (Create, Kunci Baris `FOR UPDATE` & Validasi Status/Kategori):** Mencatat transaksi (`DEPOSIT`, `INCOME`, `EXPENSE`) dengan `amount > 0`, `transaction_date` (`TIMESTAMPTZ`), `category_id` valid (bawaan atau milik sendiri), `target_id` milik sendiri (wajib bila `DEPOSIT`, wajib `NULL` bila `INCOME`/`EXPENSE`), dan `extra_attributes` (`JSONB`). **Backend wajib memvalidasi kesesuaian `categories.type` terhadap `transactions.type`** (`DEPOSIT ↔ SAVING`, `INCOME ↔ INCOME`, `EXPENSE ↔ EXPENSE`; ditolak `400`/`422` bila tidak sesuai). Pada tipe `DEPOSIT`, backend wajib menjalankan SQL Transaction atomik (`BEGIN ... COMMIT`), **mengunci baris target tujuan (`SELECT ... FROM saving_targets WHERE id = $1 FOR UPDATE`) untuk mencegah *lost update***, memastikan target berstatus **`ACTIVE`** (`409`/`422` bila `PAUSED` atau `COMPLETED`), menambahkan `current_amount`, dan mengevaluasi `FR-TGT-6` (`ACTIVE → COMPLETED` bila `current_amount >= target_amount`).
* **FR-TRX-2 (Read — Online API):** Menampilkan riwayat dan detail transaksi milik `req.user.id` melalui koneksi internet terurut dari `transaction_date` terbaru; percobaan membaca ID transaksi milik user lain ditolak `403 Forbidden` / `404 Not Found`.
* **FR-TRX-3 (Update, Kunci Seragam `FOR UPDATE` & Matriks Rekonsiliasi Saldo Atomik 5 Kondisi):** Pengguna dapat mengubah nominal, catatan, kategori, tipe, target tujuan, atau `extra_attributes` transaksi miliknya. Pada setiap operasi Update, **backend wajib memvalidasi ulang kepemilikan serta kesesuaian `categories.type` terhadap `transactions.type` yang baru (`DEPOSIT ↔ SAVING`, `INCOME ↔ INCOME`, `EXPENSE ↔ EXPENSE`; ditolak `400`/`422` bila tidak selaras)** dan mengeksekusi seluruh mutasi di dalam **satu SQL Transaction atomik (`BEGIN ... COMMIT`, dengan penguncian baris `SELECT ... FOR UPDATE` pada seluruh target terdampak agar bebas *lost update* serta `ROLLBACK` penuh apabila langkah mana pun gagal)** sesuai 5 kondisi berikut:

| Kasus Transisi (Tipe Lama → Tipe Baru) | Aksi pada Target Lama (Target A) | Aksi pada Target Baru (Target B) | Evaluasi Status (`FR-TGT-6`) |
| --- | --- | --- | --- |
| **1. `DEPOSIT` → `DEPOSIT`** *(`target_id` tetap sama: Target A == Target B)* | **Satu kali kunci tunggal (`SELECT ... FOR UPDATE` pada Target A)**; bila `amount_baru > amount_lama` pastikan status Target A `ACTIVE`; lakukan **satu kali mutasi selisih bersih** `current_amount + (amount_baru - amount_lama)` (validasi hasil ≥ `0`; **tanpa** kunci/mutasi ganda) | *(Baris target yang sama dengan Target A; tidak dikunci/dimutasi ulang)* | Saldo ≥ target → `COMPLETED`; jika `COMPLETED` turun < target → **`PAUSED`** |
| **2. `DEPOSIT` → `DEPOSIT`** *(Pindah target berbeda: Target A ≠ Target B)* | Kunci kedua target dengan **urutan deterministik `ORDER BY id ASC FOR UPDATE`** (cegah *deadlock*), validasi `current_amount_A - amount_lama >= 0`, lalu kurangi Target A sebesar `amount_lama` | Pastikan Target B berstatus **`ACTIVE`** (`409`/`422` bila bukan), lalu tambahkan `current_amount` Target B sebesar `amount_baru` | Target A: jika `COMPLETED` turun < target → **`PAUSED`**; Target B: jika ≥ target → `COMPLETED` |
| **3. `INCOME`/`EXPENSE` → `DEPOSIT`** | *(Tidak ada Target A; sebelumnya `target_id = NULL`)* | Kunci Target B (`SELECT ... FOR UPDATE`), validasi kepemilikan & pastikan status Target B **`ACTIVE`**, lalu tambahkan `current_amount` sebesar `amount_baru` | Evaluasi Target B (≥ target → `COMPLETED`) |
| **4. `DEPOSIT` → `INCOME`/`EXPENSE`** | Kunci Target A (`SELECT ... FOR UPDATE`), kurangi `current_amount` Target A sebesar `amount_lama` (validasi hasil ≥ `0`), dan tetapkan `target_id = NULL` | *(Tidak ada Target B)* | Evaluasi Target A (jika `COMPLETED` turun < target → **`PAUSED`**) |
| **5. `INCOME`/`EXPENSE` → `INCOME`/`EXPENSE`** | *(Tidak mengunci atau mengubah saldo target)* | *(Tidak mengunci atau mengubah saldo target)* | *(Tidak ada evaluasi target)* |

  *(Setelah mutasi saldo sesuai kondisi di atas, backend memperbarui baris pada tabel `transactions` sebelum `COMMIT`; apabila salah satu validasi atau query gagal, seluruh perubahan dibatalkan melalui `ROLLBACK` penuh.)*
* **FR-TRX-4 (Delete, Kunci `FOR UPDATE` & Transisi `COMPLETED → PAUSED`):** Penghapusan transaksi milik pengguna wajib berjalan dalam satu SQL Transaction atomik (`BEGIN ... COMMIT / ROLLBACK`). Apabila transaksi yang dihapus bertipe `DEPOSIT`, sistem **mengunci baris target terkait (`SELECT ... FOR UPDATE`)**, mengurangi `current_amount` sebesar `amount` transaksi tersebut, dan **mengevaluasi `FR-TGT-6`: apabila target sebelumnya berstatus `COMPLETED` dan penurunan saldo membuat `current_amount < target_amount`, status target otomatis diubah menjadi `PAUSED` (bukan `ACTIVE`)** sebelum menghapus baris transaksi dan melakukan `COMMIT`.
* **FR-TRX-5 (Search — Online API):** Pencarian transaksi milik `req.user.id` melalui koneksi internet berdasarkan catatan (`ILIKE`), tipe, kategori, atau rentang tanggal.

#### 3.5.4 Flowchart & Activity Diagram per Operasi (Create, Read, Update, Delete, Search)
![Gambar 3.5.1 Flowchart Manajemen Transaksi & Setoran (CRUDS)](diagrams/flow_3_5_transaksi.png)

![Gambar 3.5.2 Activity Diagram Create Transaksi & Rekonsiliasi Saldo](diagrams/act_3_5_1_transaksi_create.png)

![Gambar 3.5.3 Activity Diagram Read Riwayat Transaksi](diagrams/act_3_5_2_transaksi_read.png)

![Gambar 3.5.4 Activity Diagram Update Transaksi & Rekonsiliasi Ulang](diagrams/act_3_5_3_transaksi_update.png)

![Gambar 3.5.5 Activity Diagram Delete Transaksi & Pengembalian Saldo](diagrams/act_3_5_4_transaksi_delete.png)

![Gambar 3.5.6 Activity Diagram Search & Filter Transaksi](diagrams/act_3_5_5_transaksi_search.png)

---

### 3.6 Manajemen Rencana Setoran Berkala (CRUDS — Fitur `PRO`)
#### 3.6.1 Description and Priority
Membantu pengguna `PRO` membuat jadwal rencana setoran rutin (`DAILY`/`WEEKLY`/`MONTHLY`) ke target tabungan beserta pengingat notifikasi lokal Android dan field dinamis `schedule_config`.  
**Prioritas:** Must (High — Benefit: 8, Penalty: 8, Cost: 5, Risk: 4).

#### 3.6.2 Stimulus/Response Sequences
1. Pengguna `PRO` melakukan CRUDS rencana berkala → Backend memverifikasi role `PRO` dan kepemilikan `target_id`.
2. Pengguna `STANDARD` mengakses menu ini → UI menampilkan layar terkunci `PRO` dan backend mengembalikan `403 Forbidden`.

#### 3.6.3 Functional Requirements
* **FR-REC-1 (Create):** Pengguna `PRO` dapat membuat rencana setoran berkala yang terhubung ke `saving_targets` miliknya dengan `amount > 0`, `frequency` (`DAILY`/`WEEKLY`/`MONTHLY`), `next_run_date`, dan `schedule_config` (`JSONB`).
* **FR-REC-2 (Read — Online API):** Pengguna `PRO` dapat melihat daftar dan detail rencana setoran berkala miliknya melalui koneksi internet.
* **FR-REC-3 (Update):** Pengguna `PRO` dapat mengubah nominal, frekuensi, tanggal berikutnya, status aktif (`is_active`), dan `schedule_config`.
* **FR-REC-4 (Delete):** Pengguna `PRO` dapat menghapus rencana setoran berkala miliknya beserta pembatalan pengingat lokal terkait.
* **FR-REC-5 (Search — Online API):** Pengguna `PRO` dapat mencari rencana miliknya melalui koneksi internet berdasarkan judul serta memfilter berdasarkan frekuensi atau status aktif.
* **FR-REC-6 (Aturan Pengingat Non-Otomatis, Jam Notifikasi, Pembaruan `next_run_date` & Jadwal Terlewat):**
  * **Sifat Non-Otomatis:** Pengingat notifikasi lokal Android **hanya mengingatkan jadwal** dan **dilarang menambah saldo target atau membuat transaksi secara otomatis**; penambahan saldo hanya terjadi setelah pengguna menekan *Catat Setoran* dan mengonfirmasi transaksi `DEPOSIT` (`FR-TRX-1`).
  * **Jam & Zona Waktu Notifikasi:** Pengingat lokal dijadwalkan pada pukul **`08:00` waktu lokal perangkat** (default mengacu zona waktu **`Asia/Jakarta` / `WIB`, `UTC+7`**, atau mengikuti jam `HH:mm` apabila ditentukan pengguna pada `schedule_config`).
  * **Pembaruan `next_run_date` & Penanganan Jadwal Terlewat:** Setelah pengguna mencatat setoran dari jadwal (atau memilih *Lewati Periode Ini*), `next_run_date` dimajukan sebesar `+1 hari` (`DAILY`), `+7 hari` (`WEEKLY`), atau `+1 bulan kalender` dengan penyesuaian ke tanggal terakhir bulan apabila tanggal seperti `29/30/31` tidak ada pada bulan berikutnya (`MONTHLY`). Apabila perangkat mati/offline atau beberapa periode terlewat hingga `next_run_date < CURRENT_DATE`, aplikasi **tidak mengirim rentetan notifikasi susulan** melainkan menampilkan satu badge *Jadwal Terlewat* pada kartu rencana, lalu memajukan `next_run_date` secara iteratif ke tanggal jadwal valid pertama yang `>= CURRENT_DATE` saat disinkronkan.

#### 3.6.4 Flowchart & Activity Diagram per Operasi (Create, Read, Update, Delete, Search)
![Gambar 3.6.1 Flowchart Rencana Setoran Berkala (CRUDS - PRO)](diagrams/flow_3_6_rencana.png)

![Gambar 3.6.2 Activity Diagram Create Rencana Setoran Berkala (PRO)](diagrams/act_3_6_1_rencana_create.png)

![Gambar 3.6.3 Activity Diagram Read Rencana Setoran Berkala (PRO)](diagrams/act_3_6_2_rencana_read.png)

![Gambar 3.6.4 Activity Diagram Update Rencana Setoran Berkala (PRO)](diagrams/act_3_6_3_rencana_update.png)

![Gambar 3.6.5 Activity Diagram Delete Rencana Setoran Berkala (PRO)](diagrams/act_3_6_4_rencana_delete.png)

![Gambar 3.6.6 Activity Diagram Search Rencana Setoran Berkala (PRO)](diagrams/act_3_6_5_rencana_search.png)

---

### 3.7 Manajemen Anggaran Bulanan / Monthly Budgets (CRUDS — Fitur `PRO`)
#### 3.7.1 Description and Priority
Memungkinkan pengguna `PRO` menetapkan batas anggaran pengeluaran bulanan per kategori, menghitung realisasi pengeluaran secara otomatis, dan menampilkan ambang peringatan berbasis `alert_rules` (`JSONB`).  
**Prioritas:** Must (High — Benefit: 8, Penalty: 7, Cost: 5, Risk: 4).

#### 3.7.2 Stimulus/Response Sequences
1. Pengguna `PRO` melakukan CRUDS anggaran bulanan → Backend memverifikasi role `PRO`, kepemilikan kategori bertipe `EXPENSE`, keunikan `(user_id, category_id, period_month, period_year)`, serta menghitung realisasi pengeluaran.
2. Pengguna `STANDARD` mengakses menu ini → UI menampilkan layar terkunci `PRO` dan backend mengembalikan `403 Forbidden`.

#### 3.7.3 Functional Requirements
* **FR-BGT-1 (Create & Validasi Struktur `alert_rules`):** Pengguna `PRO` dapat membuat anggaran bulanan untuk kategori bertipe `EXPENSE` (bawaan atau milik sendiri) pada periode bulan (1–12) dan tahun tertentu dengan `limit_amount > 0` dan `alert_rules` (`JSONB` berstruktur `{"warning_percent": 80, "critical_percent": 100}`). Backend wajib memvalidasi bahwa kedua nilai berada pada rentang `0–100` dengan syarat **`0 <= warning_percent < critical_percent <= 100`** (`400`/`422` bila tidak memenuhi). Kombinasi `(user_id, category_id, period_month, period_year)` wajib unik (`409 Conflict` bila duplikat).
* **FR-BGT-2 (Read — Online API):** Menampilkan daftar anggaran bulanan milik `req.user.id` melalui koneksi internet lengkap dengan realisasi, sisa anggaran, persentase pemakaian, dan indikator peringatan.
* **FR-BGT-3 (Update & Validasi `alert_rules`):** Pengguna `PRO` dapat mengubah `limit_amount` (> 0) dan `alert_rules` (`{"warning_percent": ..., "critical_percent": ...}`) anggaran miliknya dengan aturan validasi yang sama (`0 <= warning_percent < critical_percent <= 100`).
* **FR-BGT-4 (Delete):** Pengguna `PRO` dapat menghapus anggaran bulanan miliknya.
* **FR-BGT-5 (Search — Online API):** Pengguna `PRO` dapat mencari/memfilter anggaran miliknya melalui koneksi internet berdasarkan nama kategori atau periode bulan/tahun.
* **FR-BGT-6 (Rumus Realisasi & Aturan Ambang Peringatan):**
  * **Realisasi Pengeluaran** = `Σ amount` transaksi milik pengguna dengan `type = 'EXPENSE'`, `category_id` sama, `EXTRACT(MONTH FROM transaction_date AT TIME ZONE 'Asia/Jakarta') = period_month`, dan `EXTRACT(YEAR FROM transaction_date AT TIME ZONE 'Asia/Jakarta') = period_year`.
  * **Sisa Anggaran** = `limit_amount - Realisasi Pengeluaran`.
  * **Persentase Pemakaian** = `(Realisasi Pengeluaran / limit_amount) × 100%`.
  * **Status Peringatan** (dari `alert_rules`, default `warning_percent = 80`, `critical_percent = 100`): `NORMAL` (< `warning_percent`), `WARNING` (`warning_percent` s.d. < `critical_percent`), dan `CRITICAL` (≥ `critical_percent`).

#### 3.7.4 Flowchart & Activity Diagram per Operasi (Create, Read, Update, Delete, Search)
![Gambar 3.7.1 Flowchart Anggaran Bulanan (CRUDS - PRO)](diagrams/flow_3_7_anggaran.png)

![Gambar 3.7.2 Activity Diagram Create Anggaran Bulanan (PRO)](diagrams/act_3_7_1_anggaran_create.png)

![Gambar 3.7.3 Activity Diagram Read Anggaran Bulanan (PRO)](diagrams/act_3_7_2_anggaran_read.png)

![Gambar 3.7.4 Activity Diagram Update Anggaran Bulanan (PRO)](diagrams/act_3_7_3_anggaran_update.png)

![Gambar 3.7.5 Activity Diagram Delete Anggaran Bulanan (PRO)](diagrams/act_3_7_4_anggaran_delete.png)

![Gambar 3.7.6 Activity Diagram Search Anggaran Bulanan (PRO)](diagrams/act_3_7_5_anggaran_search.png)

---

### 3.8 Ekspor, Simpan & Baca File Laporan Lokal (PDF/CSV) + Cache Offline
#### 3.8.1 Description and Priority
Mengambil snapshot finansial dari backend, menyimpannya ke penyimpanan lokal privat Android sebagai berkas **CSV** (`STANDARD` & `PRO`) atau **PDF** (`PRO`), membaca/menampilkan preview in-app, serta menghapus arsip berkas lokal.  
**Prioritas:** Must (High — Benefit: 8, Penalty: 9, Cost: 5, Risk: 4).

#### 3.8.2 Stimulus/Response Sequences
1. Pengguna memilih rentang tanggal dan menekan Ekspor CSV atau Ekspor PDF (`PRO`) → Aplikasi mengambil snapshot JSON dari API, membuat file pada `Dispatchers.IO`, dan menyimpannya ke `Context.filesDir/reports/`.
2. Pengguna membuka Arsip File Tersimpan dan memilih Baca → Aplikasi membaca berkas langsung dari direktori lokal (mendukung mode offline) dan menampilkan tabel CSV atau halaman PDF in-app.
3. Pengguna memilih Hapus → Setelah dialog konfirmasi, berkas dihapus dari direktori lokal.

#### 3.8.3 Functional Requirements
* **FR-FILE-1 (Simpan File Lokal, Lokasi & Izin Akses):** Berkas laporan **CSV** (semua role) dan **PDF** (`PRO`) disimpan pada penyimpanan privat internal aplikasi (`Context.filesDir/reports/`), sehingga **tidak memerlukan izin legacy `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`** pada Android 8.0–15+. Pembagian berkas atau penyalinan ke folder `Downloads` memanfaatkan **`FileProvider`** (*scoped URI permission*) atau **Android `MediaStore` / Storage Access Framework (SAF)**.
* **FR-FILE-2 (Baca & Preview File Lokal):** Aplikasi memindai `Context.filesDir/reports/`, menampilkan metadata berkas (nama, format, ukuran, tanggal modifikasi), serta menampilkan isi berkas secara langsung di dalam aplikasi (tabel CSV dan `PdfRenderer` PDF) baik saat online maupun offline.
* **FR-FILE-3 (Hapus File Lokal):** Pengguna dapat menghapus berkas laporan lokal pada `Context.filesDir/reports/` setelah konfirmasi UI.
* **FR-FILE-4 (Cache Offline Terenkripsi AES-256-GCM):** Karena Jetpack DataStore tidak melakukan enkripsi secara bawaan, aplikasi wajib mengenkripsi payload JSON cache dashboard terakhir menggunakan **AES-256-GCM dengan kunci yang dikelola Android Keystore** sebelum disimpan pada penyimpanan privat lokal (bukan Room/SQLite) untuk tampilan baca-saja saat offline.

#### 3.8.4 Flowchart & Activity Diagram per Operasi
![Gambar 3.8.1 Flowchart Ekspor & Baca File Laporan Lokal](diagrams/flow_3_8_laporan.png)

![Gambar 3.8.2 Activity Diagram Ekspor & Simpan File Laporan (CSV / PDF PRO)](diagrams/act_3_8_1_ekspor_file.png)

![Gambar 3.8.3 Activity Diagram Baca & Preview File Laporan Lokal](diagrams/act_3_8_2_baca_file_lokal.png)

![Gambar 3.8.4 Activity Diagram Hapus File Laporan Lokal](diagrams/act_3_8_3_hapus_file_lokal.png)

---

## 4 External Interface Requirements

### 4.1 User Interfaces
* **IR-UI-1:** Seluruh antarmuka dibangun menggunakan **Jetpack Compose + Material 3 (Material You Light & Dark Mode)** tanpa XML/View tradisional.
* **IR-UI-2:** Navigasi multi-halaman sepenuhnya menggunakan **Jetpack Navigation Compose** (`NavHost`) dengan pemisahan `AuthGraph` dan `MainGraph`.
* **IR-UI-3:** Form input menampilkan pesan validasi secara *inline* sebelum/saat dikirim ke server.
* **IR-UI-4:** Fitur eksklusif `PRO` menampilkan indikator visual (badge/ikon gembok) bagi pengguna `STANDARD` (*Role-based UI*).

### 4.2 Hardware Interfaces
* **IR-HW-1:** Berjalan pada perangkat smartphone Android dengan akses penyimpanan internal privat untuk menyimpan dan membaca berkas laporan PDF/CSV.
* **IR-HW-2:** Menggunakan layanan notifikasi perangkat Android (`POST_NOTIFICATIONS` pada Android 13+) untuk pengingat jadwal rencana setoran berkala atas izin pengguna.

### 4.3 Software Interfaces
* **IR-SW-1:** Klien Android menggunakan Kotlin, Jetpack Compose, **Jetpack Navigation Compose**, ViewModel (`StateFlow`), Retrofit + OkHttp + Kotlinx Serialization/Gson, `PdfDocument`/`PdfRenderer`, `FileProvider`, Jetpack DataStore, dan Android Keystore (`AES/GCM/NoPadding`). **Room dan SQLite tidak digunakan.**
* **IR-SW-2:** Komponen internal backend menggunakan Node.js + Express REST API dan terhubung ke database **PostgreSQL Cloud** menggunakan driver/ORM (`pg` / Prisma).

### 4.4 Communications Interfaces
* **IR-COM-1:** Komunikasi klien-server menggunakan protokol **HTTPS/TLS** dengan format pertukaran data **JSON**.
* **IR-COM-2:** Autentikasi menggunakan header `Authorization: Bearer <access_token>` dan kode status HTTP standar (`200`, `201`, `400`, `401`, `403`, `404`, `409`, `422`, `429`, `500`).

---

## 5 Other Nonfunctional Requirements

### 5.1 Performance Requirements
* **NFR-PERF-1 (Waktu Respons Daftar Data REST API):** Diuji pada perangkat acuan smartphone Android (minimum Android 8.0 / API 26, RAM ≥ 4 GB) atau Android Emulator standar dengan kondisi jaringan Wi-Fi/4G stabil (bandwidth ≥ 10 Mbps, RTT jaringan ≤ 100 ms) dan ukuran payload daftar hingga **100 record per permintaan (≤ 200 KB JSON)**: waktu respons *end-to-end* mulai dari pengiriman request hingga daftar selesai dirender pada UI Jetpack Compose harus **≤ 2,0 detik pada persentil ke-95 (p95)** dari minimal 20 kali pengujian berulang, dengan indikator *loading state* muncul dalam **≤ 150 ms**.
* **NFR-PERF-2 (Performa Generate & Simpan File Laporan Lokal — Diukur Terpisah per Format):** Diuji pada perangkat acuan yang sama menggunakan dataset uji berisi **1.000 baris transaksi** dengan **pengukuran terpisah secara mandiri untuk format `.csv` dan format `.pdf`** pada `Dispatchers.IO`: baik proses pembentukan & penulisan berkas **CSV** maupun berkas **PDF** **masing-masing** harus selesai dalam waktu **< 3,0 detik pada persentil ke-95 (p95)** dari minimal 10 kali pengujian per format, dengan **0 kejadian Application Not Responding (ANR)** pada *main UI thread*.

### 5.2 Safety Requirements
* **NFR-SAFE-1 (Konfirmasi Aksi Penghapusan Data & Konfirmasi Pengakhiran Sesi):** Setiap aksi penghapusan permanen data (target tabungan, transaksi, rencana berkala, anggaran bulanan, kategori pribadi, dan arsip berkas laporan lokal) wajib didahului dialog konfirmasi penghapusan yang menjelaskan dampak data; secara terpisah, aksi `Logout` wajib didahului dialog konfirmasi pengakhiran sesi (tanpa menghapus data akun pengguna).
* **NFR-SAFE-2 (Konsistensi Atomik Seluruh Mutasi Transaksi):** Seluruh operasi **Create, Update (termasuk perubahan nominal, tipe, dan perpindahan Target A → Target B), serta Delete transaksi** wajib berjalan dalam satu SQL Transaction atomik (`BEGIN ... COMMIT / ROLLBACK`) di PostgreSQL agar `saving_targets.current_amount` dan `status` selalu akurat.
* **NFR-SAFE-3 (Perlindungan Integritas Referensial):** Penghapusan kategori yang masih direferensikan atau target tabungan yang masih memiliki transaksi `DEPOSIT` diblokir oleh `ON DELETE RESTRICT` dan ditangani dengan respons informatif (`409 Conflict`).

### 5.3 Security Requirements
* **NFR-SEC-1 (Pemisahan Algoritme Hash):** Kata sandi pengguna (`users.password_hash`) wajib di-hash menggunakan **`bcrypt` (cost factor 12)**, sedangkan *refresh token* kriptografis 256-bit (`refresh_tokens.token_hash`) wajib disimpan dalam bentuk hash **`SHA-256`** (karena password manusia dan token berentropi tinggi memiliki karakteristik keamanan yang berbeda).
* **NFR-SEC-2 (Rotasi Token, Kebijakan Replay, Pencabutan Tertunda & Enkripsi Lokal):** *Refresh token* menerapkan **Refresh Token Rotation**; deteksi penggunaan ulang token tercabut (*replay attack*) secara sengaja mencabut seluruh sesi aktif pengguna pada semua perangkat (*fail-closed*). Logout saat offline menghapus token dari penyimpanan sesi aktif seketika dan menyimpan salinan sementara nilai `refresh_token` asli secara terenkripsi pada antrean `pending_revocations` untuk dicabut otomatis melalui **`WorkManager` (`NetworkType.CONNECTED`)** begitu koneksi pulih, lalu segera menghapus permanen entri antrean tersebut (dengan risiko residual sebelum online dibatasi TTL `access_token` 15 menit dan `expires_at` 7 hari). Pada klien Android, token sesi aktif, antrean `pending_revocations`, dan cache JSON privat wajib dienkripsi menggunakan **AES-256-GCM dengan kunci dari Android Keystore** sebelum disimpan pada Jetpack DataStore / penyimpanan privat.
* **NFR-SEC-3 (Otorisasi & Validasi Kepemilikan Menyeluruh):** Setiap endpoint terproteksi wajib memverifikasi signature JWT, role (`STANDARD`/`PRO`), dan **kepemilikan data pada seluruh operasi (`GET` list, `GET /:id`, `POST`, `PUT`/`PATCH`, `DELETE`, dan `Search`)** termasuk validasi kepemilikan lintas tabel (`category_id` & `target_id`), sehingga pengguna A tidak dapat membaca, mengubah, atau menghapus resource milik pengguna B dengan mengganti UUID di URL API (`403 Forbidden` / `404 Not Found`).
* **NFR-SEC-4 (Rate Limiting):** Endpoint autentikasi sensitif (`POST /api/auth/login`, `POST /api/auth/register`, `POST /api/auth/refresh`) wajib dilindungi *rate limiting* di sisi server (maks. 10 permintaan/menit per IP/akun, merespons `429 Too Many Requests`).

### 5.4 Software Quality Attributes
* **NFR-QUAL-1 (Maintainability — Kepatuhan Layer MVVM):** 100% layar klien Android menerapkan arsitektur **MVVM** dengan pemisahan paket `ui`, `viewmodel`, `data/repository`, dan `network`. Kriteria lulus: **0 pemanggilan HTTP/Retrofit maupun parsing JSON mentah** ditemukan langsung di dalam fungsi `@Composable` saat inspeksi kode.
* **NFR-QUAL-2 (Usability — Kejelasan Pesan Validasi & Error):** 100% pesan validasi form, error jaringan, banner mode offline, dan dialog konfirmasi ditampilkan dalam Bahasa Indonesia baku dengan format **(penyebab singkat + langkah perbaikan yang disarankan)** tanpa menampilkan *stack trace* atau kode error teknis mentah. Kriteria lulus: lulus **10 dari 10 skenario uji negatif (*negative test cases*)** (email duplikat, sandi < 8 karakter, nominal ≤ 0, batas 3 target aktif `STANDARD`, hapus kategori/target terpakai, akses fitur `PRO` oleh `STANDARD`, offline mode, token expired, rentang tanggal tidak valid, file korup).
* **NFR-QUAL-3 (Testability — Keterujian Terisolasi):** `ViewModel` klien serta layanan logika bisnis kritis backend (validasi kepemilikan `DBR-OWN-1`, batas 3 target `UC-07`, dan 5 kasus rekonsiliasi saldo atomik `FR-TRX-3`) menggunakan injeksi dependensi / antarmuka repository yang dapat di-*mock*. Kriteria lulus: tersedianya minimal **15 automated unit & integration test case** (backend & `ViewModel`) dengan tingkat kelulusan **100% PASS** sebelum demonstrasi akhir.

---

## 6 Other Requirements

### 6.1 Entity Relationship Diagram (ERD — Notasi Chen)
Pada desain konseptual **Savers** menggunakan **Notasi Chen**, ketujuh entitas (`USERS`, `REFRESH_TOKENS`, `CATEGORIES`, `SAVING_TARGETS`, `TRANSACTIONS`, `RECURRING_PLANS`, dan `MONTHLY_BUDGETS`) dimodelkan sebagai **Entitas Kuat (*Strong Entity*, persegi panjang garis tunggal)** karena masing-masing memiliki Primary Key mandiri (`id : UUID`).

Diagram pada **Gambar 6.1** memuat tepat **49 atribut konseptual (tanpa *Foreign Key*)** dalam bentuk elips (PK bergaris bawah): `USERS` (8), `REFRESH_TOKENS` (5), `CATEGORIES` (7), `SAVING_TARGETS` (8), `TRANSACTIONS` (7), `RECURRING_PLANS` (8), dan `MONTHLY_BUDGETS` (6). Pada tahap transformasi ke skema fisik (**Subbab 6.2 RAT** & **Subbab 6.3 Kamus Data**), ke-**11 belah ketupat relasi konseptual** menghasilkan **11 kolom Foreign Key** sehingga total skema fisik berjumlah tepat **60 kolom** (`49 atribut konseptual + 11 Foreign Key = 60 kolom fisik`). Selain 9 relasi berkardinalitas wajib `1:N`, dua relasi memiliki **partisipasi opsional (`0..1 : N`)** selaras dengan *nullable Foreign Key* pada RAT:
* **`USERS (0..1) — memiliki — (N) CATEGORIES`:** Satu kategori dapat dimiliki oleh `0` pengguna (kategori bawaan sistem dengan `categories.user_id IS NULL`) atau `1` pengguna (kategori pribadi).
* **`SAVING_TARGETS (0..1) — menerima setoran — (N) TRANSACTIONS`:** Satu transaksi dapat merujuk `0` target (`INCOME` dan `EXPENSE` dengan `transactions.target_id IS NULL`) atau `1` target (wajib bagi transaksi `DEPOSIT`), sementara satu target tabungan dapat menerima banyak (`N`) transaksi `DEPOSIT`.

![Gambar 6.1 Entity Relationship Diagram (ERD) Savers — Notasi Chen](diagrams/erd_savers.png)

### 6.2 Relasi Antar Tabel (RAT — Skema Relasional Fisik PostgreSQL)
Transformasi ERD konseptual ke skema relasional fisik **PostgreSQL Cloud** menghasilkan **7 tabel fisik** menggunakan tipe `UUID`, `TIMESTAMPTZ` (UTC), `NUMERIC(15,2)`, dan `JSONB`:

* `users` (1) ──< (N) `refresh_tokens` (`refresh_tokens.user_id` → `users.id`, `ON DELETE CASCADE`)
* `users` (1) ──< (N) `categories` (`categories.user_id` → `users.id`, *nullable* untuk kategori bawaan, `ON DELETE CASCADE`)
* `users` (1) ──< (N) `saving_targets` (`saving_targets.user_id` → `users.id`, `ON DELETE CASCADE`)
* `users` (1) ──< (N) `transactions` (`transactions.user_id` → `users.id`, `ON DELETE CASCADE`)
* `users` (1) ──< (N) `recurring_plans` (`recurring_plans.user_id` → `users.id`, `ON DELETE CASCADE`)
* `users` (1) ──< (N) `monthly_budgets` (`monthly_budgets.user_id` → `users.id`, `ON DELETE CASCADE`)
* `categories` (1) ──< (N) `saving_targets` (`saving_targets.category_id` → `categories.id`, `ON DELETE RESTRICT`)
* `categories` (1) ──< (N) `transactions` (`transactions.category_id` → `categories.id`, `ON DELETE RESTRICT`)
* `categories` (1) ──< (N) `monthly_budgets` (`monthly_budgets.category_id` → `categories.id`, `ON DELETE RESTRICT`)
* `saving_targets` (1) ──< (N) `transactions` (`transactions.target_id` → `saving_targets.id`, *nullable* kecuali `DEPOSIT`, **`ON DELETE RESTRICT`**)
* `saving_targets` (1) ──< (N) `recurring_plans` (`recurring_plans.target_id` → `saving_targets.id`, **`ON DELETE CASCADE`** — penghapusan target tanpa riwayat `DEPOSIT` diizinkan dan otomatis menghapus rencana berkala terkait; target dengan riwayat `DEPOSIT` tetap ditolak oleh `ON DELETE RESTRICT` pada `transactions`)

**Aturan Integritas & Kepemilikan Basis Data:**
* **`DBR-OWN-1` (Kepemilikan Menyeluruh):** Validasi kepemilikan `user_id` wajib diterapkan pada **seluruh operasi (`GET` list, `GET /:id`, `POST`, `PUT`/`PATCH`, `DELETE`, `Search`)** termasuk relasi lintas tabel (`category_id` harus bawaan `NULL` atau milik `req.user.id`; `target_id` harus milik `req.user.id`).
* **`DBR-CAT-1` (Kesesuaian Tipe Kategori Lintas Tabel):** Lapisan validasi backend wajib menjamin keselarasan `categories.type` pada setiap operasi Create dan Update: `saving_targets.category_id` wajib merujuk kategori bertipe `SAVING`; `monthly_budgets.category_id` wajib merujuk kategori bertipe `EXPENSE`; serta `transactions.category_id` wajib memenuhi pemetaan **`DEPOSIT → SAVING`**, **`INCOME → INCOME`**, dan **`EXPENSE → EXPENSE`** (`400 Bad Request` / `422 Unprocessable Entity` bila tidak sesuai).
* **`DBR-BAL-1` (Saldo Awal Nol & Invarian Saldo Target):** Setiap target tabungan baru wajib dibuat dengan **saldo awal `current_amount = 0.00` (`DEFAULT 0`, tanpa input saldo awal bebas)**, dan kolom `saving_targets.current_amount` selanjutnya **hanya** dapat dimodifikasi secara atomik oleh mutasi transaksi bertipe `DEPOSIT` (`FR-TRX-1`, `FR-TRX-3`, `FR-TRX-4`). Dengan demikian, untuk setiap target selalu berlaku persamaan mutlak `saving_targets.current_amount = Σ transactions.amount (WHERE type = 'DEPOSIT' AND target_id = saving_targets.id)`, dan Total Tabungan Dashboard selalu 100% konsisten dengan akumulasi setoran.

![Gambar 6.2 Relasi Antar Tabel (RAT) Savers](diagrams/rat_savers.png)

### 6.3 Kamus Data (Data Dictionary) dan Contoh Data per Tabel
Kamus data disusun terpisah untuk masing-masing dari **7 tabel** basis data Savers. Untuk setiap tabel, **Tabel Struktur Kamus Data** dipisahkan dari **Tabel Contoh Data**, dengan seluruh contoh pengenal menggunakan format **UUID v4 valid (RFC 4122)** dan waktu absolut bertipe **`TIMESTAMPTZ` (ISO-8601 UTC)**.

#### 6.3.1 Tabel `users`

**Tabel 6.3.1a — Struktur Kamus Data `users`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik pengguna (UUID v4). |
| 2 | `name` | `VARCHAR(100)` | `NOT NULL` | Nama lengkap pengguna. |
| 3 | `email` | `VARCHAR(150)` | `UNIQUE`, `NOT NULL` | Alamat email unik sebagai identitas login (*read-only*). |
| 4 | `password_hash` | `TEXT` | `NOT NULL` | Hash **`bcrypt` (cost 12)** dari kata sandi pengguna. |
| 5 | `role` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'STANDARD'`, `CHECK (role IN ('STANDARD','PRO'))` | Peran otorisasi pengguna (`STANDARD` atau `PRO`). |
| 6 | `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Status aktif akun pengguna. |
| 7 | `preferences` | `JSONB` | `NOT NULL`, `DEFAULT '{}'` | Field dinamis untuk preferensi pengguna. |
| 8 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pembuatan akun (UTC). |

**Tabel 6.3.1b — Contoh Data `users`**

| id | name | email | password_hash | role | is_active | preferences | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `11111111-1111-4111-8111-111111110001` | Ridho Faiq | `standard@savers.app` | `$2b$12$x8K...a1` | `STANDARD` | `true` | `{"currency":"IDR","theme":"light"}` | `2026-11-25T08:00:00Z` |
| `22222222-2222-4222-8222-222222220002` | Aulia Rahman | `pro@savers.app` | `$2b$12$m4P...z9` | `PRO` | `true` | `{"currency":"IDR","theme":"dark"}` | `2026-11-25T09:15:00Z` |

*(Catatan Keamanan & Keterlacakan Data Contoh: Seluruh nilai pada tabel contoh data di Subbab 6.3 merupakan data ilustrasi/dummy berformat UUID v4 valid sesuai RFC 4122; awalan `1111.../c111.../d111.../e111...` merepresentasikan data milik akun `STANDARD`, awalan `2222.../c222.../d222.../e222.../f222.../b222...` merepresentasikan data milik akun `PRO`, dan awalan `c000...` merepresentasikan kategori bawaan sistem dengan `user_id = NULL` sehingga integritas kepemilikan `DBR-OWN-1` dan saldo `DBR-BAL-1` dapat diverifikasi langsung lintas tabel.)*

#### 6.3.2 Tabel `refresh_tokens`

**Tabel 6.3.2a — Struktur Kamus Data `refresh_tokens`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik record token (Primary Key mandiri). |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NOT NULL`, `ON DELETE CASCADE` | Referensi ke pemilik sesi token. |
| 3 | `token_hash` | `TEXT` | `NOT NULL` | Hash **`SHA-256`** dari *refresh token* kriptografis 256-bit. |
| 4 | `expires_at` | `TIMESTAMPTZ` | `NOT NULL` | Waktu kedaluwarsa *refresh token* (+7 hari, UTC). |
| 5 | `revoked_at` | `TIMESTAMPTZ` | `NULLABLE` | Waktu pencabutan token saat logout atau rotasi (`NULL` bila aktif). |
| 6 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu penerbitan token (UTC). |

**Tabel 6.3.2b — Contoh Data `refresh_tokens`**

| id | user_id | token_hash | expires_at | revoked_at | created_at |
| --- | --- | --- | --- | --- | --- |
| `a1111111-1111-4111-8111-111111110001` | `11111111-1111-4111-8111-111111110001` | `9f86d081884c...4a1b` | `2026-12-02T08:00:00Z` | `NULL` | `2026-11-25T08:00:00Z` |
| `a2222222-2222-4222-8222-222222220002` | `22222222-2222-4222-8222-222222220002` | `4e07408562be...7c2d` | `2026-12-02T09:15:00Z` | `2026-11-26T14:20:00Z` | `2026-11-25T09:15:00Z` |

#### 6.3.3 Tabel `categories`

**Tabel 6.3.3a — Struktur Kamus Data `categories`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik kategori. |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NULLABLE`, `ON DELETE CASCADE` | Pemilik kategori pribadi (`NULL` untuk kategori bawaan sistem). |
| 3 | `name` | `VARCHAR(80)` | `NOT NULL` | Nama kategori. |
| 4 | `type` | `VARCHAR(20)` | `NOT NULL`, `CHECK (type IN ('INCOME','EXPENSE','SAVING'))` | Jenis penggunaan kategori. |
| 5 | `icon` | `VARCHAR(50)` | `NULLABLE` | Nama ikon Material 3. |
| 6 | `color_hex` | `VARCHAR(10)` | `NULLABLE` | Kode warna heksadesimal. |
| 7 | `metadata` | `JSONB` | `NOT NULL`, `DEFAULT '{}'` | Field dinamis metadata kategori. |
| 8 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pembuatan kategori (UTC). |

**Tabel 6.3.3b — Contoh Data `categories`**

| id | user_id | name | type | icon | color_hex | metadata | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `c0000000-0000-4000-8000-000000000001` | `NULL` | Dana Darurat | `SAVING` | `savings` | `#2B54A3` | `{"bawaan":true}` | `2026-11-20T00:00:00Z` |
| `c0000000-0000-4000-8000-000000000002` | `NULL` | Makanan | `EXPENSE` | `restaurant` | `#B3261E` | `{"bawaan":true}` | `2026-11-20T00:00:00Z` |
| `c1111111-1111-4111-8111-111111110003` | `11111111-1111-4111-8111-111111110001` | Fotografi | `EXPENSE` | `photo_camera` | `#146C2E` | `{"batas":500000}` | `2026-11-25T10:10:00Z` |
| `c2222222-2222-4222-8222-222222220004` | `22222222-2222-4222-8222-222222220002` | Tabungan Kerja | `SAVING` | `laptop_mac` | `#1D4ED8` | `{"prioritas":"PRO"}` | `2026-11-25T10:40:00Z` |
| `c2222222-2222-4222-8222-222222220005` | `22222222-2222-4222-8222-222222220002` | Transportasi | `EXPENSE` | `directions_bus` | `#0F766E` | `{"batas":600000}` | `2026-11-25T11:00:00Z` |

#### 6.3.4 Tabel `saving_targets`

**Tabel 6.3.4a — Struktur Kamus Data `saving_targets`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik target tabungan. |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NOT NULL`, `ON DELETE CASCADE` | Pemilik target tabungan. |
| 3 | `category_id` | `UUID` | `FK -> categories(id)`, `NOT NULL`, `ON DELETE RESTRICT` | Referensi kategori tabungan (`SAVING`). |
| 4 | `title` | `VARCHAR(120)` | `NOT NULL` | Judul rencana target tabungan. |
| 5 | `target_amount` | `NUMERIC(15,2)` | `NOT NULL`, `CHECK (target_amount > 0)` | Nominal target yang ingin dicapai (IDR). |
| 6 | `current_amount` | `NUMERIC(15,2)` | `NOT NULL`, `DEFAULT 0`, `CHECK (current_amount >= 0)` | Saldo awal selalu `0.00`; akumulasi setoran `DEPOSIT` (*read-only* terhadap edit manual). |
| 7 | `deadline` | `DATE` | `NOT NULL` | Tanggal batas pencapaian target. |
| 8 | `status` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'ACTIVE'`, `CHECK (status IN ('ACTIVE','COMPLETED','PAUSED'))` | Status target (`COMPLETED` saat saldo ≥ target; `COMPLETED → PAUSED` otomatis jika saldo turun < target). |
| 9 | `custom_fields` | `JSONB` | `NOT NULL`, `DEFAULT '{}'` | Field dinamis kustom buatan pengguna. |
| 10 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pembuatan target (UTC). |

**Tabel 6.3.4b — Contoh Data `saving_targets`**

| id | user_id | category_id | title | target_amount | current_amount | deadline | status | custom_fields | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `d1111111-1111-4111-8111-111111110001` | `11111111-1111-4111-8111-111111110001` | `c0000000-0000-4000-8000-000000000001` | Dana Darurat | `15000000.00` | `500000.00` | `2026-12-31` | `ACTIVE` | `{"prioritas":"Tinggi"}` | `2026-11-25T08:10:00Z` |
| `d2222222-2222-4222-8222-222222220002` | `22222222-2222-4222-8222-222222220002` | `c2222222-2222-4222-8222-222222220004` | Laptop Kerja | `20000000.00` | `1000000.00` | `2027-03-31` | `ACTIVE` | `{"prioritas":"Sedang"}` | `2026-11-25T09:20:00Z` |
| `d2222222-2222-4222-8222-222222220003` | `22222222-2222-4222-8222-222222220002` | `c0000000-0000-4000-8000-000000000001` | Dana Liburan | `8000000.00` | `0.00` | `2027-06-30` | `ACTIVE` | `{"prioritas":"Rendah"}` | `2026-11-25T09:30:00Z` |

#### 6.3.5 Tabel `transactions`

**Tabel 6.3.5a — Struktur Kamus Data `transactions`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik transaksi. |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NOT NULL`, `ON DELETE CASCADE` | Pemilik transaksi. |
| 3 | `target_id` | `UUID` | `FK -> saving_targets(id)`, `NULLABLE`, `ON DELETE RESTRICT` | Target tujuan (wajib bila `type = 'DEPOSIT'`, `NULL` bila `INCOME`/`EXPENSE`). |
| 4 | `category_id` | `UUID` | `FK -> categories(id)`, `NOT NULL`, `ON DELETE RESTRICT` | Referensi kategori transaksi (wajib selaras tipe: `SAVING` untuk `DEPOSIT`, `INCOME` untuk `INCOME`, `EXPENSE` untuk `EXPENSE`). |
| 5 | `type` | `VARCHAR(20)` | `NOT NULL`, `CHECK (type IN ('DEPOSIT','INCOME','EXPENSE'))` | Jenis arus kas transaksi. |
| 6 | `amount` | `NUMERIC(15,2)` | `NOT NULL`, `CHECK (amount > 0)` | Nominal transaksi (IDR). |
| 7 | `note` | `TEXT` | `NULLABLE` | Catatan singkat transaksi. |
| 8 | `transaction_date` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Tanggal dan waktu transaksi terjadi (UTC). |
| 9 | `extra_attributes` | `JSONB` | `NOT NULL`, `DEFAULT '{}'` | Field dinamis atribut tambahan transaksi. |
| 10 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pencatatan record di server (UTC). |

*(Constraint tambahan: `CHECK ((type = 'DEPOSIT' AND target_id IS NOT NULL) OR (type <> 'DEPOSIT' AND target_id IS NULL))`.)*

**Tabel 6.3.5b — Contoh Data `transactions`**

| id | user_id | target_id | category_id | type | amount | note | transaction_date | extra_attributes | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `e1111111-1111-4111-8111-111111110001` | `11111111-1111-4111-8111-111111110001` | `d1111111-1111-4111-8111-111111110001` | `c0000000-0000-4000-8000-000000000001` | `DEPOSIT` | `500000.00` | Setoran darurat | `2026-11-26T02:00:00Z` | `{"metode":"QRIS"}` | `2026-11-26T02:00:05Z` |
| `e1111111-1111-4111-8111-111111110002` | `11111111-1111-4111-8111-111111110001` | `NULL` | `c1111111-1111-4111-8111-111111110003` | `EXPENSE` | `35000.00` | Cetak foto | `2026-11-26T05:30:00Z` | `{"metode":"Tunai"}` | `2026-11-26T05:30:10Z` |
| `e2222222-2222-4222-8222-222222220003` | `22222222-2222-4222-8222-222222220002` | `d2222222-2222-4222-8222-222222220002` | `c2222222-2222-4222-8222-222222220004` | `DEPOSIT` | `1000000.00` | Setoran laptop | `2026-11-26T07:00:00Z` | `{"metode":"Transfer"}` | `2026-11-26T07:00:05Z` |

#### 6.3.6 Tabel `recurring_plans`

**Tabel 6.3.6a — Struktur Kamus Data `recurring_plans`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik jadwal berkala. |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NOT NULL`, `ON DELETE CASCADE` | Pemilik jadwal (`role = PRO`). |
| 3 | `target_id` | `UUID` | `FK -> saving_targets(id)`, `NOT NULL`, `ON DELETE CASCADE` | Target tujuan milik pemilik `user_id` yang sama (`DBR-OWN-1`). |
| 4 | `title` | `VARCHAR(120)` | `NOT NULL` | Judul rencana setoran berkala. |
| 5 | `amount` | `NUMERIC(15,2)` | `NOT NULL`, `CHECK (amount > 0)` | Nominal rencana setoran per periode (IDR). |
| 6 | `frequency` | `VARCHAR(20)` | `NOT NULL`, `CHECK (frequency IN ('DAILY','WEEKLY','MONTHLY'))` | Frekuensi pengulangan pengingat. |
| 7 | `next_run_date` | `DATE` | `NOT NULL` | Tanggal jadwal pengingat berikutnya. |
| 8 | `is_active` | `BOOLEAN` | `NOT NULL`, `DEFAULT TRUE` | Status aktif atau dijeda. |
| 9 | `schedule_config` | `JSONB` | `NOT NULL`, `DEFAULT '{}'` | Field dinamis konfigurasi jadwal. |
| 10 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pembuatan jadwal (UTC). |

**Tabel 6.3.6b — Contoh Data `recurring_plans`**

| id | user_id | target_id | title | amount | frequency | next_run_date | is_active | schedule_config | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `f2222222-2222-4222-8222-222222220001` | `22222222-2222-4222-8222-222222220002` | `d2222222-2222-4222-8222-222222220002` | Setoran Laptop | `500000.00` | `MONTHLY` | `2026-12-28` | `true` | `{"tgl":28,"remind":true}` | `2026-11-26T09:00:00Z` |
| `f2222222-2222-4222-8222-222222220002` | `22222222-2222-4222-8222-222222220002` | `d2222222-2222-4222-8222-222222220003` | Setoran Liburan | `150000.00` | `WEEKLY` | `2026-12-07` | `true` | `{"hari":"Senin"}` | `2026-11-26T09:05:00Z` |

#### 6.3.7 Tabel `monthly_budgets`

**Tabel 6.3.7a — Struktur Kamus Data `monthly_budgets`**

| No | Nama Field | Tipe Data & Panjang | Kunci / Constraint | Keterangan |
| --- | --- | --- | --- | --- |
| 1 | `id` | `UUID` | `PK`, `NOT NULL`, `DEFAULT gen_random_uuid()` | Pengenal unik anggaran bulanan. |
| 2 | `user_id` | `UUID` | `FK -> users(id)`, `NOT NULL`, `ON DELETE CASCADE` | Pemilik anggaran (`role = PRO`). |
| 3 | `category_id` | `UUID` | `FK -> categories(id)`, `NOT NULL`, `ON DELETE RESTRICT` | Kategori `EXPENSE` bawaan (`NULL`) atau pribadi milik `user_id` yang sama (`DBR-OWN-1`). |
| 4 | `period_month` | `INT` | `NOT NULL`, `CHECK (period_month BETWEEN 1 AND 12)` | Bulan periode anggaran (`1`–`12`). |
| 5 | `period_year` | `INT` | `NOT NULL`, `CHECK (period_year >= 2024)` | Tahun periode anggaran. |
| 6 | `limit_amount` | `NUMERIC(15,2)` | `NOT NULL`, `CHECK (limit_amount > 0)` | Batas maksimum pengeluaran (IDR). |
| 7 | `alert_rules` | `JSONB` | `NOT NULL`, `DEFAULT '{"warning_percent":80,"critical_percent":100}'` | Field dinamis ambang peringatan (`0 <= warning_percent < critical_percent <= 100`). |
| 8 | `created_at` | `TIMESTAMPTZ` | `NOT NULL`, `DEFAULT NOW()` | Waktu pembuatan anggaran (UTC). |

*(Constraint gabungan: `UNIQUE (user_id, category_id, period_month, period_year)`.)*

**Tabel 6.3.7b — Contoh Data `monthly_budgets`**

| id | user_id | category_id | period_month | period_year | limit_amount | alert_rules | created_at |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `b2222222-2222-4222-8222-222222220001` | `22222222-2222-4222-8222-222222220002` | `c0000000-0000-4000-8000-000000000002` | `12` | `2026` | `1500000.00` | `{"warning_percent":80,"critical_percent":100}` | `2026-12-01T00:00:00Z` |
| `b2222222-2222-4222-8222-222222220002` | `22222222-2222-4222-8222-222222220002` | `c2222222-2222-4222-8222-222222220005` | `12` | `2026` | `600000.00` | `{"warning_percent":75,"critical_percent":95}` | `2026-12-01T00:05:00Z` |

### 6.4 Matriks Keterlacakan (Pedoman 2026 ↔ SRS)
| Syarat Pedoman 2026 | Implementasi di Savers | ID Kebutuhan & Spesifikasi SRS |
| --- | --- | --- |
| Authentication (Login, Register, JWT + Refresh) | Auth `bcrypt` + `SHA-256` Refresh Token Rotation + AES-256-GCM DataStore | `UC-01`–`UC-03`, `FR-AUTH-1`–`FR-AUTH-4`, `NFR-SEC-1`–`2` |
| Authorization (Role-based UI) | Role `STANDARD` & `PRO` + Simulasi Paket + Backend Guard | `UC-05`, `FR-AUTH-5`–`6`, `FR-DASH-2`, `IR-UI-4` |
| Navigasi & Routing | 100% Jetpack Navigation Compose (`NavHost`) | Bab 2.4, Bab 2.5, `IR-UI-2` |
| State Management | 100% MVVM + `StateFlow` | Bab 2.5, `NFR-QUAL-1` |
| ≥ 4 Entitas Utama + Field Dinamis | 7 Strong Entities PostgreSQL (6 entitas ber-field dinamis `JSONB`: `users.preferences`, `categories.metadata`, `saving_targets.custom_fields`, `transactions.extra_attributes`, `recurring_plans.schedule_config`, `monthly_budgets.alert_rules` + 1 entitas sesi `refresh_tokens`) | Bab 6.1, 6.2, 6.3, Tabel 6.4.1 |
| ≥ 5 Fitur CRUDS Penuh | Kategori, Target, Transaksi, Rencana Berkala, Anggaran Bulanan | `UC-06`–`08`, `UC-12`–`13`, `FR-CAT/TGT/TRX/REC/BGT-*` |
| REST API Integration | Node.js/Express JSON + Retrofit/OkHttp | `IR-SW-2`, `IR-COM-1`, `IR-COM-2` |
| Database (Min MySQL, Dilarang Room) | PostgreSQL Cloud (tanpa Room/SQLite) | Bab 2.5, `IR-SW-1`, Bab 6.2 |
| File Storage (Simpan & Baca Lokal) | Ekspor PDF/CSV (`Context.filesDir/reports/`), Baca In-App, & Hapus | `UC-09`–`11`, `FR-FILE-1`–`4` |
| UI/UX Jetpack Compose | 100% Jetpack Compose Material 3 (Material You Light & Dark) | `IR-UI-1` |

**Tabel 6.4.1 — Pemetaan Eksplisit 6 Entitas Utama dan Field Dinamis (`JSONB`)**

| No | Tabel Basis Data | Nama Field Dinamis (`JSONB`) | Contoh Struktur & Kegunaan di UI Jetpack Compose |
| --- | --- | --- | --- |
| 1 | `users` | `preferences` | `{"currency":"IDR","theme":"dark"}` — pengaturan tema Material You & preferensi tampilan di layar Profil. |
| 2 | `categories` | `metadata` | `{"bawaan":true}` atau `{"batas":500000}` — penanda kategori bawaan dan metadata tambahan kategori. |
| 3 | `saving_targets` | `custom_fields` | `{"prioritas":"Tinggi","catatan_khusus":"Dana 6 bulan"}` — chip atribut dinamis buatan pengguna pada kartu & detail Target Tabungan. |
| 4 | `transactions` | `extra_attributes` | `{"metode":"QRIS","lokasi":"Kantin UMY"}` — detail metode pembayaran/tag tambahan pada riwayat & form Transaksi. |
| 5 | `recurring_plans` | `schedule_config` | `{"tgl":28,"remind":true}` atau `{"hari":"Senin"}` — konfigurasi jadwal pengingat berkala (`PRO`). |
| 6 | `monthly_budgets` | `alert_rules` | `{"warning_percent":80,"critical_percent":100}` — ambang batas peringatan persentase realisasi anggaran bulanan (`PRO`, validasi `0 <= warning_percent < critical_percent <= 100`). |

*(Catatan: Selain 6 entitas domain dengan field dinamis `JSONB` di atas yang tampil langsung di UI, terdapat 1 entitas pendukung autentikasi yaitu `refresh_tokens`, sehingga total basis data terdiri atas 7 tabel kuat yang saling terhubung.)*

---

## Appendix A: Glossary
* **Access Token:** Token JWT berumur pendek (15 menit) pada header `Authorization: Bearer` untuk mengakses resource API terproteksi.
* **AES-256-GCM:** Algoritme enkripsi simetris terautentikasi yang digunakan bersama kunci Android Keystore untuk mengenkripsi token dan cache offline sebelum disimpan pada DataStore / penyimpanan privat.
* **Atomicity (Atomisitas):** Sifat transaksi SQL (*all-or-nothing*) di mana seluruh langkah mutasi transaksi dan saldo target harus berhasil seluruhnya (`COMMIT`) atau dibatalkan seluruhnya (`ROLLBACK`).
* **Cardinality (Kardinalitas):** Batasan jumlah keterhubungan antar entitas dalam relasi ERD/RAT (misalnya *one-to-many* `1:N`).
* **CRUDS:** Singkatan dari *Create, Read, Update, Delete, dan Search*.
* **ERD (Notasi Chen):** Diagram konseptual basis data (persegi panjang untuk entitas kuat, belah ketupat untuk relasi beserta kardinalitas, elips untuk atribut dengan PK bergaris bawah, tanpa FK).
* **Field Dinamis (`JSONB`):** Kolom bertipe JSON biner pada PostgreSQL untuk atribut tambahan fleksibel tanpa mengubah skema tabel.
* **Kamus Data (Data Dictionary):** Dokumentasi struktur rinci seluruh field tabel beserta tabel contoh data secara terpisah.
* **Ownership (Kepemilikan Data):** Prinsip otorisasi di mana seluruh akses resource privat (`GET`, `POST`, `PUT`, `DELETE`, `Search`) dibatasi hanya untuk pemilik `user_id` yang sah.
* **RAT (Relasi Antar Tabel):** Skema relasional fisik yang memetakan tabel, kolom, tipe data (`UUID`, `TIMESTAMPTZ`, `JSONB`), `PK`, `FK`, dan aturan integritas (`RESTRICT`/`CASCADE`).
* **Rate Limiting:** Pembatasan jumlah permintaan HTTP per satuan waktu pada endpoint autentikasi sensitif untuk mencegah serangan *brute force*.
* **RBAC (Role-Based Access Control):** Pengendalian hak akses berdasarkan peran (`STANDARD` dan `PRO`) pada UI dan middleware backend.
* **Refresh Token & Rotation:** Token kriptografis 256-bit (disimpan sebagai hash `SHA-256`, TTL 7 hari) yang selalu dirotasi saat pembaruan sesi; deteksi penggunaan ulang token tercabut mencabut seluruh sesi aktif pengguna (*fail-closed*).
* **Role-Based UI:** Antarmuka Jetpack Compose yang menyesuaikan menu, badge, atau status terkunci sesuai role pengguna.
* **Snapshot Laporan:** Rekapitulasi finansial pada rentang tanggal tertentu yang disimpan sebagai file lokal (`PDF`/`CSV`).

---

## Appendix B: Analysis Models
Lampiran ini berfungsi sebagai **indeks terpusat seluruh 47 model analisis visual** (Use Case Diagram, Flowchart, Activity Diagram per operasi, ERD Notasi Chen, dan Skema Relasi Antar Tabel) yang telah disematkan pada bab utama dokumen SRS ini. Seluruh entri merujuk langsung ke **nomor gambar, subbab, dan nomor halaman di dalam dokumen ini** agar pembaca dapat menavigasi setiap model tanpa penggandaan gambar:

| No | Nomor Gambar | Jenis Model | Judul Model Analisis | Subbab | Halaman |
| --- | --- | --- | --- | --- | --- |
| 1 | Gambar 2.1 | Use Case Diagram (UML 2.5) | Use Case Diagram Utama Savers (Revisi v0.3) | 2.8 | 14 |
| 2 | Gambar 3.1.1 | Flowchart | Flowchart Autentikasi, Sesi JWT & Otorisasi | 3.1.4 | 25 |
| 3 | Gambar 3.1.2 | Activity Diagram | Activity Diagram Registrasi Akun | 3.1.4 | 26 |
| 4 | Gambar 3.1.3 | Activity Diagram | Activity Diagram Login & Penerbitan JWT | 3.1.4 | 27 |
| 5 | Gambar 3.1.4 | Activity Diagram | Activity Diagram Mekanisme Internal Auto Refresh & Rotasi Token | 3.1.4 | 28 |
| 6 | Gambar 3.1.5 | Activity Diagram | Activity Diagram Logout & Pencabutan Token | 3.1.4 | 29 |
| 7 | Gambar 3.1.6 | Activity Diagram | Activity Diagram Simulasi Perubahan Paket (`STANDARD <-> PRO`) | 3.1.4 | 30 |
| 8 | Gambar 3.2.1 | Flowchart | Flowchart Dashboard & Profil Pengguna | 3.2.4 | 32 |
| 9 | Gambar 3.2.2 | Activity Diagram | Activity Diagram Lihat Dashboard & Fallback Cache Offline | 3.2.4 | 33 |
| 10 | Gambar 3.2.3 | Activity Diagram | Activity Diagram Lihat Profil Pengguna | 3.2.4 | 34 |
| 11 | Gambar 3.2.4 | Activity Diagram | Activity Diagram Update Profil & Preferensi Dinamis | 3.2.4 | 35 |
| 12 | Gambar 3.3.1 | Flowchart | Flowchart Manajemen Kategori (CRUDS) | 3.3.4 | 37 |
| 13 | Gambar 3.3.2 | Activity Diagram | Activity Diagram Create Kategori Pribadi | 3.3.4 | 38 |
| 14 | Gambar 3.3.3 | Activity Diagram | Activity Diagram Read Daftar Kategori | 3.3.4 | 39 |
| 15 | Gambar 3.3.4 | Activity Diagram | Activity Diagram Update Kategori Pribadi | 3.3.4 | 40 |
| 16 | Gambar 3.3.5 | Activity Diagram | Activity Diagram Delete Kategori Pribadi | 3.3.4 | 41 |
| 17 | Gambar 3.3.6 | Activity Diagram | Activity Diagram Search & Filter Kategori | 3.3.4 | 42 |
| 18 | Gambar 3.4.1 | Flowchart | Flowchart Manajemen Target Tabungan (CRUDS) | 3.4.4 | 44 |
| 19 | Gambar 3.4.2 | Activity Diagram | Activity Diagram Create Target Tabungan | 3.4.4 | 45 |
| 20 | Gambar 3.4.3 | Activity Diagram | Activity Diagram Read Daftar & Detail Target Tabungan | 3.4.4 | 46 |
| 21 | Gambar 3.4.4 | Activity Diagram | Activity Diagram Update Target Tabungan | 3.4.4 | 47 |
| 22 | Gambar 3.4.5 | Activity Diagram | Activity Diagram Delete Target Tabungan | 3.4.4 | 48 |
| 23 | Gambar 3.4.6 | Activity Diagram | Activity Diagram Search & Filter Target Tabungan | 3.4.4 | 49 |
| 24 | Gambar 3.5.1 | Flowchart | Flowchart Manajemen Transaksi & Setoran (CRUDS) | 3.5.4 | 52 |
| 25 | Gambar 3.5.2 | Activity Diagram | Activity Diagram Create Transaksi & Rekonsiliasi Saldo | 3.5.4 | 53 |
| 26 | Gambar 3.5.3 | Activity Diagram | Activity Diagram Read Riwayat Transaksi | 3.5.4 | 54 |
| 27 | Gambar 3.5.4 | Activity Diagram | Activity Diagram Update Transaksi & Rekonsiliasi Ulang | 3.5.4 | 55 |
| 28 | Gambar 3.5.5 | Activity Diagram | Activity Diagram Delete Transaksi & Pengembalian Saldo | 3.5.4 | 56 |
| 29 | Gambar 3.5.6 | Activity Diagram | Activity Diagram Search & Filter Transaksi | 3.5.4 | 57 |
| 30 | Gambar 3.6.1 | Flowchart | Flowchart Rencana Setoran Berkala (CRUDS - PRO) | 3.6.4 | 59 |
| 31 | Gambar 3.6.2 | Activity Diagram | Activity Diagram Create Rencana Setoran Berkala (PRO) | 3.6.4 | 60 |
| 32 | Gambar 3.6.3 | Activity Diagram | Activity Diagram Read Rencana Setoran Berkala (PRO) | 3.6.4 | 61 |
| 33 | Gambar 3.6.4 | Activity Diagram | Activity Diagram Update Rencana Setoran Berkala (PRO) | 3.6.4 | 62 |
| 34 | Gambar 3.6.5 | Activity Diagram | Activity Diagram Delete Rencana Setoran Berkala (PRO) | 3.6.4 | 63 |
| 35 | Gambar 3.6.6 | Activity Diagram | Activity Diagram Search Rencana Setoran Berkala (PRO) | 3.6.4 | 64 |
| 36 | Gambar 3.7.1 | Flowchart | Flowchart Anggaran Bulanan (CRUDS - PRO) | 3.7.4 | 66 |
| 37 | Gambar 3.7.2 | Activity Diagram | Activity Diagram Create Anggaran Bulanan (PRO) | 3.7.4 | 67 |
| 38 | Gambar 3.7.3 | Activity Diagram | Activity Diagram Read Anggaran Bulanan (PRO) | 3.7.4 | 68 |
| 39 | Gambar 3.7.4 | Activity Diagram | Activity Diagram Update Anggaran Bulanan (PRO) | 3.7.4 | 69 |
| 40 | Gambar 3.7.5 | Activity Diagram | Activity Diagram Delete Anggaran Bulanan (PRO) | 3.7.4 | 70 |
| 41 | Gambar 3.7.6 | Activity Diagram | Activity Diagram Search Anggaran Bulanan (PRO) | 3.7.4 | 71 |
| 42 | Gambar 3.8.1 | Flowchart | Flowchart Ekspor & Baca File Laporan Lokal | 3.8.4 | 73 |
| 43 | Gambar 3.8.2 | Activity Diagram | Activity Diagram Ekspor & Simpan File Laporan (CSV / PDF PRO) | 3.8.4 | 74 |
| 44 | Gambar 3.8.3 | Activity Diagram | Activity Diagram Baca & Preview File Laporan Lokal | 3.8.4 | 75 |
| 45 | Gambar 3.8.4 | Activity Diagram | Activity Diagram Hapus File Laporan Lokal | 3.8.4 | 76 |
| 46 | Gambar 6.1 | ERD (Notasi Chen) | Entity Relationship Diagram (ERD) Savers — 7 Strong Entities | 6.1 | 80 |
| 47 | Gambar 6.2 | RAT (PostgreSQL) | Relasi Antar Tabel (RAT) Savers — Skema Relasional Fisik | 6.2 | 82 |
*Catatan Referensi Tambahan:* Selain 47 diagram analisis di atas, spesifikasi use case rinci tersedia pada **Tabel 2.1 s.d. Tabel 2.13** (Subbab 2.9). Dokumentasi mencakup **14 tabel penyajian pada Subbab 6.3, terdiri atas 7 tabel struktur kamus data dan 7 tabel contoh data untuk 7 tabel basis data**, sedangkan prototipe antarmuka interaktif Material You (24 layar Light & Dark Mode) dipublikasikan bersama kode proyek pada repository GitHub `https://github.com/faiqzzz/0216_Savers` (Referensi #11).

---

## Appendix C: Issues List
Daftar item operasional yang masih berstatus terbuka menjelang tahap implementasi (status wajib diperbarui menjadi tertutup segera setelah item diselesaikan agar tidak tertinggal pada rilis berikutnya):

1. **Konfirmasi Pendaftaran Tema MyKlass (Pertemuan ke-8) — *[Status: Terbuka]*:** Memastikan bukti pengisian G'Form tema `Savers` telah terverifikasi oleh dosen pengampu.
2. **Penetapan Layanan Hosting Cloud Final — *[Status: Terbuka]*:** Menentukan penyedia hosting final untuk PostgreSQL 16 Cloud (opsi kandidat: Neon / Supabase) dan REST API Node.js/Express (opsi kandidat: Render / Railway) sebelum tahap integrasi backend.
3. **Peninjauan Akademik & Pengesahan Sign Off SRS v0.3 — *[Status: Menunggu Review]*:** Melengkapi nama peninjau, tanda tangan, dan tanggal pada tabel *Reviewed By (Academic Reviewer)* serta halaman *Sign Off* setelah proses review SRS v0.3 oleh asisten dosen dan dosen pengampu selesai dilaksanakan.
