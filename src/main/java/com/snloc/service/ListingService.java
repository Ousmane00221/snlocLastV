package com.snloc.service;

import com.snloc.dto.ListingUpdateDTO;
import com.snloc.entity.Hote;
import com.snloc.entity.Listing;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ListingService {
    List<Listing> findAll();
    Optional<Listing> findById(Long id);
    void deleteById(Long id);
    List<Listing> findByDurable(boolean durable);
    void save(Listing listing, MultipartFile[] imageFiles);

	List<Listing> rechercherListings(String lieu, LocalDate dateArrivee, LocalDate dateDepart, Integer voyageurs);
	List<Listing> searchListings(String lieu, LocalDate dateArrivee, LocalDate dateDepart, Integer nbVoyageurs);
	long count(); 
	  // Publication
    Listing publish(Long id);
    Listing depublish(Long id);
    Listing togglePublication(Long id);
	Listing update(Long id, ListingUpdateDTO dto);
	Page<Listing> listAdmin(String q, Integer minPrice, Integer maxPrice, Integer capacity, Boolean durable,
			String sort, Pageable pageable);
	void deleteAll();


    List<Listing> findAllByHoteUserId(Long userId);
    Listing getOwnedListingOrThrow(Long listingId, Long userId);
    Listing saveByHote(Listing listing, Long userId, MultipartFile[] imageFiles);
    Listing updateByHote(Long listingId, Listing form, Long userId, MultipartFile[] imageFiles);

    long countByHote(Hote hote);
    long countByHoteAndPublie(Hote hote, boolean publie);
    long countByHoteAndEnAttenteValidation(Hote hote, boolean enAttenteValidation);

}
