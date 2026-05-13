package com.snloc.entity;

import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Adresse {
    private String pays = "Sénégal";
    private String region;
    private String ville;
    private String quartier;
    private String adresseDetaillee;
	public String getPays() {
		return pays;
	}
	public void setPays(String pays) {
		this.pays = pays;
	}
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	public String getVille() {
		return ville;
	}
	public void setVille(String ville) {
		this.ville = ville;
	}
	public String getQuartier() {
		return quartier;
	}
	public void setQuartier(String quartier) {
		this.quartier = quartier;
	}
	public String getAdresseDetaillee() {
		return adresseDetaillee;
	}
	public void setAdresseDetaillee(String adresseDetaillee) {
		this.adresseDetaillee = adresseDetaillee;
	}
}
