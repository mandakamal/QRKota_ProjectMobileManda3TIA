# Pemetaan untuk presentasi

|Pertemuan|Lokasi bukti|Cara demonstrasi|
|---|---|---|
|1|Session.kt, FacilityDetailActivity.report, LoginActivity.failure|Filter Logcat dengan tag QRKota. Lihat validasi profil dan penanganan gagal baca.|
|2, 9|res/layout, res/values/ui.xml, MainActivity.showFacilityDetail|Beranda, kartu fasilitas, Detail menerima ID lewat Intent.|
|3, 10|res/values/themes.xml, pertemuan_10/TenthActivity dan TabCFragment|Material Toolbar, tab dan grid fasilitas menuju Detail.|
|4|ScanFragment, AndroidManifest.xml|Buka Kamera, arahkan ke QR PNG, lihat notifikasi opsional dan Riwayat.|
|5|Session.kt, SplashScreenActivity dan LoginActivity|Sesi DataStore tetap aktif setelah restart, logout kembali ke login.|
|6, 11, 12|data/dao/FavoriteDao, FavoritesFragment, CloudBackup dan database.rules.json|Tambah lewat Cari, hapus lewat Detail, amati daftar Room. Simpan dan pulihkan lewat Firebase Emulator.|
|7, 14|ml/train.py, assets/intent.tsv, IntentModel, SearchFragment|Latih ulang sebelum build, demonstrasikan prediksi di tab Cari tanpa jaringan.|
|8|UTS|Kegiatan ujian terpisah.|
|13|SearchFragment, MainActivity, FavoriteAdapter, MapWebViewActivity|Uji pencarian cepat, navigasi kembali dari Riwayat, dialog hapus, opsi coba lagi pada peta.|

## Skenario pemeriksaan manual

- Tolak izin kamera. Input manual tetap bisa dipakai. Kode asing dan pembatalan tidak mengubah riwayat.
- Aktifkan notifikasi lalu pindai QR. Pilih Tutup dan sentuh notifikasi. Detail harus mengacu pada ID hasil pemindaian.
- Masukkan museum di Beranda. Tekan lama hasilnya. Buka Favorit dan pilih item. Hapus dari Detail, tekan Kembali dan periksa keadaan kosong. Tambahkan dari Detail dan periksa setelah menutup aplikasi.
- Masuk Profil, pilih Riwayat, pindah ke Cari lalu tekan Kembali. Isi halaman harus cocok dengan judul dan tab.
- Simpan cadangan Firebase di lingkungan uji, hapus favorit lokal, lalu Pulihkan. Cek ID yang sama tidak tersimpan dua kali.
- Coba kalimat yang tidak punya kata dikenal. Aplikasi harus meminta teks lain. Coba "membaca novel" untuk mencari perpustakaan.
- Matikan jaringan lalu buka peta. Periksa pesan dan tombol coba lagi. Uji lagi setelah jaringan aktif.
- Uji logout dan login ulang dengan sandi salah dan benar. Profil lokal tetap tersimpan.

Daftar ini berisi hasil yang diharapkan. Hasil eksekusi aktual dicatat terpisah di HASIL_UJI.md.
