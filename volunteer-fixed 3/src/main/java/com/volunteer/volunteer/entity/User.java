package com.volunteer.volunteer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    public static final String ADMIN = "admin";
    public static final String COORDINATOR = "coordinator";
    public static final String VOLUNTEER = "volunteer";

    public static final String PENDING = "pending";
    public static final String APPROVED = "approved";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String phone;

    // BCrypt hash, never the raw password
    @Column(nullable = false)
    private String password;

    private String skills;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String status = APPROVED;

    public User() {
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
