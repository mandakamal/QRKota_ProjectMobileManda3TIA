# QRKota Pekanbaru — versi 1.2 (finishing UAS)

Aplikasi informasi fasilitas publik Android. Gunakan JDK 17, Android SDK 35 dan Gradle Wrapper 8.9. Minimum Android API 23. Package tetap `com.qrkota.pekanbaru`, sehingga ID QR, login, Room, dan riwayat versi 1.1 tetap kompatibel dalam instalasi yang sama (jika APK ditandatangani dengan kunci debug yang sama).

## Buka & jalankan
1. Ekstrak ZIP ke folder baru; buka folder QRKota di Android Studio.
2. Gradle Sync (Internet aktif).
3. Di Terminal PowerShell Android Studio: `.\gradlew.bat clean assembleDebug`
4. Buka `app/build/outputs/apk/debug/app-debug.apk`. Kirim ke HP atau instal dari Android Studio. Untuk upgrade, APK harus ditandatangani dengan kunci yang sama; perbedaan kunci memerlukan instal ulang (hapus aplikasi hanya setelah memahami data lokal akan hilang).
5. Gunakan instalasi baru atau logout lalu buka ulang untuk mencoba panduan, dan aktifkan izin kamera saat Scan.

## Perubahan
- Seluruh onboarding menggunakan satu latar putih kebiruan lembut, tanpa blok terpisah di bawah. Slide kedua dan ketiga memakai ikon fitur. Tombol Lanjut, Mulai, Lewati tetap ada.
- Menu titik tiga hanya menyisakan Keluar. Bantuan tetap dapat dibuka dari Profil dan tab Panduan pada katalog.
- Favorit memiliki kartu yang membulat, gambar, penghitung tempat dan tombol Hapus dengan teks putih.
- Profil baru: avatar, aktivitas dengan ikon besar, jumlah riwayat scan dan jumlah favorit Room, bantuan dan usulan fasilitas.
- Tiga foto di Beranda berasal dari foto nyata berlisensi; resolusi sisi panjang 1440 piksel (drawable-nodpi), dengan sumber dan lisensi di Detail. Perpustakaan dan Masjid tetap memakai ilustrasi, bukan foto palsu.
- Cadangan favorit diganti dengan **Usulkan fasilitas**. Favorit tetap tersimpan lokal dengan Room. Lihat PANDUAN_FINAL.md untuk fitur Firebase, pengujian, dan berkas perubahan.

Katalog masih berisi lima contoh dan detail jam/alamat bukan data operasional terverifikasi. Untuk layanan publik, verifikasi data, siapkan QR fisik resmi, layanan Firebase produksi, moderasi, App Check/pembatasan spam, serta pengujian perangkat.
