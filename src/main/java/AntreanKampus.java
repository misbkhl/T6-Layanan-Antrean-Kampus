import java.util.Objects;

/**
 * ABSTRACTION — sisi "JENIS ANTREAN" (apa yang dilayani).
 * Atribut 'perangkat' adalah JEMBATAN (komposisi) ke sisi implementasi.
 */
public abstract class AntreanKampus {
    protected PerangkatPanggilAntrean perangkat;      // jembatan
    private final String namaPemohon;
    private final int nomorUrut;

    protected AntreanKampus(PerangkatPanggilAntrean perangkat, String namaPemohon, int nomorUrut) {
        this.perangkat = Objects.requireNonNull(perangkat, "perangkat tidak boleh null");
        this.namaPemohon = Objects.requireNonNull(namaPemohon, "nama pemohon tidak boleh null");
        if (nomorUrut <= 0) throw new IllegalArgumentException("Nomor urut harus lebih dari 0");
        this.nomorUrut = nomorUrut;
    }

    /** Ganti perangkat panggil saat program berjalan (dipakai fallback Anggota 3). */
    public void setPerangkat(PerangkatPanggilAntrean perangkatBaru) {
        this.perangkat = Objects.requireNonNull(perangkatBaru, "perangkat tidak boleh null");
    }

    public PerangkatPanggilAntrean getPerangkat() { return perangkat; }
    public String getNamaPemohon() { return namaPemohon; }
    public int getNomorUrut() { return nomorUrut; }

    /** Template method: Abstraction menyusun pesan, Implementor memanggilnya. */
    public final void panggil() {
        perangkat.panggil(susunNomor(), susunLokasi(), susunInstruksi());
    }

    /** Dipakai PemrosesAntrean (Anggota 3) untuk mengurutkan antrean campuran. */
    public abstract int bobotPrioritas();     // makin kecil, makin didahulukan

    protected abstract String susunNomor();
    protected abstract String susunLokasi();
    protected abstract String susunInstruksi();
}
