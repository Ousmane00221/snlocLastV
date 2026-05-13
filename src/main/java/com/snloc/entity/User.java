package com.snloc.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    private String password;

    private String role;
    @Column(nullable =true)
    private String nom;

    @Column(nullable = true)
    private String prenom;
    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(name = "nouvel_email")
    private String nouvelEmail;
@Column
private String telephone;
    public String getTelephone() {
	return telephone;
}
public void setTelephone(String telephone) {
	this.telephone = telephone;
}
	public String getNouvelEmail() {
		return nouvelEmail;
	}
    public Role getRoleEnum() {
        return Role.fromString(this.role);
    }

    public boolean isClient() {
        return Role.CLIENT.name().equalsIgnoreCase(this.role);
    }

    public boolean isHote() {
        return Role.HOTE.name().equalsIgnoreCase(this.role);
    }

	public void setNouvelEmail(String nouvelEmail) {
		this.nouvelEmail = nouvelEmail;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}

	public void setDateCreation(LocalDateTime dateCreation) {
		this.dateCreation = dateCreation;
	}

	

	public void setId(Long id) {
		this.id = id;
	}
	private boolean enabled = false; 
 
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public Long getId() { return id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getDateCreationFormatted() {
        return dateCreation != null
            ? dateCreation.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            : "";
    }

}
