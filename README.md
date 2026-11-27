# SAMP MOBILE CEF LAUNCHER AGUSSAMP

Launcher SA-MP Mobile berbasis Android dengan dukungan CEF (Chromium Embedded Framework), yang dirancang untuk memberikan pengalaman bermain multiplayer GTA: San Andreas Mobile dengan antarmuka HTML.

Dikembangkan dan dikelola oleh **AgusSamp**.

## Fitur

- Launcher SA-MP Mobile.
- Dukungan CEF untuk menampilkan antarmuka berbasis HTML.
- Integrasi aset HTML melalui WebView.
- Pengaturan IP dan port server.
- Dukungan native Android.
- Mendukung beberapa arsitektur ARM.

## Persyaratan

- Android Studio
- JDK 17
- Android SDK 35
- Android NDK 25.1.8937393
- CMake

## Arsitektur yang Didukung

- `armeabi-v7a`
- `arm64-v8a`

## Persiapan & Build

1. Clone atau unduh repository ini.
2. Buka folder proyek menggunakan Android Studio atau Visual Studio Code.
3. Pastikan Android SDK, NDK, dan CMake sudah terpasang sesuai versi yang dibutuhkan.
4. Pastikan JDK 17 sudah dikonfigurasi dengan benar.
5. Lakukan sinkronisasi Gradle.
6. Atur konfigurasi signing sendiri jika ingin membuat Release APK.
7. Jalankan perintah Gradle untuk membangun aplikasi.

## Build Menggunakan VS Code

Buka terminal VS Code (`Ctrl + Shift + ~`).

Masuk ke direktori proyek:

```powershell
cd C:\Users\Guz\Downloads\superfinemobilerp
```

**Build Debug APK:**

```powershell
.\gradlew.bat assembleDebug
```

**Build Release APK:**

```powershell
$env:RELEASE_STORE_FILE = "C:\path\to\release-key.jks"
$env:RELEASE_STORE_PASSWORD = "<store-password>"
$env:RELEASE_KEY_ALIAS = "<key-alias>"
$env:RELEASE_KEY_PASSWORD = "<key-password>"
.\gradlew.bat assembleRelease
```

Signing credentials must be provided through environment variables and must not be committed to the repository.

**Membersihkan hasil build sebelumnya:**

```powershell
.\gradlew.bat clean
```

**Clean sekaligus Build Debug:**

```powershell
.\gradlew.bat clean assembleDebug
```

### Lokasi Hasil APK

Debug APK:

```text
app\build\outputs\apk\debug\alyn_sampmobile.apk
```

Release APK:

```text
app\build\outputs\apk\release\alyn_sampmobile.apk
```

## Konfigurasi HTML CEF / WebView

Lokasi penyimpanan file HTML untuk antarmuka WebView/CEF:

```text
app\src\main\assets\html
```

Letakkan file berikut di dalam direktori tersebut:

- HTML
- CSS
- JavaScript
- Gambar dan aset pendukung lainnya

Gunakan direktori ini untuk mengelola tampilan dan antarmuka HTML launcher.

## Konfigurasi IP dan Port Server

Default server SA-MP diatur melalui `defaultServerHost` dan `defaultServerPort` di:

```text
app\src\main\java\ro\alynsampmobile\launcher\utils\Utils.java
```

Daftar server hosted menggunakan JSON dengan bentuk berikut:

```json
{
  "servers": [
    {
      "host": "208.84.103.75",
      "port": "7023"
    }
  ]
}
```

## Persyaratan Game

**Penting:** Launcher ini membutuhkan GTA: San Andreas Android versi **2.10** beserta data game yang sesuai agar dapat berjalan dengan baik.

## Kredit & Pengembang

**Developer:** AgusSamp

**Discord Resmi:**

https://discord.gg/FEczPuxwrt

**Grup WhatsApp Resmi:**

https://chat.whatsapp.com/KrecviKYS9a47HrJIZkxHF

---

Dikembangkan oleh **AgusSamp** dan **Suzu**.
