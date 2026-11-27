/** REFINED ABSTRACTION 1: antrean layanan administrasi biasa (FIFO). */
public class AntreanReguler extends AntreanKampus {
    private final String layanan;     // misal "Legalisir Ijazah", "Pengambilan KTM"
    private final int nomorLoket;

    public AntreanReguler(PerangkatPanggilAntrean perangkat, String namaPemohon, int nomorUrut,
                          String layanan, int nomorLoket) {
        super(perangkat, namaPemohon, nomorUrut);
        this.layanan = layanan;
        this.nomorLoket = nomorLoket;
    }

    @Override public int bobotPrioritas() { return 100; }   // paling tidak diprioritaskan

    @Override protected String susunNomor() { return String.format("R-%03d", getNomorUrut()); }

    @Override protected String susunLokasi() { return "Loket " + nomorLoket; }

    @Override
    protected String susunInstruksi() {
        return "Silakan menuju " + susunLokasi() + " untuk layanan " + layanan + ".";
    }
}
