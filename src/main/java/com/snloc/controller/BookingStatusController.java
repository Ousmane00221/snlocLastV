package com.snloc.controller;

import com.snloc.entity.Booking;
import com.snloc.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
public class BookingStatusController {

    @Autowired
    private BookingService bookingService;

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> status(
            @RequestParam(name = "ref", required = false) String ref,
            @RequestParam(name = "token", required = false) String token
    ) {
        Optional<Booking> opt = Optional.empty();

        if (token != null && !token.isBlank()) {
            opt = bookingService.findByToken(token);
        }
        if (opt.isEmpty() && ref != null && !ref.isBlank()) {
            opt = bookingService.findByRefCommand(ref);
        }

        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Booking booking = opt.get();
        return ResponseEntity.ok(Map.of("statut", booking.getStatut().name()));
    }
}
