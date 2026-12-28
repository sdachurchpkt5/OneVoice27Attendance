package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quarterly_report_meta")
public class QuarterlyReportMeta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int year = 2027;

    @Column(unique = true)
    private int quarter;

    @Column(columnDefinition = "TEXT")
    private String pastorRemarks;

    private int anggotaBerbakti;
    private int anggotaTidakAktif;
    private int jumlahKeluarga;

    @Column(columnDefinition = "TEXT")
    private String secretarySignature;

    @Column(columnDefinition = "TEXT")
    private String pastorSignature;

    // Borang A (Revised 2026) - Laporan Sekolah Sabat & Pelayanan Peribadi
    private String borangAReporter;
    private String borangAReportDate;

    private int guru0to12m;
    private int guru1to3;
    private int guru4to6;
    private int guru7to9;
    private int guru10to12;
    private int guru13to14;
    private int guru15to18;
    private int guru19to35;
    private int guru36plus;
    private int guruAlkitab;

    private int kelompokKecilCount;
    private int ahliKelompokKecilCount;
    private int aptaCount;
    private int cssCount;

    @Column(columnDefinition = "TEXT")
    private String cssDetails;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getQuarter() { return quarter; }
    public void setQuarter(int quarter) { this.quarter = quarter; }
    public String getPastorRemarks() { return pastorRemarks; }
    public void setPastorRemarks(String pastorRemarks) { this.pastorRemarks = pastorRemarks; }
    public int getAnggotaBerbakti() { return anggotaBerbakti; }
    public void setAnggotaBerbakti(int anggotaBerbakti) { this.anggotaBerbakti = anggotaBerbakti; }
    public int getAnggotaTidakAktif() { return anggotaTidakAktif; }
    public void setAnggotaTidakAktif(int anggotaTidakAktif) { this.anggotaTidakAktif = anggotaTidakAktif; }
    public int getJumlahKeluarga() { return jumlahKeluarga; }
    public void setJumlahKeluarga(int jumlahKeluarga) { this.jumlahKeluarga = jumlahKeluarga; }
    public String getSecretarySignature() { return secretarySignature; }
    public void setSecretarySignature(String secretarySignature) { this.secretarySignature = secretarySignature; }
    public String getPastorSignature() { return pastorSignature; }
    public void setPastorSignature(String pastorSignature) { this.pastorSignature = pastorSignature; }

    public String getBorangAReporter() { return borangAReporter; }
    public void setBorangAReporter(String borangAReporter) { this.borangAReporter = borangAReporter; }
    public String getBorangAReportDate() { return borangAReportDate; }
    public void setBorangAReportDate(String borangAReportDate) { this.borangAReportDate = borangAReportDate; }
    public int getGuru0to12m() { return guru0to12m; }
    public void setGuru0to12m(int guru0to12m) { this.guru0to12m = guru0to12m; }
    public int getGuru1to3() { return guru1to3; }
    public void setGuru1to3(int guru1to3) { this.guru1to3 = guru1to3; }
    public int getGuru4to6() { return guru4to6; }
    public void setGuru4to6(int guru4to6) { this.guru4to6 = guru4to6; }
    public int getGuru7to9() { return guru7to9; }
    public void setGuru7to9(int guru7to9) { this.guru7to9 = guru7to9; }
    public int getGuru10to12() { return guru10to12; }
    public void setGuru10to12(int guru10to12) { this.guru10to12 = guru10to12; }
    public int getGuru13to14() { return guru13to14; }
    public void setGuru13to14(int guru13to14) { this.guru13to14 = guru13to14; }
    public int getGuru15to18() { return guru15to18; }
    public void setGuru15to18(int guru15to18) { this.guru15to18 = guru15to18; }
    public int getGuru19to35() { return guru19to35; }
    public void setGuru19to35(int guru19to35) { this.guru19to35 = guru19to35; }
    public int getGuru36plus() { return guru36plus; }
    public void setGuru36plus(int guru36plus) { this.guru36plus = guru36plus; }
    public int getGuruAlkitab() { return guruAlkitab; }
    public void setGuruAlkitab(int guruAlkitab) { this.guruAlkitab = guruAlkitab; }
    public int getKelompokKecilCount() { return kelompokKecilCount; }
    public void setKelompokKecilCount(int kelompokKecilCount) { this.kelompokKecilCount = kelompokKecilCount; }
    public int getAhliKelompokKecilCount() { return ahliKelompokKecilCount; }
    public void setAhliKelompokKecilCount(int ahliKelompokKecilCount) { this.ahliKelompokKecilCount = ahliKelompokKecilCount; }
    public int getAptaCount() { return aptaCount; }
    public void setAptaCount(int aptaCount) { this.aptaCount = aptaCount; }
    public int getCssCount() { return cssCount; }
    public void setCssCount(int cssCount) { this.cssCount = cssCount; }
    public String getCssDetails() { return cssDetails; }
    public void setCssDetails(String cssDetails) { this.cssDetails = cssDetails; }
}
