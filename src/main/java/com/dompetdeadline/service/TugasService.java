package com.dompetdeadline.service;

import com.dompetdeadline.model.Tugas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class TugasService {

    public List<Tugas> ambilTigaTenggatTerdekat(List<Tugas> semuaTugas) {
        return semuaTugas.stream()
                .filter(t -> !t.isSelesai())
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .limit(3)
                .toList();
    }

    public long hitungTotalBiayaTugasAktif(List<Tugas> semuaTugas) {
        return semuaTugas.stream()
                .filter(t -> !t.isSelesai())
                .mapToLong(Tugas::getTotalBiaya)
                .sum();
    }

    public List<Tugas> ambilTugasMendesak24Jam(List<Tugas> semuaTugas, LocalDateTime sekarang) {
        return semuaTugas.stream()
                .filter(t -> !t.isSelesai())
                .filter(t -> {
                    long detik = Duration.between(sekarang, t.getTenggat()).getSeconds();
                    return detik >= 0 && detik < 24 * 3600;
                })
                .sorted(Comparator.comparing(Tugas::getTenggat))
                .toList();
    }
}
