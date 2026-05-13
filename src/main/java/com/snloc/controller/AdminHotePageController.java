package com.snloc.controller;

import com.snloc.entity.DemandeHote;
import com.snloc.entity.Hote;
import com.snloc.service.AdminHoteQueryService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@PreAuthorize("hasRole('ADMIN')")

public class AdminHotePageController {

    private final AdminHoteQueryService service;

    public AdminHotePageController(AdminHoteQueryService service) { this.service = service; }

    @GetMapping("/admin/hotes")
    public String index(Model model,
                        @RequestParam(value = "statut", defaultValue = "EN_ATTENTE") String statut,
                        @RequestParam(value = "q", required = false) String q,
                        @RequestParam(value = "tab", defaultValue = "demandes") String tab,
                        @RequestParam(value = "qHote", required = false) String qHote) {

        model.addAttribute("countEnAttente", service.countDemandesEnAttente());
        model.addAttribute("countApprouvees", service.countDemandesApprouvees());
        model.addAttribute("countRefusees",  service.countDemandesRefusees());
        model.addAttribute("countHotesActifs", service.countHotesActifs());

        List<DemandeHote> demandes = service.findDemandes(statut, q);
        List<Hote> hotes = service.findHotes(qHote);

        model.addAttribute("statut", statut);
        model.addAttribute("q", q);
        model.addAttribute("tab", tab);
        model.addAttribute("qHote", qHote);
        model.addAttribute("demandes", demandes);
        model.addAttribute("hotes", hotes);

        return "admin/hotes/index";
    }
}
