"""Porting Python (abc.ABC) dari Bridge Pattern Layanan Antrean Kampus (Tema T6).

Dikerjakan oleh Anggota 2 (Arsitek & Pengembang Abstraksi).

Abstraction         : AntreanKampus          (+ Refined: AntreanReguler, AntreanPrioritas)
Implementor         : PerangkatPanggilAntrean (ABC)
Concrete Implementor: LayarPanggilPy, SuaraPanggilanPy
                      (versi sederhana untuk demo/uji; versi Java lengkap dengan
                       PrinterTiket, NotifikasiAplikasi, dan factory dibangun Anggota 3)
"""
from abc import ABC, abstractmethod


class PerangkatGagalError(RuntimeError):
    """Dilempar implementor saat gagal memanggil (perangkat padam/rusak)."""


# ---------------- IMPLEMENTOR ----------------
class PerangkatPanggilAntrean(ABC):
    @abstractmethod
    def aktif(self) -> bool: ...

    @abstractmethod
    def panggil(self, nomor: str, lokasi: str, instruksi: str) -> None: ...

    @abstractmethod
    def nama(self) -> str: ...


class LayarPanggilPy(PerangkatPanggilAntrean):
    def __init__(self, gangguan: bool = False):
        self._gangguan = gangguan

    def aktif(self) -> bool:
        return not self._gangguan

    def panggil(self, nomor, lokasi, instruksi):
        if self._gangguan:
            raise PerangkatGagalError("Layar panggil sedang gangguan")
        print(f"[LAYAR] {nomor} -> {lokasi} | {instruksi}")

    def nama(self) -> str:
        return "Layar Panggil"


class SuaraPanggilanPy(PerangkatPanggilAntrean):
    def aktif(self) -> bool:
        return True

    def panggil(self, nomor, lokasi, instruksi):
        print(f"[SUARA] Nomor {nomor}, harap menuju {lokasi}. {instruksi}")

    def nama(self) -> str:
        return "Suara Panggilan"


# ---------------- ABSTRACTION ----------------
class AntreanKampus(ABC):
    def __init__(self, perangkat: PerangkatPanggilAntrean, nama_pemohon: str, nomor_urut: int):
        if nomor_urut <= 0:
            raise ValueError("Nomor urut harus lebih dari 0")
        self._perangkat = perangkat          # jembatan
        self.nama_pemohon = nama_pemohon
        self.nomor_urut = nomor_urut

    def set_perangkat(self, baru: PerangkatPanggilAntrean) -> None:
        self._perangkat = baru

    @property
    def perangkat(self) -> PerangkatPanggilAntrean:
        return self._perangkat

    def panggil(self) -> None:
        self._perangkat.panggil(self.susun_nomor(), self.susun_lokasi(), self.susun_instruksi())

    @abstractmethod
    def bobot_prioritas(self) -> int: ...

    @abstractmethod
    def susun_nomor(self) -> str: ...

    @abstractmethod
    def susun_lokasi(self) -> str: ...

    @abstractmethod
    def susun_instruksi(self) -> str: ...


class AntreanReguler(AntreanKampus):
    def __init__(self, perangkat, nama_pemohon, nomor_urut, layanan: str, nomor_loket: int):
        super().__init__(perangkat, nama_pemohon, nomor_urut)
        self.layanan = layanan
        self.nomor_loket = nomor_loket

    def bobot_prioritas(self) -> int:
        return 100

    def susun_nomor(self) -> str:
        return f"R-{self.nomor_urut:03d}"

    def susun_lokasi(self) -> str:
        return f"Loket {self.nomor_loket}"

    def susun_instruksi(self) -> str:
        return f"Silakan menuju {self.susun_lokasi()} untuk layanan {self.layanan}."


class AntreanPrioritas(AntreanKampus):
    def __init__(self, perangkat, nama_pemohon, nomor_urut, layanan: str,
                nomor_loket: int, alasan_prioritas: str):
        super().__init__(perangkat, nama_pemohon, nomor_urut)
        if not alasan_prioritas or not alasan_prioritas.strip():
            raise ValueError("Alasan prioritas wajib diisi (lansia/disabilitas/ibu hamil)")
        self.layanan = layanan
        self.nomor_loket = nomor_loket
        self.alasan_prioritas = alasan_prioritas

    def bobot_prioritas(self) -> int:
        return 10

    def susun_nomor(self) -> str:
        return f"P-{self.nomor_urut:03d}"

    def susun_lokasi(self) -> str:
        return f"Loket Prioritas {self.nomor_loket}"

    def susun_instruksi(self) -> str:
        return (f"Mohon didahulukan ke {self.susun_lokasi()} untuk layanan {self.layanan} "
                f"(Prioritas: {self.alasan_prioritas}).")


def panggil_dengan_cadangan(antrean: AntreanKampus, cadangan: list) -> None:
    """Fallback: coba perangkat sekarang, lalu cadangan, memakai objek antrean yang sama."""
    for kandidat in [antrean.perangkat, *cadangan]:
        if not kandidat.aktif():
            continue
        antrean.set_perangkat(kandidat)
        try:
            antrean.panggil()
            return
        except PerangkatGagalError:
            continue
    raise PerangkatGagalError("Semua perangkat panggil gagal")


if __name__ == "__main__":
    a = AntreanPrioritas(LayarPanggilPy(gangguan=True), "Bu Sari", 15, "Legalisir KK", 1, "Ibu hamil")
    panggil_dengan_cadangan(a, [SuaraPanggilanPy()])

    r = AntreanReguler(LayarPanggilPy(), "Dewi", 102, "Legalisir Ijazah", 2)
    r.panggil()
