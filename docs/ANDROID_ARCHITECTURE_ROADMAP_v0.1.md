# Rancangan Arsitektur Awal & Roadmap Implementasi Android Savers

**Status:** Tahap 0 selesai (kerangka awal proyek Android Gradle Kotlin DSL lulus `:app:testDebugUnitTest` & `:app:assembleDebug`; fitur aplikasi **belum diimplementasikan**)  
**Versi Dokumen:** v0.2  
**Tanggal:** 13 Desember 2026  
**Repositori Frontend:** `0216_Savers`  
**Repositori Backend Terpisah:** `0216_API_Savers`

## Acuan Resmi

Dokumen ini disusun sebagai panduan arsitektur dan urutan kerja implementasi aplikasi Android **Savers**. Seluruh kebutuhan bisnis dan kontrak integrasi mengikuti dokumen acuan berikut tanpa mengubah isinya:

1. **Kebutuhan & Aturan Bisnis:** [`SRS_Savers_v0.4.pdf`](SRS_Savers_v0.4.pdf)
2. **Kontrak Integrasi REST API:** [`API_CONTRACT_v0.4.md`](API_CONTRACT_v0.4.md)
3. **Panduan Visual & Layar Material 3:** [`UI_UX_Design_Brief_Figcraft.md`](UI_UX_Design_Brief_Figcraft.md)

---

## 1. Stack Teknologi & Batasan Arsitektur

Mengacu pada `SRS_Savers_v0.4.pdf` dan Pedoman Project Akhir PAM 2026, aplikasi Android direncanakan menggunakan:

- **Bahasa & UI:** Kotlin + **Jetpack Compose Material 3** (mendukung Light & Dark Mode sesuai token desain Material You).
- **Navigasi:** **Jetpack Navigation Compose** dengan pemisahan graf autentikasi dan graf utama.
- **Arsitektur Presentasi:** **MVVM** dengan `ViewModel` dan **`StateFlow`** (aliran data satu arah / *unidirectional data flow* antara `Screen` dan `ViewModel`).
- **Komunikasi REST API:** **Retrofit + OkHttp** dengan serializer JSON **Kotlinx Serialization** ke layanan backend pada repositori terpisah `0216_API_Savers` sesuai `API_CONTRACT_v0.4.md`.
- **Dependency Injection:** Manual dependency injection melalui **`AppContainer`** (tanpa framework DI eksternal).
- **Konfigurasi SDK:** **`minSdk 26`**, **`compileSdk 36`**, dan **`targetSdk 36`**.
- **Pekerjaan Latar Belakang:** **WorkManager** untuk sinkronisasi pencabutan sesi saat logout offline dan penjadwalan pengingat lokal rencana setoran berkala.
- **Penyimpanan Lokal Aman:** **DataStore** untuk penyimpanan lokal yang diperlukan, dengan enkripsi token sesi menggunakan **AES-GCM** dan kunci **Android Keystore**; cache Dashboard terenkripsi; serta penyimpanan file laporan lokal (`Context.filesDir/reports/`) untuk arsip PDF/CSV.

### Larangan Tegas (Sesuai SRS & Pedoman)

- **Tidak menggunakan Room.**
- **Tidak menggunakan SQLite.**
- **Tidak menggunakan XML layout maupun View tradisional** (`Activity`/`Fragment` XML-based UI).
- **Tidak menyimpan seluruh data transaksi/target secara permanen di database lokal** untuk operasi CRUDS offline (seluruh operasi CRUDS kategori, target, transaksi, rencana berkala, dan anggaran bergantung pada backend REST API).

---

## 2. Rencana Struktur Paket & Lapisan MVVM

Struktur paket yang direncanakan untuk memisahkan tanggung jawab secara jelas dan memudahkan pengujian bertahap:

```text
app/src/main/java/com/savers/app/
├── core/
│   ├── config/          # Konfigurasi API_BASE_URL & flag build variant
│   ├── format/          # Formatter Rupiah (BigDecimal), tanggal ISO-8601 UTC & Asia/Jakarta
│   └── result/          # Pemetaan amplop { data, meta } & { error: { code, message, fields } }
├── data/
│   ├── remote/          # Definisi endpoint /api, DTO snake_case, interceptor Bearer & refresh rotation
│   ├── local/
│   │   ├── security/    # Enkripsi AES-256-GCM + Android Keystore (token & pending logout queue)
│   │   ├── cache/       # Cache terenkripsi khusus Dashboard (offline read-only)
│   │   └── reports/     # Penulisan atomik (.tmp -> rename), baca, dan hapus file PDF/CSV lokal
│   └── repository/      # Implementasi repository per domain (Auth, Profile, Dashboard, Category, Target, Transaction, Recurring, Budget, Report)
├── domain/
│   └── model/           # Model domain bersih (termasuk enum Role, TargetStatus, TransactionType, Frequency)
├── worker/              # WorkManager: OfflineLogoutWorker & RecurringReminderWorker
├── navigation/          # AuthGraph & MainGraph (5 tab bottom navigation)
└── ui/
    ├── theme/           # Material 3 ColorScheme, Typography, Shape
    ├── components/      # Komponen reusable (kartu saldo, field dinamis JSON key-value, banner offline, dialog konfirmasi)
    ├── auth/            # LoginScreen, RegisterScreen, AuthViewModel
    ├── dashboard/       # DashboardScreen, DashboardViewModel
    ├── categories/      # CategoriesScreen, CategoryFormSheet, CategoriesViewModel
    ├── targets/         # TargetsScreen, TargetDetailScreen, TargetFormScreen, TargetsViewModel
    ├── transactions/    # TransactionsScreen, TransactionFormScreen, TransactionsViewModel
    ├── planning/        # PlanningHubScreen (Rencana Berkala & Anggaran Bulanan PRO), PlanningViewModel
    ├── reports/         # ReportsScreen, LocalReportPreview (CSV/PDF reader), ReportsViewModel
    └── profile/         # ProfileScreen (termasuk simulasi paket dev/demo), ProfileViewModel
```

### Peta Navigasi (`Navigation Compose`)

- **`AuthGraph`:** `LoginScreen` ↔ `RegisterScreen`
- **`MainGraph` (Bottom Navigation Bar — 5 Tab):**
  1. **Beranda** (`DashboardScreen`) → pintasan ke `CategoriesScreen` & `ReportsScreen`
  2. **Target** (`TargetsScreen` → `TargetDetailScreen` / `TargetFormScreen`)
  3. **Transaksi** (`TransactionsScreen` → `TransactionFormScreen`)
  4. **Perencanaan** (`PlanningHubScreen`: tab `Rencana Berkala` & `Anggaran Bulanan`, dengan tampilan terkunci saat role `STANDARD`)
  5. **Profil** (`ProfileScreen` → simulasi paket `STANDARD` ↔ `PRO` pada build dev/demo, `CategoriesScreen`, `ReportsScreen`, dan aksi `Logout`)

---

## 3. Penyelarasan Klien terhadap `API_CONTRACT_v0.4.md`

Bagian ini merangkum perilaku wajib sisi Android agar selaras dengan backend `0216_API_Savers`:

| Area | Rencana Perilaku Klien Android |
|---|---|
| **Base URL & Prefix** | Menggunakan `API_BASE_URL` dari konfigurasi build variant (tanpa hardcode URL produksi) dengan prefix `/api` (tanpa `/api/v1`). |
| **Amplop Respons & Error** | Mem-parse `{ data }` / `{ data, meta }` untuk sukses serta `{ error: { code, message, fields } }` untuk gagal; menampilkan `message` berbahasa Indonesia dan memetakan `fields` ke error input form. |
| **Nominal & Waktu** | Mengirim dan membaca nominal sebagai string desimal (`BigDecimal`, contoh `"500000.00"`), tidak memakai `Double`/`Float` untuk kalkulasi finansial. Timestamp memakai ISO-8601 UTC (`Z`); tanggal bisnis, filter laporan, dan pengingat memakai zona waktu tetap `Asia/Jakarta`. |
| **Pagination & Filter** | Membaca `meta.limit`, `meta.offset`, `meta.count`, dan `meta.total_count` agar daftar parsial tidak dianggap seluruh data. Filter `/api/budgets` memakai `period_month` dan `period_year`. |
| **Target Tabungan** | DTO `POST /api/targets` dan `PUT /api/targets/{id}` **tidak pernah** menyertakan `current_amount` (karena backend menolak `422`). Menangani `403` batas 3 target `ACTIVE` pada `STANDARD` dan `409` saat hapus target yang sudah memiliki setoran. |
| **Transaksi & Idempotensi** | Saat pengguna mengonfirmasi simpan `POST /api/transactions`, klien membuat UUID v4 sekali untuk `transactions.id` dan memakai ID + payload yang sama bila melakukan retry setelah timeout jaringan (`200` jika identik, `409` jika payload beda). Saat mencatat dari kartu rencana berkala, sertakan `recurring_plan_id` hanya setelah konfirmasi pengguna. |
| **Field Dinamis JSONB** | Menyediakan editor key-value yang memvalidasi struktur root JSON object (bukan array/primitif) dan batas ukuran maksimal 16 KB sebelum dikirim ke backend. |

---

## 4. Penyimpanan Lokal, WorkManager, dan File Laporan

### 4.1 Penyimpanan Token & Sesi
- Access token (JWT, masa berlaku 15 menit) dan refresh token (opaque 256-bit, 7 hari) disimpan dalam penyimpanan lokal terenkripsi **AES-256-GCM** dengan kunci di **Android Keystore**.
- Ketika access token kedaluwarsa (`401`), klien melakukan `POST /api/auth/refresh` secara tersinkronisasi (menghindari pemakaian ulang refresh token secara paralel agar tidak memicu deteksi replay di server). Jika gagal (`401 REFRESH_TOKEN_INVALID` atau `AUTHENTICATION_FAILED`), sesi lokal dibersihkan dan pengguna diarahkan ke `LoginScreen`.
- **Logout online & offline:** Aplikasi segera menghapus token aktif dan cache Dashboard lokal. Jika perangkat sedang offline, salinan refresh token yang perlu dicabut dimasukkan ke antrean terenkripsi lokal dan dikirim oleh **WorkManager** ke `POST /api/auth/logout` saat koneksi tersedia. Worker menghentikan pekerjaan secara terminal saat menerima `200` (logout idempoten) atau jika `expires_at` terlampaui, dan melakukan retry dengan *exponential backoff* untuk `5xx`/`429` atau gangguan jaringan.

### 4.2 Cache Offline Dashboard
- Hanya data ringkasan **Dashboard** (`GET /api/dashboard`) yang di-cache secara lokal terenkripsi untuk mode baca offline beserta indikator banner offline (`Mode Offline • Cache Terakhir`).
- Seluruh operasi CRUDS (Kategori, Target, Transaksi, Rencana Berkala, Anggaran) dan pengambilan snapshot laporan memerlukan koneksi internet dan menampilkan pesan status koneksi yang jelas saat offline.

### 4.3 WorkManager untuk Pengingat Rencana Setoran Berkala (`PRO`)
- Pengingat dijadwalkan lokal oleh Android melalui **WorkManager** berdasarkan `frequency`, `next_run_date`, dan `schedule_config.remind_time` (default `08:00 Asia/Jakarta`).
- Pengingat **tidak pernah** memanggil `POST /api/transactions` secara otomatis; notifikasi hanya membuka alur konfirmasi *"Catat Setoran"* sehingga pengguna tetap menyetujui transaksi secara eksplisit.
- Jika pengguna diturunkan dari `PRO` ke `STANDARD` atau melakukan logout, seluruh jadwal pengingat lokal di **WorkManager** wajib dibatalkan.

### 4.4 File Laporan Lokal (PDF & CSV)
- Klien mengambil snapshot JSON historis melalui `GET /api/reports/summary?from=YYYY-MM-DD&to=YYYY-MM-DD&format=csv|pdf`.
- File CSV (untuk `STANDARD` & `PRO`) dan PDF (khusus `PRO`) dirender di sisi Android dan ditulis secara atomik (`.tmp` lalu rename) ke `Context.filesDir/reports/`.
- Arsip laporan dibaca kembali di dalam aplikasi (*in-app preview*) dan dapat dihapus langsung dari penyimpanan lokal tanpa melibatkan API backend.

---

## 5. Penanganan Role `STANDARD` dan `PRO`

- Role aktif pengguna (`STANDARD` atau `PRO`) ditampilkan pada UI (badge profil/dashboard, informasi batas 3 target `ACTIVE`, dan kartu informasi terkunci pada tab Perencanaan/ekspor PDF untuk `STANDARD`).
- **Pembatasan UI hanya bersifat pengalaman pengguna (UX), bukan mekanisme otorisasi.** Otorisasi aktual untuk seluruh fitur `PRO` tetap diverifikasi langsung terhadap PostgreSQL pada backend `0216_API_Savers`. Jika backend mengembalikan `403`, aplikasi menyelaraskan tampilan status paket pengguna.
- **Simulasi perubahan paket (`POST /api/auth/switch-plan`):** hanya ditampilkan/diaktifkan pada build development/demo sesuai konfigurasi backend (`ENABLE_PLAN_SIMULATION=true`), tidak untuk produksi. Setelah role diperbarui, klien mengganti pasangan token sesi baru dari respons server.
- **Saat downgrade `PRO → STANDARD`:** klien membatalkan pengingat lokal WorkManager dan menampilkan state terkunci pada menu PRO, tanpa menghapus arsip laporan lokal yang sudah tersimpan di perangkat.

---

## 6. Roadmap Implementasi Android Bertahap

Implementasi akan dikerjakan bertahap setelah keputusan stack teknis frontend dan kesiapan endpoint backend pada tahap terkait dikonfirmasi:

| Tahap | Ruang Lingkup Rencana | Ketergantungan Backend (`0216_API_Savers`) | Status |
|---|---|---|---|
| **Tahap 0 — Fondasi Proyek Android** | Inisialisasi proyek Gradle Kotlin DSL (`minSdk 26`, `compileSdk 36`, `targetSdk 36`), version catalog (`gradle/libs.versions.toml`), `AppContainer`, 1 `Activity`, theme Material 3 berbasis Compose, `Navigation Compose` dengan layar awal sementara, serta struktur paket `ui`, `navigation`, `viewmodel`, `data/remote`, `data/local`, dan `di`. | Kerangka dasar backend + `GET /api/health` (sudah tersedia di `0216_API_Savers`). | Selesai (kerangka minimum & build debug lulus) |
| **Tahap 1 — Autentikasi, Sesi & Profil** | Layar Login & Register, penyimpanan token terenkripsi (Android Keystore + AES-256-GCM), refresh token rotation, logout online/offline (`WorkManager`), `ProfileScreen` (`GET`/`PATCH /api/profile`), dan simulasi paket dev/demo (`POST /api/auth/switch-plan`). | Skema PostgreSQL + endpoint `/api/auth/*` dan `/api/profile`. | Belum dimulai |
| **Tahap 2 — Dashboard & Kategori** | `DashboardScreen` (termasuk `priority_target` & cache offline terenkripsi) dan CRUDS `CategoriesScreen` (kategori bawaan read-only vs kategori pribadi + field dinamis `metadata`). | Endpoint `/api/dashboard` dan `/api/categories`. | Belum dimulai |
| **Tahap 3 — Target Tabungan & Transaksi** | CRUDS `TargetsScreen` + detail/form (field dinamis `custom_fields`, validasi batas 3 target `ACTIVE` STANDARD, tanpa kirim `current_amount`) dan CRUDS `TransactionsScreen` (`DEPOSIT`/`INCOME`/`EXPENSE`, idempotensi `transactions.id` buatan klien, `extra_attributes`). | Endpoint `/api/targets` dan `/api/transactions` (rekonsiliasi atomik). | Belum dimulai |
| **Tahap 4 — Fitur `PRO` (Perencanaan)** | `PlanningHubScreen`: state terkunci `STANDARD` vs CRUDS `Rencana Setoran Berkala` (pengingat lokal `WorkManager` + alur konfirmasi `recurring_plan_id`) dan `Anggaran Bulanan` (`period_month`/`period_year`, status `NORMAL`/`WARNING`/`CRITICAL`, `alert_rules`). | Endpoint `/api/recurring-plans` dan `/api/budgets` (RBAC PostgreSQL). | Belum dimulai |
| **Tahap 5 — Laporan Lokal & Verifikasi Akhir** | Pengambilan snapshot `GET /api/reports/summary`, generator & penyimpanan atomik CSV/PDF lokal (`Context.filesDir/reports/`), *in-app reader* + hapus arsip, serta pengujian end-to-end (skenario sukses, validasi `422`, konflik `409`, akses silang `403`, downgrade `PRO`, dan offline). | Endpoint `/api/reports/summary` & seluruh API stabil. | Belum dimulai |

---

## 7. Keputusan Stack Teknis Frontend yang Telah Dikunci

Keputusan stack awal untuk proyek Android `0216_Savers` yang telah ditetapkan:

1. **UI & Navigasi:** Kotlin + Jetpack Compose Material 3 + Jetpack Navigation Compose (tanpa XML layout/View tradisional).
2. **Arsitektur State:** MVVM dengan `ViewModel` dan `StateFlow`.
3. **HTTP Client & JSON Serializer:** `Retrofit` + `OkHttp` dan `Kotlinx Serialization`.
4. **Dependency Injection:** Manual DI melalui `AppContainer`.
5. **Konfigurasi SDK:** `minSdk 26`, `compileSdk 36`, `targetSdk 36`.
6. **Penyimpanan Lokal:** `DataStore` untuk penyimpanan lokal yang diperlukan, dengan enkripsi token menggunakan **AES-GCM** memakai kunci **Android Keystore** (dilarang menggunakan Room dan SQLite).

Keputusan teknis minor yang masih ditunda hingga tahap fitur terkait:
- Pendekatan render & preview PDF/CSV lokal (`android.graphics.pdf.PdfDocument` + `PdfRenderer` bawaan Android pada Tahap 5).
- Skema final `API_BASE_URL` produksi/demo saat hosting backend `0216_API_Savers` ditetapkan.
