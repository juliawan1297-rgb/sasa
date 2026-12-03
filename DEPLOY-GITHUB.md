# Deploy ke GitHub — Panduan Kehamilan Istriku Tasya

Hasil akhirnya:
- **APK otomatis** dibangun GitHub setiap kali ada perubahan (tanpa Android Studio).
- **Versi web** di alamat `https://NAMA-ANDA.github.io/kehamilan-tasya/` yang bisa dibuka dari browser HP.

## 1. Buat akun dan repository
1. Daftar di https://github.com (gratis) dan login.
2. Klik tombol **+** di kanan atas › **New repository**.
3. Isi **Repository name**: `kehamilan-tasya`.
4. Pilih **Public** (GitHub Pages gratis hanya untuk repository Public. Bila hanya butuh APK, boleh **Private**).
5. Klik **Create repository**.

## 2. Unggah isi proyek
1. Ekstrak `PanduanKehamilanTasya.zip` di komputer.
2. Di halaman repository, klik **uploading an existing file** (atau **Add file › Upload files**).
3. Buka folder `PanduanKehamilanTasya`, pilih **semua isinya** (bukan foldernya), lalu seret ke halaman GitHub.
4. Klik **Commit changes**.
5. Periksa apakah folder `.github` ikut terunggah. Folder berawalan titik sering tersembunyi dan tidak ikut. Bila tidak ada:
   - Klik **Add file › Create new file**.
   - Di kolom nama ketik: `.github/workflows/build-apk.yml`
   - Salin seluruh isi file `.github/workflows/build-apk.yml` dari folder proyek (buka dengan Notepad), tempel, lalu **Commit changes**.
   - Lakukan hal yang sama untuk file `docs/.nojekyll` (isi boleh kosong).

Alternatif lewat terminal (bila memakai Git):
```
cd PanduanKehamilanTasya
git init
git add .
git commit -m "Aplikasi panduan kehamilan"
git branch -M main
git remote add origin https://github.com/NAMA-ANDA/kehamilan-tasya.git
git push -u origin main
```

## 3. Mengambil APK
1. Buka tab **Actions** di repository. Proses **Build APK** berjalan otomatis (sekitar 5–8 menit). Bila diminta, klik **I understand my workflows, go ahead and enable them**, lalu **Run workflow**.
2. Setelah centang hijau, klik nama prosesnya, gulir ke bagian **Artifacts**, unduh **KehamilanTasya-apk** (file .zip berisi `KehamilanTasya.apk`).

Cara paling mudah untuk diunduh langsung dari HP (lewat Release):
1. Klik **Releases** (kolom kanan halaman repository) › **Create a new release**.
2. **Choose a tag** › ketik `v1.0` › **Create new tag**. Judul: `Versi 1.0`.
3. Klik **Publish release**. Tunggu 5–8 menit; file `KehamilanTasya.apk` akan muncul di bagian **Assets** release tersebut.
4. Buka halaman release itu dari HP Tasya, unduh APK, lalu pasang (izinkan **Instal aplikasi tidak dikenal**).

Setiap ada perubahan, buat release baru dengan tag berikutnya (`v1.1`, `v1.2`, dan seterusnya). Pasang APK baru di atas yang lama; data di HP tetap tersimpan.

## 4. Mengaktifkan versi web (GitHub Pages)
1. Di repository buka **Settings › Pages**.
2. **Source**: pilih **Deploy from a branch**.
3. **Branch**: pilih `main` dan folder `/docs`, klik **Save**.
4. Tunggu 1–3 menit. Alamatnya muncul di bagian atas halaman Pages, misalnya `https://NAMA-ANDA.github.io/kehamilan-tasya/`.
5. Buka alamat itu di Chrome HP, menu **⋮ › Tambahkan ke layar utama**.

## Mengubah isi aplikasi nanti
- Semua isi aplikasi ada di satu file: `docs/index.html`.
- Ubah file itu (di GitHub: buka file › ikon pensil › **Commit changes**). Versi web langsung ikut berubah, dan APK baru otomatis dibangun dari file yang sama.

## Perbedaan tiap versi
| Fitur | APK Android | Web GitHub Pages | Web di Claude |
| --- | --- | --- | --- |
| Alarm saat HP terkunci | Ya | Tidak (hanya saat aplikasi terbuka) | Tidak (hanya saat aplikasi terbuka) |
| Suara wanita Bahasa Indonesia | Ya (suara Google di HP) | Ya, bila suara Indonesia terpasang di HP | Ya |
| Tanya asisten (AI) | Tidak, jawaban dari panduan | Tidak, jawaban dari panduan | Ya |
| Data tersimpan | Di HP | Di browser HP | Di browser HP |

## Privasi
- Repository **Public** bisa dilihat siapa saja yang tahu alamatnya, termasuk nama "Tasya" di judul aplikasi.
- Data kesehatan yang diisi (Hb, berat badan, obat, catatan) **tidak** ikut ke GitHub. Data itu hanya tersimpan di HP yang dipakai.
