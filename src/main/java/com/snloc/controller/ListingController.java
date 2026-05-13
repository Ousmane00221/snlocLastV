package com.snloc.controller;

import com.snloc.entity.Hote;
import com.snloc.entity.Image;
import com.snloc.entity.Listing;
import com.snloc.repository.ImageRepository;
import com.snloc.service.HoteService;
import com.snloc.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/logements")
public class ListingController {

    @Autowired private ListingService listingService;
    @Autowired private HoteService hoteService;
    @Autowired private ImageRepository imageRepository;
    @GetMapping
    public String getAllListings(Model model) {
        model.addAttribute("listings", listingService.findAll());
        return "listing/list";
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/nouveau")
    public String showCreateForm(Model model) {
        model.addAttribute("listing", new Listing());
        model.addAttribute("hotes", hoteService.findAll());
        return "listing/form";
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/enregistrer")
    public String saveListing(@ModelAttribute("listing") Listing listing,
                              BindingResult br,
                              @RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
                              Model model) {

        if (listing.getHote() == null || listing.getHote().getId() == null) {
            br.rejectValue("hote", "NotNull", "Veuillez sélectionner un hôte.");
        }

        if (br.hasErrors()) {
            model.addAttribute("hotes", hoteService.findAll());
            return "listing/form";
        }

        Hote hote = hoteService.findById(listing.getHote().getId())
                .orElseThrow(() -> new IllegalArgumentException("Hôte introuvable"));
        listing.setHote(hote);

        listingService.save(listing, imageFiles);

        return "redirect:/logements";
    }

    @GetMapping("/modifier/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public String showEditForm(@PathVariable Long id, Model model) {
        Listing listing = listingService.findById(id).orElseThrow();
        model.addAttribute("listing", listing);
        model.addAttribute("hotes", hoteService.findAll());
        return "listing/form";
    }

    @GetMapping("/supprimer/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteListing(@PathVariable Long id) {
        listingService.deleteById(id);
        return "redirect:/logements"; 
    }

    @GetMapping("/{id}")
    public String afficherDetailsListing(@PathVariable Long id, Model model) {
        Listing listing = listingService.findById(id).orElse(null);
        if (listing == null) return "redirect:/";
        model.addAttribute("listing", listing);
        return "listing/details";
    }

    @GetMapping("/search")
    public String searchListings(@RequestParam(required = false) String lieu,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateArrivee,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDepart,
                                 @RequestParam(required = false) Integer voyageurs,
                                 Model model) {

        List<Listing> listings = listingService.searchListings(lieu, dateArrivee, dateDepart, voyageurs);
        model.addAttribute("lieu", lieu);
        model.addAttribute("dateArrivee", dateArrivee);
        model.addAttribute("dateDepart", dateDepart);
        model.addAttribute("voyageurs", voyageurs);
        model.addAttribute("listings", listings);
        return "listing/results";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/supprimer-image/{imageId}")
    public String supprimerImage(@PathVariable Long imageId) {
        Image image = imageRepository.findById(imageId).orElseThrow();
        Long listingId = image.getListing().getId();
        imageRepository.delete(image);
        return "redirect:/logements/modifier/" + listingId;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{listingId}/image/{imageId}/supprimer")
    public String supprimerImage2(@PathVariable Long listingId,
                                  @PathVariable Long imageId) {
        imageRepository.deleteById(imageId);
        return "redirect:/logements/modifier/" + listingId;
    }

}
