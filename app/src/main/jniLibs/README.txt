Tambahkan executable Stockfish Android dengan nama libstockfish.so pada:
- arm64-v8a/libstockfish.so
- x86_64/libstockfish.so

Binary harus executable Stockfish untuk Android/Bionic, bukan shared library biasa
atau executable Linux desktop. Packaging jniLibs mengekstraknya ke nativeLibraryDir.
