package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaksi;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvExportService {

    public void eksporTransaksi(List<Transaksi> daftarTransaksi, Path tujuan) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            writer.write("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan");
            writer.newLine();
            for (Transaksi t : daftarTransaksi) {
                String tanggal = t.getTanggal() != null ? t.getTanggal().toString() : "";
                String kategori = escapeCsv(t.getNamaKategori());
                String jenis = t.getJenisKategori() != null ? t.getJenisKategori().name() : "";
                String jumlah = String.valueOf(t.getJumlah());
                String tugas = escapeCsv(t.getJudulTugas() != null ? t.getJudulTugas() : "");
                String catatan = escapeCsv(t.getCatatan() != null ? t.getCatatan() : "");

                writer.write(String.join(",", tanggal, kategori, jenis, jumlah, tugas, catatan));
                writer.newLine();
            }
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai == null) return "";
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n") || nilai.contains("\r")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}
