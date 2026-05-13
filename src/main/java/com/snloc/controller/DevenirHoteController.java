package com.snloc.controller;

import com.snloc.entity.DemandeHote;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.DemandeHoteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Controller
public class DevenirHoteController {

    private final DemandeHoteService demandeHoteService;
    private final UserRepository userRepository;

    public DevenirHoteController(DemandeHoteService demandeHoteService, UserRepository userRepository) {
        this.demandeHoteService = demandeHoteService;
        this.userRepository = userRepository;
    }

    @GetMapping("/devenir-hote")
    public String showForm(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/seconnecter?next=/devenir-hote";
        }
        model.addAttribute("demande", new DemandeHote());
        return "hote/devenir-hote";
    }

    @PostMapping("/devenir-hote")
    public String submit(Principal principal,
                         @Validated @ModelAttribute("demande") DemandeHote demande,
                         BindingResult br,
                         @RequestParam(value="cniRecto", required=false) MultipartFile cniRecto,
                         @RequestParam(value="cniVerso", required=false) MultipartFile cniVerso,
                         @RequestParam(value="selfie", required=false) MultipartFile selfie,
                         Model model) {

        if (principal == null) {
            return "redirect:/seconnecter?next=/devenir-hote";
        }

        String email = principal.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable: " + email));

        if (br.hasErrors()) {
            return "hote/devenir-hote";
        }

        try {
            demandeHoteService.creerDemande(user, demande, cniRecto, cniVerso, selfie);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "hote/devenir-hote";
        }
        return "redirect:/devenir-hote/soumis";
    }

    @GetMapping("/devenir-hote/soumis")
    public String submitted() {
        return "hote/demande-soumise";
    }
}
