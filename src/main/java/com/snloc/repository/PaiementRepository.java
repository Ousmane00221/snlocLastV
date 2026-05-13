package com.snloc.repository;

import com.snloc.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // <-- JPA !
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    @Query("select coalesce(sum(p.montant), 0) " +
           "from Paiement p " +
           "where upper(p.statut) like 'PAY%'")
    Double sumAllPaid();

    @Query("select coalesce(sum(p.montant), 0) " +
           "from Paiement p " +
           "where upper(p.statut) like 'PAY%' " +
           "and p.datePaiement between :from and :to")
    Double sumPaidBetween(@Param("from") LocalDateTime from,
                          @Param("to")   LocalDateTime to);
}
