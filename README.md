# ParkIn: Sistem Manajemen Parkir dengan Perhitungan Tarif Otomatis Berbasis Java

Project Akhir Praktikum Pemrograman Berorientasi Objek 2026 · Asisten: Rafly Ridho' Sukardi (INYA)

## Anggota & Pembagian Coding

| Anggota | NIM | File |
|---|---|---|
| Naylarifa Maulida Asri | F1D02410019 | `Tarif.java`, `Kendaraan.java` |
| Ade Ratu Safitri | F1D02410033 | `Motor.java`, `Mobil.java`, `JamThread.java` |
| Muhammad Rifqy Habibi | F1D02410080 | `parkin_db.sql`, `DatabaseHelper.java`, `ParkirDAO.java` |
| Kadiva Alifia Nurhidayah | F1D02410060 | `MainFrame.java`, `Main.java` |

Semua file `.java` diletakkan langsung di folder utama repo, **tanpa baris `package`** dan tanpa
`import model...` / `import database...` / `import thread...` / `import view...`.
**Jangan mengganti nama class/method** karena dipakai oleh file anggota lain.

## Fitur
1. Kendaraan masuk (plat + jenis Motor/Mobil), nomor karcis otomatis `PRK-<no>`
2. Kendaraan keluar: tarif dihitung otomatis, denda jika karcis hilang
3. Riwayat transaksi + total pendapatan
4. Jam dan durasi parkir real-time (Thread)

## Tarif
| Jenis | Jam pertama | Per jam berikutnya | Denda karcis hilang |
|---|---|---|---|
| Motor | Rp2.000 | Rp1.000 | Rp10.000 |
| Mobil | Rp5.000 | Rp3.000 | Rp25.000 |

Durasi dibulatkan ke atas per jam, minimal 1 jam.

## Penerapan Materi Praktikum
| Modul | Materi | Di mana |
|---|---|---|
| 1 | Encapsulation, Inheritance, Overriding, Overloading | `Kendaraan`, `Motor`, `Mobil` |
| 2 | Abstract, Interface, Static | `Kendaraan`, `Tarif` |
| 3 | GUI Java Swing | `MainFrame` |
| 4 | Thread & JDBC | `JamThread`, `DatabaseHelper`, `ParkirDAO` |

## Cara Menjalankan
1. Pasang JDK 17+, VS Code + Extension Pack for Java, dan XAMPP.
2. Jalankan MySQL di XAMPP, lalu import `parkin_db.sql` lewat phpMyAdmin.
3. Taruh `mysql-connector-j-*.jar` di folder `lib/` (lihat `lib/README.md`).
4. Buka folder project di VS Code, lalu jalankan `Main.java`.

## Aturan Git
- Edit **hanya file milikmu** supaya tidak bentrok.
- Sebelum mulai: `git pull`
- Setelah selesai 1 bagian (misal 1 method):
  ```
  git add <file>
  git commit -m "Pesan jelas, contoh: Tambah override hitungTarif di Motor"
  git push
  ```
- Commit dari akun GitHub masing-masing, lalu catat di logbook.
