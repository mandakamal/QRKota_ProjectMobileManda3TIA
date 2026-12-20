# Catatan finishing QRKota 1.2

## Cara menjalankan tanpa Firebase
Jalankan `.\gradlew.bat clean assembleDebug` di Terminal Android Studio (Windows). APK: `app/build/outputs/apk/debug/app-debug.apk`. Tidak perlu menjalankan Firebase untuk login, beranda, pencarian, QR, favorit, riwayat, atau katalog. Peta membutuhkan internet. Usulan fasilitas hanya dapat disimpan sebagai draf bila layanan pengiriman belum dikonfigurasi. Draf bukan data yang sudah dikirim.

## Firebase: Usulkan fasilitas (kegunaan)
Warga yang belum menemukan tempat dalam katalog dapat mengusulkan nama fasilitas dan alamat/lokasi. Pengelola meninjau data melalui Firebase Console sebelum menambahkan data terverifikasi ke katalog. Tidak ada fitur admin publik dan usulan tidak langsung dipublikasikan. Aplikasi tidak mengirim nama profil, kata sandi, riwayat, atau daftar favorit. Auth anonim Firebase memberi UID teknis khusus instalasi; data tersimpan di `facility_suggestions/{uid}/{id_usulan}` (name, location, createdAt).
- Draf disimpan di perangkat bila pengguna memilih Simpan draf atau pengiriman belum terkonfirmasi.
- UI hanya menyatakan terkirim setelah SDK menerima konfirmasi sukses. ID stabil menjaga retry data yang sama dari membuat catatan baru.
- Di mode demo, pesan menyebut "server uji". Jangan mengklaim terkirim ke pemerintah atau server produksi.

### Demo Firebase (Android Emulator)
1. Pastikan Firebase CLI dan Java yang diperlukan untuk Firebase Emulator Suite sudah terinstal. Buka terminal di root QRKota.
2. Jalankan `firebase emulators:start --project demo-qrkota --only auth,database` (UI emulator di localhost:4000).
3. Di Terminal lain, build `.\gradlew.bat clean assembleDebug -PqrkotaFirebaseHost=10.0.2.2`.
4. Instal APK baru di emulator Android. Jangan menekan Run yang dapat membangun ulang tanpa property. Buka Profil > Usulkan fasilitas, isi nama dan lokasi, Kirim usulan.
5. Periksa Realtime Database pada http://127.0.0.1:4000/. Cari node facility_suggestions. Jika CLI belum siap, mode offline tetap dapat dipresentasikan dengan jujur, tanpa mengklaim pengiriman berhasil.
6. Opsional: dengan emulator Firebase masih berjalan: `python firebase-test.py`. Script menguji aturan database, tidak menguji UI.

### Demo Firebase pada HP Samsung melalui kabel USB
1. Aktifkan USB debugging dan hubungkan HP ke laptop; konfirmasi izin debugging untuk komputer sendiri.
2. Jalankan Firebase Emulator Suite di laptop seperti langkah sebelumnya.
3. Di terminal PowerShell, jika SDK Android dipasang di lokasi default:
   `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices`
   `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9099 tcp:9099`
   `& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:9000 tcp:9000`
   Bila lokasi SDK berbeda, gunakan adb.exe dari lokasi SDK yang benar. Jika lebih dari satu perangkat terhubung, pilih perangkat dengan adb -s ID_PERANGKAT. 
4. Build `.\gradlew.bat clean assembleDebug -PqrkotaFirebaseHost=127.0.0.1`; instal file APK hasil build pada HP.
5. Selama laptop dan koneksi USB tetap berjalan, coba pengiriman dan periksa node Firebase. Pengiriman ke emulator hanya untuk demonstrasi. Untuk APK masyarakat, gunakan konfigurasi produksi (bukan host emulator).

### Menyiapkan Firebase asli
Buat proyek Firebase milik pengelola khusus QRKota (bukan database demo/kampus yang dipakai bersama). Daftarkan Android dengan package `com.qrkota.pekanbaru`, aktifkan Sign-in provider Anonymous di Authentication, buat Realtime Database, lalu pasang aturan dari database.rules.json. Unduh google-services.json terbaru dan letakkan di folder app/. Pastikan database URL ada setelah RTDB dibuat. Build ulang normal tanpa property emulator. Uji koneksi, aturan, dan pengiriman; pengelola perlu meninjau usulan dan memperbarui katalog. Sebelum publikasi, evaluasi spam/abuse dan aktifkan App Check, mekanisme moderasi, kebijakan privasi dan pembatasan akses/rate; tidak ada database produksi maupun kredensial admin di ZIP.
Dokumentasi resmi: https://firebase.google.com/docs/android/setup ; https://firebase.google.com/docs/auth/android/anonymous-auth ; https://firebase.google.com/docs/emulator-suite/connect_rtdb

## File berubah
| Bagian | File utama |
|---|---|
| Pengenalan | TutorialActivity.kt, activity_tutorial.xml, fragment_tutorial_1–3.xml |
| Menu titik tiga | MainActivity.kt |
| Beranda dan foto | fragment_home.xml, item_facility.xml, FacilityAdapter.kt, FacilityRepository.kt, drawable-nodpi/facility_*.jpg |
| Favorit | fragment_favorites.xml, item_favorite.xml, FavoriteAdapter.kt, FavoritesFragment.kt |
| Profil | fragment_profile.xml, ProfileFragment.kt, drawable/bg_icon_blue.xml, bg_icon_pink.xml, bg_avatar.xml dan ikon |
| Firebase | dialog_suggest_facility.xml, FacilitySuggestion.kt, SuggestionDraftStore.kt, FirebaseSuggestions.kt, database.rules.json, firebase.json, firebase-test.py, app/build.gradle.kts, network_security_config.xml; CloudBackup.kt lama dihapus |
| Detail foto dan lisensi | activity_detail.xml, FacilityDetailActivity.kt, data/FacilityPhotoCredits.kt, SUMBER_FOTO.md |
| Warna dan komponen | colors.xml, themes.xml, bg_hero.xml, bg_input.xml, activity_main.xml |

File QR asli berada di Dokumentasi_Versi_Awal/QR_Test; ID tidak berubah, termasuk masjid-annur. Nama Jembatan Siak diperjelas menjadi Jembatan Siak IV agar sesuai dengan foto; alias nama lama masih diterima pemindai dan ID masih jembatan-siak.

## Checklist presentasi (jalankan di HP)
- Logout lalu buka aplikasi lagi; pastikan tiga slide latar seragam, Lanjut/Lewati/Mulai bekerja.
- Masuk kembali; pastikan menu titik tiga hanya Keluar, ikon profil pada Beranda berfungsi.
- Foto Beranda, ketuk foto dan detail; periksa sumber foto, peta.
- Simpan dua fasilitas, lihat jumlah pada Favorit/Profil, hapus salah satu, periksa sinkronisasi dan simpan setelah buka ulang.
- Pindai QR Masjid An-Nur (PNG tersedia); lihat detail dan jumlah riwayat di Profil.
- Cari "baca buku" pada kategori Semua; saran lokal muncul bila pencarian nama tidak cocok.
- Profil > Usulkan fasilitas; uji kosong, draf tersimpan dan dibaca kembali. Bila Firebase dikonfigurasi, kirim dan periksa node di Firebase. Uji juga saat server mati; pastikan draf tidak hilang.
- Profil > panduan penggunaan, kemudian Selesai atau Lewati kembali ke profil.

## Catatan laporan akhir
Laporan sebelumnya perlu menyesuaikan BAB III/IV bagian Profil, Firebase, versi 1.2, dan gambar aktual HP. Ganti paragraf tentang cadangan favorit dengan: "Firebase Realtime Database digunakan sebagai tempat penampungan usulan nama dan lokasi fasilitas dari pengguna untuk ditinjau pengelola. Firebase Authentication anonim digunakan untuk memberikan identitas teknis pada pengirim. Penyimpanan favorit tetap dikelola melalui Room; ketika layanan belum aktif, usulan dapat disimpan sementara sebagai draf lokal." Jangan mengubah status pengujian menjadi lulus sebelum mencoba di perangkat.
