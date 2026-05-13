package com.snloc.controller;

import com.snloc.entity.*;
import com.snloc.repository.UserRepository;
import com.snloc.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;

@Controller
@PreAuthorize("hasRole('HOTE')")
public class HoteDashboardController {

    @Autowired private BookingService bookingService;
    @Autowired private FavoriteService favoriteService;
    @Autowired private ReviewService reviewService;
    @Autowired private MessageService messageService;
    @Autowired private DocumentService documentService;

    @Autowired private ListingService listingService;
    @Autowired private HoteService hoteService;

    @Autowired private UserRepository userRepository;
    @Autowired private ClientService clientService;

    @GetMapping("/hote/dashboard")
    public String showHoteDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        Hote hote = hoteService.findByUser(user).orElseThrow();

        Client client = clientService.findByUser(user).orElse(null);

        long nbReservations = (client != null) ? bookingService.countByClient(client) : 0;
        long nbFavoris     = (client != null) ? favoriteService.countByClient(client) : 0;
        long nbAvis        = (client != null) ? reviewService.countByClient(client) : 0;
        long nbMessages    = (client != null) ? messageService.countByClient(client) : 0;
        long nbDocuments   = (client != null) ? documentService.countByClient(client) : 0;

        long nbLogements = listingService.countByHote(hote);
        long nbLogementsPublies = listingService.countByHoteAndPublie(hote, true);
        long nbLogementsAttente = listingService.countByHoteAndEnAttenteValidation(hote, true);

        List<Listing> mesLogements = Collections.emptyList();
        List<Booking> reservationsRecues = Collections.emptyList();

       

        model.addAttribute("user", user);
        model.addAttribute("hote", hote);
        model.addAttribute("client", client); 

        model.addAttribute("nbReservations", nbReservations);
        model.addAttribute("nbFavoris", nbFavoris);
        model.addAttribute("nbAvis", nbAvis);
        model.addAttribute("nbMessages", nbMessages);
        model.addAttribute("nbDocuments", nbDocuments);

        model.addAttribute("nbLogements", nbLogements);
        model.addAttribute("nbLogementsPublies", nbLogementsPublies);
        model.addAttribute("nbLogementsAttente", nbLogementsAttente);

        model.addAttribute("mesLogements", mesLogements);
        model.addAttribute("reservationsRecues", reservationsRecues);

        return "admin/hotes/dashboard";
    }
}
