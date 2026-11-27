/** REFINED ABSTRACTION 2: antrean prioritas (lansia, disabilitas, ibu hamil). */
public class AntreanPrioritas extends AntreanKampus {
    private final String layanan;
    private final int nomorLoket;
    private final String alasanPrioritas;

    public AntreanPrioritas(PerangkatPanggilAntrean perangkat, String namaPemohon, int nomorUrut,
                            String layanan, int nomorLoket, String alasanPrioritas) {
        super(perangkat, namaPemohon, nomorUrut);
        if (alasanPrioritas == null || alasanPrioritas.isBlank()) {
            throw new IllegalArgumentException("Alasan prioritas wajib diisi (lansia/disabilitas/ibu hamil)");
        }
        this.layanan = layanan;
        this.nomorLoket = nomorLoket;
        this.alasanPrioritas = alasanPrioritas;
    }

    @Override public int bobotPrioritas() { return 10; }    // didahulukan dari antrean reguler

    @Override protected String susunNomor() { return String.format("P-%03d", getNomorUrut()); }

    @Override protected String susunLokasi() { return "Loket Prioritas " + nomorLoket; }

    @Override
    protected String susunInstruksi() {
        return "Mohon didahulukan ke " + susunLokasi() + " untuk layanan " + layanan
                + " (Prioritas: " + alasanPrioritas + ").";
    }
}
