# T6 — Layanan Antrean Kampus (Bridge Pattern)
Tugas Kelompok Pertemuan 10 · Pemrograman Berorientasi Objek · Universitas Muhammadiyah Sorong 2026

Proyek ini adalah **gabungan** kontribusi Anggota 2 (Arsitek & Abstraksi + Python) dan
Anggota 3 (Implementor, Factory & QA), disatukan ke dalam satu struktur proyek yang
sudah diverifikasi dapat dikompilasi dan dijalankan bersama.

## Peta Bridge Pattern

| Sisi | Partisipan | Kelas | Dikerjakan |
|---|---|---|---|
| Abstraksi (jenis antrean) | Abstraction | `AntreanKampus` | Anggota 2 |
| | Refined Abstraction | `AntreanReguler`, `AntreanPrioritas`, `JanjiTemuDosenPA` | Anggota 2 |
| Implementasi (cara memanggil) | Implementor | `PerangkatPanggilAntrean`, `PerangkatGagalException` | disepakati bersama |
| | Concrete Implementor | `LayarPanggil`, `SuaraPanggilan`, `PrinterTiket`, `NotifikasiAplikasi` | Anggota 3 |
| Pendukung | Factory + Fallback | `SaluranFactory`, `PemrosesAntrean` | Anggota 3 |
| | Klien akhir | `AplikasiAntrean` | Anggota 3 |

Perluasan Tahap 3 (`AntreanLegalisir` oleh Anggota 1) tinggal `extends AntreanKampus`
seperti ketiga Refined Abstraction di atas, tanpa mengubah berkas apa pun di sini.

## Struktur folder
```
T6_Layanan_Antrean_Kampus/
├── config.properties            # salinan di root, untuk menjalankan cepat lewat javac/java biasa
├── pom.xml                      # untuk menjalankan pengujian JUnit 5 lewat Maven
├── jalankan.sh / jalankan.bat   # kompilasi + jalankan AplikasiAntrean
├── src/main/java/               # 13 berkas Java (Abstraction + Implementor + Factory + fallback + klien)
├── src/main/resources/config.properties
├── src/test/java/                # 4 berkas uji JUnit 5 (28 pengujian, Anggota 3)
├── python/                       # porting abc.ABC + 5 unit test (Anggota 2)
└── docs/
    ├── uml_class_t6.png, uml_seq_t6.png     # diagram (Anggota 2)
    ├── BAB4_KONTRIBUSI_ANGGOTA2.md           # draf teks Bab 4 sisi Abstraksi/Python
    ├── hasil_demo.txt                        # keluaran AplikasiAntrean (Anggota 3)
    └── hasil_tes_runner_lokal.txt            # 28/28 pengujian lulus (Anggota 3)
```

## Cara menjalankan demo (JDK 21+, tanpa Maven)
```
javac -encoding UTF-8 -d out src/main/java/*.java
java -cp out:src/main/resources AplikasiAntrean       # Linux/macOS
java -cp "out;src/main/resources" AplikasiAntrean     # Windows
```
atau cukup `./jalankan.sh` (Linux/macOS) / `jalankan.bat` (Windows).

## Cara menjalankan pengujian JUnit 5 (butuh Maven + internet sekali untuk unduh dependensi)
```
mvn test
```
Hasil run asli (28 pengujian, 0 gagal) sudah direkam di `docs/hasil_tes_runner_lokal.txt`.
**Catatan jujur:** gabungan ini diverifikasi di lingkungan tanpa akses internet, sehingga
`mvn test` tidak dapat dijalankan ulang di sini (JUnit 5 tidak bisa diunduh). Sebagai
gantinya, `src/main/java` sudah dikompilasi ulang dan `AplikasiAntrean` dijalankan ulang
di lingkungan ini — keluarannya **identik** dengan `docs/hasil_demo.txt` yang direkam
Anggota 3, sehingga penggabungan ini terbukti tidak merusak apa pun. Tim tetap perlu
menjalankan `mvn test` sendiri di komputer masing-masing untuk tangkapan layar Bab 5.

## Python
```
cd python && python3 -m unittest -v && python3 antrean_bridge.py
```
5 pengujian lulus (0 gagal), sama seperti sebelumnya.

## Status penggabungan
- Enam berkas kontrak/Abstraction dari kedua tim **identik** (sudah dibandingkan baris per
  baris, 0 perbedaan) — tidak ada konflik yang perlu diselesaikan.
- Dua berkas sementara milik Anggota 2 ( `_SementaraPerangkatUjiCoba.java`,
  `_DemoUjiCobaMandiri.java` ) **tidak disertakan** di sini karena sudah digantikan
  sepenuhnya oleh Concrete Implementor dan `AplikasiAntrean` sungguhan dari Anggota 3.
- Belum digabung: Bab 1–3, Bab 6–8, dan perluasan `AntreanLegalisir` dari Anggota 1,
  serta laporan PDF akhir. Lihat `docs/BAB4_KONTRIBUSI_ANGGOTA2.md` untuk draf Bab 4
  bagian Abstraksi; bagian Implementor/Factory/Fallback untuk Bab 4–5 bisa diambil dari
  komentar Javadoc pada tiap kelas di `src/main/java` dan `src/test/java`.
