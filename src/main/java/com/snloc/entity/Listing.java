package com.snloc.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private double prixParNuit;
    private int capacite;

    @Enumerated(EnumType.STRING)
    private TypeLogement typeLogement;

    @Embedded
    private Adresse adresse;
    @Column(nullable = false)
    private Boolean publie = false;
    @ManyToOne
    @JoinColumn(name = "hote_id")
    private Hote hote;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<Image> images;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<Booking> reservations;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<Review> avis;
    @Column(nullable = true)
    private Boolean durable; 

    @Column(name = "date_debut_disponibilite")
    private LocalDate dateDebutDisponibilite;

    @Column(name = "date_fin_disponibilite")
    private LocalDate dateFinDisponibilite;
    @Column(nullable = false)
    private Boolean enAttenteValidation = true;
   

public Boolean getEnAttenteValidation() {
		return enAttenteValidation;
	}

	public void setEnAttenteValidation(Boolean enAttenteValidation) {
		this.enAttenteValidation = enAttenteValidation;
	}

@PrePersist
public void prePersist() {
    if (publie == null) publie = false;
    if (durable == null) durable = false; 
    if (adresse == null) adresse = new Adresse();

}

@PreUpdate
public void preUpdate() {
    if (publie == null) publie = false;
}

	public Long getId() {
		return id;
	}

	public Boolean getDurable() {
		return durable;
	}


	public Boolean getPublie() {
		return publie;
	}

	public void setPublie(Boolean publie) {
		this.publie = publie;
	}

	public void setDurable(Boolean durable) {
		this.durable = durable;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public double getPrixParNuit() {
		return prixParNuit;
	}

	public void setPrixParNuit(double prixParNuit) {
		this.prixParNuit = prixParNuit;
	}

	public int getCapacite() {
		return capacite;
	}

	public void setCapacite(int capacite) {
		this.capacite = capacite;
	}

	public TypeLogement getTypeLogement() {
		return typeLogement;
	}

	public void setTypeLogement(TypeLogement typeLogement) {
		this.typeLogement = typeLogement;
	}

	public Adresse getAdresse() {
		return adresse;
	}

	public void setAdresse(Adresse adresse) {
		this.adresse = adresse;
	}

	public Hote getHote() {
		return hote;
	}

	public void setHote(Hote hote) {
		this.hote = hote;
	}

	public List<Image> getImages() {
		return images;
	}

	public void setImages(List<Image> images) {
		this.images = images;
	}

	public List<Booking> getReservations() {
		return reservations;
	}

	public void setReservations(List<Booking> reservations) {
		this.reservations = reservations;
	}

	public List<Review> getAvis() {
		return avis;
	}

	public void setAvis(List<Review> avis) {
		this.avis = avis;
	}

	public LocalDate getDateDebutDisponibilite() {
		return dateDebutDisponibilite;
	}

	public void setDateDebutDisponibilite(LocalDate dateDebutDisponibilite) {
		this.dateDebutDisponibilite = dateDebutDisponibilite;
	}

	public LocalDate getDateFinDisponibilite() {
		return dateFinDisponibilite;
	}

	public void setDateFinDisponibilite(LocalDate dateFinDisponibilite) {
		this.dateFinDisponibilite = dateFinDisponibilite;
	}
}
