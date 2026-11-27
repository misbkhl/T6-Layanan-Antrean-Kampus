/**
 * IMPLEMENTOR — KONTRAK BERSAMA dengan Anggota 3.
 * Hanya operasi primitif cara memanggil; TIDAK ADA metode yang menyebut
 * jenis antrean (reguler/prioritas/janji temu). Anggota 3 membangun
 * Concrete Implementor-nya (PrinterTiket, LayarPanggil, SuaraPanggilan,
 * NotifikasiAplikasi) dengan mengimplementasikan antarmuka ini apa adanya,
 * agar sisi Abstraction (dibangun di sini) tidak perlu diubah sedikit pun.
 */
public interface PerangkatPanggilAntrean {
    /** false jika perangkat padam/rusak/offline, dipakai logika fallback Anggota 3. */
    boolean aktif();

    /**
     * Memanggil satu nomor antrean.
     * @param nomorAntrean contoh "P-014", "R-102", "JT-003"
     * @param lokasi       contoh "Loket 2", "Ruang Dosen B203"
     * @param instruksi    kalimat siap tampil/ucap, sudah disusun oleh Abstraction
     * @throws PerangkatGagalException jika panggilan gagal diproses perangkat
     */
    void panggil(String nomorAntrean, String lokasi, String instruksi) throws PerangkatGagalException;

    String nama();
}
