package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "quarterly_report_meta")
public class QuarterlyReportMeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int year = 2027;
    private int quarter;

    private int anggotaBerbakti;
    private int anggotaTidakAktif;
    private int jumlahKeluarga;

    @Column(columnDefinition = "TEXT")
    private String pastorRemarks;

    @Column(columnDefinition = "TEXT")
    private String secretarySignature;

    @Column(columnDefinition = "TEXT")
    private String pastorSignature;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getQuarter() {
        return quarter;
    }

    public void setQuarter(int quarter) {
        this.quarter = quarter;
    }

    public int getAnggotaBerbakti() {
        return anggotaBerbakti;
    }

    public void setAnggotaBerbakti(int anggotaBerbakti) {
        this.anggotaBerbakti = anggotaBerbakti;
    }

    public int getAnggotaTidakAktif() {
        return anggotaTidakAktif;
    }

    public void setAnggotaTidakAktif(int anggotaTidakAktif) {
        this.anggotaTidakAktif = anggotaTidakAktif;
    }

    public int getJumlahKeluarga() {
        return jumlahKeluarga;
    }

    public void setJumlahKeluarga(int jumlahKeluarga) {
        this.jumlahKeluarga = jumlahKeluarga;
    }

    public String getPastorRemarks() {
        return pastorRemarks;
    }

    public void setPastorRemarks(String pastorRemarks) {
        this.pastorRemarks = pastorRemarks;
    }

    public String getSecretarySignature() {
        return secretarySignature;
    }

    public void setSecretarySignature(String secretarySignature) {
        this.secretarySignature = secretarySignature;
    }

    public String getPastorSignature() {
        return pastorSignature;
    }

    public void setPastorSignature(String pastorSignature) {
        this.pastorSignature = pastorSignature;
    }
}
