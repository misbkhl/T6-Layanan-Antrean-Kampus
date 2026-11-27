import java.io.PrintStream;
import java.util.Objects;

/**
 * CONCRETE IMPLEMENTOR 4 — notifikasi push ke aplikasi ponsel pemohon.
 * Aturan khas platform ini: judul maksimal 50 karakter dan isi maksimal 100
 * karakter; teks yang lebih panjang dipotong dan diakhiri "…" (total tetap
 * tepat pada batas). Aturan pemotongan sengaja berada di sini, bukan di
 * sisi Abstraction, karena itu keterbatasan platform, bukan aturan jenis antrean.
 */
public class NotifikasiAplikasi implements PerangkatPanggilAntrean {
    public static final int MAKS_JUDUL = 50;
    public static final int MAKS_ISI = 100;
    private static final String ELIPSIS = "…";

    private final PrintStream keluaran;
    private boolean aktif;

    public NotifikasiAplikasi() { this(true, System.out); }

    public NotifikasiAplikasi(boolean aktif, PrintStream keluaran) {
        this.aktif = aktif;
        this.keluaran = Objects.requireNonNull(keluaran, "keluaran tidak boleh null");
    }

    @Override public boolean aktif() { return aktif; }

    public void setAktif(boolean aktif) { this.aktif = aktif; }

    /** Memotong teks agar panjangnya paling banyak 'maks' (termasuk tanda "…"). */
    public static String potong(String teks, int maks) {
        if (teks == null) return "";
        if (teks.length() <= maks) return teks;
        return teks.substring(0, maks - ELIPSIS.length()) + ELIPSIS;
    }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!aktif) throw new PerangkatGagalException("Layanan notifikasi aplikasi tidak dapat dijangkau");
        String judul = potong("Antrean " + nomorAntrean + " | " + lokasi, MAKS_JUDUL);
        String isi = potong(instruksi, MAKS_ISI);
        keluaran.println("[APP] " + judul + " | " + isi);
    }

    @Override public String nama() { return "Notifikasi Aplikasi"; }
}
