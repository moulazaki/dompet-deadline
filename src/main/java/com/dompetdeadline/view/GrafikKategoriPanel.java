package com.dompetdeadline.view;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

public class GrafikKategoriPanel extends JPanel {
    private Map<String, Long> dataKategori = Collections.emptyMap();

    public GrafikKategoriPanel() {
        setPreferredSize(new Dimension(560, 290));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    public void setDataKategori(Map<String, Long> dataKategori) {
        this.dataKategori = dataKategori != null ? dataKategori : Collections.emptyMap();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padLeft = 88;
        int padRight = 28;
        int padTop = 36;
        int padBottom = 56;

        int chartW = Math.max(100, w - padLeft - padRight);
        int chartH = Math.max(80, h - padTop - padBottom);

        // Grid bantu horizontal & label sumbu Y
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics fm = g2.getFontMetrics();

        if (dataKategori.isEmpty()) {
            g2.setColor(Color.DARK_GRAY);
            g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
            g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);
            g2.setColor(Color.GRAY);
            g2.drawString("Belum ada data pengeluaran pada bulan yang dipilih.", padLeft + 24, padTop + chartH / 2);
            g2.dispose();
            return;
        }

        long maxVal = dataKategori.values().stream().mapToLong(Long::longValue).max().orElse(1L);
        if (maxVal <= 0) maxVal = 1L;

        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));
        int steps = 4;
        for (int i = 0; i <= steps; i++) {
            int yGrid = padTop + chartH - (int) ((i * 1.0 / steps) * (chartH - 16));
            long tickVal = (maxVal * i) / steps;
            g2.setColor(new Color(238, 240, 244));
            g2.drawLine(padLeft, yGrid, padLeft + chartW, yGrid);

            g2.setColor(new Color(90, 95, 105));
            String tickStr = "Rp" + nf.format(tickVal);
            g2.drawString(tickStr, Math.max(6, padLeft - fm.stringWidth(tickStr) - 8), yGrid + 4);
        }

        // Sumbu utama
        g2.setColor(new Color(70, 75, 85));
        g2.drawLine(padLeft, padTop, padLeft, padTop + chartH);
        g2.drawLine(padLeft, padTop + chartH, padLeft + chartW, padTop + chartH);

        int n = dataKategori.size();
        int slotW = chartW / n;
        int barW = Math.max(22, Math.min(64, slotW - 22));
        int lastTextRight = -1;

        int idx = 0;
        for (Map.Entry<String, Long> entry : dataKategori.entrySet()) {
            long val = entry.getValue();
            int barH = (int) ((val * 1.0 / maxVal) * (chartH - 16));
            int x = padLeft + idx * slotW + (slotW - barW) / 2;
            int y = padTop + chartH - barH;

            g2.setColor(new Color(37, 99, 235));
            g2.fillRoundRect(x, y, barW, barH, 6, 6);

            // Angka nominal di atas batang dengan pencegah tabrakan horizontal
            String valText = "Rp" + nf.format(val);
            int valW = fm.stringWidth(valText);
            int textX = x + (barW - valW) / 2;
            int textY = y - 6;
            if (textX <= lastTextRight + 4) {
                textY -= 13; // Naikkan satu baris jika terlalu rapat dengan label batang sebelumnya
            }
            lastTextRight = textX + valW;

            g2.setColor(new Color(25, 30, 40));
            g2.drawString(valText, Math.max(padLeft + 2, textX), Math.max(14, textY));

            // Label kategori sumbu X
            String label = entry.getKey();
            int maxChars = Math.max(6, slotW / 7);
            if (label.length() > maxChars) {
                label = label.substring(0, maxChars - 1) + "…";
            }
            int labelX = x + (barW - fm.stringWidth(label)) / 2;
            g2.setColor(new Color(55, 60, 70));
            g2.drawString(label, Math.max(padLeft, labelX), padTop + chartH + 20);

            idx++;
        }

        g2.dispose();
    }
}
