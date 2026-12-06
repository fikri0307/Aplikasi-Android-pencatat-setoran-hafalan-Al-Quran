# Design Tokens — HafalanQuran ("Mushaf Al-Bayan")

Diekstrak langsung dari Stitch MCP:
- **Project:** `Hafalan Quran Tracker App` (`projects/1309546443526181952`)
- **Design System:** `Mushaf Al-Bayan` (`assets/4ac09076c6844b24b688bf7bbff4374b`)
- **Mode:** Light Theme (Tactile Heritage Minimal — hangat, natural, tanpa warna neon/gradasi mencolok/glow)

## Daftar Layar di Stitch
1. **Beranda** (`screens/b2f7c24f504e4123be26f067882784dd`)
2. **Daftar Surah** (`screens/83615d28657843868ed131add9d9052a`)
3. **Detail Surah Al-Baqarah** (`screens/7b84897c74984e75a58e25a21a732046`)
4. **Form Setoran** (`screens/b370995550c240d2953d5f8b8586cbdd`)
5. **Progres 30 Juz** (`screens/857e22160eef4571b2d97f2362ef950d`)

---

## 1. Palet Warna

### Material 3 ColorScheme (Light)
| Token | Hex | Kegunaan |
| :--- | :--- | :--- |
| `primary` | `#1F3729` | Aksi utama, teks & ikon prioritas |
| `onPrimary` | `#FFFFFF` | Konten di atas `primary` |
| `primaryContainer` | `#354E3F` | Container aktif, CTA utama (*Forest Green*) |
| `onPrimaryContainer` | `#A2BEAB` | Konten di atas `primaryContainer` |
| `secondary` | `#785925` | Penanda juz, badge penting (*Antique Brass*) |
| `onSecondary` | `#FFFFFF` | Konten di atas `secondary` |
| `secondaryContainer` | `#FED393` | Chip/badge status perlu diulang |
| `onSecondaryContainer` | `#795A25` | Teks di atas `secondaryContainer` |
| `tertiary` | `#273526` | Indikator pendukung/muraja'ah |
| `onTertiary` | `#FFFFFF` | Konten di atas `tertiary` |
| `tertiaryContainer` | `#3D4C3C` | Container tersier |
| `onTertiaryContainer` | `#ABBCA7` | Konten di atas `tertiaryContainer` |
| `background` | `#FDF9F1` | Latar kanvas utama (kertas mushaf) |
| `onBackground` | `#1C1C17` | Teks utama di atas background |
| `surface` | `#FDF9F1` | Permukaan dasar |
| `onSurface` | `#1C1C17` | Teks utama di atas surface |
| `surfaceVariant` | `#E6E2DA` | Permukaan varian |
| `onSurfaceVariant` | `#424843` | Teks sekunder/metadata |
| `surfaceDim` | `#DDDAD2` | Permukaan lebih gelap |
| `surfaceBright` | `#FDF9F1` | Permukaan paling terang |
| `surfaceContainerLowest` | `#FFFFFF` | Kartu/elevasi paling bersih |
| `surfaceContainerLow` | `#F7F3EB` | Kartu rendah |
| `surfaceContainer` | `#F1EDE6` | Kartu standar |
| `surfaceContainerHigh` | `#ECE8E0` | Kartu lebih menonjol |
| `surfaceContainerHighest` | `#E6E2DA` | Container tertinggi |
| `outline` | `#727973` | Border tegas / fokus |
| `outlineVariant` | `#C2C8C2` | Divider / border halus |
| `inverseSurface` | `#31302B` | Snackbar / tooltip gelap |
| `inverseOnSurface` | `#F4F0E8` | Teks di atas `inverseSurface` |
| `inversePrimary` | `#B1CDBA` | Aksi di atas `inverseSurface` |
| `surfaceTint` | `#4A6454` | Tint permukaan |
| `error` | `#BA1A1A` | Status error/validasi gagal |
| `onError` | `#FFFFFF` | Teks di atas `error` |
| `errorContainer` | `#FFDAD6` | Latar pesan error |
| `onErrorContainer` | `#93000A` | Teks di atas `errorContainer` |

### Token Warna Semantik Tambahan (`Color.kt`)
| Token | Hex | Kegunaan |
| :--- | :--- | :--- |
| `CanvasCream` | `#FAF6EE` | Latar belakang kertas hangat (overrideNeutralColor) |
| `ForestGreen` | `#354E3F` | Tombol utama, progres lancar (overridePrimaryColor) |
| `ForestGreenPressed` | `#2B3F33` | State tekan tombol utama |
| `AntiqueBrass` | `#A27F47` | Batas juz, status perlu diulang (overrideSecondaryColor) |
| `SageGreen` | `#768673` | Indikator muraja'ah / ziyadah (overrideTertiaryColor) |
| `ParchmentCard` | `#EFE9DC` | Latar kartu ayat & review |
| `ParchmentCardPressed` | `#E7DFC9` | State tekan kartu |
| `ParchmentTrack` | `#E5DDC9` | Track progress bar & badge nomor ayat |
| `ParchmentDivider` | `#E0D7C4` | Border 1px kartu & garis pemisah |
| `ParchmentBorder` | `#D8CDAF` | Border input & floating sheet |
| `InkCharcoal` | `#2B2B28` | Tinta utama (tidak memakai `#000000`) |
| `MutedInk` | `#6E6A61` | Metadata sekunder & terjemahan |
| `ChipLancarContainer` | `rgba(53, 78, 63, 0.08)` | Latar chip status Lancar |
| `ChipUlangContainer` | `rgba(162, 127, 71, 0.12)` | Latar chip status Perlu Diulang |

---

## 2. Tipografi (`Type.kt` & `res/font/`)

| Role | Font Family | Ukuran | Weight | Line Height | Letter Spacing |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `displayLarge` | Newsreader | `32sp` | `600` (SemiBold) | `40sp` | `-0.02em` |
| `headlineLarge` | Newsreader | `26sp` | `600` (SemiBold) | `34sp` | `-0.01em` |
| `headlineMedium` | Newsreader | `22sp` | `500` (Medium) | `30sp` | `0` |
| `titleLarge` | Source Sans 3 | `19sp` | `600` (SemiBold) | `26sp` | `0` |
| `titleMedium` | Source Sans 3 | `17sp` | `600` (SemiBold) | `24sp` | `0` |
| `titleSmall` | Source Sans 3 | `15sp` | `600` (SemiBold) | `20sp` | `0` |
| `bodyLarge` | Source Sans 3 | `16sp` | `400` (Normal) | `24sp` | `0` |
| `bodyMedium` | Source Sans 3 | `14sp` | `400` (Normal) | `20sp` | `0` |
| `bodySmall` | Source Sans 3 | `13sp` | `400` (Normal) | `18sp` | `0` |
| `labelMedium` | Source Sans 3 | `12sp` | `600` (SemiBold) | `16sp` | `0.04em` |
| `labelSmall` | Source Sans 3 | `11sp` | `600` (SemiBold) | `14sp` | `0.03em` |
| `ArabicVerseTextStyle` | Amiri | min `24sp` | `400` (Normal) | `2.2em` (`52.8sp`) | `0` |

File font di `app/src/main/res/font/`:
- `amiri_regular.ttf`, `amiri_bold.ttf`
- `newsreader_regular.ttf`, `newsreader_medium.ttf`, `newsreader_semibold.ttf`
- `source_sans_3_regular.ttf`, `source_sans_3_medium.ttf`, `source_sans_3_semibold.ttf`

---

## 3. Radius Sudut (`HafalanShapes` di `Theme.kt`)
| Token Stitch | Nilai Asli | Compose `Shapes` | Penggunaan |
| :--- | :--- | :--- | :--- |
| `sm` | `0.25rem` (`4dp`) | `extraSmall` | Chip/badge kecil |
| `DEFAULT` | `0.5rem` (`8dp`) | `small` | Komponen kompak (`ROUND_EIGHT`) |
| `md` | `0.75rem` (`12dp`) | `medium` | Kartu, input field, tombol utama |
| `lg` | `1rem` (`16dp`) | `large` | Container/kartu besar |
| `xl` | `1.5rem` (`24dp`) | `extraLarge` | Bottom sheet / modal |
| `full` | `9999px` | `CircleShape` | Badge ayat bulat, progress bar pill |

---

## 4. Spasi (`HafalanSpacing` di `Theme.kt`)
| Token | Nilai Stitch | Compose (`dp`) |
| :--- | :--- | :--- |
| `space-xs` | `0.25rem` | `4.dp` |
| `space-sm` | `0.5rem` | `8.dp` |
| `gutter-sm` | `0.75rem` | `12.dp` |
| `space-md` / `gutter` / `margin-sm` | `1rem` | `16.dp` |
| `margin` | `1.25rem` | `20.dp` (margin horizontal layar mobile) |
| `space-lg` | `1.5rem` | `24.dp` (jarak vertikal antar modul) |
| `space-xl` | `2rem` | `32.dp` |
