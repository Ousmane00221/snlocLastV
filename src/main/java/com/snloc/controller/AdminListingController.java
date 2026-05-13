package com.snloc.controller;

import com.snloc.entity.Hote;
import com.snloc.entity.Listing;
import com.snloc.service.AdminListingViewService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/listings")
@PreAuthorize("hasRole('ADMIN')")

public class AdminListingController {

    private final AdminListingViewService service;

    public AdminListingController(AdminListingViewService service) { this.service = service; }

    @GetMapping
    public String byHost(@RequestParam Long hostId,
                         @RequestParam(required = false) String q,
                         Model model) {
        Hote hote = service.getHote(hostId);
        List<Listing> listings = service.findListingsByHost(hostId, q);

        model.addAttribute("hote", hote);
        model.addAttribute("listings", listings);
        model.addAttribute("q", q);
        model.addAttribute("reservationsCountMap", service.countReservationsByListing(listings));
        return "admin/listings/by-host";
    }
}
