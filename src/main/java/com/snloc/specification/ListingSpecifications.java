package com.snloc.specification;

import com.snloc.entity.Listing;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class ListingSpecifications {

    public static Specification<Listing> withFilters(String lieu, Integer voyageurs, LocalDate dateDebut, LocalDate dateFin) {
        return (root, query, builder) -> {
            Specification<Listing> spec = Specification.where(null);

            if (lieu != null && !lieu.isEmpty()) {
                String lieuLike = "%" + lieu.toLowerCase() + "%";
                spec = spec.and((root1, query1, cb) -> cb.or(
                        cb.like(cb.lower(root1.get("ville")), lieuLike),
                        cb.like(cb.lower(root1.get("region")), lieuLike),
                        cb.like(cb.lower(root1.get("quartier")), lieuLike),
                        cb.like(cb.lower(root1.get("adresseDetaillee")), lieuLike)
                ));
            }

            if (voyageurs != null) {
                spec = spec.and((root1, query1, cb) -> cb.greaterThanOrEqualTo(root1.get("capacite"), voyageurs));
            }

            if (dateDebut != null && dateFin != null) {
                spec = spec.and((root1, query1, cb) -> cb.and(
                        cb.lessThanOrEqualTo(root1.get("dateDebutDisponibilite"), dateDebut),
                        cb.greaterThanOrEqualTo(root1.get("dateFinDisponibilite"), dateFin)
                ));
            } else if (dateDebut != null) {
                spec = spec.and((root1, query1, cb) ->
                        cb.lessThanOrEqualTo(root1.get("dateDebutDisponibilite"), dateDebut));
            } else if (dateFin != null) {
                spec = spec.and((root1, query1, cb) ->
                        cb.greaterThanOrEqualTo(root1.get("dateFinDisponibilite"), dateFin));
            }

            return spec.toPredicate(root, query, builder);
        };
    }
}
