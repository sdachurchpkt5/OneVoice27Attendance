package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "perbaktian_records")
public class PerbaktianRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_year")
    private int year = 2027;

    private int quarter;
    private int sabbathNum;
    private int anggotaCount;
    private int tetamuCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getQuarter() { return quarter; }
    public void setQuarter(int quarter) { this.quarter = quarter; }
    public int getSabbathNum() { return sabbathNum; }
    public void setSabbathNum(int sabbathNum) { this.sabbathNum = sabbathNum; }
    public int getAnggotaCount() { return anggotaCount; }
    public void setAnggotaCount(int anggotaCount) { this.anggotaCount = anggotaCount; }
    public int getTetamuCount() { return tetamuCount; }
    public void setTetamuCount(int tetamuCount) { this.tetamuCount = tetamuCount; }
}
