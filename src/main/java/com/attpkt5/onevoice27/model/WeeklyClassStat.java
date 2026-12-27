package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "weekly_class_stats")
public class WeeklyClassStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_year")
    private int year = 2027;

    private int quarter;
    private int sabbathNum;
    private int tetamuCount;
    private int pmDilatih;
    private int pmPenginjilan;
    private int pmSeminar;
    private int pmPelajaranAlkitab;
    private int pmBaptisan;
    private int pmRisalah;
    private int pmMasyarakat;
    private int ksnPendaftaran;
    private int ksnTamatan;
    private int ksnBaptisan;

    @ManyToOne
    @JoinColumn(name = "sabbath_class_id")
    private SabbathClass sabbathClass;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getQuarter() { return quarter; }
    public void setQuarter(int quarter) { this.quarter = quarter; }
    public int getSabbathNum() { return sabbathNum; }
    public void setSabbathNum(int sabbathNum) { this.sabbathNum = sabbathNum; }
    public int getTetamuCount() { return tetamuCount; }
    public void setTetamuCount(int tetamuCount) { this.tetamuCount = tetamuCount; }
    public int getPmDilatih() { return pmDilatih; }
    public void setPmDilatih(int pmDilatih) { this.pmDilatih = pmDilatih; }
    public int getPmPenginjilan() { return pmPenginjilan; }
    public void setPmPenginjilan(int pmPenginjilan) { this.pmPenginjilan = pmPenginjilan; }
    public int getPmSeminar() { return pmSeminar; }
    public void setPmSeminar(int pmSeminar) { this.pmSeminar = pmSeminar; }
    public int getPmPelajaranAlkitab() { return pmPelajaranAlkitab; }
    public void setPmPelajaranAlkitab(int pmPelajaranAlkitab) { this.pmPelajaranAlkitab = pmPelajaranAlkitab; }
    public int getPmBaptisan() { return pmBaptisan; }
    public void setPmBaptisan(int pmBaptisan) { this.pmBaptisan = pmBaptisan; }
    public int getPmRisalah() { return pmRisalah; }
    public void setPmRisalah(int pmRisalah) { this.pmRisalah = pmRisalah; }
    public int getPmMasyarakat() { return pmMasyarakat; }
    public void setPmMasyarakat(int pmMasyarakat) { this.pmMasyarakat = pmMasyarakat; }
    public int getKsnPendaftaran() { return ksnPendaftaran; }
    public void setKsnPendaftaran(int ksnPendaftaran) { this.ksnPendaftaran = ksnPendaftaran; }
    public int getKsnTamatan() { return ksnTamatan; }
    public void setKsnTamatan(int ksnTamatan) { this.ksnTamatan = ksnTamatan; }
    public int getKsnBaptisan() { return ksnBaptisan; }
    public void setKsnBaptisan(int ksnBaptisan) { this.ksnBaptisan = ksnBaptisan; }
    public SabbathClass getSabbathClass() { return sabbathClass; }
    public void setSabbathClass(SabbathClass sabbathClass) { this.sabbathClass = sabbathClass; }
}
