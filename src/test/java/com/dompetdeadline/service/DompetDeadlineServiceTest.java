package com.dompetdeadline.service;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DompetDeadlineServiceTest {

    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();

    private Transaksi buatTransaksi(LocalDate tgl, long jumlah, String kat, JenisTransaksi jenis) {
        Transaksi t = new Transaksi();
        t.setTanggal(tgl);
        t.setJumlah(jumlah);
        t.setNamaKategori(kat);
        t.setJenisKategori(jenis);
        return t;
    }

    @Test
    void testHitungSisaUangBulanBerjalan() {
        YearMonth november = YearMonth.of(2026, 11);
        List<Transaksi> data = List.of(
                buatTransaksi(LocalDate.of(2026, 11, 1), 1_500_000L, "Uang Saku", JenisTransaksi.PEMASUKAN),
                buatTransaksi(LocalDate.of(2026, 11, 5), 45_000L, "Cetak & Jilid", JenisTransaksi.PENGELUARAN),
                buatTransaksi(LocalDate.of(2026, 11, 12), 255_000L, "Konsumsi", JenisTransaksi.PENGELUARAN),
                // Bulan berbeda harus diabaikan
                buatTransaksi(LocalDate.of(2026, 10, 28), 500_000L, "Uang Saku", JenisTransaksi.PEMASUKAN)
        );

        long sisa = keuanganService.hitungSisaUangBulan(data, november);
        assertEquals(1_200_000L, sisa);
    }

    @Test
    void testHitungPengeluaranPerKategori() {
        YearMonth november = YearMonth.of(2026, 11);
        List<Transaksi> data = List.of(
                buatTransaksi(LocalDate.of(2026, 11, 2), 20_000L, "Cetak & Jilid", JenisTransaksi.PENGELUARAN),
                buatTransaksi(LocalDate.of(2026, 11, 10), 35_000L, "Cetak & Jilid", JenisTransaksi.PENGELUARAN),
                buatTransaksi(LocalDate.of(2026, 11, 15), 50_000L, "Konsumsi", JenisTransaksi.PENGELUARAN),
                buatTransaksi(LocalDate.of(2026, 11, 20), 1_000_000L, "Uang Saku", JenisTransaksi.PEMASUKAN)
        );

        Map<String, Long> perKategori = keuanganService.hitungPengeluaranPerKategori(data, november);
        assertEquals(2, perKategori.size());
        assertEquals(55_000L, perKategori.get("Cetak & Jilid"));
        assertEquals(50_000L, perKategori.get("Konsumsi"));
    }

    @Test
    void testTigaTenggatTerdekatDanTotalBiayaTugasAktif() {
        LocalDateTime base = LocalDateTime.of(2026, 11, 28, 10, 0);

        Tugas t1 = new Tugas(1, "Laporan PBO", "PBO", base.plusDays(1), Prioritas.TINGGI, false);
        t1.setTotalBiaya(35_000L);

        Tugas t2 = new Tugas(2, "Makalah Jarkom", "Jarkom", base.plusDays(3), Prioritas.SEDANG, false);
        t2.setTotalBiaya(15_000L);

        Tugas t3 = new Tugas(3, "Quiz Basis Data", "Basis Data", base.plusHours(12), Prioritas.TINGGI, false);
        t3.setTotalBiaya(0L);

        Tugas t4 = new Tugas(4, "Proyek Akhir", "RPL", base.plusDays(7), Prioritas.RENDAH, false);
        t4.setTotalBiaya(50_000L);

        Tugas tSelesai = new Tugas(5, "Tugas Lama", "Algoritma", base.plusHours(2), Prioritas.TINGGI, true);
        tSelesai.setTotalBiaya(100_000L);

        List<Tugas> semua = List.of(t1, t2, t3, t4, tSelesai);

        List<Tugas> tigaTerdekat = tugasService.ambilTigaTenggatTerdekat(semua);
        assertEquals(3, tigaTerdekat.size());
        assertEquals("Quiz Basis Data", tigaTerdekat.get(0).getJudul());
        assertEquals("Laporan PBO", tigaTerdekat.get(1).getJudul());
        assertEquals("Makalah Jarkom", tigaTerdekat.get(2).getJudul());

        long totalBiayaAktif = tugasService.hitungTotalBiayaTugasAktif(semua);
        assertEquals(100_000L, totalBiayaAktif);
    }

    @Test
    void testAmbilTugasMendesak24Jam() {
        LocalDateTime sekarang = LocalDateTime.of(2026, 11, 28, 10, 0);

        Tugas mendesak1 = new Tugas(1, "Tugas 5 Jam Lagi", "PBO", sekarang.plusHours(5), Prioritas.TINGGI, false);
        Tugas mendesak2 = new Tugas(2, "Tugas 23 Jam Lagi", "SO", sekarang.plusHours(23), Prioritas.SEDANG, false);
        Tugas aman = new Tugas(3, "Tugas 25 Jam Lagi", "IMK", sekarang.plusHours(25), Prioritas.RENDAH, false);
        Tugas sudahLewat = new Tugas(4, "Tugas Kemarin", "Matdis", sekarang.minusHours(2), Prioritas.TINGGI, false);
        Tugas sudahSelesai = new Tugas(5, "Tugas Selesai", "PBO", sekarang.plusHours(3), Prioritas.TINGGI, true);

        List<Tugas> hasil = tugasService.ambilTugasMendesak24Jam(
                List.of(mendesak1, mendesak2, aman, sudahLewat, sudahSelesai),
                sekarang
        );

        assertEquals(2, hasil.size());
        assertEquals(1, hasil.get(0).getId());
        assertEquals(2, hasil.get(1).getId());
    }
}
