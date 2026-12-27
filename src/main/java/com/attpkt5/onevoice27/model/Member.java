package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    private Integer age;
    private int listOrder;
    private String status = "ACTIVE";

    @ManyToOne
    @JoinColumn(name = "sabbath_class_id")
    private SabbathClass sabbathClass;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public int getListOrder() { return listOrder; }
    public void setListOrder(int listOrder) { this.listOrder = listOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public SabbathClass getSabbathClass() { return sabbathClass; }
    public void setSabbathClass(SabbathClass sabbathClass) { this.sabbathClass = sabbathClass; }
}
