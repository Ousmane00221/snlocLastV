package com.snloc.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    private LocalDateTime expiration;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    public VerificationToken() {}

    public VerificationToken(String token, LocalDateTime expiration, User user) {
        this.token = token;
        this.expiration = expiration;
        this.user = user;
    }

    public VerificationToken(User user) {
        this.token = java.util.UUID.randomUUID().toString();
        this.expiration = LocalDateTime.now().plusHours(24);
        this.user = user;
    }


    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getToken() { return token; }

    public void setToken(String token) { this.token = token; }

    public LocalDateTime getExpiration() { return expiration; }

    public void setExpiration(LocalDateTime expiration) { this.expiration = expiration; }

    public User getUser() { return user; }

    public void setUser(User user) { this.user = user; }
}
