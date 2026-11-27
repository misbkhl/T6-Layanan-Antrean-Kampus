/** REFINED ABSTRACTION 3: janji temu mahasiswa dengan dosen Pembimbing Akademik. */
public class JanjiTemuDosenPA extends AntreanKampus {
    public static final int JAM_BUKA = 8;
    public static final int JAM_TUTUP = 16;

    private final String namaDosen;
    private final String ruangan;
    private final int jam;
    private final int menit;
    private final String keperluan;

    public JanjiTemuDosenPA(PerangkatPanggilAntrean perangkat, String namaPemohon, int nomorUrut,
                            String namaDosen, String ruangan, int jam, int menit, String keperluan) {
        super(perangkat, namaPemohon, nomorUrut);
        if (jam < JAM_BUKA || jam >= JAM_TUTUP) {
            throw new IllegalArgumentException(
                    "Jadwal janji temu harus pada jam kerja " + JAM_BUKA + ":00-" + JAM_TUTUP + ":00");
        }
        this.namaDosen = namaDosen;
        this.ruangan = ruangan;
        this.jam = jam;
        this.menit = menit;
        this.keperluan = keperluan;
    }

    @Override public int bobotPrioritas() { return 50; }    // sudah terjadwal, di antara prioritas & reguler

    @Override protected String susunNomor() { return String.format("JT-%03d", getNomorUrut()); }

    @Override protected String susunLokasi() { return ruangan; }

    @Override
    protected String susunInstruksi() {
        return String.format("Janji temu dengan %s pukul %02d:%02d, perihal %s.",
                namaDosen, jam, menit, keperluan);
    }
}
