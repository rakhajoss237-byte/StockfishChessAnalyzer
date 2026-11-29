# CHECKPOINT — StockfishFloatingAnalyzer (v4, 2026-11-29)

Catatan: proyek di ZIP bernama StockfishFloatingAnalyzer (bukan "TitanChess"). Scope tetap: analisis FEN offline / review, tanpa overlay & tanpa bantuan langkah saat game online.

## Status: APK BELUM DIBUAT
Sandbox hanya punya JDK 21: tidak ada Android SDK, NDK, Gradle, kotlinc, atau internet. Tidak ada build, test, atau uji perangkat yang dijalankan di checkpoint ini.

## Hasil audit
Selesai (sebatas source, belum dikompilasi Gradle): UI FEN, UCI controller/manager, validator FEN + 5 unit test, manifest, resource, version catalog, skrip build Stockfish, workflow CI.
Belum ada: binary Stockfish asli (jniLibs kosong), gradlew / gradlew.bat / gradle-wrapper.jar, file lisensi GPLv3 + sumber Stockfish di repo, keystore release.
Belum ada fitur: papan interaktif, validasi langkah, skak/skakmat/remis, PGN impor/ekspor, riwayat & navigasi langkah, pengaturan depth lanjutan.
Perlu diuji: handshake UCI engine asli, eksekusi dari nativeLibraryDir di Android 10+ (arm64 & x86_64), cancel/cleanup, assembleDebug/Release.

## File diubah di checkpoint ini
- app/build.gradle.kts: hapus dependency lifecycle-service (tidak dipakai), tambah signingConfig release (env RELEASE_KEYSTORE_*; fallback debug key hanya untuk uji lokal)
- gradle/libs.versions.toml: hapus entry lifecycle-service
- strings.xml, activity_main.xml, MainActivity.kt: string hardcoded dipindah ke resource
- .github/workflows/android-build.yml: tambah assembleRelease + sertakan app-release.apk di artifact
- XML parse ulang: OK (hanya sintaks)

## Pekerjaan berikutnya (berurutan)
1. Push ke GitHub, jalankan workflow "Build Android APK" (workflow_dispatch). Itu membangun Stockfish via NDK 27, generate wrapper 8.9, test, assembleDebug + assembleRelease.
2. Perbaiki error nyata dari log; commit gradlew, gradlew.bat, gradle-wrapper.jar hasil generate.
3. Simpan COPYING.txt (GPLv3) + link/commit sumber Stockfish di repo; tulis daftar dependency + lisensi.
4. Uji di perangkat arm64: UCI handshake, FEN awal, cancel, tutup app.
5. Fitur: papan + aturan catur, PGN, riwayat langkah (offline review saja).
6. Buat keystore release sungguhan, isi secrets.

Perintah build terakhir: tidak ada (lingkungan tidak mampu).
