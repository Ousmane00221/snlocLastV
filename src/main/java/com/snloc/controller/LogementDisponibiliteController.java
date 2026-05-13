package com.snloc.controller;

import com.snloc.entity.LogementDisponibilite;
import com.snloc.service.LogementDisponibiliteService;
import com.snloc.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/disponibilites")
public class LogementDisponibiliteController {

    @Autowired
    private LogementDisponibiliteService disponibiliteService;

    @Autowired
    private ListingService listingService;

    @GetMapping
    public String getAllDisponibilites(Model model) {
        model.addAttribute("disponibilites", disponibiliteService.findAll());
        return "disponibilite/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("disponibilite", new LogementDisponibilite());
        model.addAttribute("listings", listingService.findAll());
        return "disponibilite/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute LogementDisponibilite disponibilite) {
        disponibiliteService.save(disponibilite);
        return "redirect:/disponibilites";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("disponibilite", disponibiliteService.findById(id).orElseThrow());
        model.addAttribute("listings", listingService.findAll());
        return "disponibilite/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        disponibiliteService.deleteById(id);
        return "redirect:/disponibilites";
    }
}
