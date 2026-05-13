package com.snloc.service;

import com.snloc.entity.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface DemandeHoteService {
    DemandeHote creerDemande(User user, DemandeHote payload,
                             MultipartFile cniRecto, MultipartFile cniVerso, MultipartFile selfie);
    List<DemandeHote> lister(DemandeStatut statut);
    DemandeHote findById(Long id);

    void approuver(Long demandeId, User admin, String commentaire);
    void refuser(Long demandeId, User admin, String motif);
}
