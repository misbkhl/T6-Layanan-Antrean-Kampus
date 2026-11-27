import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * FACTORY — memilih Concrete Implementor berdasarkan berkas config.properties,
 * sehingga klien (AplikasiAntrean, PemrosesAntrean) tidak pernah menulis
 * "new LayarPanggil()" dan sejenisnya.
 *
 * Kunci konfigurasi:
 *   perangkat.utama     = kode perangkat utama (layar | suara | printer | notifikasi)
 *   perangkat.cadangan  = daftar kode cadangan, dipisah koma, urut percobaan
 *   [kode].aktif        = true/false, status awal perangkat (default true)
 */
public class SaluranFactory {
    public static final String BERKAS_DEFAULT = "config.properties";
    static final String KUNCI_UTAMA = "perangkat.utama";
    static final String KUNCI_CADANGAN = "perangkat.cadangan";

    private final Properties config;

    public SaluranFactory(Properties config) {
        this.config = Objects.requireNonNull(config, "config tidak boleh null");
    }

    /** Membaca konfigurasi dari berkas di sistem berkas (UTF-8). */
    public static SaluranFactory dariBerkas(Path lokasi) throws IOException {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(lokasi, StandardCharsets.UTF_8)) {
            p.load(r);
        }
        return new SaluranFactory(p);
    }

    /** Membaca /config.properties dari classpath (src/main/resources). */
    public static SaluranFactory dariClasspath() throws IOException {
        try (InputStream in = SaluranFactory.class.getResourceAsStream("/" + BERKAS_DEFAULT)) {
            if (in == null) throw new IOException("config.properties tidak ditemukan di classpath");
            Properties p = new Properties();
            p.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            return new SaluranFactory(p);
        }
    }

    /** Membuat satu perangkat berdasarkan kode. Kode tidak dikenal -> IllegalArgumentException. */
    public PerangkatPanggilAntrean buat(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode perangkat tidak boleh kosong");
        }
        String k = kode.trim().toLowerCase();
        boolean aktif = Boolean.parseBoolean(config.getProperty(k + ".aktif", "true").trim());
        switch (k) {
            case "layar":      return new LayarPanggil(aktif, System.out);
            case "suara":      return new SuaraPanggilan(aktif, System.out);
            case "printer":    return new PrinterTiket(aktif, System.out);
            case "notifikasi": return new NotifikasiAplikasi(aktif, System.out);
            default:
                return buatDariNamaKelas(kode.trim());   // perluasan tanpa mengubah Factory (OCP)
        }
    }

    /**
     * Titik perluasan Open/Closed: bila kode bukan salah satu dari keempat kode bawaan,
     * kode dianggap NAMA KELAS (mis. "PapanLedKampus") yang mengimplementasikan
     * PerangkatPanggilAntrean dan memiliki konstruktor publik tanpa argumen.
     * Dengan begitu Concrete Implementor baru cukup ditambahkan sebagai kelas baru
     * + satu baris pada config.properties, tanpa menyunting kelas lama.
     */
    private PerangkatPanggilAntrean buatDariNamaKelas(String namaKelas) {
        try {
            Class<?> kelas = Class.forName(namaKelas, false, SaluranFactory.class.getClassLoader());
            if (!PerangkatPanggilAntrean.class.isAssignableFrom(kelas)) {
                throw new IllegalArgumentException("Kelas '" + namaKelas
                        + "' tidak mengimplementasikan PerangkatPanggilAntrean");
            }
            return (PerangkatPanggilAntrean) kelas.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Kode perangkat tidak dikenal: '" + namaKelas
                    + "' (gunakan: layar, suara, printer, notifikasi, atau nama kelas lengkap)", e);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Kelas '" + namaKelas
                    + "' tidak dapat dibuat (perlu konstruktor publik tanpa argumen)", e);
        }
    }

    /** Perangkat utama sesuai kunci perangkat.utama. */
    public PerangkatPanggilAntrean buatUtama() {
        String kode = config.getProperty(KUNCI_UTAMA);
        if (kode == null || kode.isBlank()) {
            throw new IllegalStateException("Kunci '" + KUNCI_UTAMA + "' belum diisi pada config.properties");
        }
        return buat(kode);
    }

    /** Daftar perangkat cadangan sesuai urutan pada perangkat.cadangan (boleh kosong). */
    public List<PerangkatPanggilAntrean> buatCadangan() {
        List<PerangkatPanggilAntrean> hasil = new ArrayList<>();
        String daftar = config.getProperty(KUNCI_CADANGAN, "");
        for (String kode : daftar.split(",")) {
            if (!kode.isBlank()) hasil.add(buat(kode));
        }
        return hasil;
    }
}
