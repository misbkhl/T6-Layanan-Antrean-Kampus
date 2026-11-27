import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * MOCK / IMPLEMENTOR TIRUAN untuk pengujian.
 * - Tidak mencetak apa pun; hanya merekam pemanggilan agar bisa diperiksa uji.
 * - Dapat diatur aktif/tidak (aktif()) dan dapat dipaksa melempar
 *   PerangkatGagalException meskipun aktif() true (simulasi gagal di tengah jalan).
 */
public class PerangkatTiruan implements PerangkatPanggilAntrean {
    /** Satu catatan pemanggilan yang diterima perangkat tiruan. */
    public record Panggilan(String nomor, String lokasi, String instruksi) { }

    private final String nama;
    private boolean aktif;
    private boolean gagalSaatPanggil;
    private final List<Panggilan> riwayat = new ArrayList<>();

    public PerangkatTiruan(String nama) { this(nama, true, false); }

    public PerangkatTiruan(String nama, boolean aktif, boolean gagalSaatPanggil) {
        this.nama = nama;
        this.aktif = aktif;
        this.gagalSaatPanggil = gagalSaatPanggil;
    }

    /** Pabrik kecil agar kode uji ringkas dan terbaca. */
    public static PerangkatTiruan padam(String nama) { return new PerangkatTiruan(nama, false, false); }
    public static PerangkatTiruan rusak(String nama) { return new PerangkatTiruan(nama, true, true); }

    @Override public boolean aktif() { return aktif; }

    @Override
    public void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException {
        if (!aktif) throw new PerangkatGagalException(nama + " tidak aktif");
        if (gagalSaatPanggil) throw new PerangkatGagalException(nama + " gagal memproses panggilan");
        riwayat.add(new Panggilan(nomorAntrean, lokasi, instruksi));
    }

    @Override public String nama() { return nama; }

    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public void setGagalSaatPanggil(boolean gagal) { this.gagalSaatPanggil = gagal; }

    public int jumlahPanggilan() { return riwayat.size(); }
    public List<Panggilan> getRiwayat() { return Collections.unmodifiableList(riwayat); }
    public Panggilan panggilanTerakhir() { return riwayat.isEmpty() ? null : riwayat.get(riwayat.size() - 1); }
}
