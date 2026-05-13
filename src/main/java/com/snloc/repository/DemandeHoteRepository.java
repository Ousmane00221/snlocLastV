package com.snloc.repository;

import com.snloc.entity.DemandeHote;
import com.snloc.entity.DemandeStatut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandeHoteRepository extends JpaRepository<DemandeHote, Long> {
    List<DemandeHote> findByStatutOrderByCreatedAtDesc(DemandeStatut statut);
    boolean existsByUser_IdAndStatut(Long userId, DemandeStatut statut);
}
