<div align="center">

# SakuKos

**Pencatat keuangan sederhana untuk membantu anak kos mengatur pemasukan, pengeluaran, dan anggaran bulanan.**

</div>

SakuKos adalah aplikasi Android untuk mencatat aktivitas keuangan sehari-hari dan melihat ringkasannya dalam satu tempat. Catatan disimpan secara lokal di perangkat, sehingga aplikasi dapat digunakan tanpa koneksi internet.

> **Status distribusi:** repository ini berisi source code, belum menyediakan APK untuk diunduh. Ikuti petunjuk di bawah untuk membuat APK sendiri atau gunakan APK yang nantinya diterbitkan pada halaman [Releases](https://github.com/indrawi15/SakuKos/releases).

## Fitur

- Catat pemasukan dan pengeluaran, termasuk kategori, metode pembayaran, tanggal, dan catatan.
- Lihat ringkasan aktivitas harian maupun transaksi per bulan.
- Atur batas pengeluaran harian dan anggaran per kategori.
- Tinjau laporan arus kas, pengeluaran per kategori, dan metode pembayaran.
- Ekspor laporan bulanan ke PDF atau CSV.
- Simpan backup data sebagai JSON, bagikan/simpan lewat aplikasi lain seperti Google Drive, dan pulihkan data dari file backup.
- Gunakan data lokal secara offline.

## Memasang di HP Android

### Opsi 1 — Instal APK dari GitHub Releases

Opsi ini tersedia setelah pemilik proyek menerbitkan file APK di halaman Releases.

1. Buka [GitHub Releases SakuKos](https://github.com/indrawi15/SakuKos/releases) dari HP Android.
2. Buka versi terbaru dan unduh file APK yang dilampirkan.
3. Ketuk file APK yang telah diunduh.
4. Jika diminta, izinkan browser atau aplikasi File memasang aplikasi dari sumber ini. Pengaturan ini biasanya ada di **Setelan → Keamanan/Privasi → Instal aplikasi tidak dikenal**; nama menu bisa berbeda menurut merek HP.
5. Kembali ke file APK, pilih **Instal**, lalu buka SakuKos.

Unduh APK hanya dari rilis resmi proyek dan nonaktifkan kembali izin pemasangan dari sumber tersebut bila sudah selesai. Jika belum ada file APK pada Releases, gunakan Opsi 2.

### Opsi 2 — Buat APK dari source code

Anda memerlukan komputer dengan Android Studio dan koneksi internet untuk mengunduh komponen build.

1. Pasang [Android Studio](https://developer.android.com/studio) pada komputer.
2. Clone repository:

   ```bash
   git clone https://github.com/indrawi15/SakuKos.git
   cd SakuKos
   ```

3. Buka Android Studio, pilih **Open**, lalu pilih folder `SakuKos` hasil clone.
4. Tunggu Gradle Sync selesai. Jika Android Studio meminta Android SDK Platform 37 atau komponen build lain, pasang dari SDK Manager.
5. Buat APK debug melalui menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
6. Setelah build selesai, pilih notifikasi **Locate**. File APK biasanya ada di:

   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

7. Pindahkan APK ke HP (misalnya melalui kabel USB, penyimpanan cloud, atau transfer file), lalu ikuti langkah 3–5 pada Opsi 1.

Alternatif melalui terminal, dari folder proyek:

```bash
./gradlew assembleDebug
```

Di Windows gunakan `gradlew.bat assembleDebug`. APK debug tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

### Persyaratan Android

- Android 7.0 (Nougat) atau lebih baru (API 24+).
- Untuk build: Android Studio dengan Android SDK yang diminta proyek (compile SDK 37) dan koneksi internet saat Gradle mengunduh dependensi.

## Menjalankan di emulator atau perangkat

1. Buka proyek di Android Studio dan tunggu Gradle Sync selesai.
2. Pilih emulator atau hubungkan HP dengan **USB debugging** aktif.
3. Tekan tombol **Run ▶** untuk membangun dan menjalankan varian debug.

## Teknologi

- Kotlin
- Jetpack Compose dan Material 3
- Room untuk penyimpanan data lokal
- Gradle Kotlin DSL

## Data dan privasi

Data transaksi dan pengaturan disimpan secara lokal menggunakan database Room. Laporan dan backup dibuat di perangkat dan dapat dibagikan menggunakan aplikasi lain yang tersedia. Fitur backup ke Drive menggunakan mekanisme berbagi Android; aplikasi tidak melakukan sinkronisasi cloud otomatis.

Simpan file backup dengan aman: file tersebut dapat berisi informasi keuangan pribadi. Pastikan file yang dipulihkan berasal dari sumber tepercaya.

## Berkontribusi

Pull request dan laporan masalah sangat dipersilakan. Untuk perubahan besar, buka issue terlebih dahulu agar cakupan perubahan dapat didiskusikan.

## Lisensi

Belum ada file lisensi di repository ini. Sampai lisensi ditambahkan, jangan menganggap source code boleh digunakan ulang atau didistribusikan dengan ketentuan lisensi open source tertentu.
