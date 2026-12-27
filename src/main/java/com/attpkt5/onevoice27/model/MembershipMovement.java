package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "membership_movements")
public class MembershipMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_year")
    private int year = 2027;

    private int quarter;
    private String fullName;
    private String movementType; // BAPTISAN, PENGAKUAN_IMAN, PINDAH_MASUK, PINDAH_KELUAR, KEMATIAN, MURTAD, HILANG
    private String movementDate;
    private String churchNote;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getQuarter() { return quarter; }
    public void setQuarter(int quarter) { this.quarter = quarter; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }
    public String getMovementDate() { return movementDate; }
    public void setMovementDate(String movementDate) { this.movementDate = movementDate; }
    public String getChurchNote() { return churchNote; }
    public void setChurchNote(String churchNote) { this.churchNote = churchNote; }
}
