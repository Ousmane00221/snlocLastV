package com.snloc.controller;

import com.snloc.entity.Booking;
import com.snloc.entity.Client;
import com.snloc.entity.Listing;
import com.snloc.entity.StatutReservation;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.BookingService;
import com.snloc.service.ClientService;
import com.snloc.service.ListingService;
import com.snloc.dto.PayTechRequestPaymentResponse;
import com.snloc.service.PayTechService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ListingService listingService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String getAllBookings(Model model) {
        List<Booking> bookings = bookingService.findAll();
        model.addAttribute("bookings", bookings);
        return "booking/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("booking", new Booking());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "booking/form";
    }

    @PostMapping("/save")
    public String saveBooking(@ModelAttribute Booking booking) {
        bookingService.save(booking);
        return "redirect:/bookings";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Booking booking = bookingService.findById(id).orElseThrow();
        model.addAttribute("booking", booking);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "booking/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteBooking(@PathVariable Long id) {
        bookingService.deleteById(id);
        return "redirect:/bookings";
    }


    @Autowired
    private PayTechService payTechService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/reserver/{listingId}")
    public String reserver(
            @PathVariable Long listingId,
            @RequestParam String dateDebut,
            @RequestParam String dateFin,
            @RequestParam int nbPersonnes,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        Listing listing = listingService.findById(listingId).orElseThrow();

        if (listing.getDateDebutDisponibilite() == null || listing.getDateFinDisponibilite() == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Ce logement n’a pas de période de disponibilité configurée. Merci de contacter l’hôte.");
            return "redirect:/logements/" + listingId;
        }

        if (dateDebut == null || dateDebut.isBlank() || dateFin == null || dateFin.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Veuillez renseigner la date d'arrivée et la date de départ.");
            return "redirect:/logements/" + listingId;
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();

        LocalDate debut, fin;
        try {
            debut = LocalDate.parse(dateDebut);
            fin = LocalDate.parse(dateFin);
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute("error", "Format de date invalide.");
            return "redirect:/logements/" + listingId;
        }

        if (!debut.isBefore(fin)) {
            redirectAttributes.addFlashAttribute("error", "La date d'arrivée doit être avant la date de départ.");
            return "redirect:/logements/" + listingId;
        }

        if (debut.isBefore(listing.getDateDebutDisponibilite()) || fin.isAfter(listing.getDateFinDisponibilite())) {
            redirectAttributes.addFlashAttribute("error", "Les dates choisies ne sont pas disponibles.");
            return "redirect:/logements/" + listingId;
        }

        if (nbPersonnes <= 0) {
            redirectAttributes.addFlashAttribute("error", "Nombre de personnes invalide.");
            return "redirect:/logements/" + listingId;
        }
        if (nbPersonnes > listing.getCapacite()) {
            redirectAttributes.addFlashAttribute("error", "Ce logement ne peut pas accueillir autant de personnes.");
            return "redirect:/logements/" + listingId;
        }

        long nuits = ChronoUnit.DAYS.between(debut, fin);
        if (nuits <= 0) {
            redirectAttributes.addFlashAttribute("error", "Durée du séjour invalide.");
            return "redirect:/logements/" + listingId;
        }

        Booking booking = new Booking();
        booking.setListing(listing);
        booking.setClient(client);
        booking.setDateDebut(debut);
        booking.setDateFin(fin);
        booking.setMontantTotal(listing.getPrixParNuit() * nuits);
        booking.setStatut(StatutReservation.EN_ATTENTE);

        bookingService.save(booking);

        String refCommand = "BOOKING_" + booking.getId() + "_" + System.currentTimeMillis();
        booking.setRefCommand(refCommand);
        bookingService.save(booking);

        String baseUrl = "https://www.universejour.com";
        String ipnUrl = baseUrl + "/api/paytech/ipn";
        String successUrl = baseUrl + "/bookings/success?ref=" + refCommand;
        String cancelUrl  = baseUrl + "/bookings/cancel?ref=" + refCommand;
        try {
        	PayTechRequestPaymentResponse resp = payTechService.requestPayment(Map.of(
        		    "item_name", "Booking UniverSejour",
        		    "item_price", String.valueOf((int) booking.getMontantTotal()),
        		    "currency", "XOF",
        		    "ref_command", refCommand,
        		    "command_name", "Réservation de " + listing.getTitre(),
        		    "ipn_url", ipnUrl,
        		    "success_url", successUrl,
        		    "cancel_url", cancelUrl,
        		    "env", "prod"
        		));


System.out.println("PAYTECH RESP => success=" + (resp != null ? resp.getSuccess() : "null")
        + " token=" + (resp != null ? resp.getToken() : "null")
        + " redirectUrl=" + (resp != null ? resp.getRedirectUrl() : "null")
        + " message=" + (resp != null ? resp.getMessage() : "null"));
redirectAttributes.addFlashAttribute("error",
        "PayTech refusé: " + (resp != null ? resp.getMessage() : "aucune réponse"));
        if (resp != null && resp.getSuccess() == 1 && resp.getToken() != null && resp.getRedirectUrl() != null) {
            booking.setTokenPaiement(resp.getToken());
            bookingService.save(booking);
            return "redirect:" + resp.getRedirectUrl();
        }
        } catch (Exception ex) {
            ex.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Erreur PayTech (appel API): " + ex.getMessage());
            return "redirect:/logements/" + listingId;
        }
    
        return "redirect:/logements/" + listingId;

    }

    
    @GetMapping("/details/{id}")
    public String details(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails userDetails,
                          Model model,
                          RedirectAttributes ra) {
        Booking booking = bookingService.findById(id).orElseThrow();

       
        long nuits = 0;
        if (booking.getDateDebut() != null && booking.getDateFin() != null) {
            nuits = ChronoUnit.DAYS.between(booking.getDateDebut(), booking.getDateFin());
        }

        model.addAttribute("booking", booking);
        model.addAttribute("listing", booking.getListing());
        model.addAttribute("nuits", nuits);
        model.addAttribute("prixParNuit", booking.getListing() != null ? booking.getListing().getPrixParNuit() : 0d);
        model.addAttribute("montantTotal", booking.getMontantTotal());
        return "booking/details";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails userDetails,
                          RedirectAttributes ra) {
        Booking booking = bookingService.findById(id).orElseThrow();

        if (booking.getStatut() != StatutReservation.EN_ATTENTE) {
            ra.addFlashAttribute("error", "Impossible d’annuler: statut actuel " + booking.getStatut());
            return "redirect:/bookings/details/" + id;
        }
        if (booking.getDateDebut() == null) {
            ra.addFlashAttribute("error", "Date de début manquante.");
            return "redirect:/bookings/details/" + id;
        }

        var today = java.time.LocalDate.now();
        var limit = booking.getDateDebut().minusDays(2); 

        if (today.isAfter(limit)) {
            ra.addFlashAttribute("error", "Annulation impossible : autorisée jusqu’à 2 jours avant l’arrivée.");
            return "redirect:/bookings/details/" + id;
        }

        booking.setStatut(StatutReservation.ANNULEE);
        bookingService.save(booking);
        ra.addFlashAttribute("success", "Réservation annulée.");
        return "redirect:/bookings/details/" + id;
    }


    @PostMapping("/reserver-durable/{listingId}")
    public String reserverDurable(
            @PathVariable Long listingId,
            @RequestParam String dateDebut,
            @RequestParam int duree,
            @RequestParam(required = false) String message,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        Listing listing = listingService.findById(listingId).orElseThrow();

        LocalDate debut;
        try {
            debut = LocalDate.parse(dateDebut);
        } catch (DateTimeParseException e) {
            redirectAttributes.addFlashAttribute("error", "Date invalide.");
            return "redirect:/logements/" + listingId;
        }

        if (duree <= 0) {
            redirectAttributes.addFlashAttribute("error", "La durée du séjour doit être supérieure à 0.");
            return "redirect:/logements/" + listingId;
        }

        LocalDate fin = debut.plusDays(duree);

        if (debut.isBefore(listing.getDateDebutDisponibilite()) || fin.isAfter(listing.getDateFinDisponibilite())) {
            redirectAttributes.addFlashAttribute("error", "Les dates sont hors de la période de disponibilité.");
            return "redirect:/logements/" + listingId;
        }


        redirectAttributes.addFlashAttribute("success", "Demande de location durable soumise !");
        return "redirect:/logements/" + listingId;
    }

    @GetMapping("/success")
    public String paiementSuccess(@RequestParam(name="ref", required=false) String ref,
                                  @RequestParam(name="token", required=false) String token,
                                  Model model) {

        return "booking/confirmation";
    }

    @GetMapping("/cancel")
    public String paiementAnnule(@RequestParam(name="ref", required=false) String ref,
                                 @RequestParam(name="token", required=false) String token,
                                 Model model) {
        return "booking/confirmation";
    }


    @GetMapping("/mes-reservations")
    public String mesReservations(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();

        List<Booking> bookings = bookingService.findByClientOrderByDateDebutDesc(client); 
        model.addAttribute("bookings", bookings);
        model.addAttribute("client", client);
        return "booking/my"; 
    }

}
