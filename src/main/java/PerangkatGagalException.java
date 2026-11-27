/**
 * KONTRAK BERSAMA (disepakati dengan Anggota 3).
 * Dilempar implementor saat gagal memanggil (perangkat padam, rusak, dsb).
 * Dipakai oleh logika fallback yang dibangun Anggota 3 di PemrosesAntrean.
 */
public class PerangkatGagalException extends RuntimeException {
    public PerangkatGagalException(String pesan) { super(pesan); }
    public PerangkatGagalException(String pesan, Throwable sebab) { super(pesan, sebab); }
}
