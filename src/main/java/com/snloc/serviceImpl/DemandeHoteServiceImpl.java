package com.snloc.serviceImpl;

import com.snloc.entity.*;
import com.snloc.repository.DemandeHoteRepository;
import com.snloc.repository.HoteRepository;
import com.snloc.repository.UserRepository;
import com.snloc.service.CloudinaryService;
import com.snloc.service.DemandeHoteService;
import com.snloc.service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemandeHoteServiceImpl implements DemandeHoteService {

	  private final DemandeHoteRepository demandeRepo;
	    private final HoteRepository hoteRepo;
	    private final UserRepository userRepo;
	    private final EmailService emailService;
	    private final CloudinaryService cloudinaryService;

	    public DemandeHoteServiceImpl(DemandeHoteRepository demandeRepo,
	                                  HoteRepository hoteRepo,
	                                  UserRepository userRepo,
	                                  EmailService emailService,
	                                  CloudinaryService cloudinaryService) {
	        this.demandeRepo = demandeRepo;
	        this.hoteRepo = hoteRepo;
	        this.userRepo = userRepo;
	        this.emailService = emailService;
	        this.cloudinaryService = cloudinaryService;
	    }

	    @Override
	    @Transactional
	    public DemandeHote creerDemande(User user, DemandeHote payload,
	                                    MultipartFile cniRecto, MultipartFile cniVerso, MultipartFile selfie) {

	        if (demandeRepo.existsByUser_IdAndStatut(user.getId(), DemandeStatut.EN_ATTENTE)) {
	            throw new IllegalStateException("Une demande est déjà en attente de validation.");
	        }

	        if (cniRecto != null && !cniRecto.isEmpty()) {
	            payload.setCniRectoUrl(cloudinaryService.upload(cniRecto));
	        }
	        if (cniVerso != null && !cniVerso.isEmpty()) {
	            payload.setCniVersoUrl(cloudinaryService.upload(cniVerso));
	        }
	        if (selfie != null && !selfie.isEmpty()) {
	            payload.setSelfieAvecCniUrl(cloudinaryService.upload(selfie));
	        }

	        payload.setUser(user);
	        payload.setStatut(DemandeStatut.EN_ATTENTE);
	        payload.setCreatedAt(java.time.LocalDateTime.now());

	        DemandeHote saved = demandeRepo.save(payload);

	        try {
	         
	            emailService.sendEmail("contact@tekinfini.com","Nouvelle demande d’hôte",  "Nouvelle demande soumise par " + user.getEmail() + " (ID #" + saved.getId() + ")");
	        } catch (Exception ignored) {}

	        return saved;
	    }

    @Override
    public List<DemandeHote> lister(DemandeStatut statut) {
        return demandeRepo.findByStatutOrderByCreatedAtDesc(statut);
    }

    @Override
    public DemandeHote findById(Long id) {
        return demandeRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));
    }

    @Override
    @Transactional
    public void approuver(Long demandeId, User admin, String commentaire) {
        DemandeHote d = findById(demandeId);
        d.setStatut(DemandeStatut.APPROUVEE);
        d.setReviewedAt(LocalDateTime.now());
        d.setReviewedBy(admin);
        d.setCommentaireAdmin(commentaire);
        demandeRepo.save(d);
        if (hoteRepo.findFirstByUserOrderByIdDesc(d.getUser()).isEmpty()) {

        Hote h = new Hote();
        h.setUser(d.getUser());
        h.setNom(d.getNom());
        h.setPrenom(d.getPrenom());
        h.setTelephone(d.getTelephone());
        h.setPhotoUrl(d.getSelfieAvecCniUrl());
        h.setDateInscription(LocalDate.now());
        hoteRepo.save(h);
        }
        User u = d.getUser();
        u.setRole(Role.HOTE.name());
        userRepo.save(u);

        // Notif email
        try {
            emailService.sendEmail(u.getEmail(), "Votre demande hôte est approuvée",
                    "Félicitations ! Votre demande pour devenir hôte a été approuvée. Vous pouvez maintenant publier vos logements.");
        } catch (Exception ignored) {}
    }

    @Override
    @Transactional
    public void refuser(Long demandeId, User admin, String motif) {
        DemandeHote d = findById(demandeId);
        d.setStatut(DemandeStatut.REFUSEE);
        d.setReviewedAt(LocalDateTime.now());
        d.setReviewedBy(admin);
        d.setCommentaireAdmin(motif);
        demandeRepo.save(d);

        // Nettoyage Cloudinary (optionnel)
        cloudinaryService.delete(cloudinaryService.extractPublicId(d.getCniRectoUrl()));
        cloudinaryService.delete(cloudinaryService.extractPublicId(d.getCniVersoUrl()));
        cloudinaryService.delete(cloudinaryService.extractPublicId(d.getSelfieAvecCniUrl()));

        emailService.sendEmail(d.getUser().getEmail(),
                "Votre demande hôte a été refusée",
                "Motif : " + (motif != null ? motif : "non précisé"));
    }

}
