import java.util.Objects;

/**
 * REFINED ABSTRACTION BARU (Tahap 3) — antrean khusus legalisir dokumen resmi kampus.
 *
 * Ditambahkan sebagai kelas baru TANPA mengubah satu baris pun pada AntreanKampus,
 * AntreanReguler, AntreanPrioritas, JanjiTemuDosenPA, maupun kelas lama lainnya
 * → membuktikan Open/Closed Principle pada sisi hierarki Abstraction.
 *
 * Perilaku khas kelas ini (tidak ada di kelas Abstraction lain):
 * - Menyimpan jenis dokumen yang dilegalisir (misalnya "Ijazah", "Transkrip Nilai").
 * - Menyimpan jumlah lembar yang diminta; validasi: minimal 1, maksimal MAKS_LEMBAR (20).
 * - Format nomor: "LG-" + 3 digit (misal LG-001), berbeda dari R-, P-, JT-.
 * - bobotPrioritas() = 80: didahulukan dari antrean reguler (100) karena
 *   legalisir biasanya memiliki tenggat waktu (deadline wisuda, beasiswa, dsb.),
 *   tetapi tidak sepenting janji temu terjadwal (50) atau antrean prioritas (10).
 */
public class AntreanLegalisir extends AntreanKampus {

    public static final int MAKS_LEMBAR = 20;

    private final String jenisDokumen;   // misal "Ijazah", "Transkrip Nilai", "SK Aktif"
    private final int jumlahLembar;      // 1 s.d. MAKS_LEMBAR
    private final int nomorLoket;

    /**
     * @param perangkat     implementor yang akan memanggil (injeksi dari luar)
     * @param namaPemohon   nama mahasiswa pemohon
     * @param nomorUrut     nomor urut positif
     * @param jenisDokumen  jenis dokumen yang dilegalisir (tidak boleh kosong)
     * @param jumlahLembar  jumlah lembar yang diminta (1–{@value #MAKS_LEMBAR})
     * @param nomorLoket    loket tujuan
     */
    public AntreanLegalisir(PerangkatPanggilAntrean perangkat, String namaPemohon, int nomorUrut,
                            String jenisDokumen, int jumlahLembar, int nomorLoket) {
        super(perangkat, namaPemohon, nomorUrut);
        if (jenisDokumen == null || jenisDokumen.isBlank())
            throw new IllegalArgumentException("Jenis dokumen tidak boleh kosong");
        if (jumlahLembar < 1 || jumlahLembar > MAKS_LEMBAR)
            throw new IllegalArgumentException(
                    "Jumlah lembar harus antara 1 dan " + MAKS_LEMBAR + " (diterima: " + jumlahLembar + ")");
        this.jenisDokumen  = jenisDokumen;
        this.jumlahLembar  = jumlahLembar;
        this.nomorLoket    = nomorLoket;
    }

    /** 80 — lebih didahulukan dari antrean reguler (100), di bawah janji temu (50). */
    @Override public int bobotPrioritas() { return 80; }

    @Override protected String susunNomor() { return String.format("LG-%03d", getNomorUrut()); }

    @Override protected String susunLokasi() { return "Loket Legalisir " + nomorLoket; }

    @Override
    protected String susunInstruksi() {
        return String.format(
                "Silakan menuju %s untuk legalisir %s sebanyak %d lembar.",
                susunLokasi(), jenisDokumen, jumlahLembar);
    }

    // --- getter tambahan khas kelas ini ---
    public String getJenisDokumen() { return jenisDokumen; }
    public int    getJumlahLembar() { return jumlahLembar; }
}
