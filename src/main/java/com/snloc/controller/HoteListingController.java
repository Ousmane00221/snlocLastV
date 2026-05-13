package com.snloc.controller;

import com.snloc.entity.Adresse;
import com.snloc.entity.Hote;
import com.snloc.entity.Image;
import com.snloc.entity.Listing;
import com.snloc.entity.User;
import com.snloc.repository.ImageRepository;
import com.snloc.repository.UserRepository;
import com.snloc.service.HoteService;
import com.snloc.service.ListingService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hote/logements")
@PreAuthorize("hasRole('HOTE')")
public class HoteListingController {

    private final ListingService listingService;
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;
    private final HoteService hoteService;

    public HoteListingController(ListingService listingService,
                                 ImageRepository imageRepository,
                                 UserRepository userRepository, HoteService hoteService) {
        this.listingService = listingService;
        this.imageRepository = imageRepository;
        this.userRepository = userRepository;
        this.hoteService= hoteService;
    }

    @GetMapping
    public String mesLogements(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = currentUserId(userDetails);
        model.addAttribute("listings", listingService.findAllByHoteUserId(userId));
        return "hote/listing/list";
    }

    @GetMapping("/nouveau")
    public String formCreate(Model model) {
        Listing listing = new Listing();
        if (listing.getAdresse() == null) {
            listing.setAdresse(new Adresse());
        }
        model.addAttribute("listing", listing);
        return "hote/listing/form";
    }


    @PostMapping("/enregistrer")
    public String create(@ModelAttribute("listing") Listing listing,
                         @RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        Hote hote = hoteService.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil hôte introuvable."));

        listing.setHote(hote);

        listing.setPublie(false);
        listing.setEnAttenteValidation(true);

        listingService.save(listing, imageFiles);

        ra.addFlashAttribute("success", "Logement enregistré. En attente de validation admin.");
        return "redirect:/hote/logements";
    }


    @GetMapping("/modifier/{id}")
    public String formEdit(@PathVariable Long id,
                           Model model,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes ra) {
        Long userId = currentUserId(userDetails);
        try {
            Listing listing = listingService.getOwnedListingOrThrow(id, userId);
            model.addAttribute("listing", listing);
            return "hote/listing/form";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/hote/logements";
        }
    }

    @PostMapping("/modifier/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("listing") Listing form,
                         @RequestParam(value = "imageFiles", required = false) MultipartFile[] imageFiles,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {
        Long userId = currentUserId(userDetails);
        try {
            listingService.updateByHote(id, form, userId, imageFiles);
            ra.addFlashAttribute("success", "Modifications enregistrées. En attente de validation admin.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/hote/logements";
    }

    @PostMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {
        Long userId = currentUserId(userDetails);
        try {
            Listing owned = listingService.getOwnedListingOrThrow(id, userId);
            listingService.deleteById(owned.getId());
            ra.addFlashAttribute("success", "Logement supprimé.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/hote/logements";
    }

    @PostMapping("/{listingId}/image/{imageId}/supprimer")
    public String supprimerImage(@PathVariable Long listingId,
                                 @PathVariable Long imageId,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes ra) {

        Long userId = currentUserId(userDetails);

        Listing owned = listingService.getOwnedListingOrThrow(listingId, userId);

        Image img = imageRepository.findById(imageId)
                .orElseThrow(() -> new IllegalArgumentException("Image introuvable."));

        if (img.getListing() == null || !img.getListing().getId().equals(owned.getId())) {
            ra.addFlashAttribute("error", "Action non autorisée.");
            return "redirect:/hote/logements/modifier/" + listingId;
        }

        imageRepository.delete(img);

        owned.setPublie(false);
        owned.setEnAttenteValidation(true);

        listingService.save(owned, null);

        ra.addFlashAttribute("success", "Image supprimée. En attente de validation admin.");
        return "redirect:/hote/logements/modifier/" + listingId;
    }

    private Long currentUserId(UserDetails userDetails) {
        if (userDetails == null) throw new IllegalStateException("Utilisateur non authentifié");

        User u = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable: " + userDetails.getUsername()));

        return u.getId();
    }
}
