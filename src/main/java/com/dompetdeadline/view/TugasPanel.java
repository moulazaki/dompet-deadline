package com.dompetdeadline.view;

import com.dompetdeadline.model.Prioritas;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.TugasRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TugasPanel extends JPanel {
    private final TugasRepository tugasRepo;
    private final Runnable onDataChanged;

    private final JTextField txtJudul = new JTextField(18);
    private final JTextField txtMatkul = new JTextField(14);
    private final JTextField txtTenggat = new JTextField(14);
    private final JComboBox<Prioritas> cbPrioritas = new JComboBox<>(Prioritas.values());
    private final JCheckBox chkSelesai = new JCheckBox("Sudah selesai");

    private final JButton btnSimpan = new JButton("Simpan Tugas");
    private final JButton btnBatalEdit = new JButton("Batal Ubah");
    private final JButton btnTandaiSelesai = new JButton("Tandai Selesai / Aktif");
    private final JButton btnHapus = new JButton("Hapus Tugas");

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Tugas> daftarTugas = List.of();
    private Integer idEdit = null;

    public TugasPanel(TugasRepository tugasRepo, Runnable onDataChanged) {
        this.tugasRepo = tugasRepo;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Form Input Tugas dengan GridBagLayout
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Tugas Kuliah"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        txtTenggat.setText(LocalDateTime.now().plusDays(2).withHour(23).withMinute(59).format(FormatUtils.FORMAT_TENGGAT));

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Judul Tugas:"), gbc);
        gbc.gridx = 1; formPanel.add(txtJudul, gbc);

        gbc.gridx = 2; formPanel.add(new JLabel("Mata Kuliah:"), gbc);
        gbc.gridx = 3; formPanel.add(txtMatkul, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Tenggat (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1; formPanel.add(txtTenggat, gbc);

        gbc.gridx = 2; formPanel.add(new JLabel("Prioritas:"), gbc);
        gbc.gridx = 3; formPanel.add(cbPrioritas, gbc);

        gbc.gridx = 4; gbc.gridy = 0; formPanel.add(chkSelesai, gbc);

        JPanel tombolForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombolForm.add(btnSimpan);
        btnBatalEdit.setVisible(false);
        tombolForm.add(btnBatalEdit);
        gbc.gridx = 4; gbc.gridy = 1; formPanel.add(tombolForm, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Tabel Tugas
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel Aksi Bawah
        JPanel aksiBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnMuatEdit = new JButton("Ubah Terpilih");
        aksiBawah.add(btnMuatEdit);
        aksiBawah.add(btnTandaiSelesai);
        aksiBawah.add(btnHapus);
        add(aksiBawah, BorderLayout.SOUTH);

        // Event Listeners
        btnSimpan.addActionListener(e -> simpanTugas());
        btnBatalEdit.addActionListener(e -> resetForm());
        btnMuatEdit.addActionListener(e -> muatKeForm());
        btnTandaiSelesai.addActionListener(e -> toggleSelesai());
        btnHapus.addActionListener(e -> hapusTerpilih());
    }

    public JButton getDefaultButton() {
        return btnSimpan;
    }

    public void setDaftarTugas(List<Tugas> daftar) {
        this.daftarTugas = daftar;
        tableModel.setRowCount(0);
        for (Tugas t : daftar) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getJudul(),
                    t.getMataKuliah(),
                    t.getTenggat().format(FormatUtils.FORMAT_TENGGAT_TAMPIL),
                    t.getPrioritas().name(),
                    t.isSelesai() ? "Selesai" : "Aktif",
                    FormatUtils.formatRupiah(t.getTotalBiaya())
            });
        }
    }

    private Tugas getSelectedTugas() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return daftarTugas.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private void simpanTugas() {
        String judul = txtJudul.getText().trim();
        String matkul = txtMatkul.getText().trim();
        String tenggatStr = txtTenggat.getText().trim();

        if (judul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul tugas tidak boleh kosong. Silakan isi judul tugas.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtJudul.requestFocus();
            return;
        }
        if (matkul.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mata kuliah tidak boleh kosong. Silakan isi nama mata kuliah.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtMatkul.requestFocus();
            return;
        }

        LocalDateTime tenggat;
        try {
            tenggat = LocalDateTime.parse(tenggatStr, FormatUtils.FORMAT_TENGGAT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tenggat tidak valid. Gunakan format yyyy-MM-dd HH:mm (contoh: 2026-12-05 23:59).",
                    "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtTenggat.requestFocus();
            return;
        }

        Tugas t = new Tugas(
                idEdit != null ? idEdit : 0,
                judul,
                matkul,
                tenggat,
                (Prioritas) cbPrioritas.getSelectedItem(),
                chkSelesai.isSelected()
        );

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (idEdit == null) {
                    tugasRepo.tambah(t);
                } else {
                    tugasRepo.ubah(t);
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
                    JOptionPane.showMessageDialog(TugasPanel.this,
                            modeEdit ? "Tugas berhasil diperbarui." : "Tugas baru berhasil disimpan.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TugasPanel.this,
                            "Gagal menyimpan tugas: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void muatKeForm() {
        Tugas t = getSelectedTugas();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Pilih satu baris tugas pada tabel terlebih dahulu.");
            return;
        }
        idEdit = t.getId();
        txtJudul.setText(t.getJudul());
        txtMatkul.setText(t.getMataKuliah());
        txtTenggat.setText(t.getTenggat().format(FormatUtils.FORMAT_TENGGAT));
        cbPrioritas.setSelectedItem(t.getPrioritas());
        chkSelesai.setSelected(t.isSelesai());
        btnSimpan.setText("Perbarui Tugas");
        btnBatalEdit.setVisible(true);
    }

    private void toggleSelesai() {
        Tugas t = getSelectedTugas();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Pilih satu tugas pada tabel terlebih dahulu.");
            return;
        }
        boolean statusBaru = !t.isSelesai();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tugasRepo.ubahStatusSelesai(t.getId(), statusBaru);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    onDataChanged.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TugasPanel.this,
                            "Gagal mengubah status tugas: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void hapusTerpilih() {
        Tugas t = getSelectedTugas();
        if (t == null) {
            JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus tugas \"" + t.getJudul() + "\"?\nTransaksi terkait tetap tersimpan tanpa tautan tugas.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tugasRepo.hapus(t.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (idEdit != null && idEdit == t.getId()) resetForm();
                    onDataChanged.run();
                    JOptionPane.showMessageDialog(TugasPanel.this, "Tugas berhasil dihapus.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TugasPanel.this,
                            "Gagal menghapus tugas: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void resetForm() {
        idEdit = null;
        txtJudul.setText("");
        txtMatkul.setText("");
        txtTenggat.setText(LocalDateTime.now().plusDays(2).withHour(23).withMinute(59).format(FormatUtils.FORMAT_TENGGAT));
        cbPrioritas.setSelectedIndex(0);
        chkSelesai.setSelected(false);
        btnSimpan.setText("Simpan Tugas");
        btnBatalEdit.setVisible(false);
    }
}
