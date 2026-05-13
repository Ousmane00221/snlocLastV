package com.snloc.serviceImpl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.snloc.dto.ListingUpdateDTO;
import com.snloc.entity.Hote;
import com.snloc.entity.Image;
import com.snloc.entity.Listing;
import com.snloc.repository.HoteRepository;
import com.snloc.repository.ImageRepository;
import com.snloc.repository.ListingRepository;
import com.snloc.service.CloudinaryService;
import com.snloc.service.ListingService;
import com.snloc.specification.ListingSpecifications;

import jakarta.persistence.criteria.Predicate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ListingServiceImpl implements ListingService {

    @Autowired
    private ListingRepository listingRepository;
    @Autowired
    private CloudinaryService cloudinaryService;
    @Autowired
    private ImageRepository imageRepository;
    @Autowired
    private Cloudinary cloudinary;
    @Autowired
    private HoteRepository hoteRepository;

    @Override
    public List<Listing> findAll() {
        return listingRepository.findAll();
    }

    @Override
    public Optional<Listing> findById(Long id) {
        return listingRepository.findById(id);
    }

    @Override
    public void save(Listing listing, MultipartFile[] imageFiles) {
        Listing savedListing = listingRepository.save(listing);

        if (imageFiles != null && imageFiles.length > 0) {
            for (MultipartFile file : imageFiles) {
                if (!file.isEmpty()) {
                    try {
                        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
                        String url = (String) uploadResult.get("secure_url");
                        String publicId = (String) uploadResult.get("public_id"); 

                        Image image = new Image();
                        image.setUrl(url);
                        image.setPublicId(publicId); 
                        image.setListing(savedListing);
                        imageRepository.save(image);
                    } catch (IOException e) {
                        throw new RuntimeException("Erreur lors de l'upload Cloudinary", e);
                    }
                }
            }
        }
    }
    @Override
    public void deleteById(Long id) {
        Optional<Listing> listingOpt = listingRepository.findById(id);
        if (listingOpt.isPresent()) {
            Listing listing = listingOpt.get();

            if (listing.getImages() != null) {
                for (Image image : listing.getImages()) {
                    if (image.getPublicId() != null) {
                        cloudinaryService.delete(image.getPublicId()); 
                    }
                    imageRepository.delete(image);
                }
            }

            listingRepository.deleteById(id);
        }
    }

    @Override
    public List<Listing> findByDurable(boolean durable) {
        return listingRepository.findByDurable(durable);
    }
    public void deleteImageFromCloudinary(Image image) {
        cloudinaryService.delete(image.getPublicId()); 
		imageRepository.delete(image);
    }

    public void uploadImageToCloudinary(Listing listing, MultipartFile imageFile) {
        String url = cloudinaryService.upload(imageFile);
        String publicId = cloudinaryService.extractPublicId(url);
        Image image = new Image();
        image.setUrl(url);
        image.setPublicId(publicId); 
        image.setListing(listing);

        listing.getImages().add(image);
    }


    @Override
    public List<Listing> rechercherListings(String lieu, LocalDate dateArrivee, LocalDate dateDepart, Integer voyageurs) {
        Specification<Listing> spec = ListingSpecifications.withFilters(lieu, voyageurs, dateArrivee, dateDepart);
        return listingRepository.findAll(spec);
    }
    @Override
    public List<Listing> searchListings(String lieu, LocalDate dateArrivee, LocalDate dateDepart, Integer nbVoyageurs) {
        Specification<Listing> spec = Specification.where(null);

        if (lieu != null && !lieu.isBlank()) {
            spec = spec.and((root, query, cb) -> {
                String pattern = "%" + lieu.toLowerCase() + "%";
                return cb.or(
                        cb.like(cb.lower(root.get("adresse").get("ville")), pattern),
                        cb.like(cb.lower(root.get("adresse").get("region")), pattern),
                        cb.like(cb.lower(root.get("adresse").get("quartier")), pattern),
                        cb.like(cb.lower(root.get("adresse").get("adresseDetaillee")), pattern),
                        cb.like(cb.lower(root.get("adresse").get("pays")), pattern)

                    );
            });
        }

        if (nbVoyageurs != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("capacite"), nbVoyageurs));
        }

        if (dateArrivee != null || dateDepart != null) {
            spec = spec.and((root, query, cb) -> {
                List<Predicate> predicates = new ArrayList<>();
                if (dateArrivee != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("dateDebutDisponibilite"), dateArrivee));
                }
                if (dateDepart != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("dateFinDisponibilite"), dateDepart));
                }
                return cb.and(predicates.toArray(new Predicate[0]));
            });
        }

        return listingRepository.findAll(spec);
    }

	@Override
	public long count() {
		// TODO Auto-generated method stub
		return listingRepository.count();
	}

    @Override
    public Page<Listing> listAdmin(String q, Integer minPrice, Integer maxPrice,
                                   Integer capacity, Boolean durable, String sort, Pageable pageable) {
        return listingRepository.findAll(pageable);
    }

 

    @Override
    public Listing update(Long id, ListingUpdateDTO dto) {
        Listing l = listingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Listing introuvable: " + id));

        if (dto.titre() != null) l.setTitre(dto.titre());
        if (dto.description() != null) l.setDescription(dto.description());
        if (dto.prixParNuit() != null) l.setPrixParNuit(dto.prixParNuit());
        if (dto.capacite() != null) l.setCapacite(dto.capacite());
        if (dto.typeLogement() != null) l.setTypeLogement(dto.typeLogement());
        if (dto.durable() != null) l.setDurable(dto.durable());
        if (dto.dateDebutDisponibilite() != null) l.setDateDebutDisponibilite(dto.dateDebutDisponibilite());
        if (dto.dateFinDisponibilite() != null) l.setDateFinDisponibilite(dto.dateFinDisponibilite());
        if (dto.adresse() != null) l.setAdresse(dto.adresse());

        return listingRepository.save(l);
    }

 

    @Override
    public Listing publish(Long id) {
        Listing l = listingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Listing introuvable: " + id));
        l.setPublie(true);
        return listingRepository.save(l);
    }

    @Override
    public Listing depublish(Long id) {
        Listing l = listingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Listing introuvable: " + id));
        l.setPublie(false);
        return listingRepository.save(l);
    }

    @Override
    public Listing togglePublication(Long id) {
        Listing l = listingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Listing introuvable: " + id));
        l.setPublie(!l.getPublie());
        return listingRepository.save(l);
    }

	@Override
	public void deleteAll() {
		// TODO Auto-generated method stub
		listingRepository.deleteAll();
	}

	 @Override
	    public List<Listing> findAllByHoteUserId(Long userId) {
	        return listingRepository.findByHote_User_Id(userId);
	    }

	    @Override
	    public Listing getOwnedListingOrThrow(Long listingId, Long userId) {
	        return listingRepository.findByIdAndHote_User_Id(listingId, userId)
	                .orElseThrow(() -> new IllegalArgumentException("Logement introuvable ou non autorisé."));
	    }

	    @Override
	    public Listing saveByHote(Listing listing, Long userId, MultipartFile[] imageFiles) {
	        Hote hote = hoteRepository.findByUser_Id(userId)
	                .orElseThrow(() -> new IllegalArgumentException("Profil hôte introuvable."));

	        listing.setHote(hote);

	    
	        listing.setPublie(false);
	        listing.setEnAttenteValidation(true);

	        Listing saved = listingRepository.save(listing);

	    

	        return saved;
	    }

	    @Override
	    public Listing updateByHote(Long listingId, Listing form, Long userId, MultipartFile[] imageFiles) {
	        Listing existing = getOwnedListingOrThrow(listingId, userId);

	        existing.setTitre(form.getTitre());
	        existing.setDescription(form.getDescription());
	        existing.setPrixParNuit(form.getPrixParNuit());
	        existing.setCapacite(form.getCapacite());
	        existing.setTypeLogement(form.getTypeLogement());
	        existing.setDurable(form.getDurable());
	        existing.setDateDebutDisponibilite(form.getDateDebutDisponibilite());
	        existing.setDateFinDisponibilite(form.getDateFinDisponibilite());
	        existing.setAdresse(form.getAdresse());

	        existing.setPublie(false);
	        existing.setEnAttenteValidation(true);

	        Listing saved = listingRepository.save(existing);


	        return saved;
	    }
	    
	    @Override
	    public long countByHote(Hote hote) {
	        if (hote == null) return 0L;
	        return listingRepository.countByHote(hote);
	    }

	    @Override
	    public long countByHoteAndPublie(Hote hote, boolean publie) {
	        if (hote == null) return 0L;
	        return listingRepository.countByHoteAndPublie(hote, publie);
	    }

	    @Override
	    public long countByHoteAndEnAttenteValidation(Hote hote, boolean enAttenteValidation) {
	        if (hote == null) return 0L;
	        return listingRepository.countByHoteAndEnAttenteValidation(hote, enAttenteValidation);
	    }

	
}

