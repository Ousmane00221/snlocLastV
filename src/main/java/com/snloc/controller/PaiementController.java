package com.snloc.controller;

import com.snloc.entity.Booking;
import com.snloc.entity.StatutReservation;
import com.snloc.service.BookingService;
import com.snloc.service.PayDunyaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Map;

@Controller
@RequestMapping("/paiement")
public class PaiementController {

    @Autowired private BookingService bookingService;
    @Autowired private PayDunyaService payDunyaService;

   
    @GetMapping("/checkout/{bookingId}")
    public String checkout(@PathVariable Long bookingId, RedirectAttributes ra) {
        Booking booking = bookingService.findById(bookingId).orElseThrow();

        if (booking.getStatut() == StatutReservation.CONFIRMEE) {
            ra.addFlashAttribute("success", "Cette réservation est déjà payée.");
            return "redirect:/bookings/details/" + bookingId;
        }
        if (booking.getStatut() == StatutReservation.ANNULEE) {
            ra.addFlashAttribute("error", "Réservation annulée — paiement indisponible.");
            return "redirect:/bookings/details/" + bookingId;
        }

        String successUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/bookings/success")
                .toUriString();

        int amount = (int) Math.round(booking.getMontantTotal());

        Map<String, String> result = payDunyaService.initierPaiementEtRetourneTokenEtUrl(
                "Booking SNLOC #" + booking.getId(),
                "Réservation de " + (booking.getListing() != null ? booking.getListing().getTitre() : "logement"),
                amount,
                successUrl  
        );

        String token = result != null ? result.get("token") : null;
        String url   = result != null ? result.get("url")   : null;

        if (token != null && url != null) {
            booking.setTokenPaiement(token);
            bookingService.save(booking);
            return "redirect:" + url;
        }

        ra.addFlashAttribute("error", "Impossible de lancer le paiement. Réessaie plus tard.");
        return "redirect:/bookings/details/" + bookingId;
    }
}
