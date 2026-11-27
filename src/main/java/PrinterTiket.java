import java.io.PrintStream;
import java.util.Objects;

/**
 * CONCRETE IMPLEMENTOR 1 — mencetak tiket antrean ke printer.
 * Seluruh kode khas "printer" hanya berada di kelas ini (disimulasikan dengan System.out).
 * Perangkat dianggap tidak aktif bila kertas/tinta habis atau printer offline.
 */
public class PrinterTiket implements PerangkatPanggilAntrean {
    private final PrintStream keluaran;
    private boolean aktif;
    private int jumlahTercetak = 0;

    public PrinterTiket() { this(true, System.out); }

    public PrinterTiket(boolean aktif, PrintStream keluaran) {
        this.aktif = aktif;
        this.keluaran = Objects.requireNonNull(keluaran, "keluaran tidak boleh null");
    }

    @Override public boolean aktif() { return aktif; }

    /** Simulasi kertas habis / printer offline atau sudah pulih. */
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public int getJumlahTercetak() { return jumlahTercetak; }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!aktif) throw new PerangkatGagalException("Printer tiket offline / kertas habis");
        jumlahTercetak++;
        keluaran.println("[PRINTER] +------------------------------+");
        keluaran.println("[PRINTER] |  TIKET ANTREAN KAMPUS UNAMIN |");
        keluaran.println("[PRINTER] |  No. " + nomorAntrean);
        keluaran.println("[PRINTER] |  Tujuan: " + lokasi);
        keluaran.println("[PRINTER] |  " + instruksi);
        keluaran.println("[PRINTER] +------------------------------+");
    }

    @Override public String nama() { return "Printer Tiket"; }
}
