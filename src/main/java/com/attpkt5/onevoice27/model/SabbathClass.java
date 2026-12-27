package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sabbath_classes")
public class SabbathClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    public SabbathClass() {}
    public SabbathClass(String name) { this.name = name; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
