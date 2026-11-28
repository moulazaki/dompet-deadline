package com.dompetdeadline.service;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Transaksi;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class KeuanganService {

    public long hitungTotalPemasukanBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)
                    && t.getJenisKategori() == JenisTransaksi.PEMASUKAN) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public long hitungTotalPengeluaranBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)
                    && t.getJenisKategori() == JenisTransaksi.PENGELUARAN) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public long hitungSisaUangBulan(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        return hitungTotalPemasukanBulan(daftarTransaksi, bulan)
                - hitungTotalPengeluaranBulan(daftarTransaksi, bulan);
    }

    public Map<String, Long> hitungPengeluaranPerKategori(List<Transaksi> daftarTransaksi, YearMonth bulan) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi t : daftarTransaksi) {
            if (YearMonth.from(t.getTanggal()).equals(bulan)
                    && t.getJenisKategori() == JenisTransaksi.PENGELUARAN) {
                String kat = t.getNamaKategori() != null ? t.getNamaKategori() : "Lainnya";
                hasil.merge(kat, t.getJumlah(), Long::sum);
            }
        }
        return hasil;
    }
}
