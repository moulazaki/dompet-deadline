package com.dompetdeadline.repository;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Transaksi;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository {

    public void tambah(Transaksi tr) throws SQLException {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tr.getTanggal().toString());
            ps.setLong(2, tr.getJumlah());
            ps.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() != null) {
                ps.setInt(4, tr.getTugasId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, tr.getCatatan() != null ? tr.getCatatan().trim() : "");
            ps.executeUpdate();
        }
    }

    public void ubah(Transaksi tr) throws SQLException {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tr.getTanggal().toString());
            ps.setLong(2, tr.getJumlah());
            ps.setInt(3, tr.getKategoriId());
            if (tr.getTugasId() != null) {
                ps.setInt(4, tr.getTugasId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, tr.getCatatan() != null ? tr.getCatatan().trim() : "");
            ps.setInt(6, tr.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Transaksi> ambilSemua() throws SQLException {
        String sql = """
            SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id,
                k.nama AS nama_kategori, k.jenis AS jenis_kategori,
                   tr.tugas_id, tg.judul AS judul_tugas, tr.catatan
            FROM transaksi tr
            JOIN kategori k ON tr.kategori_id = k.id
            LEFT JOIN tugas tg ON tr.tugas_id = tg.id
            ORDER BY tr.tanggal DESC, tr.id DESC
            """;
        List<Transaksi> daftar = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaksi tr = new Transaksi();
                tr.setId(rs.getInt("id"));
                tr.setTanggal(LocalDate.parse(rs.getString("tanggal")));
                tr.setJumlah(rs.getLong("jumlah"));
                tr.setKategoriId(rs.getInt("kategori_id"));
                tr.setNamaKategori(rs.getString("nama_kategori"));
                tr.setJenisKategori(JenisTransaksi.valueOf(rs.getString("jenis_kategori")));
                int tugasId = rs.getInt("tugas_id");
                tr.setTugasId(rs.wasNull() ? null : tugasId);
                tr.setJudulTugas(rs.getString("judul_tugas"));
                tr.setCatatan(rs.getString("catatan"));
                daftar.add(tr);
            }
        }
        return daftar;
    }
}
