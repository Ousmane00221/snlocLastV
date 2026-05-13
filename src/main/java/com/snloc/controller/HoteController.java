package com.snloc.controller;

import com.snloc.entity.Hote;
import com.snloc.service.HoteService;
import com.snloc.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/hotes")
@PreAuthorize("hasRole('ADMIN')")

public class HoteController {

    @Autowired
    private HoteService hoteService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String getAllHotes(Model model) {
        List<Hote> hotes = hoteService.findAll();
        model.addAttribute("hotes", hotes);
        return "hote/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("hote", new Hote());
        model.addAttribute("users", userRepository.findAll());
        return "hote/form";
    }

    @PostMapping("/save")
    public String saveHote(@ModelAttribute Hote hote) {
        hoteService.save(hote);
        return "redirect:/hotes";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Hote hote = hoteService.findById(id).orElseThrow();
        model.addAttribute("hote", hote);
        model.addAttribute("users", userRepository.findAll());
        return "hote/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteHote(@PathVariable Long id) {
        hoteService.deleteById(id);
        return "redirect:/hotes";
    }
}
