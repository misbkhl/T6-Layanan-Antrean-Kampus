import unittest
from antrean_bridge import (AntreanReguler, AntreanPrioritas, LayarPanggilPy, SuaraPanggilanPy,
                            PerangkatGagalError, panggil_dengan_cadangan)


class TestBridgePython(unittest.TestCase):
    def test_nomor_antrean_prioritas_berformat_p(self):
        a = AntreanPrioritas(LayarPanggilPy(), "Sari", 7, "Legalisir", 1, "Lansia")
        self.assertEqual(a.susun_nomor(), "P-007")

    def test_alasan_prioritas_kosong_ditolak(self):
        with self.assertRaises(ValueError):
            AntreanPrioritas(LayarPanggilPy(), "Sari", 7, "Legalisir", 1, "  ")

    def test_fallback_saat_layar_gangguan(self):
        a = AntreanPrioritas(LayarPanggilPy(gangguan=True), "Sari", 7, "Legalisir", 1, "Lansia")
        panggil_dengan_cadangan(a, [SuaraPanggilanPy()])
        self.assertEqual(a.perangkat.nama(), "Suara Panggilan")

    def test_bobot_prioritas_lebih_kecil_dari_reguler(self):
        p = AntreanPrioritas(LayarPanggilPy(), "Sari", 1, "L", 1, "Lansia")
        r = AntreanReguler(LayarPanggilPy(), "Dewi", 1, "L", 1)
        self.assertLess(p.bobot_prioritas(), r.bobot_prioritas())

    def test_perangkat_bisa_diganti_saat_runtime(self):
        a = AntreanReguler(LayarPanggilPy(), "Dewi", 1, "Legalisir", 1)
        a.panggil()
        a.set_perangkat(SuaraPanggilanPy())
        a.panggil()
        self.assertEqual(a.perangkat.nama(), "Suara Panggilan")


if __name__ == "__main__":
    unittest.main()
