package com.dompetdeadline.view;

import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final KeuanganService keuanganService;
    private final TugasService tugasService;

    private final JLabel lblSisaUang = new JLabel("Rp 0");
    private final JLabel lblBiayaTugasAktif = new JLabel("Rp 0");
    private final JLabel lblJumlahTugasAktif = new JLabel("0 tugas aktif");

    private final DefaultTableModel modelTenggat;
    private final GrafikKategoriPanel grafikPanel = new GrafikKategoriPanel();
    private final JComboBox<YearMonth> cbBulanGrafik = new JComboBox<>();

    private List<Transaksi> cacheTransaksi = List.of();
    private List<Tugas> cacheTugas = List.of();

    public DashboardPanel(KeuanganService keuanganService, TugasService tugasService) {
        this.keuanganService = keuanganService;
        this.tugasService = tugasService;

        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Kartu Ringkasan Atas
        JPanel kartuPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        kartuPanel.add(buatKartu("Sisa Uang Bulan Ini", lblSisaUang, new Color(22, 163, 74)));
        kartuPanel.add(buatKartu("Total Biaya Tugas Aktif", lblBiayaTugasAktif, new Color(37, 99, 235)));
        kartuPanel.add(buatKartu("Status Tugas Belum Selesai", lblJumlahTugasAktif, new Color(217, 119, 6)));
        add(kartuPanel, BorderLayout.NORTH);

        // Bagian Tengah: 3 Tenggat Terdekat + Grafik Pengeluaran
        JPanel tengahPanel = new JPanel(new GridLayout(1, 2, 14, 14));

        // Panel Kiri: 3 Tenggat Terdekat
        JPanel panelTenggat = new JPanel(new BorderLayout(8, 8));
        panelTenggat.setBorder(BorderFactory.createTitledBorder("3 Tenggat Terdekat (Belum Selesai)"));
        modelTenggat = new DefaultTableModel(new String[]{"Judul Tugas", "Mata Kuliah", "Tenggat", "Prioritas", "Biaya"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelTenggat = new JTable(modelTenggat);
        tabelTenggat.setRowHeight(26);
        panelTenggat.add(new JScrollPane(tabelTenggat), BorderLayout.CENTER);

        // Panel Kanan: Grafik Pengeluaran per Kategori
        JPanel panelGrafikWrapper = new JPanel(new BorderLayout(8, 8));
        panelGrafikWrapper.setBorder(BorderFactory.createTitledBorder("Pengeluaran per Kategori"));

        JPanel filterBulanPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBulanPanel.add(new JLabel("Pilih Bulan:"));
        isiPilihanBulan();
        cbBulanGrafik.addActionListener(e -> perbaruiGrafik());
        filterBulanPanel.add(cbBulanGrafik);

        panelGrafikWrapper.add(filterBulanPanel, BorderLayout.NORTH);
        panelGrafikWrapper.add(grafikPanel, BorderLayout.CENTER);

        tengahPanel.add(panelTenggat);
        tengahPanel.add(panelGrafikWrapper);
        add(tengahPanel, BorderLayout.CENTER);
    }

    private JPanel buatKartu(String judul, JLabel nilaiLabel, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel titleLbl = new JLabel(judul);
        titleLbl.setForeground(new Color(90, 95, 105));
        titleLbl.setFont(titleLbl.getFont().deriveFont(Font.PLAIN, 12f));

        nilaiLabel.setForeground(aksen);
        nilaiLabel.setFont(nilaiLabel.getFont().deriveFont(Font.BOLD, 20f));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(nilaiLabel, BorderLayout.CENTER);
        return card;
    }

    private void isiPilihanBulan() {
        YearMonth sekarang = YearMonth.now();
        for (int i = -6; i <= 2; i++) {
            cbBulanGrafik.addItem(sekarang.plusMonths(i));
        }
        cbBulanGrafik.setSelectedItem(sekarang);
    }

    public void perbaruiData(List<Transaksi> transaksi, List<Tugas> tugas) {
        this.cacheTransaksi = transaksi;
        this.cacheTugas = tugas;

        YearMonth bulanIni = YearMonth.now();
        long sisa = keuanganService.hitungSisaUangBulan(transaksi, bulanIni);
        lblSisaUang.setText(FormatUtils.formatRupiah(sisa));
        lblSisaUang.setForeground(sisa < 0 ? new Color(220, 38, 38) : new Color(22, 163, 74));

        long totalBiayaAktif = tugasService.hitungTotalBiayaTugasAktif(tugas);
        lblBiayaTugasAktif.setText(FormatUtils.formatRupiah(totalBiayaAktif));

        long aktifCount = tugas.stream().filter(t -> !t.isSelesai()).count();
        lblJumlahTugasAktif.setText(aktifCount + " tugas aktif");

        modelTenggat.setRowCount(0);
        for (Tugas t : tugasService.ambilTigaTenggatTerdekat(tugas)) {
            modelTenggat.addRow(new Object[]{
                    t.getJudul(),
                    t.getMataKuliah(),
                    t.getTenggat().format(FormatUtils.FORMAT_TENGGAT_TAMPIL),
                    t.getPrioritas().name(),
                    FormatUtils.formatRupiah(t.getTotalBiaya())
            });
        }

        perbaruiGrafik();
    }

    private void perbaruiGrafik() {
        YearMonth terpilih = (YearMonth) cbBulanGrafik.getSelectedItem();
        if (terpilih == null) terpilih = YearMonth.now();
        Map<String, Long> data = keuanganService.hitungPengeluaranPerKategori(cacheTransaksi, terpilih);
        grafikPanel.setDataKategori(data);
    }
}
