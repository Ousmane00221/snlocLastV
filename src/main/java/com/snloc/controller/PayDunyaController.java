package com.snloc.controller;

import com.snloc.entity.Booking;
import com.snloc.entity.StatutReservation;
import com.snloc.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/paydunya")
@PreAuthorize("hasRole('ADMIN')")

public class PayDunyaController {

    @Autowired
    private BookingService bookingService;

    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> callback(@RequestParam Map<String, String> formData) {
        System.out.println("Callback reçu (form-urlencoded) : " + formData);

        try {
            String token = formData.getOrDefault("data[invoice][token]", "").trim();
            String statut = formData.getOrDefault("data[status]", "").trim().toLowerCase();
            String code = formData.getOrDefault("data[response_code]", "").trim();

            if (token.isEmpty()) {
                return ResponseEntity.badRequest().body("Token manquant");
            }

            Optional<Booking> bookingOpt = bookingService.findByToken(token);
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Réservation introuvable");
            }

            Booking booking = bookingOpt.get();

            switch (statut) {
                case "completed":
                    if ("00".equals(code)) {
                        booking.setStatut(StatutReservation.CONFIRMEE);
                        System.out.println("Réservation confirmée : " + booking.getId());
                    }
                    break;
                case "canceled":
                    booking.setStatut(StatutReservation.ANNULEE);
                    System.out.println("Réservation annulée : " + booking.getId());
                    break;
                default:
                    System.out.println("Statut non géré : " + statut + " pour " + booking.getId());
                    break;
            }

            bookingService.save(booking);
            return ResponseEntity.ok("Callback traité avec succès");

        } catch (Exception e) {
            System.err.println("❌ Erreur callback PayDunya : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur traitement callback");
        }
    }


}
