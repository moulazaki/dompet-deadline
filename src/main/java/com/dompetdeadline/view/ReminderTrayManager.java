package com.dompetdeadline.view;

import com.dompetdeadline.model.Tugas;
import com.dompetdeadline.service.TugasService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ReminderTrayManager {
    private final TugasService tugasService;
    private final Supplier<List<Tugas>> supplierTugas;
    private final Set<Integer> sudahDinotifikasi = new HashSet<>();
    private TrayIcon trayIcon;
    private Timer timer;

    public ReminderTrayManager(TugasService tugasService, Supplier<List<Tugas>> supplierTugas) {
        this.tugasService = tugasService;
        this.supplierTugas = supplierTugas;
        initTray();
    }

    private void initTray() {
        if (SystemTray.isSupported()) {
            try {
                Image img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = (Graphics2D) img.getGraphics();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(37, 99, 235));
                g.fillOval(1, 1, 14, 14);
                g.dispose();

                trayIcon = new TrayIcon(img, "Dompet Deadline");
                trayIcon.setImageAutoSize(true);
                SystemTray.getSystemTray().add(trayIcon);
            } catch (AWTException ignored) {
                trayIcon = null;
            }
        }
    }

    public void mulai(int intervalMs) {
        timer = new Timer(intervalMs, e -> cekTenggat());
        timer.setInitialDelay(1500);
        timer.start();
    }

    public void cekTenggat() {
        List<Tugas> daftar = supplierTugas.get();
        if (daftar == null) return;

        List<Tugas> mendesak = tugasService.ambilTugasMendesak24Jam(daftar, LocalDateTime.now());
        for (Tugas t : mendesak) {
            if (sudahDinotifikasi.add(t.getId())) {
                String pesan = t.getJudul() + " (" + t.getMataKuliah() + ") — Tenggat: "
                        + t.getTenggat().format(FormatUtils.FORMAT_TENGGAT_TAMPIL);
                if (trayIcon != null) {
                    trayIcon.displayMessage("Pengingat Tenggat < 24 Jam", pesan, TrayIcon.MessageType.WARNING);
                } else {
                    JOptionPane.showMessageDialog(null, pesan, "Pengingat Tenggat Tugas", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }
}
