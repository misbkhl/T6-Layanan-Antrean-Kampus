import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pengujian perilaku khas tiap Concrete Implementor (keluaran ditangkap, bukan ke konsol). */
class ConcreteImplementorTest {
    private ByteArrayOutputStream buffer;
    private PrintStream keluaran;

    @BeforeEach
    void siapkan() {
        buffer = new ByteArrayOutputStream();
        keluaran = new PrintStream(buffer, true, StandardCharsets.UTF_8);
    }

    private String hasil() { return buffer.toString(StandardCharsets.UTF_8); }

    @Test
    @DisplayName("Notifikasi: isi yang lebih dari 100 karakter dipotong tepat 100 karakter berakhiran …")
    void notifikasiMemotongIsiTepat100Karakter() {
        String panjang = "x".repeat(300);
        String hasilPotong = NotifikasiAplikasi.potong(panjang, NotifikasiAplikasi.MAKS_ISI);

        assertEquals(100, hasilPotong.length());
        assertTrue(hasilPotong.endsWith("…"));
    }

    @Test
    @DisplayName("Notifikasi: teks pendek / tepat pada batas tidak diubah")
    void notifikasiTidakMemotongTeksPendek() {
        assertEquals("halo", NotifikasiAplikasi.potong("halo", 100));
        String tepat = "a".repeat(100);
        assertEquals(tepat, NotifikasiAplikasi.potong(tepat, 100));
        assertEquals("", NotifikasiAplikasi.potong(null, 100));
    }

    @Test
    @DisplayName("Notifikasi: judul dibatasi 50 karakter dan baris keluaran tidak melebihi batas gabungan")
    void notifikasiMenerapkanBatasPadaKeluaran() {
        assertEquals(50, NotifikasiAplikasi.potong("j".repeat(80), NotifikasiAplikasi.MAKS_JUDUL).length());

        NotifikasiAplikasi n = new NotifikasiAplikasi(true, keluaran);
        n.panggil("P-014", "Loket Prioritas Sangat Panjang Namanya Sekali Untuk Menguji Batas",
                "Silakan menuju loket untuk layanan ".repeat(10));

        String baris = hasil().trim();
        int batas = "[APP] ".length() + NotifikasiAplikasi.MAKS_JUDUL + " | ".length() + NotifikasiAplikasi.MAKS_ISI;
        assertTrue(baris.length() <= batas, "panjang baris " + baris.length() + " melebihi " + batas);
        assertTrue(baris.contains("…"));
    }

    @Test
    @DisplayName("Layar padam: aktif()==false dan panggil() melempar PerangkatGagalException")
    void layarPadamMelemparException() {
        LayarPanggil layar = new LayarPanggil(false, keluaran);

        assertFalse(layar.aktif());
        assertThrows(PerangkatGagalException.class, () -> layar.panggil("R-001", "Loket 1", "x"));
        assertEquals("", hasil(), "layar padam tidak boleh menulis apa pun");
    }

    @Test
    @DisplayName("Layar: dapat dinyalakan kembali setelah padam")
    void layarDapatDinyalakanKembali() {
        LayarPanggil layar = new LayarPanggil(true, keluaran);
        layar.padamkan();
        assertFalse(layar.aktif());
        layar.nyalakan();
        assertTrue(layar.aktif());
        layar.panggil("R-001", "Loket 1", "Silakan.");
        assertTrue(hasil().contains("R-001"));
    }

    @Test
    @DisplayName("Printer: mencetak tiket berisi nomor & tujuan dan menambah penghitung cetak")
    void printerMencetakTiket() {
        PrinterTiket printer = new PrinterTiket(true, keluaran);
        printer.panggil("JT-003", "Ruang B203", "Janji temu dengan Dr. Nadia.");

        assertTrue(hasil().contains("JT-003"));
        assertTrue(hasil().contains("Ruang B203"));
        assertEquals(1, printer.getJumlahTercetak());
    }

    @Test
    @DisplayName("Suara: keluaran berawalan [TTS] dan memuat nomor serta lokasi")
    void suaraMembacakanPanggilan() {
        SuaraPanggilan suara = new SuaraPanggilan(true, keluaran);
        suara.panggil("R-102", "Loket 2", "Silakan menuju Loket 2.");

        assertTrue(hasil().startsWith("[TTS]"));
        assertTrue(hasil().contains("R-102"));
        assertTrue(hasil().contains("Loket 2"));
    }

    @Test
    @DisplayName("Semua Concrete Implementor yang tidak aktif melempar PerangkatGagalException")
    void semuaPerangkatNonaktifMelemparException() {
        PerangkatPanggilAntrean[] semua = {
                new PrinterTiket(false, keluaran), new LayarPanggil(false, keluaran),
                new SuaraPanggilan(false, keluaran), new NotifikasiAplikasi(false, keluaran)
        };
        for (PerangkatPanggilAntrean p : semua) {
            assertFalse(p.aktif(), p.nama());
            assertThrows(PerangkatGagalException.class, () -> p.panggil("R-001", "Loket 1", "x"), p.nama());
        }
    }

    @Test
    @DisplayName("Integrasi Bridge: AntreanPrioritas -> NotifikasiAplikasi lewat setPerangkat() saat runtime")
    void integrasiGantiPerangkatSaatRuntime() {
        AntreanKampus a = new AntreanPrioritas(new LayarPanggil(false, keluaran), "Bu Sari", 15,
                "Legalisir KK", 1, "Ibu hamil");
        a.setPerangkat(new NotifikasiAplikasi(true, keluaran));
        a.panggil();

        assertTrue(hasil().startsWith("[APP]"));
        assertTrue(hasil().contains("P-015"));
    }
}
