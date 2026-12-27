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

## Status Progress Fitur (Mingguan)

- [x] **Minggu 1**: Inisialisasi proyek Android Kotlin + Jetpack Compose dan konfigurasi dependensi (Navigation Compose, Retrofit, DataStore, Lifecycle ViewModel).
- [x] **Minggu 2**: Implementasi autentikasi JWT & Refresh Token (`SplashScreen`, `LoginScreen`, `RegisterScreen`, `ProfileScreen`, `TokenManager`).
- [x] **Minggu 3**: Implementasi modul Data Peserta Lansia (CRUDS) dan Pencatatan/Pemantauan Parameter Kesehatan Vital (Tensi & Gula Darah) dengan RBAC `Petugas` & `Keluarga`.
- [x] **Minggu 4**: Implementasi modul Jadwal Kegiatan Posyandu (CRUDS), penyempurnaan UI/UX Material 3, dan verifikasi build aplikasi (`assembleDebug`).
