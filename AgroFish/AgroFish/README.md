# AgroFish — Integrated Smart Agriculture & Aquaculture Management Platform

Aplikasi Android (Java + XML + Room/SQLite) untuk mengelola **pertanian** dan **akuakultur** dalam satu aplikasi.
Seluruh data tersimpan lokal di perangkat (offline, tanpa akun, tanpa biaya langganan).

> **Status verifikasi (jujur):** kode ditulis lengkap, tetapi **belum pernah di-build atau dijalankan** di lingkungan
> pembuatnya (tidak ada Android SDK di sana). Yang sudah diperiksa: seluruh XML valid, seluruh referensi
> `R.id / R.layout / R.drawable / R.color / R.string` konsisten, dan tidak ada error sintaks Java.
> Karena itu **APK debug belum disertakan** dan tidak ada fitur yang diklaim "lulus uji".
> Gunakan checklist di bagian *Uji Manual* setelah build pertama, dan laporkan error kompilasi bila ada.

## Menjalankan di Android Studio
1. Pasang **Android Studio** versi terbaru (Koala/2024.1 atau lebih baru; sudah membawa JDK 17).
2. `File > Open` → pilih folder `AgroFish` (yang berisi `settings.gradle`).
3. Tunggu *Gradle Sync* selesai (butuh internet pertama kali untuk mengunduh Gradle 8.7, AGP 8.5.2, Room, Material).
   Bila diminta, pasang **Android SDK Platform 34** lewat SDK Manager.
4. Pilih emulator (API 26+) atau perangkat fisik, lalu tekan **Run ▶**.
5. APK debug via terminal: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
   (jika `gradlew` bermasalah, cukup buat dari menu *Build > Build Bundle(s)/APK(s) > Build APK(s)*).

Konfigurasi: `minSdk 26`, `targetSdk/compileSdk 34`, Java 17, Room 2.6.1, Material Components 1.12.0.

## Fitur
| Menu | Fitur |
|---|---|
| **Home** | Sapaan pengguna, jumlah lahan, kolam, tanaman yang dikelola, populasi ikan, aktivitas (pengingat) hari ini, ringkasan panen, tombol menuju Agriculture/Aquaculture. |
| **Agriculture** | CRUD lahan; di detail lahan: tanaman (tambah/ubah/hapus, tanggal tanam), aktivitas (penyiraman, pemupukan, kondisi tanaman), hasil panen, riwayat aktivitas. |
| **Aquaculture** | CRUD kolam; di detail kolam: populasi ikan (jenis, jumlah, tanggal tebar benih), pakan, kondisi kolam (suhu & pH **manual**), kematian ikan, pemeriksaan, hasil panen, riwayat. |
| **Reports** | Filter rentang tanggal, jumlah aktivitas pertanian/akuakultur, total panen, 2 grafik batang, riwayat panen. |
| **Profile** | Ubah nama/peran, buka Smart Reminder, saklar notifikasi, muat ulang/hapus data demo, hapus semua data, versi, Tentang AgroFish. |
| **Smart Reminder** | Buat/ubah/aktif-nonaktif/hapus pengingat (penyiraman, pemupukan, pakan ikan, pemeriksaan kolam, jadwal panen), sekali atau harian, notifikasi lokal. Dijadwalkan ulang setelah perangkat restart. |

Aturan bisnis yang diterapkan:
- Mencatat **kematian ikan** mengurangi populasi saat ini; menghapus catatannya mengembalikan populasi. Jumlah mati tidak boleh melebihi populasi.
- Mencatat **panen ikan** (opsional jumlah ekor) mengurangi populasi; dapat menandai populasi "Dipanen". Panen tanaman dapat menandai tanaman "Dipanen".
- Suhu (0–50 °C) dan pH (0–14) hanya diisi manual. **Tidak ada sensor IoT.**
- Menghapus lahan/kolam ikut menghapus data turunannya (CASCADE) setelah konfirmasi.

## Data demo
Pada peluncuran pertama dibuat: Lahan Cabai, Lahan Tomat, Kolam Lele, Kolam Nila, aktivitas penyiraman/pemupukan/pakan,
catatan panen contoh, dan 4 pengingat (penyiraman & pakan harian, dst.). Semuanya bertanda **DEMO** (lencana kuning, banner di Home,
catatan di Reports) dan **bukan hasil produksi nyata**. Hapus lewat *Profile > Hapus data demonstrasi*.

## Struktur proyek
```
AgroFish/
├── settings.gradle, build.gradle, gradle.properties, gradlew*, gradle/wrapper/
└── app/
    ├── build.gradle                       # dependensi & konfigurasi Android
    └── src/main/
        ├── AndroidManifest.xml            # activity, receiver, izin notifikasi & boot
        ├── java/com/agrofish/app/
        │   ├── AgroFishApp.java           # Application: membuat channel notifikasi
        │   ├── data/                      # LAPISAN DATA
        │   │   ├── AppDatabase.java       # Room database (9 tabel)
        │   │   ├── DemoData.java          # seeding / penghapusan data demo
        │   │   ├── entity/                # User, Farm, Crop, AgricultureActivity, Pond,
        │   │   │                          # FishStock, AquacultureActivity, Reminder, HarvestRecord
        │   │   └── dao/                   # UserDao, AgricultureDao, AquacultureDao, ReminderDao, HarvestDao
        │   ├── ui/                        # LAPISAN TAMPILAN
        │   │   ├── MainActivity.java      # Bottom Navigation 5 menu
        │   │   ├── HomeFragment / AgricultureFragment / AquacultureFragment / ReportsFragment / ProfileFragment
        │   │   ├── ModuleFragment.java    # kerangka daftar lahan/kolam
        │   │   ├── DetailBaseActivity.java, FarmDetailActivity.java, PondDetailActivity.java
        │   │   ├── ReminderActivity.java
        │   │   ├── RowAdapter.java        # adapter kartu generik
        │   │   └── BarChartView.java      # grafik batang (Canvas, tanpa library)
        │   ├── reminder/                  # ReminderScheduler, ReminderReceiver, BootReceiver
        │   └── util/                      # Async, DateUtil, UiUtil, FormDialog (validasi), Prefs
        └── res/                           # layout XML, drawable vektor, warna, tema, menu, ikon launcher
```
Arsitektur: modular berlapis (data → util → ui). Akses database selalu di thread latar lewat `Async`
(executor berurutan), hasil dikembalikan ke UI thread. Aplikasi tidak memakai ViewModel/LiveData agar mudah dipelajari.

## Skema database (relasi)
```
users 1─* farms 1─* crops 1─* agriculture_activities(farmId, cropId?)
users 1─* ponds 1─* fish_stocks 1─* aquaculture_activities(pondId, stockId?)
farms/ponds ─? reminders(farmId?, pondId?)
harvest_records(sector, farmId?, cropId?, pondId?, stockId?, itemName, date, quantityKg, fishCount)
```
Hapus lahan/kolam → CASCADE ke data turunan; hapus tanaman/populasi → referensi di aktivitas/panen menjadi NULL (riwayat tetap ada).

## Validasi input
Semua formulir memakai `FormDialog`: kolom wajib, angka valid, rentang nilai (luas > 0, pH 0–14, suhu 0–50, kg > 0, jumlah ekor bulat),
serta validasi lintas-kolom (pakan butuh jumlah, kematian butuh populasi & tidak melebihi stok, pengingat sekali jalan tidak boleh di masa lalu).

## Uji manual (checklist setelah build)
1. Buka aplikasi → Home menampilkan banner DEMO, 2 lahan, 2 kolam, 2 tanaman, 3.400 ikan (1.950 + 1.450), pengingat hari ini.
2. Agriculture: tambah, ubah, hapus lahan; buka lahan → tambah tanaman, catat penyiraman/pemupukan/kondisi, catat panen, hapus catatan.
3. Aquaculture: tambah kolam; tambah ikan; catat pakan, kondisi (suhu/pH), kematian (populasi turun), panen; hapus kematian (populasi naik).
4. Coba kirim form kosong / angka tidak valid → pesan error di kolom.
5. Reminder: buat pengingat 1–2 menit ke depan, tunggu notifikasi (izinkan notifikasi di Android 13+); ubah, nonaktifkan, hapus.
6. Reports: ubah rentang tanggal, cek angka, grafik, dan riwayat panen.
7. Profile: ubah nama (sapaan Home berubah), hapus data demo, muat ulang demo, tentang.
8. Tutup paksa aplikasi lalu buka lagi → data tetap ada.

## Batasan yang diketahui
- Notifikasi memakai alarm tidak-tepat (`setAndAllowWhileIdle`); waktu dapat bergeser beberapa menit saat mode hemat daya.
- Aktivitas dan catatan panen tidak punya fitur *ubah* (hanya tambah/hapus). Lahan, kolam, tanaman, populasi ikan, dan pengingat dapat diubah.
- Hasil panen dicatat dalam kg; tidak ada ekspor laporan.
- Ikon menu memakai vektor sederhana buatan sendiri.
