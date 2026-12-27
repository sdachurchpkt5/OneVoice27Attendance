package com.attpkt5.onevoice27.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role; // ADMIN, SETIAUSAHA, GURU_KELAS

    @ManyToOne
    @JoinColumn(name = "sabbath_class_id")
    private SabbathClass sabbathClass;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public SabbathClass getSabbathClass() { return sabbathClass; }
    public void setSabbathClass(SabbathClass sabbathClass) { this.sabbathClass = sabbathClass; }
}
