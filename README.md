# Savers

Savers adalah rancangan aplikasi Android untuk membantu pengguna merencanakan target tabungan, mencatat transaksi, dan melihat ringkasan finansial.

Repository ini digunakan untuk Project Akhir mata kuliah Pengembangan Aplikasi Mobile 2026 sebagai repositori aplikasi Android (frontend). Layanan backend REST API dikelola secara terpisah pada repositori [`0216_API_Savers`](https://github.com/faiqzzz/0216_API_Savers). Dokumen SRS utama disusun di Google Docs.

## Dokumen SRS, Kontrak API & Desain

- [SRS Savers — Google Docs](https://docs.google.com/document/d/15so5JyJsKTVwFuSzWbWM98Xkp1HAo5C1/edit?usp=sharing&ouid=115803387639461553803&rtpof=true&sd=true)
- [SRS Savers v0.4 Final (PDF, 98 Halaman)](docs/SRS_Savers_v0.4.pdf)
- [Laporan Audit Konsistensi SRS v0.4](docs/FINAL_AUDIT_REPORT.md)
- [Kontrak REST API Savers v0.4 (Sinkron dengan `0216_API_Savers`)](docs/API_CONTRACT_v0.4.md)
- [Rancangan Arsitektur Awal & Roadmap Implementasi Android v0.1](docs/ANDROID_ARCHITECTURE_ROADMAP_v0.1.md)
- [Design Brief UI/UX Material You (24 Layar Light & Dark Mode)](docs/UI_UX_Design_Brief_Figcraft.md)

SRS mengikuti template resmi mata kuliah dan Pedoman Project Akhir PAM 2026. Cakupan dokumen meliputi Bab 1–6 serta Appendix A–C, termasuk Use Case Diagram UML 2.5 (`UC-01`–`UC-13`), 8 Flowchart dan 36 Activity Diagram per operasi, ERD Notasi Chen (7 entitas kuat, 49 atribut konseptual), Relasi Antar Tabel PostgreSQL 16 (60 kolom fisik), serta 14 tabel Kamus Data dan contoh data UUID v4.

## Ringkasan proyek

Savers dirancang untuk membantu pengguna membuat target tabungan dengan nominal dan tenggat, mencatat setoran serta transaksi umum, mengatur rencana setoran berkala (`PRO`), mengelola anggaran bulanan (`PRO`), dan melihat ringkasan keuangan. Aplikasi juga menyediakan ekspor serta pembacaan kembali laporan PDF/CSV secara lokal, serta pembedaan hak akses berbasis peran (`STANDARD` dan `PRO`) termasuk simulasi perubahan paket di halaman Profil.

## Teknologi dan batasan yang direncanakan

- Android: Kotlin, Jetpack Compose Material 3, Jetpack Navigation Compose, dan MVVM.
- State UI dikelola melalui ViewModel menggunakan StateFlow.
- Backend: REST API JSON dengan Node.js/Express.
- Database: PostgreSQL cloud (6 entitas utama berelasi dengan field dinamis `JSONB`).
- Autentikasi & Otorisasi: JWT access token, refresh token, serta RBAC (`STANDARD` & `PRO`).
- Penyimpanan lokal untuk file laporan PDF/CSV (simpan & baca) dan cache offline terenkripsi; Room, SQLite, XML layout, dan View tradisional tidak digunakan.

## Status

- [x] Repository publik dibuat.
- [x] README proyek disusun dan diperbarui berkala tiap minggu.
- [x] SRS v0.4 difinalisasi dan diaudit sesuai template mata kuliah dan Pedoman PAM 2026 (98 halaman).
- [x] Seluruh 47 model analisis SRS dilengkapi (Use Case UML 2.5, 8 Flowchart, 36 Activity Diagram per operasi, ERD Notasi Chen, dan RAT PostgreSQL 16).
- [x] Prototipe UI/UX Material You (24 layar Light & Dark Mode) dan brief desain dirancang.
- [x] Kontrak REST API v0.4 diselaraskan di repositori Android dan rancangan arsitektur awal serta roadmap implementasi Android disusun.
- [ ] Aplikasi Android diimplementasikan.
- [ ] Fitur, keamanan, integrasi API, serta penanganan kondisi gagal diverifikasi.

Aplikasi Android belum diimplementasikan (kode sumber dan fitur belum dibuat maupun diuji). Checklist ini akan diperbarui sesuai pekerjaan yang benar-benar selesai.

## Progres

| Tanggal | Minggu | Progres |
| --- | --- | --- |
| 2026-11-20 | Week 1 | Repository dibuat. |
| 2026-11-21 | Week 1 | Repository dikembalikan ke keadaan awal untuk memulai ulang dokumentasi proyek; README diperbarui untuk merujuk SRS di Google Docs. |
| 2026-11-25 | Week 2 | Finalisasi SRS v0.2 (role `STANDARD` & `PRO`, 6 entitas `JSONB`, 5 fitur CRUDS penuh, simpan & baca PDF/CSV lokal) beserta 19 diagram UML, Flowchart, Activity, ERD, dan RAT. |
| 2026-12-06 | Week 3 | Penyusunan prototipe UI/UX Material You (Figcraft), pembaruan 47 model analisis SRS (Use Case UML 2.5, 36 Activity Diagram per operasi, ERD Chen, RAT PostgreSQL 16), baseline SRS v0.3, serta finalisasi & audit konsistensi SRS v0.4 (98 halaman). |
| 2026-12-13 | Week 4 | Penyelarasan salinan `docs/API_CONTRACT_v0.4.md` dari repositori backend `0216_API_Savers`, penyusunan dokumen rencana arsitektur & roadmap implementasi Android (`docs/ANDROID_ARCHITECTURE_ROADMAP_v0.1.md`), serta pembaruan `README.md`. |

Pedoman proyek meminta pembaruan progres sekurang-kurangnya sekali setiap minggu dan minimal 30 commit nyata. Commit akan dibuat bertahap untuk mencatat perubahan yang benar-benar dikerjakan.

## Catatan

Nama repository `0216_Savers` mengikuti format pedoman dengan asumsi `0216` adalah empat digit terakhir NIM. Pastikan asumsi ini benar sebelum pengumpulan.
