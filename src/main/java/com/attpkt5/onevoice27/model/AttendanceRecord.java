package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "attendance_records",
        indexes = {
                @Index(name = "idx_att_member_period", columnList = "member_id, record_year, quarter, sabbath_num"),
                @Index(name = "idx_att_year_quarter", columnList = "record_year, quarter")
        }
)
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_year")
    private int year = 2027;

    private int quarter;
    private int sabbathNum;
    private String status; // "H", "TH", or ""

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getQuarter() { return quarter; }
    public void setQuarter(int quarter) { this.quarter = quarter; }
    public int getSabbathNum() { return sabbathNum; }
    public void setSabbathNum(int sabbathNum) { this.sabbathNum = sabbathNum; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
}
