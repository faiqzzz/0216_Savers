# Savers — Detailed UI/UX & Figcraft Vibe Design Brief

Acuan desain UI/UX untuk aplikasi Android **Savers** (100% selaras dengan **SRS v0.2** dan **Jetpack Compose Material 3**).

---

## 1. Vibe & Visual Direction
* **Konsep Visual:** *Calm Modern Fintech* (bersih, lega, terpercaya, bernuansa finansial modern seperti Bank Jago / Bibit / Wise, namun 100% mengikuti komponen native **Android Material 3** agar mudah ditranslasikan 1:1 ke Jetpack Compose).
* **Viewport:** Mobile Android `412 x 915` (Material 3 standard) dengan corner radius kartu `16dp`–`20dp`, tombol `12dp`, dan padding horizontal `16dp`.
* **Bahasa & Format:** Bahasa Indonesia penuh, mata uang Rupiah (`Rp 12.500.000`) menggunakan angka *tabular* (`tabular-nums`).

### Design Tokens (Color Palette)
| Token | Hex | Penggunaan |
| --- | --- | --- |
| `Primary` | `#0F766E` | Deep Emerald — tombol utama, ikon aktif, header saldo tabungan |
| `Primary Container` | `#CCFBF1` | Highlight chip aktif, ikon background |
| `Secondary / Mint` | `#10B981` | Indikator progres tabungan, transaksi pemasukan/setoran |
| `Background` | `#F7F9F8` | Soft Alabaster — latar layar agar kartu putih menonjol |
| `Surface / Card` | `#FFFFFF` | Kartu utama dengan border halus `1dp #E2E8F0` |
| `Pro Accent` | `#D97706` / `#FEF3C7` | Warm Gold — badge `PRO`, ikon gembok fitur terkunci, kartu upgrade |
| `Expense / Error` | `#DC2626` / `#FEE2E2` | Nominal pengeluaran, validasi form, peringatan anggaran > 90% |
| `Text Primary` | `#0F172A` | Judul, nominal utama |
| `Text Secondary` | `#64748B` | Label, tanggal, deskripsi pendukung |

### Typography
* **Display & Headings / Angka Saldo:** `Plus Jakarta Sans` (SemiBold / Bold, `tabular-nums`)
* **Body & Form Labels:** `Inter` (Regular / Medium)

---

## 2. Peta Navigasi (`Navigation Compose`)
* **`AuthGraph`:** `LoginScreen` ↔ `RegisterScreen`
* **`MainGraph` (Bottom Navigation Bar — 5 Tab):**
  1. **Beranda** (`DashboardScreen`) → shortcut ke `CategoriesScreen` & `ReportsScreen`
  2. **Target** (`TargetsScreen` → `TargetDetailScreen` / `TargetFormScreen`)
  3. **Transaksi** (`TransactionsScreen` → `TransactionFormScreen`)
  4. **Perencanaan** (`PlanningHubScreen`: segmented tab `Rencana Berkala` & `Anggaran Bulanan` — fitur `PRO`)
  5. **Profil** (`ProfileScreen` → `Simulasi Paket STANDARD ↔ PRO`, `CategoriesScreen`, `ReportsScreen`)

---

## 3. Master Prompt untuk Figcraft (Copy-Paste Pertama)

> Design a modern, clean Indonesian personal savings & finance Android mobile app named **"Savers"** using **Material Design 3** (412x915px).
> **Aesthetic Vibe:** Calm modern fintech (inspired by Wise & Bank Jago) — airy layout, soft off-white background (`#F7F9F8`), crisp white rounded cards (`16px` radius, `1px #E2E8F0` border), Deep Emerald primary (`#0F766E`), Mint Green accents (`#10B981`) for savings/income, Coral Red (`#DC2626`) for expenses, and Warm Gold (`#D97706` on `#FEF3C7`) for **PRO** badges.
> **Typography:** Plus Jakarta Sans for bold headings and Rupiah currency (`Rp 15.750.000`), Inter for clean UI labels.
> All text MUST be in **Bahasa Indonesia** with Rupiah (`Rp`) currency. Use clean Material 3 icons, subtle shadows, clear visual hierarchy, and bottom navigation bar (`Beranda`, `Target`, `Transaksi`, `Rencana`, `Profil`).

---

## 4. Prompt Detail Per Layar (Copy-Paste Satu per Satu di Figcraft)

### Screen 1 — Login & Register (`AuthGraph`)
> Create 2 mobile screens side-by-side for **Savers** (Material 3, Bahasa Indonesia):
> 1. **Layar Masuk (Login):** Top subtle emerald header logo "Savers" + tagline "Rencanakan tabungan lebih terarah". Clean white card with Material 3 outlined text fields for `Email` and `Kata Sandi` (with show/hide eye icon and subtle inline validation state), full-width Deep Emerald button `Masuk`, divider, and link `Belum punya akun? Daftar`.
> 2. **Layar Daftar (Register):** Fields for `Nama Lengkap`, `Email`, `Kata Sandi (min. 8 karakter)`, `Konfirmasi Kata Sandi`, info note "Akun baru dimulai dengan paket STANDARD", Deep Emerald CTA `Buat Akun`, and link `Sudah punya akun? Masuk`.

### Screen 2 — Dashboard Beranda (Versi `STANDARD` vs Versi `PRO`)
> Create 2 mobile screens comparing **Beranda (Dashboard)** for `STANDARD` vs `PRO` users in **Savers** (Material 3, Bahasa Indonesia):
> - **Top bar:** Greeting "Halo, Ridho" + pill badge (`STANDARD` in slate gray OR `PRO` in warm gold) + icon button for `Arsip Laporan` & `Kategori`.
> - **Optional compact pill banner:** subtle offline status indicator example (`Mode Offline • Cache Terakhir`).
> - **Hero Balance Card (Deep Emerald gradient `#0F766E` to `#115E59`):** "Total Tabungan Terkumpul", bold `Rp 18.450.000`, small progress chip `+Rp 1.200.000 bulan ini`.
> - **2-Column Cashflow Summary Row (strictly separated from savings):** Card 1 `Pemasukan Bulan Ini` (`Rp 6.500.000` in Mint Green), Card 2 `Pengeluaran Bulan Ini` (`Rp 3.150.000` in Coral Red).
> - **Target Prioritas Section:** 2 clean cards with category icon, title ("Dana Darurat", "Laptop Kerja"), progress bar (68%, 42%), `Rp 10.200.000 / Rp 15.000.000`, deadline badge.
> - **Bottom Section (Role-Based UI difference):**
>   - On **STANDARD** screen: Locked gold-bordered card with lock icon: `Anggaran & Analitik Lanjutan` + badge `PRO` + button `Aktifkan PRO di Profil`.
>   - On **PRO** screen: Live `Ringkasan Anggaran Bulanan` card with category progress bars (Makanan 72%, Transportasi 45%) and mini trend chart.
> - **Bottom Navigation Bar:** `Beranda` (active), `Target`, `Transaksi`, `Rencana`, `Profil`.

### Screen 3 — Target Tabungan (List CRUDS + Form dengan Field Dinamis)
> Create 2 mobile screens for **Target Tabungan** in **Savers** (Material 3, Bahasa Indonesia):
> 1. **Daftar Target Tabungan:** Search bar `Cari target tabungan...`, horizontal filter chips (`Semua`, `Aktif`, `Selesai`, `Dijeda`), subtle banner for STANDARD user `2/3 Target Aktif (Upgrade PRO untuk tanpa batas)`. Vertical list of rich target cards showing category icon, title, circular/linear progress bar, collected vs target Rp amount, deadline date, dynamic field tags (e.g. `Prioritas: Tinggi`), and overflow menu (Edit / Hapus). Emerald FAB `+ Target`.
> 2. **Form Tambah/Edit Target:** Material 3 fields for `Judul Target`, `Kategori` dropdown, `Nominal Target (Rp)`, `Tenggat Waktu` date picker, `Status` selector, and a distinct section **"Field Dinamis (Atribut Tambahan)"** with editable key-value rows (e.g. `Prioritas` = `Tinggi`, `Motivasi` = `Keamanan finansial`) + button `+ Tambah Field Dinamis`. Primary CTA `Simpan Target`.

### Screen 4 — Transaksi & Setoran (List CRUDS + Form)
> Create 2 mobile screens for **Transaksi & Setoran** in **Savers** (Material 3, Bahasa Indonesia):
> 1. **Riwayat Transaksi:** Search bar `Cari catatan transaksi...`, filter chips (`Semua`, `Setoran`, `Pemasukan`, `Pengeluaran`) + date range filter button. Grouped by date ("Hari Ini", "Kemarin"). Each row has tinted category icon, note title, category & target chip (for `Setoran`), dynamic attribute pill (e.g. `QRIS`), and color-coded amount (`+Rp 500.000` emerald for Setoran, `+Rp 5.000.000` green for Pemasukan, `-Rp 45.000` red for Pengeluaran). FAB `+ Catat`.
> 2. **Form Catat Transaksi:** 3-segment toggle (`Setoran Target`, `Pemasukan`, `Pengeluaran`), large currency input `Rp 500.000`, `Pilih Target Tabungan` dropdown (highlighted when Setoran), `Kategori` selector, `Tanggal`, `Catatan`, and **"Atribut Tambahan (Field Dinamis)"** (`Metode Pembayaran`, `Lokasi`, `+ Tambah Atribut`). Primary CTA `Simpan Transaksi`.

### Screen 5 — Manajemen Kategori (CRUDS)
> Create a mobile screen for **Manajemen Kategori** in **Savers** (Material 3, Bahasa Indonesia):
> - Top app bar with back button, title `Kategori`, and search bar `Cari kategori...`.
> - Filter tabs: `Semua`, `Tabungan`, `Pemasukan`, `Pengeluaran`.
> - Section 1: **Kategori Bawaan** — cards with colored icon, name ("Dana Darurat", "Gaji", "Makanan"), subtle gray badge `Bawaan` (no edit/delete buttons, read-only).
> - Section 2: **Kategori Pribadi** — cards with custom color icon, name ("Hobi Fotografi", "Freelance"), dynamic metadata chip (`Batas wajar: Rp 500rb`), and Edit/Delete icon buttons.
> - FAB `+ Kategori` (plus a compact bottom-sheet preview showing Name, Type, Icon/Color picker, and Dynamic Metadata field).

### Screen 6 — Perencanaan PRO: Rencana Setoran Berkala & Anggaran Bulanan (Locked vs Unlocked)
> Create 3 mobile screens for the **Perencanaan (`PRO`)** tab in **Savers** (Material 3, Bahasa Indonesia):
> 1. **Tampilan Terkunci (`STANDARD` Role):** Clean blurred/preview cards in background with a centered Material 3 paywall-style info card (gold lock icon, `Fitur Khusus Paket PRO`, bullet benefits: Rencana Setoran Berkala, Anggaran Bulanan, Ekspor PDF, Target Tanpa Batas, and emerald CTA `Buka Profil untuk Simulasi PRO`).
> 2. **Rencana Setoran Berkala (`PRO` Active):** Segmented control (`Rencana Berkala` active | `Anggaran Bulanan`). Search bar + frequency filter (`Harian`, `Mingguan`, `Bulanan`). Cards showing target name, routine amount `Rp 250.000 / Minggu`, next date `Senin, 1 Des 2026`, Material 3 Switch toggle (`Aktif`), button `Catat Setoran Sekarang`, and edit/delete actions. FAB `+ Rencana`.
> 3. **Anggaran Bulanan (`PRO` Active):** Segmented control (`Rencana Berkala` | `Anggaran Bulanan` active). Month selector `< November 2026 >` + search bar. Cards per expense category ("Makanan & Minuman", "Transportasi") showing spent vs limit (`Rp 1.250.000 / Rp 1.500.000`), progress bar turning amber/red at 83% with alert badge `Mendekati Batas (80%)`, and edit/delete actions. FAB `+ Anggaran`.

### Screen 7 — Laporan, Ekspor (CSV/PDF) & Arsip File Lokal
> Create a mobile screen for **Laporan & Arsip Lokal** in **Savers** (Material 3, Bahasa Indonesia):
> - **Section 1 — Buat Snapshot Laporan:** Date range picker (`01 Nov 2026 – 25 Nov 2026`), mini summary preview card (Total Setoran, Pemasukan, Pengeluaran). Two action buttons side-by-side: Outlined emerald button `Ekspor CSV` (available for all) and Filled gold/emerald button `Ekspor PDF` with `PRO` badge (locked icon if STANDARD).
> - **Section 2 — Arsip File Tersimpan (Penyimpanan Lokal):** List of locally saved files (`Laporan_Nov_2026.pdf`, `Transaksi_Nov_2026.csv`) showing file type badge (`PDF`/`CSV`), file size (`124 KB`), timestamp, and action icons (`Baca / Preview`, `Bagikan`, `Hapus`).
> - Include a small overlay/sheet preview showing the in-app **CSV/PDF Reader** displaying parsed transaction rows directly inside the app.

### Screen 8 — Profil & Simulasi Perubahan Paket (`STANDARD` ↔ `PRO`)
> Create a mobile screen for **Profil & Pengaturan** in **Savers** (Material 3, Bahasa Indonesia):
> - Profile header with avatar initials `RF`, name `Ridho Faiq Ahmad`, email `ridho@savers.app`, and prominent role badge (`STANDARD` or `PRO`).
> - **Highlight Card — Status Paket & Demo Otorisasi:** Clear card explaining current plan, with a prominent toggle/button **"Simulasi Upgrade ke PRO"** (or **"Kembalikan ke STANDARD"** when PRO) and helper caption: *"Memperbarui role di database & menerbitkan JWT baru secara instan"*.
> - **Preferensi Dinamis (JSONB):** Editable rows for `Mata Uang` (`IDR`), `Target Tabungan Bulanan` (`Rp 2.000.000`), `Notifikasi Pengingat` (Switch).
> - **Menu Pintasan:** `Kelola Kategori`, `Arsip Laporan Lokal (PDF/CSV)`, and red outlined button `Keluar (Logout)`.
