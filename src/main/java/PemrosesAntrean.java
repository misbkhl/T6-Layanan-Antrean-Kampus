import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Pemroses antrean: menjalankan pemanggilan dengan FALLBACK OTOMATIS dan
 * mengurutkan antrean campuran berdasarkan bobotPrioritas() (Anggota 2).
 *
 * Fallback memakai setPerangkat() pada objek antrean yang SAMA — tidak ada
 * objek antrean baru yang dibuat (syarat tugas), sehingga jembatan Bridge
 * berpindah saat runtime.
 */
public class PemrosesAntrean {
    private final List<PerangkatPanggilAntrean> cadangan;
    private final Consumer<String> pencatat;

    public PemrosesAntrean(List<PerangkatPanggilAntrean> cadangan) {
        this(cadangan, pesan -> System.out.println("!! " + pesan));
    }

    public PemrosesAntrean(List<PerangkatPanggilAntrean> cadangan, Consumer<String> pencatat) {
        this.cadangan = new ArrayList<>(Objects.requireNonNull(cadangan, "cadangan tidak boleh null"));
        this.pencatat = Objects.requireNonNull(pencatat, "pencatat tidak boleh null");
    }

    /**
     * Memanggil antrean lewat perangkat yang terpasang; bila tidak aktif atau
     * melempar PerangkatGagalException, beralih ke cadangan berikutnya.
     *
     * @return perangkat yang akhirnya berhasil dipakai
     * @throws PerangkatGagalException bila utama dan semua cadangan gagal
     */
    public PerangkatPanggilAntrean panggilDenganFallback(AntreanKampus antrean) {
        Objects.requireNonNull(antrean, "antrean tidak boleh null");
        final PerangkatPanggilAntrean asli = antrean.getPerangkat();
        List<PerangkatPanggilAntrean> kandidat = new ArrayList<>();
        kandidat.add(asli);
        for (PerangkatPanggilAntrean c : cadangan) {
            if (!kandidat.contains(c)) kandidat.add(c);   // hindari mencoba perangkat yang sama dua kali
        }

        for (PerangkatPanggilAntrean k : kandidat) {
            if (!k.aktif()) {
                pencatat.accept(k.nama() + " tidak aktif -> beralih ke perangkat cadangan");
                continue;
            }
            antrean.setPerangkat(k);              // jembatan berpindah, objek antrean sama
            try {
                antrean.panggil();
                return k;
            } catch (PerangkatGagalException e) {
                pencatat.accept(k.nama() + " gagal (" + e.getMessage() + ") -> beralih ke perangkat cadangan");
            }
        }
        antrean.setPerangkat(asli);               // semua gagal: pulihkan jembatan ke perangkat semula
        throw new PerangkatGagalException("Semua perangkat panggil (utama dan cadangan) gagal");
    }

    /**
     * Mengurutkan antrean campuran (bobot kecil lebih dulu; bobot sama -> nomor urut kecil
     * lebih dulu) lalu memanggil satu per satu dengan fallback. Daftar asli tidak diubah.
     */
    public List<AntreanKampus> prosesSemua(List<AntreanKampus> daftar) {
        List<AntreanKampus> terurut = new ArrayList<>(daftar);
        terurut.sort(Comparator.comparingInt(AntreanKampus::bobotPrioritas)
                .thenComparingInt(AntreanKampus::getNomorUrut));
        for (AntreanKampus a : terurut) {
            panggilDenganFallback(a);
        }
        return terurut;
    }
}
