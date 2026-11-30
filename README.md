T6 — Layanan Antrean Kampus (Bridge Pattern)

Tugas Kelompok Pertemuan 10 · Pemrograman Berorientasi Objek · Universitas Muhammadiyah Sorong 2026

Proyek ini menerapkan Bridge Pattern pada sistem layanan antrean kampus, memisahkan dua dimensi variasi secara independen: jenis antrean (Abstraction) dan cara memanggil (Implementor), sehingga keduanya dapat berkembang tanpa saling memengaruhi.

Peta Bridge Pattern
Sisi Partisipan Kelas Dikerjakan
Abstraksi (jenis antrean) Abstraction AntreanKampus Anggota 2
Refined Abstraction AntreanReguler, AntreanPrioritas, JanjiTemuDosenPA Anggota 2
Implementasi (cara memanggil) Implementor PerangkatPanggilAntrean, PerangkatGagalException Disepakati bersama
Concrete Implementor LayarPanggil, SuaraPanggilan, PrinterTiket, NotifikasiAplikasi Anggota 3
Concrete Implementor (Tahap 3 — OCP) PapanLedKampus Kelompok
Pendukung Factory + Fallback SaluranFactory, PemrosesAntrean Anggota 3
Klien akhir AplikasiAntrean Anggota 3
Bukti Open/Closed Principle (Tahap 3)

Kelas PapanLedKampus (papan LED running text di koridor kampus) ditambahkan sebagai Concrete Implementor baru tanpa mengubah satu baris pun kelas lama. Bukti:

git diff --stat HEAD~1 HEAD
src/main/java/PapanLedKampus.java | 54 ++++++++++++++++++++++++++++++++++++
1 file changed, 54 insertions(+)

Untuk mengaktifkan PapanLedKampus, cukup ubah config.properties tanpa menyunting kode Java:

properties
perangkat.utama = layar
perangkat.cadangan = PapanLedKampus,notifikasi,suara
layar.aktif = false
Struktur Folder
T6_Layanan_Antrean_Kampus/
├── config.properties # salinan di root, untuk menjalankan cepat lewat javac/java biasa
├── pom.xml # untuk menjalankan pengujian JUnit 5 lewat Maven
├── jalankan.sh / jalankan.bat # kompilasi + jalankan AplikasiAntrean
├── src/main/java/ # 14 berkas Java
│ ├── AntreanKampus.java # Abstraction
│ ├── AntreanReguler.java # Refined Abstraction 1
│ ├── AntreanPrioritas.java # Refined Abstraction 2
│ ├── JanjiTemuDosenPA.java # Refined Abstraction 3
│ ├── PerangkatPanggilAntrean.java# Implementor (interface)
│ ├── PerangkatGagalException.java# Exception kontrak bersama
│ ├── LayarPanggil.java # Concrete Implementor 1
│ ├── SuaraPanggilan.java # Concrete Implementor 2
│ ├── PrinterTiket.java # Concrete Implementor 3
│ ├── NotifikasiAplikasi.java # Concrete Implementor 4
│ ├── PapanLedKampus.java # Concrete Implementor 5 (Tahap 3 — OCP)
│ ├── SaluranFactory.java # Factory
│ ├── PemrosesAntrean.java # Fallback otomatis
│ └── AplikasiAntrean.java # Klien akhir (main)
├── src/main/resources/
│ └── config.properties # konfigurasi perangkat
├── src/test/java/ # 4 berkas uji JUnit 5
├── python/ # porting abc.ABC + 5 unit test (Anggota 2)
└── docs/
├── uml_class_t6.png # diagram kelas UML
├── uml_seq_t6.png # diagram sekuens UML
├── BAB4_KONTRIBUSI_ANGGOTA2.md # draf teks Bab 4
├── hasil_demo.txt # keluaran AplikasiAntrean
└── hasil_tes_runner_lokal.txt # 28/28 pengujian lulus
Cara Menjalankan Demo (JDK 21+, tanpa Maven)
bash
javac -encoding UTF-8 -d out src/main/java/\*.java
java -cp out:src/main/resources AplikasiAntrean # Linux/macOS
java -cp "out;src/main/resources" AplikasiAntrean # Windows

Atau cukup jalankan:

bash
./jalankan.sh # Linux/macOS
jalankan.bat # Windows
Cara Menjalankan Pengujian JUnit 5 (butuh Maven)
bash
mvn test

Hasil run asli (28 pengujian, 0 gagal) sudah direkam di docs/hasil_tes_runner_lokal.txt.

Cara Menjalankan Python
bash
cd python && python3 -m unittest -v && python3 antrean_bridge.py

5 pengujian lulus (0 gagal).

Pembagian Peran Anggota
Anggota Peran Kontribusi Utama
Anggota 1 (Mokhammad Misbakhul Munir) Analisis, Dokumentator, & Perluasan Fitur Bab 1 (Latar Belakang & Analisis Masalah), Bab 2 (Perhitungan M×N vs M+N), Bab 3 (Justifikasi Bridge Pattern), PapanLedKampus.java AntranLegalisir.java (Tahap 3 — OCP), Laporan PDF utuh (Bab 1–7), README.md, video demo
Anggota 2 Arsitek & Abstraksi AntreanKampus, 3 Refined Abstraction, Python, UML
Anggota 3 Implementor, Factory & QA 4 Concrete Implementor, SaluranFactory, PemrosesAntrean, JUnit 5

Kelompok Perluasan OCP PapanLedKampus (Tahap 3)
Riwayat Commit Penting
Commit Keterangan
Initial commit Seluruh implementasi awal Bridge Pattern
Tahap 3: tambah PapanLedKampus Perluasan OCP — hanya 1 file baru, 0 file lama diubah

## Video Demo

Tautan video demo presentasi kelompok:
(https://drive.google.com/file/d/1fWN2Jj3hUICdl0k-n2PTgEnClIEFBnC0/view?usp=sharing)
