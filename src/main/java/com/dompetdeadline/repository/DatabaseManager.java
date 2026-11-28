package com.dompetdeadline.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_FOLDER = ".dompet-deadline";
    private static final String DB_FILE = "dompet_deadline.db";

    public static Connection getConnection() throws SQLException {
        try {
            Path dir = Paths.get(System.getProperty("user.home"), DB_FOLDER);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            String url = "jdbc:sqlite:" + dir.resolve(DB_FILE).toAbsolutePath();
            Connection conn = DriverManager.getConnection(url);
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            }
            return conn;
        } catch (Exception e) {
            throw new SQLException("Gagal membuka koneksi SQLite: " + e.getMessage(), e);
        }
    }

    public static void initDatabase() throws SQLException {
        String sqlKategori = """
            CREATE TABLE IF NOT EXISTS kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL UNIQUE,
                jenis TEXT NOT NULL CHECK (jenis IN ('PEMASUKAN', 'PENGELUARAN'))
            );
            """;

        String sqlTugas = """
            CREATE TABLE IF NOT EXISTS tugas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                mata_kuliah TEXT NOT NULL,
                tenggat TEXT NOT NULL,
                prioritas TEXT NOT NULL CHECK (prioritas IN ('TINGGI', 'SEDANG', 'RENDAH')),
                selesai INTEGER NOT NULL DEFAULT 0
            );
            """;

        String sqlTransaksi = """
            CREATE TABLE IF NOT EXISTS transaksi (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tanggal TEXT NOT NULL,
                jumlah INTEGER NOT NULL CHECK (jumlah >= 0),
                kategori_id INTEGER NOT NULL,
                tugas_id INTEGER NULL,
                catatan TEXT,
                FOREIGN KEY (kategori_id) REFERENCES kategori(id) ON DELETE RESTRICT,
                FOREIGN KEY (tugas_id) REFERENCES tugas(id) ON DELETE SET NULL
            );
            """;

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(sqlKategori);
            st.execute(sqlTugas);
            st.execute(sqlTransaksi);

            st.execute("""
                INSERT OR IGNORE INTO kategori (nama, jenis) VALUES
                ('Uang Saku', 'PEMASUKAN'),
                ('Beasiswa / Honor', 'PEMASUKAN'),
                ('Cetak & Jilid', 'PENGELUARAN'),
                ('Alat & Komponen', 'PENGELUARAN'),
                ('Konsumsi', 'PENGELUARAN'),
                ('Transportasi', 'PENGELUARAN');
                """);
        }
    }
}