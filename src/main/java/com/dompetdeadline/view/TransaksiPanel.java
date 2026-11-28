package com.dompetdeadline.view;

import com.dompetdeadline.model.JenisTransaksi;
import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TransaksiPanel extends JPanel {
    private final TransaksiRepository transaksiRepo;
    private final KategoriRepository kategoriRepo;
    private final Runnable onDataChanged;

    private final JTextField txtTanggal = new JTextField(10);
    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JComboBox<TugasItem> cbTugas = new JComboBox<>();
    private final JTextField txtCatatan = new JTextField(20);

    private final JButton btnSimpan = new JButton("Simpan Transaksi");
    private final JButton btnBatalEdit = new JButton("Batal Ubah");
    private final JButton btnTambahKategori = new JButton("+ Kategori");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Transaksi> daftarTransaksi = List.of();
    private Integer idEdit = null;

    private record TugasItem(Integer id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    public TransaksiPanel(TransaksiRepository transaksiRepo, KategoriRepository kategoriRepo, Runnable onDataChanged) {
        this.transaksiRepo = transaksiRepo;
        this.kategoriRepo = kategoriRepo;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Form Input Transaksi
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Catat / Ubah Transaksi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        txtTanggal.setText(LocalDate.now().format(FormatUtils.FORMAT_TANGGAL));

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Tanggal (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1; formPanel.add(txtTanggal, gbc);

        gbc.gridx = 2; formPanel.add(new JLabel("Jumlah (Rp):"), gbc);
        gbc.gridx = 3; formPanel.add(txtJumlah, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Kategori:"), gbc);
        JPanel katPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        katPanel.add(cbKategori);
        katPanel.add(btnTambahKategori);
        gbc.gridx = 1; formPanel.add(katPanel, gbc);

        gbc.gridx = 2; formPanel.add(new JLabel("Tugas Terkait (Opsional):"), gbc);
        gbc.gridx = 3; formPanel.add(cbTugas, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Catatan:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(txtCatatan, gbc);
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;

        JPanel tombolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombolPanel.add(btnSimpan);
        btnBatalEdit.setVisible(false);
        tombolPanel.add(btnBatalEdit);
        gbc.gridx = 3; gbc.gridy = 2; formPanel.add(tombolPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Tabel Transaksi (Dapat Diurutkan)
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas Terkait", "Catatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Tombol Aksi Tabel
        JPanel aksiBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnUbah = new JButton("Ubah Terpilih");
        JButton btnHapus = new JButton("Hapus Terpilih");
        aksiBawah.add(btnUbah);
        aksiBawah.add(btnHapus);
        add(aksiBawah, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBatalEdit.addActionListener(e -> resetForm());
        btnUbah.addActionListener(e -> muatKeForm());
        btnHapus.addActionListener(e -> hapusTerpilih());
        btnTambahKategori.addActionListener(e -> dialogTambahKategori());
    }

    public JButton getDefaultButton() {
        return btnSimpan;
    }

    public void setReferensi(List<Kategori> daftarKategori, List<Tugas> daftarTugas) {
        Kategori katTerpilih = (Kategori) cbKategori.getSelectedItem();
        cbKategori.removeAllItems();
        for (Kategori k : daftarKategori) {
            cbKategori.addItem(k);
        }
        if (katTerpilih != null) cbKategori.setSelectedItem(katTerpilih);

        TugasItem tugasTerpilih = (TugasItem) cbTugas.getSelectedItem();
        cbTugas.removeAllItems();
        cbTugas.addItem(new TugasItem(null, "-- Tidak terkait tugas --"));
        for (Tugas t : daftarTugas) {
            cbTugas.addItem(new TugasItem(t.getId(), t.getJudul() + " (" + t.getMataKuliah() + ")"));
        }
        if (tugasTerpilih != null) {
            for (int i = 0; i < cbTugas.getItemCount(); i++) {
                if (java.util.Objects.equals(cbTugas.getItemAt(i).id(), tugasTerpilih.id())) {
                    cbTugas.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    public void setDaftarTransaksi(List<Transaksi> daftar) {
        this.daftarTransaksi = daftar;
        tableModel.setRowCount(0);
        for (Transaksi tr : daftar) {
            tableModel.addRow(new Object[]{
                    tr.getId(),
                    tr.getTanggal().toString(),
                    tr.getNamaKategori(),
                    tr.getJenisKategori().name(),
                    FormatUtils.formatRupiah(tr.getJumlah()),
                    tr.getJudulTugas() != null ? tr.getJudulTugas() : "-",
                    tr.getCatatan()
            });
        }
    }

    private Transaksi getSelectedTransaksi() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return daftarTransaksi.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private void simpanTransaksi() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim(), FormatUtils.FORMAT_TANGGAL);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal salah. Gunakan yyyy-MM-dd (contoh: 2026-11-28).",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtTanggal.requestFocus();
            return;
        }

        long jumlah;
        try {
            String raw = txtJumlah.getText().trim().replace(".", "").replace(",", "");
            jumlah = Long.parseLong(raw);
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah rupiah harus berupa bilangan bulat lebih dari 0 (contoh: 15000).",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtJumlah.requestFocus();
            return;
        }

        Kategori kat = (Kategori) cbKategori.getSelectedItem();
        if (kat == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TugasItem tugasItem = (TugasItem) cbTugas.getSelectedItem();
        Integer tugasId = tugasItem != null ? tugasItem.id() : null;

        Transaksi tr = new Transaksi(
                idEdit != null ? idEdit : 0,
                tanggal,
                jumlah,
                kat.getId(),
                tugasId,
                txtCatatan.getText().trim()
        );

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idEdit == null) {
                    transaksiRepo.tambah(tr);
                } else {
                    transaksiRepo.ubah(tr);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    boolean modeEdit = idEdit != null;
                    resetForm();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            modeEdit ? "Transaksi berhasil diperbarui." : "Transaksi berhasil disimpan.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Gagal menyimpan transaksi: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void muatKeForm() {
        Transaksi tr = getSelectedTransaksi();
        if (tr == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi pada tabel terlebih dahulu.");
            return;
        }
        idEdit = tr.getId();
        txtTanggal.setText(tr.getTanggal().toString());
        txtJumlah.setText(String.valueOf(tr.getJumlah()));
        txtCatatan.setText(tr.getCatatan());

        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getId() == tr.getKategoriId()) {
                cbKategori.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cbTugas.getItemCount(); i++) {
            if (java.util.Objects.equals(cbTugas.getItemAt(i).id(), tr.getTugasId())) {
                cbTugas.setSelectedIndex(i);
                break;
            }
        }

        btnSimpan.setText("Perbarui Transaksi");
        btnBatalEdit.setVisible(true);
    }

    private void hapusTerpilih() {
        Transaksi tr = getSelectedTransaksi();
        if (tr == null) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus transaksi " + tr.getNamaKategori() + " sebesar " + FormatUtils.formatRupiah(tr.getJumlah()) + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                transaksiRepo.hapus(tr.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (idEdit != null && idEdit == tr.getId()) resetForm();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TransaksiPanel.this, "Transaksi berhasil dihapus.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Gagal menghapus transaksi: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void dialogTambahKategori() {
        JTextField txtNama = new JTextField(15);
        JComboBox<JenisTransaksi> cbJenis = new JComboBox<>(JenisTransaksi.values());

        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("Nama Kategori:"));
        panel.add(txtNama);
        panel.add(new JLabel("Jenis:"));
        panel.add(cbJenis);

        int res = JOptionPane.showConfirmDialog(this, panel, "Tambah Kategori Baru", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori tidak boleh kosong.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori baru = new Kategori(0, nama, (JenisTransaksi) cbJenis.getSelectedItem());
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                kategoriRepo.tambah(baru);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TransaksiPanel.this, "Kategori \"" + nama + "\" berhasil ditambahkan.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TransaksiPanel.this,
                            "Gagal menambah kategori (pastikan nama belum ada): " + ex.getMessage(),
                            "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void resetForm() {
        idEdit = null;
        txtTanggal.setText(LocalDate.now().format(FormatUtils.FORMAT_TANGGAL));
        txtJumlah.setText("");
        txtCatatan.setText("");
        if (cbTugas.getItemCount() > 0) cbTugas.setSelectedIndex(0);
        btnSimpan.setText("Simpan Transaksi");
        btnBatalEdit.setVisible(false);
    }
}
