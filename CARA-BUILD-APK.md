# Panduan Kehamilan Istriku Tasya — cara membuat APK

Proyek ini adalah aplikasi Android yang berisi seluruh aplikasi panduan kehamilan, ditambah alarm Android asli: alarm tetap berbunyi, bergetar, dan suara wanita Bahasa Indonesia membacakan pengingat walau HP terkunci atau aplikasi ditutup.

## Yang dibutuhkan
- Komputer Windows, Mac, atau Linux dengan RAM minimal 8 GB dan internet.
- Android Studio (gratis): https://developer.android.com/studio
- HP Android 8.0 ke atas dan kabel USB (atau kirim file APK lewat WhatsApp/Drive).

## Langkah membuat APK
1. Pasang Android Studio, lalu buka sekali dan ikuti pemasangan awal sampai selesai (SDK akan diunduh otomatis).
2. Ekstrak file `PanduanKehamilanTasya.zip`.
3. Di Android Studio pilih **File › Open**, lalu pilih folder `PanduanKehamilanTasya` (folder yang berisi `settings.gradle.kts`).
4. Tunggu proses **Gradle Sync** selesai (pertama kali bisa 5–15 menit karena mengunduh bahan). Bila muncul tawaran memperbarui Gradle atau Android Gradle Plugin, boleh dipilih **Update** atau diabaikan.
5. Pilih menu **Build › Build App Bundle(s) / APK(s) › Build APK(s)**.
6. Setelah selesai, klik **locate** pada notifikasi di pojok kanan bawah. File APK ada di:
   `app/build/outputs/apk/debug/app-debug.apk`

## Memasang di HP Tasya
1. Kirim `app-debug.apk` ke HP (WhatsApp ke diri sendiri, Google Drive, atau kabel USB).
2. Buka file tersebut di HP. Bila diminta, izinkan **Instal aplikasi tidak dikenal** untuk aplikasi yang dipakai membuka file (misalnya File Manager atau WhatsApp).
3. Bila Google Play Protect memperingatkan, pilih **Detail lainnya › Tetap instal** (aplikasi ini dibuat sendiri, tidak dari Play Store).
4. Buka aplikasi **Kehamilan Tasya**, izinkan **Notifikasi**.

## Menyalakan alarm (sekali saja)
1. Buka menu **Jadwal**, tekan **Aktifkan alarm suara**.
2. Buka bagian **Izin alarm Android** dan tekan **Izinkan** pada setiap baris yang belum centang:
   - Notifikasi diizinkan
   - Alarm tepat waktu
   - Layar alarm saat HP terkunci
   - Bebas penghemat baterai (penting di HP Xiaomi, Oppo, Vivo, Realme, Samsung)
3. Tekan **Coba alarm sekarang** untuk mendengar suaranya.
4. Bila suara terdengar berbahasa Inggris atau tidak ada suara: buka **Setelan HP › Bahasa & masukan › Output teks-ke-ucapan**, pilih mesin **Google**, unduh **Bahasa Indonesia**, lalu buka ulang aplikasi. Suara bisa dipilih di **Pengaturan alarm › Suara**.

## Catatan untuk HP tertentu
- **Xiaomi / Redmi / POCO:** Setelan › Aplikasi › Kehamilan Tasya › aktifkan **Mulai otomatis** dan atur **Penghemat baterai** ke **Tidak ada pembatasan**.
- **Oppo / Realme / Vivo:** izinkan **Mulai otomatis** dan **Aktivitas latar belakang** untuk aplikasi ini.
- **Samsung:** Setelan › Baterai › **Batas penggunaan latar belakang**, pastikan aplikasi tidak masuk daftar aplikasi tidur.

## Cara kerja alarm
- Jadwal dari menu Jadwal (makan, susu, obat, aktivitas) dikirim ke sistem alarm Android setiap kali aplikasi dibuka atau jadwal berubah.
- Jam mengikuti jam dan zona waktu HP. Bila jam/zona waktu HP diubah atau HP dinyalakan ulang, alarm dijadwalkan ulang otomatis.
- Obat dengan lama minum tertentu (misalnya antibiotik 5 hari) berhenti otomatis setelah masanya.
- Buka aplikasi sesekali (misalnya setiap pagi) agar jadwal mengikuti perubahan usia kehamilan dan catatan terbaru.
- Fitur **Tanya asisten** (AI) hanya ada di versi web Claude; di APK, menu Tanya menjawab dari isi panduan.

## Struktur proyek
- `app/src/main/assets/index.html` — seluruh aplikasi panduan (sama dengan versi web).
- `MainActivity.java` — menampilkan aplikasi dan menghubungkannya ke Android.
- `AlarmStore.java` — menyimpan dan menjadwalkan alarm (AlarmManager).
- `AlarmReceiver.java` — menerima alarm dan tombol Sudah/Tunda.
- `AlarmService.java` — membunyikan nada, getar, dan suara (TextToSpeech Bahasa Indonesia).
- `AlarmActivity.java` — layar alarm penuh di atas layar kunci.
- `BootReceiver.java` — menjadwalkan ulang setelah HP dinyalakan ulang.

Aplikasi ini untuk edukasi dan pengingat, bukan pengganti pemeriksaan bidan atau dokter.
