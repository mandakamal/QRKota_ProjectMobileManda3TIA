# QRKota 1.1 • hasil 19 Desember 2026

## Pengujian selesai

- JDK 21 dan Gradle 8.9, assembleDebug, testDebugUnitTest, assembleDebugAndroidTest dan lintDebug berhasil. Bukti ada di build.txt. Android Lint menghasilkan 0 error dan 56 peringatan. Lihat lint.txt untuk rincian seperti overdraw, versi dependensi dan target 34. Belum diuji untuk publikasi Play Store.
- APK debug dipasang pada Android Emulator API 37. apksigner memverifikasi tanda tangan v1 dan v2. SHA-256 APK d99e43e18113effaa133662fa98751e3d3d5dca48bdb15d0f68daaf0066f4792.
- 5 tes JVM lulus tanpa skip (tes-jvm.xml). Periksa ID dan nama, penolakan input, decoding 5 PNG, Code 128 yang dibangkitkan saat tes, serta 20 kalimat uji dan penolakan token asing. Semua 20 kalimat buatan cocok dengan kelasnya. Ini bukan ukuran akurasi lapangan.
- 2 tes instrumentasi lulus (tes-android.txt). FlowTest menguji pencarian, perpindahan dari Profil ke Riwayat lalu Scan dan Favorit. RoomTest memakai database in-memory untuk toggle, observasi status, penggabungan berulang, ID asing dan hapus. Beberapa percobaan sebelumnya dihentikan Android ketika proses instrumentasi melewati waktu startup. Launcher dan System UI juga sempat tidak merespons. Pengujian terakhir pada APK yang sama berhasil setelah emulator lebih stabil.
- Firebase Local Emulator Suite menjalankan tes REST dengan dua pengguna anonim. Simpan, baca dan hapus milik sendiri berhasil. Akses baca/tulis antar-UID dan ID asing ditolak (firebase.txt). Tidak ada konfigurasi Firebase produksi. Pengujian ini menguji Auth, Realtime Database dan aturan di emulator, belum menguji tombol cadangan Android sampai ke server.

## Pemeriksaan langsung di emulator

- 01–05 menunjukkan profil lokal uji, pencarian museum dari Beranda yang mempertahankan teks, hasil tunggal, favorit dari tekan lama, label Hapus Favorit pada Detail dan daftar kosong setelah menghapus dari Detail.
- 06 menunjukkan input baca buku memberi rekomendasi Perpustakaan Soeman H.S. dengan skor 75%. Pencarian literal tidak menemukan teks tersebut.
- 07–10 menunjukkan halaman Scan, pratinjau kamera virtual, input manual taman-kota dan hasil Taman Kota. Android mencatat notifikasi dengan ID -474781487 untuk com.qrkota.pekanbaru melalui cmd notification list. Izin kamera dan notifikasi diberikan pada perangkat uji menggunakan ADB.

## Batas verifikasi

Tidak ada QR fisik dalam bingkai kamera virtual. Jalur optik penuh, penolakan izin, pintasan dari notifikasi, pengujian jaringan/peta di lapangan, migrasi instalasi lama, dan sinkronisasi Firebase produksi belum diverifikasi. Lokasi dan jam katalog tetap berupa data contoh. Lihat PETA_KONTRAK.md untuk skenario lanjutan.
