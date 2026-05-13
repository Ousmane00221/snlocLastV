package com.snloc.controller;

import com.snloc.entity.*;
import com.snloc.service.DemandeHoteService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/hotes")
@PreAuthorize("hasRole('ADMIN')")

public class AdminHoteController {

    private final DemandeHoteService service;
    public AdminHoteController(DemandeHoteService service) { this.service = service; }

    @GetMapping("/demandes")
    public String list(Model model,
                       @RequestParam(value = "statut", required = false, defaultValue = "EN_ATTENTE") DemandeStatut statut) {
        model.addAttribute("statut", statut);
        model.addAttribute("demandes", service.lister(statut));
        return "admin/hotes/demandes";
    }

    @GetMapping("/demandes/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("demande", service.findById(id));
        return "admin/hotes/demande-detail";
    }

    @PostMapping("/demandes/{id}/approuver")
    public String approve(@PathVariable Long id,
                          @AuthenticationPrincipal User admin,
                          @RequestParam(required = false) String commentaire) {
        service.approuver(id, admin, commentaire);
        return "redirect:/admin/hotes/demandes?statut=EN_ATTENTE";
    }

    @PostMapping("/demandes/{id}/refuser")
    public String reject(@PathVariable Long id,
                         @AuthenticationPrincipal User admin,
                         @RequestParam(required = false) String motif) {
        service.refuser(id, admin, motif);
        return "redirect:/admin/hotes/demandes?statut=EN_ATTENTE";
    }
}
