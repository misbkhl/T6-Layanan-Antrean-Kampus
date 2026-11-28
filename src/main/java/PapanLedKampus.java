import java.io.PrintStream;
import java.util.Objects;

/**
 * CONCRETE IMPLEMENTOR BARU (Tahap 3) — papan LED running text di gerbang/koridor kampus.
 * Ditambahkan HANYA sebagai kelas baru, memanfaatkan titik perluasan reflektif pada
 * {@link SaluranFactory#buat(String)} (metode buatDariNamaKelas): tidak ada satu baris pun
 * pada PerangkatPanggilAntrean, SaluranFactory, AntreanKampus, atau kelas lama lainnya
 * yang diubah untuk menambahkan kelas ini -> Open/Closed Principle terbukti.
 *
 * Perilaku khas platform ini (hanya ada di kelas ini, bukan di sisi Abstraction):
 * teks ditampilkan dalam format running text dengan panjang maksimum per baris,
 * dan bila melebihi batas, teks dipotong dengan tanda "..." di akhir.
 *
 * Cara pakai tanpa menyunting kode lama, cukup menambah baris pada config.properties:
 *   perangkat.utama = PapanLedKampus
 * atau
 *   perangkat.cadangan = layar,PapanLedKampus
 */
public class PapanLedKampus implements PerangkatPanggilAntrean {
    public static final int MAKS_KARAKTER_PER_BARIS = 40;
    private static final String TANDA_POTONG = "...";

    private final PrintStream keluaran;
    private boolean menyala;

    public PapanLedKampus() { this(true, System.out); }

    public PapanLedKampus(boolean menyala, PrintStream keluaran) {
        this.menyala = menyala;
        this.keluaran = Objects.requireNonNull(keluaran, "keluaran tidak boleh null");
    }

    @Override public boolean aktif() { return menyala; }

    public void nyalakan() { this.menyala = true; }
    public void padamkan() { this.menyala = false; }

    /** Memotong teks agar panjangnya paling banyak 'maks' (termasuk tanda "..."). */
    public static String potong(String teks, int maks) {
        if (teks == null) return "";
        if (teks.length() <= maks) return teks;
        return teks.substring(0, maks - TANDA_POTONG.length()) + TANDA_POTONG;
    }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!menyala) throw new PerangkatGagalException("Papan LED padam (listrik mati / gangguan)");
        String baris = potong(nomorAntrean + " - " + lokasi + " - " + instruksi, MAKS_KARAKTER_PER_BARIS);
        keluaran.println("[LED] >> " + baris + " <<");
    }

    @Override public String nama() { return "Papan LED Kampus"; }
}
