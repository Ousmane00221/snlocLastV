package com.snloc.controller;

import com.snloc.entity.Booking;
import com.snloc.entity.StatutReservation;
import com.snloc.service.BookingService;
import com.snloc.service.PayTechService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/paytech")
public class PayTechController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PayTechService payTechService;

    @Value("${paytech.api-key}")
    private String apiKey;

    @Value("${paytech.api-secret}")
    private String apiSecret;

   
    @PostMapping(value = "/ipn", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<String> ipn(
            @RequestParam(name = "type_event", required = false) String typeEvent,
            @RequestParam(name = "token", required = false) String token,
            @RequestParam(name = "ref_command", required = false) String refCommand,
            @RequestParam(name = "api_key_sha256", required = false) String apiKeySha,
            @RequestParam(name = "api_secret_sha256", required = false) String apiSecretSha
    ) {
        if (typeEvent == null || typeEvent.isBlank()) return ResponseEntity.badRequest().body("type_event manquant");
        if ((token == null || token.isBlank()) && (refCommand == null || refCommand.isBlank()))
            return ResponseEntity.badRequest().body("token/ref_command manquant");

        String expectedKeyHash = payTechService.sha256Hex(apiKey);
        String expectedSecretHash = payTechService.sha256Hex(apiSecret);

        if (apiKeySha == null || apiSecretSha == null ||
                !expectedKeyHash.equalsIgnoreCase(apiKeySha) ||
                !expectedSecretHash.equalsIgnoreCase(apiSecretSha)) {
            return ResponseEntity.status(403).body("IPN non authentique");
        }

        Optional<Booking> opt = Optional.empty();
        if (token != null && !token.isBlank()) opt = bookingService.findByToken(token);
        if (opt.isEmpty() && refCommand != null && !refCommand.isBlank()) opt = bookingService.findByRefCommand(refCommand);

        if (opt.isEmpty()) return ResponseEntity.status(404).body("Booking introuvable");

        Booking booking = opt.get();

        if ("sale_complete".equalsIgnoreCase(typeEvent)) {
            booking.setStatut(StatutReservation.CONFIRMEE);
        } else if ("sale_canceled".equalsIgnoreCase(typeEvent)) {
            booking.setStatut(StatutReservation.ANNULEE);
        } else {
            return ResponseEntity.ok("Event ignoré");
        }

        if (token != null && !token.isBlank()) booking.setTokenPaiement(token);

        bookingService.save(booking);
        return ResponseEntity.ok("OK");
    }
}
