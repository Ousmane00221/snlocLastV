package com.snloc.repository;

import com.snloc.entity.Client;
import com.snloc.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByClient_User_IdOrderByDateAvisDesc(Long userId, Pageable pageable);

    // Compter les avis d’un logement
    long countByListing_Id(Long listingId);

    @org.springframework.data.jpa.repository.Query(
        "select avg(r.note) from Review r where r.listing.id = :listingId"
    )
    Double averageNoteByListingId(@Param("listingId") Long listingId);

 
    List<Review> findByListing_IdOrderByDateAvisDesc(Long listingId, Pageable pageable);

	long countByClient(Client client);

}
