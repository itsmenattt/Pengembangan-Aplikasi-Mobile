# LaporKampus

Proyek Kotlin Multiplatform (KMP) untuk target Android, iOS, dan Desktop (JVM).

## Konsep Kotlin Multiplatform (Pertemuan 1 - Bagian 2)

Logika bersama ditulis sekali di `commonMain`, sedangkan kode yang bergantung pada API sistem operasi dipisah ke source set platform masing-masing. Pasangan `expect` dan `actual` menghubungkan kontrak di `commonMain` dengan implementasi tiap platform.

### Pembagian Source Set
* `shared/src/commonMain/kotlin`: kode bersama untuk semua target (`Platform.kt`, `Perangkat.kt`, `Greeting.kt`, `App.kt`).
* `shared/src/androidMain/kotlin`: implementasi khusus Android memakai Android SDK (`Platform.android.kt`, `Perangkat.android.kt`).
* `shared/src/iosMain/kotlin`: implementasi khusus iOS memakai UIKit (`Platform.ios.kt`, `Perangkat.ios.kt`).
* `shared/src/jvmMain/kotlin`: implementasi khusus Desktop JVM (`Platform.jvm.kt`, `Perangkat.jvm.kt`).

### Jawaban Tugas Bagian 2

1. **Dua kode yang masuk `commonMain` dan dua yang masuk folder platform**
   * `commonMain`: aturan status laporan (`Baru -> Diproses -> Selesai`) dan fungsi bersama `sapaan()` (`Platform.kt`) serta deklarasi `expect` (`Platform.kt`, `Perangkat.kt`), ditambah UI bersama (`App.kt`).
   * Folder platform (`androidMain`, `iosMain`, `jvmMain`): `actual fun namaPlatform()` (`Platform.*.kt`) dan `actual fun namaPerangkat()` (`Perangkat.*.kt`), serta fitur khusus OS seperti akses kamera atau sensor.

2. **Implementasi `expect` dan `actual` untuk `namaPerangkat()`**
   * `commonMain` (`Perangkat.kt`): `expect fun namaPerangkat(): String`
   * `jvmMain` (`Perangkat.jvm.kt`): `actual fun namaPerangkat(): String = System.getProperty("os.name") ?: "Desktop JVM"`
   * `androidMain` (`Perangkat.android.kt`) dan `iosMain` (`Perangkat.ios.kt`): implementasi `actual` masing-masing target agar seluruh target proyek tetap bisa di-build.

3. **Kenapa compiler menolak build kalau `actual` hilang?**
   `expect` di `commonMain` merupakan kontrak bahwa fungsi tersebut tersedia di semua target. Saat kompilasi, compiler memeriksa setiap target secara terpisah; jika ada target yang belum memiliki `actual`, kontraknya belum terpenuhi sehingga build untuk target tersebut ditolak.

## Menjalankan Aplikasi dan Test

* Android: `./gradlew :androidApp:assembleDebug`
* Desktop (JVM): `./gradlew :desktopApp:run`
* iOS: buka folder `iosApp` di Xcode
* Unit test Desktop: `./gradlew :shared:jvmTest`
* Unit test Android: `./gradlew :shared:testAndroidHostTest`

## Screenshot

### Desktop (JVM)
![Desktop JVM](docs/screenshots/desktop-jvm.png)

### Android
![Android](docs/screenshots/android.png)
