import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pengujian fallback & pengurutan (memakai PerangkatTiruan, tanpa keluaran ke layar). */
class PemrosesAntreanTest {
    private List<String> catatan;

    @BeforeEach
    void siapkan() { catatan = new ArrayList<>(); }

    private PemrosesAntrean pemroses(PerangkatPanggilAntrean... cadangan) {
        return new PemrosesAntrean(List.of(cadangan), catatan::add);
    }

    @Test
    @DisplayName("Perangkat utama aktif -> dipakai langsung, cadangan tidak tersentuh")
    void utamaAktifDipakaiTanpaFallback() {
        PerangkatTiruan utama = new PerangkatTiruan("Layar");
        PerangkatTiruan cadangan = new PerangkatTiruan("Notifikasi");
        AntreanKampus a = new AntreanReguler(utama, "Dewi", 102, "Legalisir Ijazah", 2);

        PerangkatPanggilAntrean dipakai = pemroses(cadangan).panggilDenganFallback(a);

        assertSame(utama, dipakai);
        assertEquals(1, utama.jumlahPanggilan());
        assertEquals(0, cadangan.jumlahPanggilan());
        assertTrue(catatan.isEmpty());
    }

    @Test
    @DisplayName("Fallback: layar padam (aktif()==false) -> beralih ke notifikasi, objek antrean sama")
    void fallbackSaatPerangkatPadam() {
        PerangkatTiruan layar = PerangkatTiruan.padam("Layar");
        PerangkatTiruan notifikasi = new PerangkatTiruan("Notifikasi");
        AntreanKampus a = new AntreanPrioritas(layar, "Bu Sari", 15, "Legalisir KK", 1, "Ibu hamil");
        AntreanKampus referensiAwal = a;

        PerangkatPanggilAntrean dipakai = pemroses(notifikasi).panggilDenganFallback(a);

        assertSame(notifikasi, dipakai);
        assertSame(notifikasi, a.getPerangkat(), "jembatan harus sudah berpindah ke cadangan");
        assertSame(referensiAwal, a, "tidak boleh ada objek antrean baru");
        assertEquals(0, layar.jumlahPanggilan());
        assertEquals("P-015", notifikasi.panggilanTerakhir().nomor());
        assertEquals(1, catatan.size());
    }

    @Test
    @DisplayName("Fallback: perangkat aktif tetapi melempar PerangkatGagalException")
    void fallbackSaatPerangkatMelemparException() {
        PerangkatTiruan rusak = PerangkatTiruan.rusak("Printer");
        PerangkatTiruan suara = new PerangkatTiruan("Suara");
        AntreanKampus a = new AntreanReguler(rusak, "Dewi", 1, "KTM", 1);

        PerangkatPanggilAntrean dipakai = pemroses(suara).panggilDenganFallback(a);

        assertSame(suara, dipakai);
        assertEquals(1, suara.jumlahPanggilan());
        assertTrue(catatan.get(0).contains("gagal"));
    }

    @Test
    @DisplayName("Fallback berantai: melompati cadangan yang juga mati hingga menemukan yang hidup")
    void fallbackBerantaiSampaiPerangkatKetiga() {
        PerangkatTiruan layar = PerangkatTiruan.padam("Layar");
        PerangkatTiruan notifikasi = PerangkatTiruan.rusak("Notifikasi");
        PerangkatTiruan suara = new PerangkatTiruan("Suara");
        AntreanKampus a = new JanjiTemuDosenPA(layar, "Rian", 3, "Dr. Nadia", "Ruang B203", 10, 30, "Konsultasi KRS");

        PerangkatPanggilAntrean dipakai = pemroses(notifikasi, suara).panggilDenganFallback(a);

        assertSame(suara, dipakai);
        assertEquals(2, catatan.size());
    }

    @Test
    @DisplayName("Semua perangkat gagal -> PerangkatGagalException")
    void semuaPerangkatGagal() {
        AntreanKampus a = new AntreanReguler(PerangkatTiruan.padam("Layar"), "Tono", 4, "KTM", 1);
        PemrosesAntrean p = pemroses(PerangkatTiruan.padam("Notifikasi"), PerangkatTiruan.rusak("Suara"));

        assertThrows(PerangkatGagalException.class, () -> p.panggilDenganFallback(a));
    }

    @Test
    @DisplayName("Semua gagal -> jembatan antrean dipulihkan ke perangkat semula")
    void semuaGagalMemulihkanPerangkatAsli() {
        PerangkatTiruan asli = PerangkatTiruan.rusak("Layar");
        AntreanKampus a = new AntreanReguler(asli, "Tono", 4, "KTM", 1);
        PemrosesAntrean p = pemroses(PerangkatTiruan.rusak("Notifikasi"));

        assertThrows(PerangkatGagalException.class, () -> p.panggilDenganFallback(a));
        assertSame(asli, a.getPerangkat());
    }

    @Test
    @DisplayName("Perangkat yang sama di utama & cadangan tidak dicoba dua kali")
    void perangkatSamaTidakDicobaDuaKali() {
        PerangkatTiruan layar = PerangkatTiruan.rusak("Layar");
        AntreanKampus a = new AntreanReguler(layar, "Dewi", 1, "KTM", 1);
        PemrosesAntrean p = pemroses(layar);

        assertThrows(PerangkatGagalException.class, () -> p.panggilDenganFallback(a));
        assertEquals(1, catatan.size(), "hanya satu kegagalan tercatat, bukan dua");
    }

    @Test
    @DisplayName("prosesSemua mengurutkan: Prioritas (10) -> Janji Temu (50) -> Reguler (100)")
    void prosesSemuaMengurutkanBerdasarkanBobot() {
        PerangkatTiruan layar = new PerangkatTiruan("Layar");
        List<AntreanKampus> daftar = new ArrayList<>();
        daftar.add(new AntreanReguler(layar, "Dewi", 102, "Legalisir Ijazah", 2));
        daftar.add(new AntreanPrioritas(layar, "Pak Slamet", 14, "KTM", 1, "Lansia"));
        daftar.add(new JanjiTemuDosenPA(layar, "Rian", 3, "Dr. Nadia", "Ruang B203", 10, 30, "KRS"));

        pemroses().prosesSemua(daftar);

        List<String> urutanNomor = layar.getRiwayat().stream().map(PerangkatTiruan.Panggilan::nomor).toList();
        assertEquals(List.of("P-014", "JT-003", "R-102"), urutanNomor);
        assertEquals(102, daftar.get(0).getNomorUrut(), "daftar asli tidak boleh diubah urutannya");
    }

    @Test
    @DisplayName("prosesSemua: bobot sama diurutkan menurut nomor urut (FIFO)")
    void bobotSamaDiurutkanMenurutNomorUrut() {
        PerangkatTiruan layar = new PerangkatTiruan("Layar");
        List<AntreanKampus> daftar = List.of(
                new AntreanReguler(layar, "B", 9, "KTM", 1),
                new AntreanReguler(layar, "A", 5, "KTM", 1));

        pemroses().prosesSemua(daftar);

        assertEquals("R-005", layar.getRiwayat().get(0).nomor());
        assertEquals("R-009", layar.getRiwayat().get(1).nomor());
    }

    @Test
    @DisplayName("Bridge: pesan disusun Abstraction, diterima Implementor apa adanya")
    void abstraksiMenyusunPesanImplementorMenerima() {
        PerangkatTiruan tiruan = new PerangkatTiruan("Tiruan");
        new AntreanPrioritas(tiruan, "Pak Slamet", 14, "Pengambilan KTM", 1, "Lansia").panggil();

        PerangkatTiruan.Panggilan p = tiruan.panggilanTerakhir();
        assertEquals("P-014", p.nomor());
        assertEquals("Loket Prioritas 1", p.lokasi());
        assertTrue(p.instruksi().contains("Lansia"));
    }
}
