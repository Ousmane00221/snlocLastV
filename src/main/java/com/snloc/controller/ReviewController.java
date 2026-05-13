package com.snloc.controller;

import com.snloc.entity.Review;
import com.snloc.service.ReviewService;
import com.snloc.service.ClientService;
import com.snloc.service.ListingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ListingService listingService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String getAllReviews(Model model) {
        List<Review> reviews = reviewService.findAll();
        model.addAttribute("reviews", reviews);
        return "review/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("review", new Review());
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "review/form";
    }

    @PostMapping("/save")
    public String saveReview(@ModelAttribute Review review) {
        review.setDateAvis(LocalDate.now());
        reviewService.save(review);
        return "redirect:/reviews";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Review review = reviewService.findById(id).orElseThrow();
        model.addAttribute("review", review);
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("listings", listingService.findAll());
        return "review/form";
    }

    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id) {
        reviewService.deleteById(id);
        return "redirect:/reviews";
    }
}
