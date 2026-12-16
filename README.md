# EduBook

## Membuka proyek
File > Open > pilih folder `EduBook`, tunggu Gradle Sync (perlu internet). Proyek memakai AGP 8.5.2, Gradle 8.9, JDK 17/21, compileSdk 35. Tolak dulu tawaran upgrade AGP sampai build pertama berhasil.

## 1. Adaptive Icon + Monochrome
Ikon bawaan sudah ada. Untuk menggantinya:
1. Klik kanan `app` > New > Image Asset.
2. Icon type: **Launcher Icons (Adaptive and Legacy)**, Name: `ic_launcher`.
3. Foreground Layer: pilih Image (PNG min. 512x512 transparan, contoh `design/icon_512.png`) atau vektor/SVG. Atur Resize agar berada di dalam safe zone.
4. Background Layer: Color `#1A56DB`.
5. Tab Monochrome (atau opsi **Generate Monochrome**, tergantung versi): aktifkan dengan gambar siluet yang sama. Jika opsinya tidak ada, pastikan `mipmap-anydpi-v26/ic_launcher*.xml` tetap punya baris `<monochrome>`.
6. Next > Finish, setujui penimpaan file.

## 2. Keystore dan key.properties
1. Build > Generate Signed App Bundle / APK > APK > Next > **Create new**.
2. Simpan sebagai `edubook-release.jks` di root proyek, alias `edubook`, validity 25 tahun atau lebih.

Atau lewat terminal:

    keytool -genkeypair -v -keystore edubook-release.jks -alias edubook -keyalg RSA -keysize 2048 -validity 10000

3. Salin `key.properties.example` menjadi `key.properties`, isi password (untuk keystore PKCS12, keyPassword sama dengan storePassword).
4. Cadangkan `.jks` dan password. Jika hilang, aplikasi terpasang tidak bisa diperbarui.

## 3. Build Release APK
    ./gradlew assembleRelease        (Windows: gradlew.bat assembleRelease)

Hasil: `app/build/outputs/apk/release/app-release.apk`. Jika namanya `app-release-unsigned.apk`, berarti `key.properties` belum ada atau belum lengkap.
Cara GUI: Build > Generate Signed App Bundle / APK > APK > pilih keystore > release.

Instal (hapus versi debug lebih dulu karena tanda tangannya berbeda):

    adb uninstall com.arbim.edubook
    adb install app/build/outputs/apk/release/app-release.apk

## Checklist uji di perangkat
- [ ] APK rilis terpasang dan terbuka tanpa crash.
- [ ] Splash tampil, logo mengecil dan memudar.
- [ ] Ikon launcher bulat rapi (tidak terpotong).
- [ ] Android 13+: aktifkan Themed icons, ikon mengikuti warna wallpaper.
- [ ] Info aplikasi menampilkan versi 1.0.
- [ ] Pencarian awal "programming" tampil, pencarian lain berfungsi.
- [ ] Mode pesawat menampilkan pesan error, "Coba Lagi" berfungsi setelah online.
- [ ] Kata kunci acak menampilkan empty state.
- [ ] Simpan, edit catatan/status, hapus (dengan konfirmasi) berfungsi, data bertahan setelah aplikasi ditutup.
- [ ] Rotasi layar tidak menyebabkan crash.
