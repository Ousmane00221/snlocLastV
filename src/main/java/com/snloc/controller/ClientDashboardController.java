package com.snloc.controller;

import com.snloc.entity.Client;
import com.snloc.entity.Booking;
import com.snloc.entity.Favorite;
import com.snloc.entity.Review;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;

@Controller
public class ClientDashboardController {

    @Autowired private BookingService bookingService;
    @Autowired private FavoriteService favoriteService;
    @Autowired private ReviewService reviewService;
    @Autowired private MessageService messageService;
    @Autowired private DocumentService documentService;
    @Autowired private ClientService clientService;
    @Autowired private UserRepository userRepository;

    @GetMapping("/client/dashboard")
    public String showClientDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();

        long nbReservations = bookingService.countByClient(client);
        long nbFavoris     = favoriteService.countByClient(client);
        long nbAvis        = reviewService.countByClient(client);
        long nbMessages    = messageService.countByClient(client);
        long nbDocuments   = documentService.countByClient(client);

        List<Booking> bookings     = Collections.emptyList();
        List<Favorite> favoris     = Collections.emptyList();
        List<Review> reviews       = Collections.emptyList();
        Double totalPaye           = 0d;
       

        model.addAttribute("client", client);
        model.addAttribute("nbReservations", nbReservations);
        model.addAttribute("nbFavoris", nbFavoris);
        model.addAttribute("nbAvis", nbAvis);
        model.addAttribute("nbMessages", nbMessages);
        model.addAttribute("nbDocuments", nbDocuments);

        model.addAttribute("bookings", bookings);
        model.addAttribute("favoris", favoris);
        model.addAttribute("reviews", reviews);
        model.addAttribute("totalPaye", totalPaye);

        return "client/dashboard";
    }
}
