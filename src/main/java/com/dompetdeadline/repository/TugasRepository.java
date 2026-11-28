package com.dompetdeadline.repository;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TugasRepository {

    public void tambah(Tugas t) throws SQLException {
        String sql = "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getJudul().trim());
            ps.setString(2, t.getMataKuliah().trim());
            ps.setString(3, t.getTenggat().toString());
            ps.setString(4, t.getPrioritas().name());
            ps.setInt(5, t.isSelesai() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void ubah(Tugas t) throws SQLException {
        String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getJudul().trim());
            ps.setString(2, t.getMataKuliah().trim());
            ps.setString(3, t.getTenggat().toString());
            ps.setString(4, t.getPrioritas().name());
            ps.setInt(5, t.isSelesai() ? 1 : 0);
            ps.setInt(6, t.getId());
            ps.executeUpdate();
        }
    }

    public void ubahStatusSelesai(int id, boolean selesai) throws SQLException {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selesai ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Tugas> ambilSemuaDenganTotalBiaya() throws SQLException {
        String sql = """
            SELECT tg.id, tg.judul, tg.mata_kuliah, tg.tenggat, tg.prioritas, tg.selesai,
                   COALESCE(SUM(CASE WHEN k.jenis = 'PENGELUARAN' THEN tr.jumlah ELSE 0 END), 0) AS total_biaya
            FROM tugas tg
            LEFT JOIN transaksi tr ON tr.tugas_id = tg.id
            LEFT JOIN kategori k ON tr.kategori_id = k.id
            GROUP BY tg.id
            ORDER BY tg.selesai ASC, tg.tenggat ASC
            """;
        List<Tugas> daftar = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tugas t = new Tugas(
                        rs.getInt("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat")),
                        Prioritas.valueOf(rs.getString("prioritas")),
                        rs.getInt("selesai") == 1
                );
                t.setTotalBiaya(rs.getLong("total_biaya"));
                daftar.add(t);
            }
        }
        return daftar;
    }
}
