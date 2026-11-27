import java.io.PrintStream;
import java.util.Objects;

/**
 * CONCRETE IMPLEMENTOR 3 — pengeras suara (text-to-speech) yang membacakan panggilan.
 * Disimulasikan dengan System.out berawalan "[TTS]".
 */
public class SuaraPanggilan implements PerangkatPanggilAntrean {
    private final PrintStream keluaran;
    private boolean aktif;

    public SuaraPanggilan() { this(true, System.out); }

    public SuaraPanggilan(boolean aktif, PrintStream keluaran) {
        this.aktif = aktif;
        this.keluaran = Objects.requireNonNull(keluaran, "keluaran tidak boleh null");
    }

    @Override public boolean aktif() { return aktif; }

    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!aktif) throw new PerangkatGagalException("Pengeras suara tidak aktif");
        keluaran.println("[TTS] Nomor antrean " + nomorAntrean + ", silakan menuju " + lokasi + ". " + instruksi);
    }

    @Override public String nama() { return "Suara Panggilan"; }
}
