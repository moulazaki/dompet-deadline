package com.dompetdeadline.view;

import com.dompetdeadline.model.Kategori;
import com.dompetdeadline.model.Transaksi;
import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.repository.KategoriRepository;
import com.dompetdeadline.repository.TransaksiRepository;
import com.dompetdeadline.repository.TugasRepository;
import com.dompetdeadline.service.CsvExportService;
import com.dompetdeadline.service.KeuanganService;
import com.dompetdeadline.service.TugasService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class MainFrame extends JFrame {
    private final KategoriRepository kategoriRepo = new KategoriRepository();
    private final TugasRepository tugasRepo = new TugasRepository();
    private final TransaksiRepository transaksiRepo = new TransaksiRepository();

    private final KeuanganService keuanganService = new KeuanganService();
    private final TugasService tugasService = new TugasService();
    private final CsvExportService csvExportService = new CsvExportService();

    private final DashboardPanel dashboardPanel;
    private final TransaksiPanel transaksiPanel;
    private final TugasPanel tugasPanel;
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private volatile List<Transaksi> daftarTransaksiTerbaru = List.of();
    private volatile List<Tugas> daftarTugasTerbaru = List.of();

    public MainFrame() {
        super("Dompet Deadline — Pengatur Keuangan & Tenggat Tugas Mahasiswa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        dashboardPanel = new DashboardPanel(keuanganService, tugasService);
        transaksiPanel = new TransaksiPanel(transaksiRepo, kategoriRepo, this::muatUlangSemuaData);
        tugasPanel = new TugasPanel(tugasRepo, this::muatUlangSemuaData);

        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Transaksi", transaksiPanel);
        tabbedPane.addTab("Tugas Kuliah", tugasPanel);
        tabbedPane.addChangeListener(e -> perbaruiDefaultButton());

        setJMenuBar(buatMenuBar());
        add(tabbedPane, BorderLayout.CENTER);

        muatUlangSemuaData();

        // Pengingat tenggat berkala setiap 60 detik
        ReminderTrayManager reminderManager = new ReminderTrayManager(tugasService, () -> daftarTugasTerbaru);
        reminderManager.mulai(60_000);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuBerkas = new JMenu("Berkas");
        JMenuItem itemEksporCsv = new JMenuItem("Ekspor Transaksi ke CSV...");
        JMenuItem itemMuatUlang = new JMenuItem("Muat Ulang Data");
        JMenuItem itemKeluar = new JMenuItem("Keluar");

        itemEksporCsv.addActionListener(e -> eksporCsv());
        itemMuatUlang.addActionListener(e -> muatUlangSemuaData());
        itemKeluar.addActionListener(e -> dispose());

        menuBerkas.add(itemEksporCsv);
        menuBerkas.add(itemMuatUlang);
        menuBerkas.addSeparator();
        menuBerkas.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        JMenuItem itemTentang = new JMenuItem("Tentang Aplikasi");
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Dompet Deadline v1.0\nAplikasi keuangan dan tenggat tugas mahasiswa.\nDatabase tersimpan di: ~/.dompet-deadline/dompet_deadline.db",
                "Tentang Dompet Deadline",
                JOptionPane.INFORMATION_MESSAGE
        ));
        menuBantuan.add(itemTentang);

        menuBar.add(menuBerkas);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private void perbaruiDefaultButton() {
        Component selected = tabbedPane.getSelectedComponent();
        if (selected == transaksiPanel) {
            getRootPane().setDefaultButton(transaksiPanel.getDefaultButton());
        } else if (selected == tugasPanel) {
            getRootPane().setDefaultButton(tugasPanel.getDefaultButton());
        } else {
            getRootPane().setDefaultButton(null);
        }
    }

    private void muatUlangSemuaData() {
        record DataSnapshot(List<Kategori> kategori, List<Tugas> tugas, List<Transaksi> transaksi) {}

        new SwingWorker<DataSnapshot, Void>() {
            @Override
            protected DataSnapshot doInBackground() throws Exception {
                return new DataSnapshot(
                        kategoriRepo.ambilSemua(),
                        tugasRepo.ambilSemuaDenganTotalBiaya(),
                        transaksiRepo.ambilSemua()
                );
            }

            @Override
            protected void done() {
                try {
                    DataSnapshot snap = get();
                    daftarTugasTerbaru = snap.tugas();
                    daftarTransaksiTerbaru = snap.transaksi();

                    transaksiPanel.setReferensi(snap.kategori(), snap.tugas());
                    transaksiPanel.setDaftarTransaksi(snap.transaksi());
                    tugasPanel.setDaftarTugas(snap.tugas());
                    dashboardPanel.perbaruiData(snap.transaksi(), snap.tugas());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal memuat data dari database: " + ex.getMessage(),
                            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void eksporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan Transaksi CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File("transaksi_dompet_deadline.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        Path tujuan = file.getName().toLowerCase().endsWith(".csv")
                ? file.toPath()
                : Path.of(file.getAbsolutePath() + ".csv");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                csvExportService.eksporTransaksi(daftarTransaksiTerbaru, tujuan);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Berhasil mengekspor " + daftarTransaksiTerbaru.size() + " transaksi ke:\n" + tujuan.toAbsolutePath());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Gagal mengekspor CSV: " + ex.getMessage(), "Kesalahan Ekspor", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
