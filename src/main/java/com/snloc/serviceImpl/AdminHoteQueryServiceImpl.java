package com.snloc.serviceImpl;

import com.snloc.entity.*;
import com.snloc.repository.*;
import com.snloc.service.AdminHoteQueryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminHoteQueryServiceImpl implements AdminHoteQueryService {

    private final DemandeHoteRepository demandeRepo;
    private final HoteRepository hoteRepo;

    public AdminHoteQueryServiceImpl(DemandeHoteRepository demandeRepo, HoteRepository hoteRepo) {
        this.demandeRepo = demandeRepo; this.hoteRepo = hoteRepo;
    }

    @Override public long countDemandesEnAttente() { return demandeRepo.findByStatutOrderByCreatedAtDesc(DemandeStatut.EN_ATTENTE).size(); }
    @Override public long countDemandesApprouvees() { return demandeRepo.findByStatutOrderByCreatedAtDesc(DemandeStatut.APPROUVEE).size(); }
    @Override public long countDemandesRefusees() { return demandeRepo.findByStatutOrderByCreatedAtDesc(DemandeStatut.REFUSEE).size(); }
    @Override public long countHotesActifs() { return hoteRepo.count(); }

    @Override
    public List<DemandeHote> findDemandes(String statut, String q) {
        List<DemandeHote> demandes =
            "TOUS".equalsIgnoreCase(statut) ? demandeRepo.findAll()
            : demandeRepo.findByStatutOrderByCreatedAtDesc(DemandeStatut.valueOf(statut));

        if (q != null && !q.isBlank()) {
            final String s = q.toLowerCase();
            demandes = demandes.stream().filter(d ->
                (d.getUser()!=null && d.getUser().getEmail()!=null && d.getUser().getEmail().toLowerCase().contains(s)) ||
                (d.getNom()!=null && d.getNom().toLowerCase().contains(s)) ||
                (d.getPrenom()!=null && d.getPrenom().toLowerCase().contains(s)) ||
                (d.getTelephone()!=null && d.getTelephone().toLowerCase().contains(s)) ||
                (d.getVille()!=null && d.getVille().toLowerCase().contains(s))
            ).toList();
        }
        return demandes;
    }

    @Override
    public List<Hote> findHotes(String q) {
        List<Hote> hotes = hoteRepo.findAll();
        if (q != null && !q.isBlank()) {
            final String s = q.toLowerCase();
            hotes = hotes.stream().filter(h ->
                (h.getNom()!=null && h.getNom().toLowerCase().contains(s)) ||
                (h.getPrenom()!=null && h.getPrenom().toLowerCase().contains(s)) ||
                (h.getTelephone()!=null && h.getTelephone().toLowerCase().contains(s)) ||
                (h.getUser()!=null && h.getUser().getEmail()!=null && h.getUser().getEmail().toLowerCase().contains(s))
            ).toList();
        }
        return hotes;
    }
}
