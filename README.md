# Stockfish Chess Analyzer — checkpoint Tahap 2

Aplikasi Android Kotlin untuk **analisis posisi yang dimasukkan pengguna, latihan, dan review catur secara offline**. Build ini tidak menyediakan pembacaan layar pertandingan, panah overlay, atau bantuan langkah ketika pertandingan online berlangsung.

## Status yang benar-benar ada

- [x] Struktur Android Studio, Gradle Kotlin DSL, version catalog, tema, dan layar status dari Tahap 1; izin dan UI overlay yang tidak diperlukan telah dihapus.
- [x] Layar input FEN dan depth.
- [x] Lapisan pengendali proses Stockfish melalui UCI.
- [x] Tombol analisis dapat membatalkan analisis aktif; proses engine dibersihkan saat pembatalan.
- [x] Pembacaan output UCI pada thread terpisah dengan antrean, agar timeout tidak tertahan oleh `BufferedReader.readLine()`.
- [x] Timeout analisis dan pembersihan proses setelah analisis/cancellation.
- [x] Parser evaluasi centipawn, mate distance, depth, PV, dan bestmove.
- [x] Validasi struktur dasar FEN diperketat (rank, digit berurutan, king, pawn back-rank, dan rank en-passant).
- [x] Status UI kini memeriksa ketersediaan binary Stockfish, bukan library OpenCV yang belum dipakai.
- [x] Unit test JVM untuk kasus dasar validator FEN ditambahkan.
- [x] Script native build diselaraskan dengan target compiler Android API 29 dan nama arsitektur resmi Stockfish `x86_64`.
- [ ] Binary Stockfish Android belum dibundel.
- [ ] Gradle Wrapper executable/JAR belum tersedia dalam ZIP; workflow membuatnya dari Gradle 8.9.
- [ ] Belum pernah berhasil di-build dengan Android SDK; APK belum tersedia.
- [ ] Belum diuji pada perangkat fisik.

## Struktur engine yang diharapkan

Script bantu build tersedia di `tools/build-stockfish-android.sh`. Script ini memerlukan source checkout resmi Stockfish, Android NDK yang sesuai, `make`, dan Bash (misalnya MSYS2/Git Bash di Windows). Contoh pemakaian dari root proyek:

```bash
export STOCKFISH_SRC="/path/to/official/Stockfish"
export ANDROID_NDK_ROOT="/path/to/android-ndk"
export ANDROID_NDK_HOST_TAG="windows-x86_64" # untuk Windows; Linux gunakan linux-x86_64
bash tools/build-stockfish-android.sh
```

Script memakai compiler NDK Android API 29, `ARCH=armv8` untuk arm64-v8a dan `ARCH=x86_64` untuk x86_64, menyalinnya ke folder berikut, lalu mencetak commit source dan SHA-256. Periksa output build dan simpan informasi tersebut untuk kepatuhan lisensi.

Tempatkan binary Stockfish Android yang dibangun untuk ABI terkait di:

- `app/src/main/jniLibs/arm64-v8a/libstockfish.so`
- `app/src/main/jniLibs/x86_64/libstockfish.so`

Meskipun ekstensi file `.so`, pada integrasi ini file tersebut harus berupa executable PIE Stockfish untuk Android/Bionic yang sesuai ABI, bukan shared library biasa dan bukan binary Linux desktop.

**Jangan mengambil binary acak dari sumber tidak dikenal.** Bangun dari source resmi Stockfish dan catat commit/version, konfigurasi compiler, serta SHA-256 setiap binary. Workflow CI juga mengarsipkan source Stockfish pada commit yang sama dan file lisensi/NNUE yang digunakan. Panduan resmi: https://official-stockfish.github.io/docs/stockfish-wiki/Compiling-from-source.html dan https://github.com/official-stockfish/Stockfish.

Stockfish menggunakan GPLv3. Jika binary Stockfish dibundel atau aplikasi didistribusikan, sertakan lisensi dan source code yang sesuai dengan binary yang digunakan. Rujukan: https://github.com/official-stockfish/Stockfish#terms-of-use.

## Build Android

1. Install Android Studio, JDK 17, Android SDK Platform 35, dan Android NDK bila membangun binary native sendiri.
2. Buka folder `StockfishFloatingAnalyzer` melalui Android Studio.
3. Proyek meminta AGP 8.7.3 dan Gradle 8.9. Gradle perlu mengunduh plugin/dependensi saat Sync.
4. ZIP ini belum menyertakan `gradlew`, `gradlew.bat`, atau `gradle-wrapper.jar`. Workflow GitHub Actions menghasilkan Wrapper Gradle 8.9 dari distribusi resmi. Untuk build lokal, gunakan Gradle 8.9 yang tepercaya untuk menjalankan `gradle wrapper --gradle-version 8.9 --distribution-type bin`.
5. Jalankan `./gradlew testDebugUnitTest assembleDebug` (Windows: `gradlew.bat testDebugUnitTest assembleDebug`). Alternatif, gunakan `bash tools/build-debug.sh` atau PowerShell `tools/build-debug.ps1`; keduanya mengunduh Gradle 8.9 dari server resmi dan memverifikasi SHA-256 sebelum build.

Untuk CI: push folder proyek ke repository GitHub, buka tab **Actions**, pilih workflow **Build Android APK**, lalu tekan **Run workflow**. Setelah selesai, unduh artifact `StockfishChessAnalyzer-debug-...`; APK dan source handoff ada di dalamnya. Workflow ini belum dijalankan dari checkpoint ini.

APK debug, jika build berhasil, biasanya berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Penggunaan setelah binary tersedia

1. Buka aplikasi.
2. Masukkan FEN posisi yang ingin dipelajari (default FEN pada kolom input dapat diganti).
3. Atur depth 1–30.
4. Tekan **Analisis**.
5. Layar menampilkan evaluasi, depth, best move dalam notasi UCI, dan PV.

Analisis depth tinggi dapat memakan waktu, baterai, dan membuat perangkat hangat. Mulai dari depth rendah.

## Batasan parser

Validator FEN memeriksa bentuk enam field dan susunan rank, tetapi bukan validator aturan catur penuh. Posisi ilegal secara aturan masih mungkin lolos dan kemudian ditolak oleh engine. Evaluasi cp dan mate ditampilkan terpisah; mate tidak dipalsukan menjadi nilai centipawn.

## Checkpoint untuk melanjutkan di akun/chat lain

Lihat `PROGRESS.md` untuk status, file utama, keputusan teknis, serta pekerjaan berikutnya. Jangan menyebut Tahap 2 runtime selesai sebelum binary tersedia dan pengujian UCI berhasil di perangkat.
