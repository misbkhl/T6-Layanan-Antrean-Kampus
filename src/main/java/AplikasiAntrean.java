import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * KLIEN AKHIR (main) — mendemonstrasikan:
 *  (a) tiga jenis antrean dipanggil lewat perangkat hasil SaluranFactory (tanpa menyebut kelas konkret),
 *  (b) skenario perangkat utama (layar) padam -> fallback otomatis ke cadangan,
 *  (c) penggantian konfigurasi tanpa mengubah kode.
 *
 * Jalankan: java -cp out:src/main/resources AplikasiAntrean [lokasi/config.properties]
 */
public class AplikasiAntrean {
    public static void main(String[] args) throws IOException {
        // Pastikan karakter "…" (notifikasi) tampil benar di konsol mana pun.
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out),
                true, java.nio.charset.StandardCharsets.UTF_8));

        SaluranFactory factory = (args.length > 0)
                ? SaluranFactory.dariBerkas(Path.of(args[0]))
                : SaluranFactory.dariClasspath();

        System.out.println("--- 1. Tiga jenis antrean lewat perangkat utama dari config.properties ---");
        PerangkatPanggilAntrean utama = factory.buatUtama();
        PemrosesAntrean pemroses = new PemrosesAntrean(factory.buatCadangan());

        List<AntreanKampus> antrean = new ArrayList<>();
        antrean.add(new AntreanReguler(utama, "Dewi", 102, "Legalisir Ijazah", 2));
        antrean.add(new AntreanPrioritas(utama, "Pak Slamet", 14, "Pengambilan KTM", 1, "Lansia"));
        antrean.add(new JanjiTemuDosenPA(utama, "Rian", 3, "Dr. Nadia", "Ruang B203", 10, 30, "Konsultasi KRS"));
        pemroses.prosesSemua(antrean);

        System.out.println();
        System.out.println("--- 2. Skenario gangguan: layar panggil padam -> fallback otomatis ---");
        Properties gangguan = new Properties();
        gangguan.setProperty("perangkat.utama", "layar");
        gangguan.setProperty("perangkat.cadangan", "PapanLedKampus,notifikasi,suara");
        gangguan.setProperty("layar.aktif", "false");           // simulasi listrik padam
        SaluranFactory factoryGangguan = new SaluranFactory(gangguan);

        AntreanKampus bu = new AntreanPrioritas(factoryGangguan.buatUtama(), "Bu Sari", 15,
                "Legalisir KK", 1, "Ibu hamil");
        PemrosesAntrean pemrosesGangguan = new PemrosesAntrean(factoryGangguan.buatCadangan());
        PerangkatPanggilAntrean dipakai = pemrosesGangguan.panggilDenganFallback(bu);
        System.out.println("Perangkat yang akhirnya dipakai: " + dipakai.nama()
                + " (objek antrean yang sama, tidak dibuat baru)");

        System.out.println();
        System.out.println("--- 3. Semua perangkat gagal -> exception terkendali ---");
        Properties mati = new Properties();
        mati.setProperty("perangkat.utama", "layar");
        mati.setProperty("perangkat.cadangan", "notifikasi");
        mati.setProperty("layar.aktif", "false");
        mati.setProperty("notifikasi.aktif", "false");
        SaluranFactory factoryMati = new SaluranFactory(mati);
        AntreanKampus tono = new AntreanReguler(factoryMati.buatUtama(), "Tono", 103, "Pengambilan KTM", 3);
        try {
            new PemrosesAntrean(factoryMati.buatCadangan()).panggilDenganFallback(tono);
        } catch (PerangkatGagalException e) {
            System.out.println("Ditangani: " + e.getMessage());
        }

        System.out.println();
        System.out.println("--- 4. Satu objek antrean, keempat perangkat bergantian lewat setPerangkat() ---");
        AntreanKampus legalisir = new AntreanReguler(factory.buat("layar"), "Dewi", 104,
                "Legalisir Ijazah dan Transkrip Nilai untuk keperluan melamar beasiswa luar negeri", 2);
        for (String kode : new String[] {"layar", "suara", "printer", "notifikasi"}) {
            legalisir.setPerangkat(factory.buat(kode));      // jembatan berpindah saat runtime
            legalisir.panggil();
        }
    }
}
