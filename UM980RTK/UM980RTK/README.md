# UM980 RTK — Aplikasi Android Bluetooth SPP untuk UM980 (via HC-05)

Aplikasi Android sederhana (Kotlin, native, tanpa dependency berat) untuk
mengendalikan modul GNSS RTK **UM980** melalui modul **Bluetooth Classic
HC-05** (profil **SPP**, bukan BLE).

## Struktur menu

1. **SURVEY** — kirim urutan command self-survey, baca data GNGGA secara
   live (Lat/Lon/Height/Fix/Jumlah Satelit/HDOP), simpan hasil dengan nama.
2. **HASIL SURVEY** — daftar semua hasil survey tersimpan (persisten),
   dengan aksi **KIRIM** (set UM980 sebagai base pada koordinat tersebut),
   **RENAME**, dan **HAPUS**.
3. **TERMINAL** — terminal serial manual: lihat data RX, ketik & kirim
   command TX bebas.

## Struktur project

```
UM980RTK/
├── build.gradle, settings.gradle, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/           <- Gradle wrapper (siap pakai)
└── app/
    ├── build.gradle
    ├── src/main/AndroidManifest.xml
    ├── src/main/res/...                             <- layout, values, drawable, ikon
    └── src/main/java/com/um980/rtk/
        ├── MainActivity.kt                          <- halaman utama (pilih HC-05, connect)
        ├── bluetooth/BtManager.kt                    <- pengelola koneksi Bluetooth SPP
        ├── gnss/GnggaData.kt                         <- model data GNGGA
        ├── gnss/GnggaParser.kt                       <- parser NMEA GNGGA
        ├── gnss/Um980Commands.kt                     <- daftar command UM980
        ├── data/SurveyResult.kt                      <- model hasil survey
        ├── data/SurveyRepository.kt                  <- penyimpanan lokal (SharedPreferences+JSON)
        ├── survey/SurveyActivity.kt                  <- menu SURVEY
        ├── hasil/HasilSurveyActivity.kt              <- menu HASIL SURVEY
        ├── hasil/SurveyAdapter.kt                    <- adapter RecyclerView
        └── terminal/TerminalActivity.kt              <- menu TERMINAL
```

## Cara build APK

### Opsi 1 — Android Studio (paling mudah, direkomendasikan)
1. Buka Android Studio → **Open** → pilih folder `UM980RTK`.
2. Tunggu proses **Gradle Sync** selesai (butuh koneksi internet untuk
   mengunduh Gradle 8.4 dan dependency Android pertama kali).
3. Pilih menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. APK hasil build ada di `app/build/outputs/apk/debug/app-debug.apk`.
5. Untuk instal langsung ke HP: sambungkan HP via USB (mode developer +
   USB debugging aktif), lalu klik tombol **Run ▶** di Android Studio.

### Opsi 2 — command line (Gradle wrapper sudah disertakan)
```bash
cd UM980RTK
./gradlew assembleDebug
```
APK akan dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`.
(Membutuhkan Android SDK terpasang / `ANDROID_HOME` di-set, atau cukup
buka sekali dengan Android Studio agar `local.properties` otomatis
dibuat.)

## Cara pakai di lapangan

1. Pairing HC-05 terlebih dahulu lewat **Pengaturan Bluetooth Android**
   (PIN default HC-05 biasanya `1234` atau `0000`).
2. Buka aplikasi **UM980 RTK** → pilih **HC-05** di dropdown → tekan
   **CONNECT**. Status akan berubah menjadi *Connected*.
3. Masuk menu **SURVEY** → tekan **MULAI SURVEY**. Aplikasi mengirim
   seluruh command setup (unlogall, config baud rate, mode base
   self-survey, RTCM, gngga) satu per satu dengan akhiran CR+LF.
4. Data GNGGA (Lat, Lon, Height, Fix, Jumlah Satelit, HDOP) akan otomatis
   tampil dan ter-update setiap kali UM980 mengirim kalimat GNGGA baru.
5. Tekan **SIMPAN HASIL**, masukkan nama (misal `Base UNY`), hasil
   tersimpan otomatis dengan tanggal/waktu.
6. Masuk menu **HASIL SURVEY** untuk melihat semua titik yang pernah
   disimpan. Tekan **KIRIM** pada salah satu titik untuk langsung
   mengeset UM980 sebagai base pada koordinat tetap tersebut (perintah
   `mode base LAT LON HGT` otomatis dibentuk dari data tersimpan).
7. Gunakan **RENAME** untuk mengganti nama titik, atau **HAPUS** untuk
   menghapus (dengan konfirmasi).
8. Menu **TERMINAL** bisa dipakai kapan saja untuk mengirim command
   manual (misal `log com1 gngga ontime 1`) dan melihat balasan mentah
   dari UM980.

## Catatan teknis

- **UUID SPP**: `00001101-0000-1000-8000-00805F9B34FB` — standar profil
  Serial Port Profile Bluetooth Classic.
- Semua command dikirim dengan akhiran **CR+LF** (`\r\n`), dengan jeda
  ~150 ms antar command agar UM980 sempat memproses tiap perintah.
- Koneksi Bluetooth dikelola oleh singleton `BtManager` sehingga status
  koneksi tetap terjaga saat berpindah antar menu SURVEY / HASIL SURVEY
  / TERMINAL.
- Hasil survey disimpan di `SharedPreferences` dalam bentuk JSON array,
  sehingga tidak hilang setelah aplikasi ditutup, dan bisa menyimpan
  banyak titik.
- `minSdk` diset ke 26 (Android 8.0+) agar ikon adaptif & API modern bisa
  dipakai tanpa perlu aset ikon raster tambahan.
- Tidak ada fitur Map, NTRIP, Cloud, Login, Server, BLE, grafik, atau
  export Excel — sesuai permintaan, fokus hanya pada alur
  HC-05 → UM980 → Survey → GNGGA → simpan → pilih → kirim kembali.

## Referensi

Struktur command dan alur kerja mengacu pada spesifikasi yang diberikan,
sejalan dengan konsep pada repository referensi:
https://github.com/Veralion/Aplikasi_Baca_RTK_UM980.git
