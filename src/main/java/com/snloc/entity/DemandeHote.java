package com.snloc.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class DemandeHote {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)               
    @JoinColumn(name = "user_id")
    private User user;

   private String nom;
   private String prenom;

    private String telephone;

 private String ville;
 private String adresse;

    private String cniRectoUrl;
    private String cniVersoUrl;
    private String selfieAvecCniUrl;

    private String presentation; 

    @Enumerated(EnumType.STRING)
    private DemandeStatut statut = DemandeStatut.EN_ATTENTE;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime reviewedAt;

    @ManyToOne
    @JoinColumn(name = "reviewer_id")
    private User reviewedBy;    

    private String commentaireAdmin; 

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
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

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public String getVille() {
		return ville;
	}

	public void setVille(String ville) {
		this.ville = ville;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getCniRectoUrl() {
		return cniRectoUrl;
	}

	public void setCniRectoUrl(String cniRectoUrl) {
		this.cniRectoUrl = cniRectoUrl;
	}

	public String getCniVersoUrl() {
		return cniVersoUrl;
	}

	public void setCniVersoUrl(String cniVersoUrl) {
		this.cniVersoUrl = cniVersoUrl;
	}

	public String getSelfieAvecCniUrl() {
		return selfieAvecCniUrl;
	}

	public void setSelfieAvecCniUrl(String selfieAvecCniUrl) {
		this.selfieAvecCniUrl = selfieAvecCniUrl;
	}

	public String getPresentation() {
		return presentation;
	}

	public void setPresentation(String presentation) {
		this.presentation = presentation;
	}

	public DemandeStatut getStatut() {
		return statut;
	}

	public void setStatut(DemandeStatut statut) {
		this.statut = statut;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getReviewedAt() {
		return reviewedAt;
	}

	public void setReviewedAt(LocalDateTime reviewedAt) {
		this.reviewedAt = reviewedAt;
	}

	public User getReviewedBy() {
		return reviewedBy;
	}

	public void setReviewedBy(User reviewedBy) {
		this.reviewedBy = reviewedBy;
	}

	public String getCommentaireAdmin() {
		return commentaireAdmin;
	}

	public void setCommentaireAdmin(String commentaireAdmin) {
		this.commentaireAdmin = commentaireAdmin;
	}
    
}
