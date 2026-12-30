# 0184_LansiaCare

Aplikasi mobile **LansiaCare** (Digitalisasi Pencatatan dan Pemantauan Kesehatan Posyandu Lansia) berbasis **Kotlin** dan **Jetpack Compose** dengan arsitektur **MVVM**, terhubung ke layanan backend REST API ([0184_API_LansiaCare](../0184_API_LansiaCare)) dan basis data **PostgreSQL** sesuai dokumen **SRS LansiaCare (v0.1)**.

- **Nama**: Daffansyah Arya Hakim
- **NIM**: 20240140184
- **Mata Kuliah**: Pengembangan Aplikasi Mobile (PAM) — Universitas Muhammadiyah Yogyakarta

---

## Teknologi & Arsitektur

- **Bahasa & UI**: Kotlin, Pure Jetpack Compose, Material Design 3 (tanpa layout XML)
- **Arsitektur**: MVVM (`View` / Compose Screens → `ViewModel` + `StateFlow` → `Repository` → `ApiService`)
- **Navigasi**: Jetpack Navigation Compose (`NavHost`)
- **Jaringan & Serialisasi**: Retrofit 2, OkHttp, Gson
- **Penyimpanan Sesi Lokal**: Jetpack Preferences DataStore (menyimpan Access Token JWT, Refresh Token, dan informasi peran pengguna)
- **Keamanan & Otorisasi (RBAC)**:
  - `Petugas`: Akses penuh (**CRUDS**) untuk data Peserta Lansia, Parameter Kesehatan Vital (Tensi & Gula Darah), dan Jadwal Posyandu.
  - `Keluarga`: Mode baca & pencarian (*Read-Only*) untuk memantau kondisi kesehatan lansia dan jadwal kegiatan Posyandu, serta kelola profil pribadi.

---

## Struktur Proyek

```text
app/src/main/java/com/example/lansiacare/
├── MainActivity.kt
├── data/
│   ├── local/
│   │   └── TokenManager.kt          # Preferences DataStore untuk JWT & sesi
│   ├── model/
│   │   ├── Akun.kt                  # Model & request DTO Akun
│   │   ├── ApiResponse.kt           # Wrapper respons REST API
│   │   ├── Jadwal.kt                # Model & request DTO Jadwal
│   │   └── Lansia.kt                # Model & request DTO Lansia + Vital
│   ├── remote/
│   │   ├── ApiService.kt            # Definisi endpoint Retrofit
│   │   ├── AuthInterceptor.kt       # Penyisipan header Authorization: Bearer <token>
│   │   ├── RetrofitClient.kt        # Konfigurasi Retrofit & OkHttp
│   │   └── TokenAuthenticator.kt    # Auto-refresh Access Token JWT
│   └── repository/
│       ├── AuthRepository.kt
│       ├── JadwalRepository.kt
│       ├── LansiaRepository.kt
│       ├── NetworkUtils.kt
│       └── Resource.kt              # Sealed class Loading / Success / Error
├── ui/
│   ├── components/                  # Komponen UI modular & stateless
│   ├── navigation/                  # Screen routes & LansiaCareNavGraph
│   ├── screens/                     # Splash, Login, Register, Home, Lansia, Jadwal, Profile
│   ├── theme/                       # Material 3 Color, Theme, Typography
│   └── viewmodel/                   # AuthViewModel, LansiaViewModel, JadwalViewModel, ProfileViewModel
└── utils/
    ├── DateUtils.kt
    └── HealthStatusUtils.kt
```

---

## Konfigurasi & Menjalankan Aplikasi

1. Pastikan backend **0184_API_LansiaCare** sudah berjalan di port `3000` (`http://localhost:3000`).
2. Pada `RetrofitClient.kt`, `BASE_URL` default adalah `http://10.0.2.2:3000/api/` (untuk Android Emulator). Jika menjalankan di perangkat fisik, ganti `10.0.2.2` dengan alamat IPv4 lokal komputer pada jaringan Wi-Fi yang sama.
3. Buka proyek di Android Studio atau jalankan via Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 1. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa perkembangan pengerjaan proyek **LansiaCare (`0184_LansiaCare`)** yang direkonstruksi secara riil berdasarkan riwayat *git commit*:

### 📅 Minggu 1 (6 – 17 Desember 2026)
- **Inisialisasi, Konfigurasi Gradle & Tema Material 3** (`0c4379b`, `e3b464f`, `40c3785`, `ce93624`, `900f89a`, `afec8a9`, `1adc8aa`, `f02c394`, `d9ea75b`, `e28721e`, `cadc8fc`, `a6391b7`): Inisialisasi repositori proyek Android Jetpack Compose, penambahan izin internet dan konfigurasi dependensi (Navigation Compose, Retrofit, Gson, Preferences DataStore, Lifecycle ViewModel), serta penerapan palet warna medis dan tipografi Material Design 3.
- **Model Data 3 Entitas Inti & DTO API** (`bdbaada`, `d480b05`, `9d6d14d`, `89ad3e5`, `26c8862`, `8a3f4e7`, `959a25c`, `3d58ae5`): Pembuatan struktur wrapper respons API serta model data untuk entitas **Akun** (`Akun`, `RegisterRequest`, `LoginRequest`, `UpdateProfileRequest`), **Lansia** (`Lansia`, `LansiaRequest`, `PemeriksaanRequest`), dan **Jadwal** (`Jadwal`, `JadwalRequest`).
- **Lapisan Jaringan Retrofit, JWT & AuthRepository** (`2ed74db`, `95c1403`, `77861b5`, `e77b39e`, `fff2bef`, `6a26102`, `7aa88d0`, `4bcbd2e`, `f1b951f`, `085151a`, `a499d7c`, `70f95cd`): Penyimpanan sesi JWT terenkripsi menggunakan Preferences DataStore (`TokenManager`), interceptor otorisasi `Bearer` dan *auto-refresh* token OkHttp (`AuthInterceptor`, `TokenAuthenticator`), konfigurasi klien jaringan (`RetrofitClient`, `ApiService`), serta implementasi `AuthRepository` (register, login, profil, logout).

### 📅 Minggu 2 (19 – 21 Desember 2026)
- **Utilitas Tanggal & Klasifikasi Kesehatan Vital** (`65c9b45`, `38aa08f`): Pembuatan `DateUtils` untuk pemformatan tanggal standar Indonesia dan perhitungan usia, serta `HealthStatusUtils` untuk mengklasifikasikan status tekanan darah (sistolik/diastolik) dan kadar gula darah.
- **Komponen UI Modular Jetpack Compose** (`8e89c64`, `635669f`, `a600f87`, `1afd1c4`, `758b637`, `8de1f3d`, `0b69fa4`, `efde07d`, `4419520`): Pembangunan komponen antarmuka *reusable* (`LansiaSearchBar`, `RoleBadge`, `VitalStatusPill`, `VitalOverviewCard`, `EmptyStateView`, `LoadingStateView`, `ErrorBanner`, `ConfirmDeleteDialog`, `HealthIllustrations`, `JadwalCard`, `LansiaCard`, `CompactVitalChip`).
- **Lapisan ViewModel MVVM Berbasis StateFlow & Repository** (`1fc09aa`, `e192221`, `8033a01`, `18ca58f`, `464cdd2`, `12dfb7a`, `99de052`, `ebe78b0`, `790151f`, `6270e9c`, `c8cac1a`, `5b9682e`, `50bb2fa`, `6db998d`, `3738a07`, `1731597`, `8afd424`, `c4de4a8`, `de815e9`, `4bb81de`, `b50e953`, `6e51da2`, `49cd72b`): Implementasi `Resource` (`Loading`/`Success`/`Error`), `AppViewModelFactory`, `LansiaRepository`, `JadwalRepository`, serta 4 ViewModel terpisah dari UI (`AuthViewModel`, `LansiaViewModel`, `JadwalViewModel`, `ProfileViewModel`).
- **Layar Autentikasi, Beranda, Modul Lansia, Jadwal & Navigasi Compose** (`c56a20a`, `68c29a0`, `1ba3824`, `56701fd`, `56f1720`, `a518e51`, `857d440`, `dfc7ca6`, `cbcdc22`, `37a41fb`, `8803c34`, `cf632c5`, `773d506`, `2b080e4`, `b6fd6b8`, `4329945`, `9726aef`, `98f232e`, `cf348b7`, `095dd4d`, `d89a8ac`, `1e17b7b`, `63fe9c4`, `8ef7984`): Pembangunan `SplashScreen`, `LoginScreen`, `RegisterScreen` (pemilih peran `Petugas`/`Keluarga`), `HomeTabScreen`, modul CRUDS Lansia + dialog pencatatan tensi & gula darah (`LansiaListScreen`, `LansiaDetailScreen`, `LansiaFormScreen`, `VitalExamDialog`), modul CRUDS Jadwal (`JadwalScreen`, `JadwalFormScreen`), serta rute navigasi multi-halaman pada `LansiaCareNavGraph`.

### 📅 Minggu 3 (27 Desember 2026)
- **Layar Profil, Navigasi Utama & Penanganan Error Jaringan** (`7e80fa3`, `ac50e16`, `6b2173e`, `ffbd4f9`): Pembangunan `ProfileScreen` (lihat/ubah profil & konfirmasi logout), `MainScreen` dengan bilah navigasi bawah 4 tab (Beranda, Lansia, Jadwal, Profil), `NetworkUtils` untuk parsing pesan galat HTTP dan pengecualian jaringan, serta dokumentasi awal `README.md`.
- **Penguatan RBAC, Tata Letak Form & Penautan Akun Keluarga** (`b1f60a6`, `99057b0`, `ac5f070`, `a0a0d61`, `736b9c2`, `5701ce9`, `551838e`, `9069f52`): Pembatasan tampilan Ringkasan Kesehatan Posyandu khusus `Petugas`, pemindahan tombol **Simpan** menjadi *sticky* `bottomBar` pada `LansiaFormScreen` dan `JadwalFormScreen`, serta integrasi pemilihan **Akun Keluarga Pemantau** (`id_akun`) agar setiap akun `Keluarga` hanya memantau riwayat kesehatan lansia yang ditautkan ke akunnya.

### 📅 Minggu 4 (28 – 30 Desember 2026)
- **Standarisasi Autentikasi Email & Penyesuaian Tampilan Peran Keluarga** (`e505d71`, `e578bc2`, `9692d5f`, `032f5b1`, `e2a7567`, `54031ba`): Pembaruan label serta validasi format **Email** pada `LoginScreen`, `RegisterScreen`, `ProfileScreen`, dan `AuthViewModel`, penyembunyian statistik peserta lansia pada profil akun `Keluarga`, serta pembatasan chip filter status pemeriksaan (`Semua`, `Sudah Diperiksa`, `Belum Diperiksa`) khusus untuk `Petugas` di `LansiaListScreen`.
- **Validasi Nama Lengkap Tanpa Angka di Seluruh Formulir** (`de2a880`, `3f48f46`, `3528827`, `9692d5f`, `032f5b1`, `e2a7567`): Pencegahan input angka dan penolakan validasi pada seluruh kolom `nama_lengkap` (registrasi akun, ubah profil, serta form peserta lansia) di UI Compose maupun ViewModel.
- **Pembatasan Rentang Tanggal Lahir Lansia & Tanggal Jadwal Posyandu** (`4a224cc`, `ab41739`, `3295a94`, `7fdfacd`): Pembatasan `DatePicker` dan validasi ViewModel pada `JadwalFormScreen` agar tanggal pelaksanaan hanya dapat dipilih mulai **hari ini hingga 5 tahun ke depan**, serta pembatasan tanggal lahir peserta lansia pada `LansiaFormScreen` dan `LansiaViewModel` dalam rentang tahun **1920 – 1985**.
