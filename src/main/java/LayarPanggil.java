import java.io.PrintStream;
import java.util.Objects;

/**
 * CONCRETE IMPLEMENTOR 2 — layar panggil (monitor/TV) di ruang tunggu.
 * Memiliki status menyala/padam; saat padam, aktif() bernilai false dan
 * panggil() melempar PerangkatGagalException sehingga fallback dapat bekerja.
 */
public class LayarPanggil implements PerangkatPanggilAntrean {
    private final PrintStream keluaran;
    private boolean menyala;

    public LayarPanggil() { this(true, System.out); }

    public LayarPanggil(boolean menyala, PrintStream keluaran) {
        this.menyala = menyala;
        this.keluaran = Objects.requireNonNull(keluaran, "keluaran tidak boleh null");
    }

    @Override public boolean aktif() { return menyala; }

    public void nyalakan() { this.menyala = true; }
    public void padamkan() { this.menyala = false; }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!menyala) throw new PerangkatGagalException("Layar panggil padam (listrik mati / gangguan)");
        keluaran.println("[LAYAR] ===== NOMOR " + nomorAntrean + " =====");
        keluaran.println("[LAYAR] Silakan menuju: " + lokasi);
        keluaran.println("[LAYAR] " + instruksi);
    }

    @Override public String nama() { return "Layar Panggil"; }
}
