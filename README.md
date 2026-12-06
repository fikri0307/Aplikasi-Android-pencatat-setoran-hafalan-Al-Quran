# HafalanQuran

Aplikasi Android pencatat setoran hafalan Al-Quran berbasis Jetpack Compose dengan gaya desain **Mushaf Al-Bayan** (hangat, natural, dan tenang). Pengguna dapat mencatat setoran hafalan per rentang ayat serta memantau persentase progres per surah, per juz (30 juz), dan total keseluruhan dari 6.236 ayat.

## Fitur Utama
- **Beranda:** Ringkasan progres total (*"X dari 6.236 ayat"*), jumlah surah selesai penuh dan juz terjangkau, kartu setoran terakhir, daftar singkat setoran berstatus *Perlu diulang* (maksimal 3), serta state kosong dengan tombol tambah setoran.
- **Daftar Surah:** Menampilkan 114 surah (nomor, nama Latin, nama Arab dengan font Naskh *Amiri*, arti, jumlah ayat, tempat turun, serta progress bar), pencarian real-time berdasarkan nama atau nomor surah, dan dukungan offline penuh lewat cache Room.
- **Detail Surah:** Header progres surah, riwayat setoran (ketuk untuk ubah, tombol hapus dengan dialog konfirmasi), daftar ayat Arab & terjemahan Indonesia dengan penanda halus pada ayat yang berstatus *Lancar*, serta tombol tambah setoran yang otomatis mengisi surah terpilih.
- **Form Setoran:** Pemilih surah dengan pencarian, input rentang ayat dengan validasi (`1 <= ayatMulai <= ayatSelesai <= jumlahAyat`), pemilih tanggal (`DatePicker`), status *Lancar* / *Perlu diulang*, catatan opsional, serta dukungan mode tambah dan ubah setoran.
- **Progres 30 Juz:** Matriks 30 juz (5 kolom) dengan 4 tingkat warna tonal, legenda kategori, dan panel rincian rentang surah-ayat serta persentase tiap juz menggunakan `JuzTable` standar Madinah.

## Tech Stack
- **Bahasa & UI:** Kotlin (`2.2.10`), Jetpack Compose (Material 3, Compose BOM `2026.02.01`)
- **Arsitektur:** MVVM (`UI -> ViewModel -> Repository -> Retrofit | Room`) dengan manual DI melalui `AppContainer` di `HafalanQuranApp`
- **Database Lokal:** Room (`2.8.5`) via KSP (`2.3.14`)
- **Jaringan:** Retrofit (`3.0.0`) + Gson Converter + OkHttp Logging Interceptor (`5.5.1`)
- **Navigasi & Lifecycle:** Navigation Compose (`2.10.2`), Lifecycle Runtime & ViewModel Compose (`2.11.1`), Coroutines & Flow
- **Unit Test:** JUnit 4 (`4.13.2`), `kotlinx-coroutines-test` (`1.11.0`)

## Struktur Paket
```text
com.fikri.hafalanquran
├── data
│   ├── local
│   │   ├── dao        (SurahDao, SetoranDao)
│   │   ├── database   (AppDatabase, Converters)
│   │   ├── entity     (SurahEntity, SetoranEntity, StatusSetoran)
│   │   └── relation   (SurahWithSetoran)
│   ├── remote
│   │   ├── dto        (ApiResponse, SurahDto, DetailSurahDto, AyatDto, SurahMapper)
│   │   └── ApiService.kt
│   └── repository     (SurahRepository, SetoranRepository, UiResult)
├── domain
│   ├── model          (RentangSetoran)
│   ├── AyatCounts.kt
│   ├── JuzTable.kt
│   └── ProgressCalculator.kt
├── ui
│   ├── components     (StateViews, StatusSetoranBadge)
│   ├── navigation     (Route, AppNavHost)
│   ├── screen
│   │   ├── beranda
│   │   ├── surah
│   │   ├── detailsurah
│   │   ├── formsetoran
│   │   └── juz
│   └── theme          (Color, Type, Theme)
├── AppContainer.kt
├── HafalanQuranApp.kt
└── MainActivity.kt
```

## API yang Dipakai
- **Base URL:** `https://equran.id/api/v2/`
- `GET surat` — mengambil daftar 114 surah (disimpan ke cache Room saat tabel kosong atau saat *Coba lagi*).
- `GET surat/{nomor}` — mengambil daftar ayat dan terjemahan untuk layar Detail Surah.

## Cara Menjalankan
1. Buka folder proyek di **Android Studio** (AGP `9.5.3`, Gradle `9.6.0`, `minSdk 24`, `compileSdk 37`), tunggu sinkronisasi Gradle selesai, lalu klik **Run** ke emulator atau perangkat Android.
2. Atau lewat terminal di root proyek:
   - Jalankan unit test:
     ```bash
     ./gradlew testDebugUnitTest
     ```
   - Bangun APK debug:
     ```bash
     ./gradlew assembleDebug
     ```
   *(Di Windows PowerShell gunakan `.\gradlew.bat`.)*
