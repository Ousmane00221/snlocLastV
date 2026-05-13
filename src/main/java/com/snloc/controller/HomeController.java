package com.snloc.controller;

import com.snloc.entity.Client;
import com.snloc.entity.Experience;
import com.snloc.entity.Favorite;
import com.snloc.entity.Listing;

import com.snloc.repository.UserRepository;
import com.snloc.service.ClientService;
import com.snloc.service.ExperienceService;
import com.snloc.service.FavoriteService;
import com.snloc.service.ListingService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.Optional;


@Controller
public class HomeController {

    @Autowired
    private ListingService listingService;
    @Autowired
    private ExperienceService experienceService;
    @Autowired
    private ClientService clientService;
    @Autowired
    private com.snloc.service.EmailService emailService;
    @Autowired
    private UserRepository userRepository; 
    @Autowired
    private FavoriteService favoriteService;
    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {

        List<Listing> allListings = listingService.findAll();
        List<Listing> durableListings = listingService.findByDurable(true);
        List<Experience> topExperiences = experienceService.getAll()
                .stream().limit(2).toList();

        model.addAttribute("favorisListingIds", java.util.Collections.emptySet());

        if (userDetails != null) {
            userRepository.findByEmail(userDetails.getUsername()).ifPresent(user -> {
                boolean isClient = userDetails.getAuthorities().stream()
                        .anyMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()));

                if (isClient) {
                    clientService.findByUser(user).ifPresent(client -> {
                        List<Favorite> favorites = favoriteService.findByClient(client);
                        java.util.Set<Long> favorisListingIds = favorites.stream()
                                .map(fav -> fav.getListing().getId())
                                .collect(java.util.stream.Collectors.toSet());
                        model.addAttribute("favorisListingIds", favorisListingIds);
                    });
                }
            });
        }

        model.addAttribute("listings", allListings);       
        model.addAttribute("durables", durableListings); 
        model.addAttribute("experiences", topExperiences);

        return "home";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("titre", "Contactez le service UniverSejour");
        return "contact"; 
    }
    @PostMapping("/contact/user-nonconnecte")
    public String contactAdminnon(@RequestParam String nomcomplet,@RequestParam String email,
                               @RequestParam String message, RedirectAttributes redirectAttributes,
                               Principal principal) {
    	String sujet="Prise de contact client";
        Optional<Client> client = clientService.findByUserEmail(email);
        if(client.isEmpty()) {
        	 String body = "Message de : " + nomcomplet +
                     "\nEmail : " +email +
                     "\n\n" + message+
                     "\n L'utilisateur n'a pas encore de compte sur le systeme";
       
       emailService.sendEmail("contact@universejour.com", sujet, body);
       redirectAttributes.addFlashAttribute("message", "Message envoyé avec succès");
       return "redirect:/contact";
        }
        

        String body = "Message de : " + client.get().getNom() + " " + client.get().getPrenom() +
                      "\nEmail : " + client.get().getUser().getEmail() +
                      "\n\n" + message;
        
        emailService.sendEmail("contact@universejour.com", sujet, body);
        redirectAttributes.addFlashAttribute("message", "Message envoyé avec succès");
        return "redirect:/contact";
    }
    @GetMapping("/cgu")
    public String cgu() {
        return "cgu";
    }
}
