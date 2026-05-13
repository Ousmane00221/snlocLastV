package com.snloc.service;

import com.snloc.entity.Booking;
import com.snloc.entity.Client;
import com.snloc.entity.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    List<Booking> findAll();
    Optional<Booking> findById(Long id);
    Booking save(Booking booking);
    void deleteById(Long id);long countByClient(Client client);
	void marquerPaiementReussi(String token);
	Optional<Booking> findByToken(String tokenPaiement);

    List<Booking> findByClientOrderByDateDebutDesc(Client client);

    List<Booking> findTop10ByClientOrderByDateDebutDesc(Client client);
    long count();
    long countByStatut(StatutReservation statut);
    long countByStatutBetween(StatutReservation statut, LocalDate from, LocalDate to);

    List<Booking> findRecent(LocalDate from, LocalDate to, int limit);

    // Top N listings par nb de bookings dans [from, to]
    List<Object[]> topListingsByBookingsBetween(LocalDate from, LocalDate to, int limit);

    double sumMontantByStatut(StatutReservation statut);
    Double sumMontantByStatutBetween(StatutReservation statut, LocalDate from, LocalDate to);

    Optional<Booking> findByRefCommand(String refCommand);
}
