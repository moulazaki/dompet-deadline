package com.dompetdeadline.repository;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {

    public void tambah(Kategori kategori) throws SQLException {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategori.getNama().trim());
            ps.setString(2, kategori.getJenis().name());
            ps.executeUpdate();
        }
    }

    public List<Kategori> ambilSemua() throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis ASC, nama ASC";
        List<Kategori> daftar = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Kategori(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        JenisTransaksi.valueOf(rs.getString("jenis"))
                ));
            }
        }
        return daftar;
    }
}