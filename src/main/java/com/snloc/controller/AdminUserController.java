package com.snloc.controller;

import com.snloc.entity.*;
import com.snloc.service.AdminUserViewService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")

public class AdminUserController {

    private final AdminUserViewService service;

    public AdminUserController(AdminUserViewService service) { this.service = service; }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        User user = service.getUser(id);
        model.addAttribute("user", user);
        model.addAttribute("client", service.getClientByUserId(id).orElse(null));
        model.addAttribute("hote", service.getHoteByUserId(id).orElse(null));
        model.addAttribute("recentBookings", service.getRecentBookingsForUser(id, 5));
        model.addAttribute("recentReviews", service.getRecentReviewsForUser(id, 5));
        return "admin/users/detail";
    }
}
