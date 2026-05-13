package com.snloc.service;

import com.snloc.entity.Paiement;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PaiementService {
    List<Paiement> findAll();
    Optional<Paiement> findById(Long id);
    Paiement save(Paiement paiement);
    void deleteById(Long id);

    // Agrégats
    Double sumAllPaid();                            // somme des paiements PAYÉ
    Double sumPaidBetween(LocalDate from, LocalDate to); // somme entre deux dates (inclus)

    long count();
}
