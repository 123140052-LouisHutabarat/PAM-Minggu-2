# News Feed Simulator (Kotlin Multiplatform)

Aplikasi simulasi news feed menggunakan **Kotlin Coroutines + Flow**.
Berita muncul otomatis setiap 2 detik, bisa difilter berdasarkan kategori dan dicari lewat search.
Saat klik **Baca detail**, aplikasi mengambil detail (simulasi delay) dan **Read count** bertambah.

## Fitur (sesuai tugas)
- Flow mengeluarkan berita baru setiap 2 detik
- Filter kategori (All / Tech / Sports / Food)
- Map/format tampilan berita (`formatNews`)
- StateFlow untuk menghitung jumlah berita yang dibaca (Read count)
- Coroutine (suspend) untuk mengambil detail berita (`fetchNewsDetail`)

## Struktur File Penting
- `composeApp/src/commonMain/kotlin/news/NewsFeedSimulator.kt`  
  Logic: Flow berita, StateFlow readCount, format berita, fetch detail.
- `composeApp/src/commonMain/kotlin/org/example/project/App.kt`  
  UI Compose: tema putih-biru, search, filter kategori, list berita, detail dialog.
- `composeApp/src/commonMain/kotlin/news/Time.kt`  
  `expect fun currentTimeMillis(): Long`
- `composeApp/src/androidMain/kotlin/news/Time.android.kt`  
  `actual fun currentTimeMillis(): Long = System.currentTimeMillis()`
- `composeApp/src/jvmMain/kotlin/news/Time.jvm.kt`  
  `actual fun currentTimeMillis(): Long = System.currentTimeMillis()`

## Cara Menjalankan (Android)
1. Buka project di **Android Studio**
2. Klik **File > Sync Project with Gradle Files** (atau tombol Sync Now)
3. Nyalakan emulator:
    - **Tools > Device Manager >** pilih emulator > **Play**
      (atau sambungkan HP Android dengan USB + aktifkan USB Debugging)
4. Pilih target device di atas (emulator/HP)
5. Klik **Run**

Aplikasi akan berjalan otomatis (tanpa tombol Start).
- Pilih kategori untuk filter berita
- Ketik di search untuk mencari judul/kategori
- Tekan **Baca detail** untuk melihat detail dan menambah Read count

Dokumentasi App
![Screenshot](https://github.com/user-attachments/assets/e09634de-40f6-4074-9fef-096283a9c3bd)

