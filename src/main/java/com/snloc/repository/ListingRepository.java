package com.snloc.repository;

import com.snloc.entity.Hote;
import com.snloc.entity.Listing;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing>  {
	List<Listing> findByDurable(boolean durable);
	@Query("""
			SELECT l FROM Listing l
			WHERE (:lieu IS NULL OR
			       LOWER(l.adresse.ville) LIKE LOWER(CONCAT('%', :lieu, '%')) OR
			       LOWER(l.adresse.region) LIKE LOWER(CONCAT('%', :lieu, '%')) OR
			       LOWER(l.adresse.quartier) LIKE LOWER(CONCAT('%', :lieu, '%')) OR
			       LOWER(l.adresse.adresseDetaillee) LIKE LOWER(CONCAT('%', :lieu, '%')))
			AND (:voyageurs IS NULL OR l.capacite >= :voyageurs)
			AND (
			     (:dateArrivee IS NULL AND :dateDepart IS NULL)
			     OR (:dateArrivee IS NOT NULL AND :dateDepart IS NULL AND l.dateDebutDisponibilite <= :dateArrivee)
			     OR (:dateArrivee IS NULL AND :dateDepart IS NOT NULL AND l.dateFinDisponibilite >= :dateDepart)
			     OR (:dateArrivee IS NOT NULL AND :dateDepart IS NOT NULL AND
			         l.dateDebutDisponibilite <= :dateArrivee AND l.dateFinDisponibilite >= :dateDepart)
			)
			""")
			List<Listing> findByFilters(
			    @Param("lieu") String lieu,
			    @Param("dateArrivee") LocalDate dateArrivee,
			    @Param("dateDepart") LocalDate dateDepart,
			    @Param("voyageurs") Integer voyageurs
			);


    List<Listing> findByPublie(boolean publie);
	List<Listing> findByHote_Id(Long hostId);

	   List<Listing> findByHote_User_Id(Long userId);
	   long countByHote(Hote hote);
	    long countByHoteAndPublie(Hote hote, Boolean publie);
	    long countByHoteAndEnAttenteValidation(Hote hote, Boolean enAttenteValidation);

	    Optional<Listing> findByIdAndHote_User_Id(Long id, Long userId);
	}
