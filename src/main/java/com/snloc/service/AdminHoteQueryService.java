package com.snloc.service;

import com.snloc.entity.*;
import java.util.List;

public interface AdminHoteQueryService {
    // Dashboard counts
    long countDemandesEnAttente();
    long countDemandesApprouvees();
    long countDemandesRefusees();
    long countHotesActifs();

    // Demandes
    List<DemandeHote> findDemandes(String statut /* EN_ATTENTE/APPROUVEE/REFUSEE/TOUS */, String q);

    // Hôtes
    List<Hote> findHotes(String q);
}
