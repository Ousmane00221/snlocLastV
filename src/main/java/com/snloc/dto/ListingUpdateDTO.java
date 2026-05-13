package com.snloc.dto;

import com.snloc.entity.Adresse;
import com.snloc.entity.TypeLogement;
import java.time.LocalDate;

public record ListingUpdateDTO(
    String titre,
    String description,
    Double prixParNuit,
    Integer capacite,
    TypeLogement typeLogement,
    Boolean durable,
    LocalDate dateDebutDisponibilite,
    LocalDate dateFinDisponibilite,
    Adresse adresse // embeddable
) {}
