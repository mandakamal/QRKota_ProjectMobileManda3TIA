# Status verifikasi versi 1.2
- 56 file XML dapat diparse; pemeriksaan referensi resource lokal pada XML/Kotlin tidak menemukan ID/resource lokal yang hilang (resource eksternal Material diketahui dikecualikan).
- Kedua file JSON Firebase dapat diparse. Aturan belum dijalankan pada Firebase Emulator Suite.
- Tiga foto di drawable-nodpi adalah JPEG nyata dengan resolusi 1440×960 (taman), 1440×1080 (museum), dan 1440×900 (jembatan). Foto telah diperiksa secara visual dan kredit dimuat di Detail.
- Lima PNG QR uji dipertahankan. Jalur fixture sebelumnya yang berubah setelah folder bukti lama dipindahkan sudah disesuaikan pada BehaviorTest.kt.
- Percobaan Gradle assembleDebug tidak berhasil sampai tahap kompilasi karena wrapper Gradle 8.9 tidak dapat mengunduh distribusi (Network is unreachable). Android SDK/emulator tidak tersedia di lingkungan pemeriksaan ini. Tidak ada APK baru atau klaim kelulusan build/tes runtime.
- Build, pengujian Android, pengujian Firebase, dan screenshot tampilan baru perlu dilakukan di Android Studio/perangkat pengguna. Bukti lama di Dokumentasi_Versi_Awal tetap bukti versi lama, bukan bukti 1.2. 
