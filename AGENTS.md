# HafalanQuran: Aturan Proyek

Aplikasi Android pencatat setoran hafalan Al-Quran. Tugas akhir Pemrograman Perangkat Bergerak (TRPL). Pengguna mencatat setoran (surah, rentang ayat, status), lalu aplikasi menghitung persentase progres per surah dan per juz.

## Stack
- Kotlin, Jetpack Compose (Material 3), template Empty Activity
- Arsitektur MVVM: UI -> ViewModel -> Repository -> (Retrofit | Room)
- Room (KSP), Retrofit + OkHttp + Gson, Coroutines + Flow
- Navigation Compose, lifecycle-viewmodel-compose
- Tanpa Hilt/Dagger. Dependency injection manual lewat `AppContainer` di kelas `Application`.
- Gunakan version catalog (`gradle/libs.versions.toml`). Jangan menulis versi langsung di `build.gradle.kts`.

## Struktur paket
```
com.<paket>.hafalanquran
├── data
│   ├── local      (entity, dao, database, relation)
│   ├── remote     (ApiService, dto)
│   └── repository
├── domain         (ProgressCalculator, JuzTable, model)
├── ui
│   ├── theme      (Color, Type, Theme)
│   ├── components (komponen yang dipakai ulang)
│   ├── navigation
│   └── screen     (beranda, surah, detailsurah, formsetoran, juz)
└── AppContainer.kt
```

## API (equran.id)
- Base URL: `https://equran.id/api/v2/`
- `GET surat`: daftar 114 surah
- `GET surat/{nomor}`: detail surah beserta ayat
- Nama field respons HARUS dicek dari respons nyata atau dokumentasi equran.id sebelum membuat DTO. Jangan menebak.
- Data juz tidak diandalkan dari API. Pakai tabel statis `JuzTable` (30 juz: surah dan ayat awal tiap juz) di lapisan domain.

## Data lokal (Room)
- `SurahEntity`: nomor (PK), namaLatin, nama, arti, jumlahAyat, tempatTurun. Berfungsi sebagai cache dari API.
- `SetoranEntity`: id (PK auto), nomorSurah (FK ke SurahEntity), ayatMulai, ayatSelesai, tanggal, status (LANCAR / PERLU_DIULANG), catatan.
- Relasi satu surah banyak setoran, lewat `SurahWithSetoran` memakai `@Relation`.
- Strategi cache: baca dari Room. Panggil API hanya jika tabel surah kosong atau pengguna melakukan refresh. Aplikasi harus tetap jalan offline setelah data surah tersimpan.

## Logika progres (`ProgressCalculator`, kelas Kotlin murni tanpa dependensi Android)
- Hanya setoran berstatus LANCAR yang dihitung sebagai hafal.
- Progres surah = jumlah ayat unik yang tersetor / jumlahAyat. Gabungkan rentang yang tumpang tindih (union), jangan dijumlahkan.
- Progres juz = ayat unik yang tersetor di dalam juz / total ayat juz. Rentang yang melintasi dua juz dipotong sesuai batas juz.
- Total = ayat terhafal / 6.236.
- Wajib ada unit test: rentang tumpang tindih, rentang lintas juz, dan data kosong.

## UI dan desain
- Sumber desain adalah project Stitch lewat MCP Stitch. Ambil warna, tipografi, spasi, dan struktur layar dari sana. Jangan mengarang desain sendiri.
- Gaya: natural, hangat, tenang. TIDAK BOLEH ada warna neon, gradasi mencolok, efek glow, atau glassmorphism.
- Semua warna lewat `MaterialTheme.colorScheme` atau token di `ui/theme`. Jangan hardcode warna di composable.
- Teks Arab memakai font Naskh (Amiri atau sejenisnya) dari folder `res/font`.
- Semua teks antarmuka berbahasa Indonesia dan disimpan di `strings.xml`, tidak ditulis langsung di composable.
- Layar: Beranda, Daftar Surah, Detail Surah, Form Setoran, Progres Juz. Wajib ada state loading, error (tombol "Coba lagi"), dan kosong.

## Aturan kode
- Satu tanggung jawab per kelas. Composable tidak boleh memanggil Retrofit atau Room langsung.
- ViewModel mengekspos `StateFlow` berisi UI state. Composable hanya membaca state dan mengirim event.
- Validasi form: ayatMulai <= ayatSelesai <= jumlahAyat surah.
- Penamaan: kelas PascalCase, fungsi dan variabel camelCase, konstanta UPPER_SNAKE_CASE.
- Tambahkan komentar singkat hanya untuk logika yang tidak jelas.

## Cara kerja agen
- Kerjakan bertahap, satu tahap per permintaan. Jangan membuat semua fitur sekaligus.
- Setelah setiap tahap, jalankan build (`./gradlew assembleDebug`) dan laporkan hasilnya.
- Jika ada yang tidak jelas (nama field API, versi library, desain), tanyakan atau verifikasi. Jangan menebak.
- Jangan mengubah `applicationId`, `minSdk`, atau struktur paket tanpa izin.