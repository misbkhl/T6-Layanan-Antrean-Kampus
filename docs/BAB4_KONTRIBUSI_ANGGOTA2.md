# Bab 4 — Implementasi (Kontribusi Anggota 2: Sisi Abstraksi & Python)

> Catatan: teks ini draf siap tempel untuk bagian "Implementasi" yang disusun
> Anggota 1 (Dokumentator). Sesuaikan penomoran sub-bab dengan kerangka akhir
> laporan, dan gabungkan dengan bagian implementor/factory/fallback dari Anggota 3.

## 4.x Kontrak Implementor (disepakati bersama Anggota 3)

Agar sisi abstraksi dan sisi implementasi dapat dikerjakan paralel tanpa saling
menunggu, lebih dulu disepakati kontrak antarmuka `PerangkatPanggilAntrean` dan
exception `PerangkatGagalException`. Antarmuka ini hanya berisi operasi primitif
cara memanggil; tidak ada satu pun metode yang menyebut jenis antrean (reguler,
prioritas, janji temu), sehingga Concrete Implementor Anggota 3 dapat dibangun
tanpa mengubah sisi abstraksi, dan sebaliknya.

```java
public interface PerangkatPanggilAntrean {
    boolean aktif();
    void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException;
    String nama();
}
```

## 4.x Abstraction: AntreanKampus

`AntreanKampus` menyimpan jembatan `perangkat` (diterima lewat konstruktor, bukan
dibuat sendiri), menyediakan `setPerangkat()` agar dapat diganti saat runtime
(dipakai logika fallback Anggota 3), dan metode template `panggil()` yang
menyusun nomor, lokasi, dan instruksi lalu menyerahkannya ke implementor.

```java
public abstract class AntreanKampus {
    protected PerangkatPanggilAntrean perangkat;      // jembatan
    ...
    public final void panggil() {
        perangkat.panggil(susunNomor(), susunLokasi(), susunInstruksi());
    }
    public abstract int bobotPrioritas();             // dipakai PemrosesAntrean untuk mengurutkan
    protected abstract String susunNomor();
    protected abstract String susunLokasi();
    protected abstract String susunInstruksi();
}
```

## 4.x Tiga Refined Abstraction

| Kelas | Aturan khas | Validasi |
|---|---|---|
| `AntreanReguler` | Nomor "R-xxx", lokasi "Loket N", bobot prioritas 100 (paling akhir) | - |
| `AntreanPrioritas` | Nomor "P-xxx", instruksi memuat alasan prioritas, bobot 10 (paling awal) | alasan prioritas wajib diisi |
| `JanjiTemuDosenPA` | Nomor "JT-xxx", instruksi memuat nama dosen & jam, bobot 50 | jam harus 08:00–16:00 |

Setiap Refined Abstraction **hanya** mengurus aturan jenis antreannya sendiri
(Single Responsibility); format tampilan sepenuhnya menjadi urusan implementor,
sesuai prinsip pemisahan abstraksi–implementasi.

```java
public class AntreanPrioritas extends AntreanKampus {
    ...
    public AntreanPrioritas(..., String alasanPrioritas) {
        super(perangkat, namaPemohon, nomorUrut);
        if (alasanPrioritas == null || alasanPrioritas.isBlank()) {
            throw new IllegalArgumentException("Alasan prioritas wajib diisi (lansia/disabilitas/ibu hamil)");
        }
        ...
    }
    @Override public int bobotPrioritas() { return 10; }
    @Override protected String susunInstruksi() {
        return "Mohon didahulukan ke " + susunLokasi() + " untuk layanan " + layanan
                + " (Prioritas: " + alasanPrioritas + ").";
    }
}
```

## 4.x Pengurutan antrean campuran

`bobotPrioritas()` memungkinkan `PemrosesAntrean` (Anggota 3) mengurutkan
campuran ketiga jenis antrean tanpa mengenal jenisnya satu per satu, misalnya
`daftarAntrean.sort(Comparator.comparingInt(AntreanKampus::bobotPrioritas))`.
Urutan yang dihasilkan: Prioritas (10) → Janji Temu (50) → Reguler (100).

## 4.x Porting ke Python (abc.ABC)

Abstraction (`AntreanKampus`) dan dua Refined Abstraction (`AntreanReguler`,
`AntreanPrioritas`) dipindahkan ke Python dengan `abc.ABC`, disertai dua
implementor sederhana (`LayarPanggilPy`, `SuaraPanggilanPy`) dan fungsi
`panggil_dengan_cadangan()` yang meniru logika fallback.

```python
class AntreanKampus(ABC):
    def __init__(self, perangkat, nama_pemohon, nomor_urut):
        self._perangkat = perangkat          # jembatan
        ...
    def panggil(self):
        self._perangkat.panggil(self.susun_nomor(), self.susun_lokasi(), self.susun_instruksi())
    @abstractmethod
    def bobot_prioritas(self) -> int: ...
```

Hasil `python3 -m unittest`: 5 pengujian lulus (format nomor, validasi alasan
prioritas, fallback saat layar gangguan, perbandingan bobot prioritas, dan
penggantian perangkat saat runtime).

## Catatan jujur tentang keterbatasan bagian ini

Sisi implementasi (PrinterTiket, LayarPanggil, SuaraPanggilan, NotifikasiAplikasi,
SaluranFactory, PemrosesAntrean, dan pengujian JUnit resminya) adalah tanggung
jawab Anggota 3 dan **tidak** termasuk dalam kontribusi ini. Berkas
`_SementaraPerangkatUjiCoba.java` dan `_DemoUjiCobaMandiri.java` di folder ini
hanyalah implementor tiruan untuk menguji sisi abstraksi secara mandiri sebelum
digabung, dan harus dihapus/diganti saat penggabungan akhir.
