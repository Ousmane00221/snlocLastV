package com.snloc.controller;

import com.snloc.entity.Client;
import com.snloc.entity.Favorite;
import com.snloc.entity.Listing;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.FavoriteService;
import com.snloc.service.ClientService;
import com.snloc.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ListingService listingService;
    @Autowired  private UserRepository userRepository;
    @GetMapping
    public String getAllFavorites(Model model) {
        List<Favorite> favorites = favoriteService.findAll();
        model.addAttribute("favorites", favorites);
        return "favorite/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("favorite", new Favorite());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "favorite/form";
    }

    @PostMapping("/save")
    public String saveFavorite(@ModelAttribute Favorite favorite) {
        favoriteService.save(favorite);
        return "redirect:/favorites";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Favorite favorite = favoriteService.findById(id).orElseThrow();
        model.addAttribute("favorite", favorite);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "favorite/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteFavorite(@PathVariable Long id) {
        favoriteService.deleteById(id);
        return "redirect:/favorites";
    }
    @PostMapping("/add")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CLIENT')")
    public String addFavorite(@RequestParam("listingId") Long listingId,
                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable (email)."));

        Client client = clientService.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Aucun profil client associé à cet utilisateur."));

        Listing listing = listingService.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Logement introuvable."));

        favoriteService.addFavorite(client, listing);
        return "redirect:/logements/" + listingId;
    }

    @PostMapping("/remove")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CLIENT')")
    public String removeFavorite(@RequestParam("listingId") Long listingId,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable (email)."));

        Client client = clientService.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Aucun profil client associé à cet utilisateur."));

        Listing listing = listingService.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Logement introuvable."));

        favoriteService.removeFavorite(client, listing);
        return "redirect:/logements/" + listingId;
    }

    @GetMapping("/me")
    public String mesFavoris(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();

        List<Favorite> favoris = favoriteService.findByClient(client); 
        model.addAttribute("favoris", favoris);
        model.addAttribute("client", client);
        return "favorite/my"; 
    }

}
