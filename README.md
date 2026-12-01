# LaporKampus

Proyek Kotlin Multiplatform (KMP) untuk target Android, iOS, dan Desktop (JVM).

## Pertemuan 1 - Bagian 2: Kotlin Multiplatform dan `expect`/`actual`

Logika bersama ditulis sekali di `commonMain`, sedangkan kode yang memakai API sistem operasi dipisah ke `androidMain`, `iosMain`, dan `jvmMain`.

1. **Dua kode di `commonMain` dan dua di folder platform**
   * `commonMain`: aturan status laporan (`Baru -> Diproses -> Selesai`) dan fungsi bersama `sapaan()` (`Platform.kt`) serta deklarasi `expect` (`Platform.kt`, `Perangkat.kt`).
   * Folder platform (`androidMain`, `iosMain`, `jvmMain`): `actual fun namaPlatform()` (`Platform.*.kt`) dan `actual fun namaPerangkat()` (`Perangkat.*.kt`).
2. **`expect`/`actual` untuk `namaPerangkat()`**
   * `Perangkat.kt` (`commonMain`), `Perangkat.jvm.kt` (`jvmMain`), `Perangkat.android.kt` (`androidMain`), dan `Perangkat.ios.kt` (`iosMain`).
3. **Kenapa compiler menolak build kalau `actual` hilang?**
   `expect` adalah kontrak di `commonMain`. Compiler memeriksa setiap target platform secara terpisah; jika satu target belum memiliki implementasi `actual`, build target tersebut ditolak.

## Pertemuan 1 - Bagian 3: Menjalankan Aplikasi dan Menulis `App.kt`

* **Implementasi `App.kt`** (`shared/src/commonMain/kotlin/id/ac/itera/laporkampus/App.kt`): menampilkan judul nama (`Nadia Anatashiva`), tombol `Cek platform` dengan state `remember { mutableStateOf(false) }`, dan `AnimatedVisibility` untuk menampilkan `sapaan()`.
* **Catatan error dan perbaikannya**:
  * Error: `SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable or by setting the sdk.dir path in local.properties.` saat menjalankan Gradle pertama kali.
  * Perbaikan: membuat berkas `local.properties` di root proyek berisi `sdk.dir=/home/ntshva/Android/Sdk` lalu menjalankan ulang Gradle.

## Menjalankan Aplikasi dan Test

* Android (build APK): `./gradlew :androidApp:assembleDebug`
* Android (pasang ke perangkat): `./gradlew :androidApp:installDebug`
* Desktop (JVM): `./gradlew :desktopApp:run`
* iOS: buka folder `iosApp` di Xcode
* Unit test Desktop: `./gradlew :shared:jvmTest`
* Unit test Android: `./gradlew :shared:testAndroidHostTest`

## Screenshot

### Desktop (JVM)
![Desktop JVM](docs/screenshots/desktop-jvm.png)

### Android
![Android](docs/screenshots/android.png)
