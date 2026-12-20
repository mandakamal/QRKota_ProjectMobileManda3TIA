# QRKota Pekanbaru 1.1

Salinan mandiri berdasarkan mandakamal/QRKota_ProjectMobileManda3TIA commit be15cf2. Nama paket tetap com.qrkota.pekanbaru. Gunakan Android Studio, JDK 21, Android SDK Platform 35, Gradle Wrapper 8.9 dan AGP 8.7.3. Android minimum 6 (API 23), target 34. Buka direktori yang berisi settings.gradle.kts. Biarkan Android Studio membuat local.properties sendiri.

## Mulai

1. Instal APK debug di perangkat uji. Jika sudah ada aplikasi bernama paket sama dengan tanda tangan berbeda, gunakan emulator atau perangkat terpisah agar data lama tetap aman.
2. Buat satu profil lokal dengan nama/email dan kata sandi 8–128 karakter. Profil ini hanya berlaku di instalasi tersebut. Logout mengakhiri sesi tanpa menghapus data. Tidak ada pemulihan sandi atau akun kedua. Sesi demo lama membutuhkan pembuatan sandi baru. Ini proyek praktikum untuk satu pengguna.
3. Beranda → ketik museum → tekan Cari pada keyboard. Tekan lama hasil untuk menambah/menghapus favorit atau buka Detail. Semua perubahan melalui FavoriteDao. Daftar dan tombol mengamati Flow Room. Saat upgrade, ID lama yang dikenali digabungkan dengan insert IGNORE. Riwayat disimpan terpisah dalam QRKotaPrefs.
4. Tab Scan QR → aktifkan notifikasi bila diinginkan → pindai salah satu PNG di Dokumentasi/QR_Test. Alternatif tanpa kamera berupa input ID atau nama. Hanya data valid dicatat. Peta menggunakan pencarian web OpenStreetMap. Jam dan alamat katalog merupakan contoh, belum diverifikasi ke pengelola.
5. Tab Cari → ketik "ingin piknik bersama anak" → tekan Rekomendasi ML. Pencarian biasa tetap memfilter teks dan chip. Rekomendasi menggunakan seluruh katalog, terpisah dari filter chip.
6. Profil → Firebase untuk mencadangkan ID favorit atau menggabungkan cadangan. Langkah berikut diperlukan hanya untuk pengujian Firebase.

## Firebase Auth dan Realtime Database

APK debug tanpa google-services.json memakai project demo-qrkota. Fitur lokal bisa dipakai tanpa server. API emulator lokal 10.0.2.2 merujuk ke komputer host dari Android Emulator standar. Tombol Firebase pada ponsel fisik tidak terhubung ke server produksi. Jangan memasukkan data sensitif ke emulator. Identitas anonim terpisah dari profil lokal dan dipertahankan saat logout. Cadangan ini tidak memulihkan data lintas perangkat atau setelah hapus data aplikasi.

Dari direktori proyek dengan Node, firebase-tools 14 dan Java 21, jalankan pada komputer host dan biarkan aktif selama demo.

    firebase emulators:start --only auth,database --project demo-qrkota

Untuk menguji aturan secara terpisah, hentikan emulator Firebase sebelumnya lalu jalankan dengan Python 3.

    firebase emulators:exec --only auth,database --project demo-qrkota "python firebase-test.py"

Tombol Simpan menimpa kumpulan ID milik UID saat ini, termasuk bila daftar kosong. Pulihkan menggabungkan data. Data berada di users/{uid}/favorites. Jika server tidak merespons, periksa status sebelum mengulang karena penulisan dapat tertunda. Data emulator bersifat sementara. Mode cloud memerlukan aplikasi Firebase dengan package yang cocok, Auth anonim aktif, Realtime Database default, rules yang ditinjau dan dipasang dari database.rules.json, serta konfigurasi app/google-services.json yang memuat URL database. Build ulang setelah menambah file tersebut. Gunakan project khusus QRKota, bukan database Buku Supabase. APK ini tidak menyertakan konfigurasi cloud pribadi.

## Model rekomendasi offline

Model Multinomial Naive Bayes dengan prior kelas sama dan Laplace smoothing dilatih pada 60 kalimat Bahasa Indonesia buatan untuk lima tujuan. Setiap baris ml/dataset.tsv berisi ID, 12 contoh latih dan 4 contoh uji terpisah. Perintah python ml/train.py membuat ulang bobot app/src/main/assets/intent.tsv dan tabel prediksi ml/evaluasi.tsv. Tidak perlu modul Python tambahan. Aplikasi memakai IntentModel.kt untuk tokenisasi huruf a–z, penjumlahan log likelihood dan normalisasi skor. Tidak ada pencocokan hasil dengan label uji di aplikasi. Input tanpa token dikenal atau skor tertinggi di bawah 30% tidak diberi saran. Skor bukan jaminan kebenaran. Model belajar dari contoh kecil dengan kosakata yang beririsan. Negasi, salah eja dan tujuan di luar katalog belum ditangani secara andal.

## Pengujian

    gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleDebugAndroidTest
    gradlew.bat connectedDebugAndroidTest

Perintah kedua membutuhkan perangkat Android uji aktif. Lihat Dokumentasi/HASIL_UJI.md untuk hasil aktual. Sumber utama ada di app/src/main/java/com/qrkota/pekanbaru dan app/src/main/java/pertemuan_10. Layar lama tetap menggunakan layout XML, Material, ViewPager2 dan RecyclerView. Konfigurasi build tidak membutuhkan folder cache lama.
