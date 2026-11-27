import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pengujian Factory pembaca config.properties. */
class SaluranFactoryTest {

    private static Properties config(String... pasangan) {
        Properties p = new Properties();
        for (int i = 0; i < pasangan.length; i += 2) p.setProperty(pasangan[i], pasangan[i + 1]);
        return p;
    }

    @Test
    @DisplayName("buat(kode) menghasilkan Concrete Implementor yang tepat untuk keempat kode")
    void buatMenghasilkanKelasSesuaiKode() {
        SaluranFactory f = new SaluranFactory(new Properties());
        assertInstanceOf(LayarPanggil.class, f.buat("layar"));
        assertInstanceOf(SuaraPanggilan.class, f.buat("suara"));
        assertInstanceOf(PrinterTiket.class, f.buat("printer"));
        assertInstanceOf(NotifikasiAplikasi.class, f.buat("notifikasi"));
    }

    @Test
    @DisplayName("Kode tidak dikenal -> IllegalArgumentException; kode kosong/null juga ditolak")
    void kodeTidakDikenalDitolak() {
        SaluranFactory f = new SaluranFactory(new Properties());
        assertThrows(IllegalArgumentException.class, () -> f.buat("hologram"));
        assertThrows(IllegalArgumentException.class, () -> f.buat("  "));
        assertThrows(IllegalArgumentException.class, () -> f.buat(null));
    }

    @Test
    @DisplayName("Perluasan OCP: kelas Implementor baru dimuat lewat nama kelas di config, tanpa mengubah Factory")
    void implementorBaruDimuatLewatNamaKelas() {
        SaluranFactory f = new SaluranFactory(config("perangkat.utama", "PerangkatPluginUji"));

        PerangkatPanggilAntrean p = f.buatUtama();

        assertInstanceOf(PerangkatPluginUji.class, p);
        assertEquals("Plugin Uji", p.nama());
    }

    @Test
    @DisplayName("Nama kelas yang bukan PerangkatPanggilAntrean ditolak dengan IllegalArgumentException")
    void kelasBukanImplementorDitolak() {
        SaluranFactory f = new SaluranFactory(new Properties());
        assertThrows(IllegalArgumentException.class, () -> f.buat("java.lang.String"));
    }

    @Test
    @DisplayName("Perangkat utama dan cadangan dibaca sesuai config (urutan terjaga, spasi diabaikan)")
    void utamaDanCadanganSesuaiConfig() {
        SaluranFactory f = new SaluranFactory(config(
                "perangkat.utama", "suara",
                "perangkat.cadangan", " notifikasi , printer ,"));

        assertEquals("Suara Panggilan", f.buatUtama().nama());
        List<PerangkatPanggilAntrean> cadangan = f.buatCadangan();
        assertEquals(2, cadangan.size());
        assertEquals("Notifikasi Aplikasi", cadangan.get(0).nama());
        assertEquals("Printer Tiket", cadangan.get(1).nama());
    }

    @Test
    @DisplayName("Kunci [kode].aktif=false pada config membuat perangkat tidak aktif")
    void statusAktifDibacaDariConfig() {
        SaluranFactory f = new SaluranFactory(config("layar.aktif", "false"));
        assertFalse(f.buat("layar").aktif());
        assertTrue(f.buat("suara").aktif(), "tanpa kunci, default aktif");
    }

    @Test
    @DisplayName("perangkat.utama belum diisi -> IllegalStateException; cadangan kosong -> daftar kosong")
    void konfigurasiTidakLengkap() {
        SaluranFactory f = new SaluranFactory(new Properties());
        assertThrows(IllegalStateException.class, f::buatUtama);
        assertTrue(f.buatCadangan().isEmpty());
    }

    @Test
    @DisplayName("dariBerkas membaca config.properties dari disk")
    void membacaDariBerkas(@TempDir Path folder) throws IOException {
        Path berkas = folder.resolve("config.properties");
        Files.writeString(berkas, "perangkat.utama=printer\nperangkat.cadangan=layar\n", StandardCharsets.UTF_8);

        SaluranFactory f = SaluranFactory.dariBerkas(berkas);

        assertEquals("Printer Tiket", f.buatUtama().nama());
        assertEquals(1, f.buatCadangan().size());
    }

    @Test
    @DisplayName("dariBerkas pada berkas yang tidak ada -> IOException")
    void berkasTidakAda(@TempDir Path folder) {
        assertThrows(IOException.class, () -> SaluranFactory.dariBerkas(folder.resolve("tidak-ada.properties")));
    }
}
