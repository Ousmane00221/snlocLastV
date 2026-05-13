package com.snloc.repository;

import com.snloc.entity.Booking;
import com.snloc.entity.Client;
import com.snloc.entity.StatutReservation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByClient(Client client);
    long countByStatut(StatutReservation statut);

    @Query("select count(b) from Booking b " +
           "where b.statut = :statut and b.dateDebut between :from and :to")
    long countByStatutBetween(@Param("statut") StatutReservation statut,
                              @Param("from") LocalDate from,
                              @Param("to") LocalDate to);

    Optional<Booking> findByTokenPaiement(String tokenPaiement);

    @Query("select b from Booking b where b.client = :client order by b.dateDebut desc")
    List<Booking> findByClientOrderByDateDebutDesc(@Param("client") Client client);

    List<Booking> findTop10ByClientOrderByDateDebutDesc(Client client);

    List<Booking> findByDateDebutBetweenOrderByDateDebutDesc(LocalDate from,
                                                             LocalDate to,
                                                             Pageable pageable);

    @Query("""
           select b.listing as listing, count(b) as nb
           from Booking b
           where b.dateDebut between :from and :to
           group by b.listing
           order by count(b) desc
           """)
    List<Object[]> topListingsByBookingsBetween(@Param("from") LocalDate from,
                                                @Param("to") LocalDate to,
                                                Pageable pageable);

    @Query("select coalesce(sum(b.montantTotal),0) from Booking b where b.statut = :statut")
    Double sumMontantByStatut(@Param("statut") StatutReservation statut);

    @Query("select coalesce(sum(b.montantTotal),0) from Booking b " +
           "where b.statut = :statut and b.dateDebut between :from and :to")
    Double sumMontantByStatutBetween(@Param("statut") StatutReservation statut,
                                     @Param("from") LocalDate from,
                                     @Param("to") LocalDate to);
    List<Booking> findByClient_User_IdOrderByDateDebutDesc(Long userId, Pageable pageable);

    long countByListing_Id(Long listingId);

    long countByListing_Hote_Id(Long hoteId);

    List<Booking> findByListing_Hote_IdOrderByDateDebutDesc(Long hoteId, Pageable pageable);
    Optional<Booking> findByRefCommand(String refCommand);


}
