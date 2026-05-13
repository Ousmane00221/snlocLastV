package com.snloc.controller;

import com.snloc.entity.Experience;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.ExperienceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;
    private final UserRepository userRepository;

    public ExperienceController(ExperienceService experienceService, UserRepository userRepository) {
        this.experienceService = experienceService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String listExperiences(Model model) {
        model.addAttribute("experiences", experienceService.getAll());
        return "experience/list";
    }

    @GetMapping("/{id}")
    public String viewExperience(@PathVariable Long id, Model model) {
        Experience experience = experienceService.getById(id);
        model.addAttribute("experience", experience);
        return "experience/view";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("experience", new Experience());
        return "experience/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public String createExperience(@ModelAttribute("experience") Experience experience,
                                   @RequestParam(value = "image", required = false) MultipartFile image,
                                   @AuthenticationPrincipal UserDetails userDetails) {

        User admin = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable."));

        experienceService.save(experience, image, admin);

        return "redirect:/experiences";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Experience experience = experienceService.getById(id);
        model.addAttribute("experience", experience);
        return "experience/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/edit/{id}")
    public String updateExperience(@PathVariable Long id,
                                   @ModelAttribute("experience") Experience form,
                                   @RequestParam(value = "image", required = false) MultipartFile image) {

        experienceService.update(id, form, image);
        return "redirect:/experiences/" + id;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete/{id}")
    public String deleteExperience(@PathVariable Long id) {
        experienceService.delete(id);
        return "redirect:/experiences";
    }
}
