# Savers

Savers adalah rancangan aplikasi Android untuk membantu pengguna merencanakan target tabungan, mencatat transaksi, dan melihat ringkasan finansial.

Repository ini digunakan untuk Project Akhir mata kuliah Pengembangan Aplikasi Mobile 2026 sebagai repositori aplikasi Android (frontend). Layanan backend REST API dikelola secara terpisah pada repositori [`0216_API_Savers`](https://github.com/faiqzzz/0216_API_Savers). Dokumen SRS utama disusun di Google Docs.

## Dokumen SRS, Kontrak API & Desain

- [SRS Savers — Google Docs](https://docs.google.com/document/d/15so5JyJsKTVwFuSzWbWM98Xkp1HAo5C1/edit?usp=sharing&ouid=115803387639461553803&rtpof=true&sd=true)
- [SRS Savers v0.4 Final (PDF, 98 Halaman)](docs/SRS_Savers_v0.4.pdf)
- [Laporan Audit Konsistensi SRS v0.4](docs/FINAL_AUDIT_REPORT.md)
- [Kontrak REST API Savers v0.6 (Aktif, sinkron dengan `0216_API_Savers`)](docs/API_CONTRACT_v0.6.md) *(riwayat: [`v0.4`](docs/API_CONTRACT_v0.4.md), [`v0.5`](docs/API_CONTRACT_v0.5.md))*
- [Rancangan Arsitektur Awal & Roadmap Implementasi Android v0.1](docs/ANDROID_ARCHITECTURE_ROADMAP_v0.1.md)
- [Design Brief UI/UX Material You (24 Layar Light & Dark Mode)](docs/UI_UX_Design_Brief_Figcraft.md)

SRS mengikuti template resmi mata kuliah dan Pedoman Project Akhir PAM 2026. Cakupan dokumen meliputi Bab 1–6 serta Appendix A–C, termasuk Use Case Diagram UML 2.5 (`UC-01`–`UC-13`), 8 Flowchart dan 36 Activity Diagram per operasi, ERD Notasi Chen (7 entitas kuat, 49 atribut konseptual), Relasi Antar Tabel PostgreSQL 16 (60 kolom fisik), serta 14 tabel Kamus Data dan contoh data UUID v4.

## Ringkasan proyek

Savers dirancang untuk membantu pengguna membuat target tabungan dengan nominal dan tenggat, mencatat setoran serta transaksi umum, mengatur rencana setoran berkala (`PRO`), mengelola anggaran bulanan (`PRO`), dan melihat ringkasan keuangan. Aplikasi juga menyediakan ekspor serta pembacaan kembali laporan PDF/CSV secara lokal, serta pembedaan hak akses berbasis peran (`STANDARD` dan `PRO`) termasuk simulasi perubahan paket di halaman Profil.

## Teknologi dan batasan proyek

- **Android UI & Navigasi:** Kotlin, Jetpack Compose Material 3, Jetpack Navigation Compose (`minSdk 26`, `compileSdk 36`, `targetSdk 36`).
- **Arsitektur & DI:** MVVM dengan `ViewModel` + `StateFlow` dan manual dependency injection melalui `AppContainer`.
- **Jaringan & Serialisasi:** Retrofit + OkHttp dan Kotlinx Serialization (`docs/API_CONTRACT_v0.6.md`).
- **Penyimpanan Lokal:** DataStore untuk penyimpanan lokal yang diperlukan (token dienkripsi AES-GCM memakai kunci Android Keystore) serta penyimpanan file laporan lokal PDF/CSV (`Context.filesDir/reports/`). **Room, SQLite, XML layout, dan View tradisional tidak digunakan.**
- **Backend (repositori terpisah `0216_API_Savers`):** REST API JSON dengan Node.js/Express dan PostgreSQL cloud (6 entitas utama berelasi dengan field dinamis `JSONB`), autentikasi JWT + refresh token, serta RBAC (`STANDARD` & `PRO`).

## Kerangka Proyek Android (Tahap 0)

Struktur sumber utama pada modul `:app` (`com.savers.app`):

```text
app/src/main/java/com/savers/app/
├── SaversApplication.kt               # Inisialisasi manual DI AppContainer
├── MainActivity.kt                    # Satu-satunya Activity (Jetpack Compose)
├── di/AppContainer.kt                 # Kontainer manual DI
├── data/
│   ├── remote/                        # AuthApi, DashboardApi, ProfileApi, CategoryApi, TargetApi, TransactionApi, RecurringPlanApi, BudgetApi, ReportApi, TokenRefreshCoordinator & ApiEnvelope
│   ├── repository/                    # Auth, Dashboard, Profile, Category, Target, Transaction, RecurringPlan, Budget, Report repositories & SessionManager
│   └── local/                         # AppDataStore, AndroidKeystoreCrypto (AES-GCM), SecureTokenStorage, FileDashboardCacheStorage, DataStorePendingRevocationStorage, PendingRevocationWorker, WorkManagerRecurringReminderScheduler, LocalReportStorage
├── viewmodel/                         # ViewModel auth/session restore, Dashboard, Profil, Kategori, Target, Transaksi, Rencana Berkala, Anggaran, dan Laporan (StateFlow)
├── navigation/                        # AppRoute & SaversNavHost
└── ui/
    ├── theme/                         # Theme Material 3 (Color, Type, Theme)
    ├── auth/                          # SessionRestore, Login/Register, dan Dashboard Compose (termasuk Ringkasan Anggaran PRO)
    ├── profile/                       # ProfileScreen (baca/edit profil, logout, simulasi paket dev/demo)
    ├── categories/                    # CategoriesScreen & CategoryColorPicker (CRUDS kategori pribadi)
    ├── targets/                       # TargetsScreen & TargetFormFormatting (CRUDS penuh Target Tabungan)
    ├── transactions/                  # TransactionsScreen (CRUDS Transaksi & Setoran Target)
    ├── recurring/                     # RecurringPlansScreen (CRUDS Rencana Setoran Berkala PRO + konfirmasi setoran)
    ├── budgets/                       # BudgetsScreen (CRUDS Anggaran Bulanan PRO & indikator ambang peringatan)
    ├── reports/                       # ReportsScreen (ekspor CSV/PDF atomik & arsip lokal offline)
    └── initial/InitialFoundationScreen.kt
```

Verifikasi build lokal (Windows PowerShell, membutuhkan JDK 17–25 seperti JBR Android Studio dan Android SDK API 36):

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

Konfigurasi `API_BASE_URL` default pada `gradle.properties` mengarah ke backend cloud HTTPS di Render (`https://savers-api-qn70.onrender.com/api/`) dan dapat ditimpa untuk pengembangan lokal lewat `local.properties` atau argumen `-PAPI_BASE_URL=http://10.0.2.2:3000/api/`.

## Status

- [x] Repository publik dibuat.
- [x] README proyek disusun dan diperbarui berkala tiap minggu.
- [x] SRS v0.4 difinalisasi dan diaudit sesuai template mata kuliah dan Pedoman PAM 2026 (98 halaman).
- [x] Seluruh 47 model analisis SRS dilengkapi (Use Case UML 2.5, 8 Flowchart, 36 Activity Diagram per operasi, ERD Notasi Chen, dan RAT PostgreSQL 16).
- [x] Prototipe UI/UX Material You (24 layar Light & Dark Mode) dan brief desain dirancang.
- [x] Kontrak REST API diselaraskan hingga [`docs/API_CONTRACT_v0.6.md`](docs/API_CONTRACT_v0.6.md) dan rancangan arsitektur awal serta roadmap implementasi Android disusun.
- [x] Kerangka awal proyek Android Gradle Kotlin DSL Tahap 0 disiapkan (1 `Activity`, Compose Material 3, Navigation Compose, `ViewModel` + `StateFlow`, `AppContainer`, Retrofit/OkHttp/Kotlinx Serialization, DataStore + AES-GCM Android Keystore) dan lulus `:app:testDebugUnitTest` serta `:app:assembleDebug`.
- [x] Login/Register terhubung ke API backend dengan penyimpanan token terenkripsi (AES-GCM Android Keystore), dan Dashboard inti membaca ringkasan melalui `GET /api/dashboard` (build debug terakhir sukses).
- [x] CRUDS penuh Target Tabungan (`GET`/`POST`/`PUT`/`DELETE /api/targets`, baca kategori `GET /api/categories`, validasi kepemilikan & penolakan hapus jika memiliki setoran) beserta penyempurnaan UX form target Android (DatePicker Material 3, format Rupiah `BigDecimal`, status edit `Aktif`/`Dijeda`, field dinamis terarah, dan dialog konfirmasi hapus) terhubung di backend dan Android.
- [x] Fondasi CRUDS Transaksi & Setoran Target (`GET`/`POST`/`PUT`/`DELETE /api/transactions` untuk `DEPOSIT`, `INCOME`, `EXPENSE`, idempotensi UUID, rekonsiliasi saldo & status target atomik `COMPLETED`/`PAUSED`, serta layar Transaksi Android dengan pencarian/filter, validasi sisa target, edit, dan hapus) terhubung di backend dan Android.
- [x] CRUDS penuh Kategori (`GET`/`POST`/`PUT`/`DELETE /api/categories` untuk kategori bawaan baca-saja dan kategori pribadi, penolakan `403` untuk bawaan/akun lain & `409` saat direferensikan, serta layar Kelola Kategori Android dengan visual color picker & live search) terhubung di backend dan Android.
- [x] Halaman Profil (`GET`/`PATCH /api/profile` dengan email read-only, tampilan akun & paket, logout yang mencabut sesi server + menghapus token lokal terenkripsi, serta simulasi paket khusus build debug/demo) terhubung di backend dan Android.
- [x] Rencana Setoran Berkala (`PRO`) (`GET`/`POST`/`PUT`/`DELETE /api/recurring-plans` dengan verifikasi role `PRO` langsung di PostgreSQL, alur konfirmasi manual `Catat Setoran` non-otomatis, layar terkunci untuk `STANDARD`, dan penjadwalan pengingat lokal WorkManager yang dibatalkan saat logout/downgrade) terhubung di backend dan Android.
- [x] Anggaran Bulanan (`PRO`) dan Ringkasan Dashboard PRO (`GET`/`POST`/`PUT`/`DELETE /api/budgets` dengan verifikasi role `PRO` langsung di PostgreSQL, kalkulasi pemakaian/sisa/ambang `NORMAL`/`WARNING`/`CRITICAL` zona `Asia/Jakarta`, integrasi `budget_summary` ke `GET /api/dashboard` khusus `PRO`, layar terkunci untuk `STANDARD`, serta sinkronisasi Dashboard setelah perubahan anggaran/transaksi/role) terhubung di backend dan Android.
- [x] Ringkasan Laporan, Ekspor CSV/PDF, & Arsip Lokal (`GET /api/reports/summary` dengan batas rentang 366 hari, 5.000 baris, 10 MB, saldo target historis per akhir tanggal `to`, PDF khusus `PRO` dari PostgreSQL, sanitasi formula injection CSV, penyimpanan atomik `.tmp` → `Context.filesDir/reports/`, serta pratinjau & hapus arsip lokal offline) terhubung di backend dan Android.
- [x] Refresh token otomatis & pemulihan sesi startup Android (`TokenRefreshCoordinator` single-flight + `TokenRefreshAuthenticator` maksimal 1 retry tanpa deadlock, pengecualian endpoint publik `login`/`register`/`refresh`/`logout`, sinkronisasi role/user via `SessionManager`, pembersihan sesi & redirect ke Login saat refresh gagal/kedaluwarsa/replay, serta `SessionRestoreScreen` saat aplikasi dibuka kembali).
- [x] Cache Dashboard offline terenkripsi & mode baca-saja (`FileDashboardCacheStorage` AES-256-GCM Android Keystore + penulisan atomik `.tmp`, ikatan `user_id` + penghapusan saat logout/ganti akun/ganti paket, pembersihan data PRO saat downgrade `PRO → STANDARD`, banner **Mode Offline — Baca Saja** beserta waktu snapshot WIB, serta empty state offline bila cache belum tersedia).
- [x] Antrean pencabutan logout offline via WorkManager (`DataStorePendingRevocationStorage` AES-256-GCM Android Keystore + `PendingRevocationWorker` dengan constraint jaringan `CONNECTED` dan exponential backoff, penghapusan sesi/cache/pengingat seketika saat logout offline, pembersihan terminal saat `200` atau lewat `expires_at`, dukungan multi-item idempoten, serta isolasi penuh dari sesi login baru).
- [x] Backend REST API & database PostgreSQL 16 di-deploy ke cloud (**Render HTTPS** + **Neon PostgreSQL Singapore**), migrasi & seed 9 kategori bawaan terverifikasi, dan klien Android diarahkan ke `https://savers-api-qn70.onrender.com/api/`.

Seluruh fitur utama sesuai SRS v0.4 dan kontrak v0.6 (Login/Register, refresh token otomatis & pemulihan sesi startup, antrean pencabutan logout offline WorkManager, Dashboard inti + Ringkasan Anggaran PRO + cache offline terenkripsi, halaman Profil & Logout, CRUDS penuh Kategori, Target Tabungan, Transaksi & Setoran Target, Rencana Setoran Berkala `PRO`, Anggaran Bulanan `PRO`, serta Ringkasan Laporan + Ekspor CSV/PDF & Arsip Lokal) telah diimplementasikan, diaudit, dan dihubungkan ke backend cloud HTTPS (`27/27` tes backend lulus; unit test & build APK Android lulus).

## Progres

| Tanggal | Minggu | Progres |
| --- | --- | --- |
| 2026-11-20 | Week 1 | Repository dibuat. |
| 2026-11-21 | Week 1 | Repository dikembalikan ke keadaan awal untuk memulai ulang dokumentasi proyek; README diperbarui untuk merujuk SRS di Google Docs. |
| 2026-11-25 | Week 2 | Finalisasi SRS v0.2 (role `STANDARD` & `PRO`, 6 entitas `JSONB`, 5 fitur CRUDS penuh, simpan & baca PDF/CSV lokal) beserta 19 diagram UML, Flowchart, Activity, ERD, dan RAT. |
| 2026-12-06 | Week 3 | Penyusunan prototipe UI/UX Material You (Figcraft), pembaruan 47 model analisis SRS (Use Case UML 2.5, 36 Activity Diagram per operasi, ERD Chen, RAT PostgreSQL 16), baseline SRS v0.3, serta finalisasi & audit konsistensi SRS v0.4 (98 halaman). |
| 2026-12-13 | Week 4 | Penyelarasan kontrak API v0.4, penyusunan arsitektur & roadmap Android (`docs/ANDROID_ARCHITECTURE_ROADMAP_v0.1.md`), inisialisasi kerangka proyek Android Gradle Kotlin DSL Tahap 0, serta fondasi UI dan validasi form Login/Register. |
| 2026-12-18 | Week 5 | Penyelarasan validasi password & kontrak API hingga `docs/API_CONTRACT_v0.6.md`, integrasi Login/Register ke backend dengan penyimpanan token terenkripsi, serta implementasi layar Dashboard inti (`GET /api/dashboard`) dengan build debug terakhir sukses. |
| 2026-12-19 | Week 5 | Implementasi halaman Profil & Logout (`GET`/`PATCH /api/profile`, `POST /api/auth/logout`, simulasi paket dev/demo), CRUDS penuh Kategori (visual color picker & live search), CRUDS penuh Target Tabungan (`GET`/`POST`/`PUT`/`DELETE /api/targets` + DatePicker & format Rupiah), serta fondasi CRUDS Transaksi & Setoran Target (`GET`/`POST`/`PUT`/`DELETE /api/transactions`, idempotensi & rekonsiliasi saldo atomik). |
| 2026-12-20 | Week 5 | Implementasi fitur `PRO` Rencana Setoran Berkala, Anggaran Bulanan (`PRO`) & Ringkasan Dashboard PRO, Ringkasan Laporan + Ekspor CSV/PDF & Arsip Lokal, refresh token otomatis single-flight & pemulihan sesi startup Android, cache Dashboard offline terenkripsi AES-256-GCM dan mode baca-saja, serta antrean pencabutan logout offline terenkripsi (`pending_revocations`) via WorkManager. |
| 2026-12-28 | Week 6 | Audit akhir lintas fitur, deployment backend & PostgreSQL cloud (Render HTTPS + Neon Singapore), verifikasi live endpoint produksi (`/api/health` & CRUDS Neon), penyelarasan validasi sesuai SRS v0.4, redesign UI Jetpack Compose (botanical emerald fintech, floating bottom bar, font Inter Variable global, Dark Mode), dan build APK final. |

Pedoman proyek meminta pembaruan progres sekurang-kurangnya sekali setiap minggu dan minimal 30 commit nyata. Commit akan dibuat bertahap untuk mencatat perubahan yang benar-benar dikerjakan.

## Catatan

Nama repository `0216_Savers` mengikuti format pedoman dengan asumsi `0216` adalah empat digit terakhir NIM. Pastikan asumsi ini benar sebelum pengumpulan.
