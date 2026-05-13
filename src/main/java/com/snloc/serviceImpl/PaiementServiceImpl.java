package com.snloc.serviceImpl;

import com.snloc.entity.Paiement;
import com.snloc.repository.PaiementRepository;
import com.snloc.service.PaiementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PaiementServiceImpl implements PaiementService {

    private final PaiementRepository paiementRepository;

    public PaiementServiceImpl(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Paiement> findAll() {
        return paiementRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Paiement> findById(Long id) {
        return paiementRepository.findById(id);
    }

    @Override
    public Paiement save(Paiement paiement) {
        return paiementRepository.save(paiement);
    }

    @Override
    public void deleteById(Long id) {
        paiementRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Double sumAllPaid() {
        Double v = paiementRepository.sumAllPaid();
        return v != null ? v : 0d;
    }

    @Override
    @Transactional(readOnly = true)
    public Double sumPaidBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) return 0d;
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end   = to.atTime(23, 59, 59);
        Double v = paiementRepository.sumPaidBetween(start, end);
        return v != null ? v : 0d;
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return paiementRepository.count();
    }
}
