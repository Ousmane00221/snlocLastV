package com.snloc.controller;

import com.snloc.entity.Experience;
import com.snloc.service.ExperienceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/admin/experiences")
@PreAuthorize("hasRole('ADMIN')")
public class AdminExperienceController {

    private final ExperienceService experienceService;

    public AdminExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public String adminList(Model model) {
        model.addAttribute("experiences", experienceService.getAll());
        return "experience/listAdmin"; 
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("experience", new Experience());
        model.addAttribute("mode", "create");
        return "experience/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute Experience experience,
                         @RequestParam(value = "image", required = false) MultipartFile image,
                         RedirectAttributes ra) {
        try {
            experienceService.save(experience, image, null); 
            ra.addFlashAttribute("success", "Expérience créée avec succès.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la création: " + e.getMessage());
        }
        return "redirect:/admin/experiences";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Experience exp = experienceService.getById(id);
            model.addAttribute("experience", exp);
            model.addAttribute("mode", "edit");
            return "admin/experience/form";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Expérience introuvable.");
            return "redirect:/admin/experiences";
        }
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Experience form,
                         @RequestParam(value = "image", required = false) MultipartFile image,
                         RedirectAttributes ra) {
        try {
            Experience existing = experienceService.getById(id);
            existing.setTitre(form.getTitre());
            existing.setLieu(form.getLieu());
            existing.setPrix(form.getPrix());
            existing.setDescription(form.getDescription()); 

            
            experienceService.save(existing, image, null);
            ra.addFlashAttribute("success", "Expérience mise à jour.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la mise à jour: " + e.getMessage());
        }
        return "redirect:/admin/experiences";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            experienceService.delete(id);
            ra.addFlashAttribute("success", "Expérience supprimée.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur suppression: " + e.getMessage());
        }
        return "redirect:/admin/experiences";
    }
}
