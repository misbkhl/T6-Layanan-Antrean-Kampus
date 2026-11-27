/**
 * Concrete Implementor "pihak ketiga" untuk menguji titik perluasan SaluranFactory:
 * kelas ini TIDAK dikenal Factory (tidak ada case-nya), tetapi dapat dimuat lewat
 * nama kelas pada config.properties.
 */
public class PerangkatPluginUji implements PerangkatPanggilAntrean {
    public PerangkatPluginUji() { }

    @Override public boolean aktif() { return true; }

    @Override public void panggil(String nomorAntrean, String lokasi, String instruksi) { }

    @Override public String nama() { return "Plugin Uji"; }
}
