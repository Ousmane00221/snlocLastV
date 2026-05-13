package com.snloc.serviceImpl;

import com.snloc.entity.Booking;
import com.snloc.entity.Client;
import com.snloc.entity.StatutReservation;
import com.snloc.repository.BookingRepository;
import com.snloc.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    @Override
    public Booking save(Booking booking) {
        return bookingRepository.save(booking);
    }

    @Override
    public void deleteById(Long id) {
        bookingRepository.deleteById(id);
    }
    @Override
    public long countByClient(Client client) {
        return bookingRepository.countByClient(client);
    }
    @Override
    public void marquerPaiementReussi(String token) {
        Optional<Booking> optBooking = bookingRepository.findByTokenPaiement(token);
        if (optBooking.isPresent()) {
            Booking booking = optBooking.get();
            booking.setStatut(StatutReservation.CONFIRMEE);
            bookingRepository.save(booking);
            System.out.println("✅ Paiement confirmé pour la réservation ID : " + booking.getId());
        } else {
            System.err.println("❌ Aucun booking trouvé pour le token : " + token);
        }
    }

    @Override
    public Optional<Booking> findByToken(String tokenPaiement) {
        return bookingRepository.findByTokenPaiement(tokenPaiement);
    }

    @Override
    public List<Booking> findByClientOrderByDateDebutDesc(Client client) {
        if (client == null) return List.of();
        return bookingRepository.findByClientOrderByDateDebutDesc(client);
    }

    @Override
    public List<Booking> findTop10ByClientOrderByDateDebutDesc(Client client) {
        if (client == null) return List.of();
        return bookingRepository.findTop10ByClientOrderByDateDebutDesc(client);
    }


    @Override public long count() { return bookingRepository.count(); }
    @Override public long countByStatut(StatutReservation statut){ return bookingRepository.countByStatut(statut); }
    @Override public long countByStatutBetween(StatutReservation statut, LocalDate f, LocalDate t){
        return bookingRepository.countByStatutBetween(statut, f, t);
    }
    @Override
    public List<Booking> findRecent(LocalDate from, LocalDate to, int limit) {
        return bookingRepository.findByDateDebutBetweenOrderByDateDebutDesc(from, to, PageRequest.of(0, limit));
    }

    @Override public List<Object[]> topListingsByBookingsBetween(LocalDate f, LocalDate t, int limit){
        return bookingRepository.topListingsByBookingsBetween(f, t, org.springframework.data.domain.PageRequest.of(0, limit));
    }

    @Override public double sumMontantByStatut(StatutReservation statut){ return bookingRepository.sumMontantByStatut(statut); }

    @Override public Double sumMontantByStatutBetween(StatutReservation statut, LocalDate f, LocalDate t){
        return bookingRepository.sumMontantByStatutBetween(statut, f, t);
    }
    @Override
    public Optional<Booking> findByRefCommand(String refCommand) {
        return bookingRepository.findByRefCommand(refCommand);
    }

}
