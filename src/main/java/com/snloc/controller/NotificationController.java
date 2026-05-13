package com.snloc.controller;

import com.snloc.entity.Notification;
import com.snloc.repository.UserRepository;
import com.snloc.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public String getAllNotifications(Model model) {
        model.addAttribute("notifications", notificationService.findAll());
        return "notification/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("notification", new Notification());
        model.addAttribute("users", userRepository.findAll());
        return "notification/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Notification notification) {
        notificationService.save(notification);
        return "redirect:/notifications";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Notification notification = notificationService.findById(id).orElseThrow();
        model.addAttribute("notification", notification);
        model.addAttribute("users", userRepository.findAll());
        return "notification/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        notificationService.deleteById(id);
        return "redirect:/notifications";
    }
}
