package com.snloc.controller;

import com.snloc.dto.ListingUpdateDTO;
import com.snloc.entity.Booking;
import com.snloc.entity.Listing;
import com.snloc.entity.StatutReservation;
import com.snloc.service.BookingService;
import com.snloc.service.ClientService;
import com.snloc.service.FavoriteService;
import com.snloc.service.ListingService;
import com.snloc.service.PaiementService;
import com.snloc.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    @Autowired private BookingService bookingService;
    @Autowired private ListingService listingService;
    @Autowired private ClientService clientService;
    @Autowired private ReviewService reviewService;
    @Autowired private FavoriteService favoriteService;
    @Autowired private PaiementService paiementService; 

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalClients   = safeCount(clientService::count);
        long totalListings  = safeCount(listingService::count);
        long totalBookings  = safeCount(bookingService::count);
        long totalReviews   = safeCount(reviewService::count);
        long totalFavoris   = safeCount(favoriteService::count);

        double caTotal = Optional.ofNullable(paiementService.sumAllPaid())
                                 .orElseGet(() -> bookingService.sumMontantByStatut(StatutReservation.CONFIRMEE));

        long nbAttente   = bookingService.countByStatut(StatutReservation.EN_ATTENTE);
        long nbConfirme  = bookingService.countByStatut(StatutReservation.CONFIRMEE);
        long nbAnnule    = bookingService.countByStatut(StatutReservation.ANNULEE);

        LocalDate today = LocalDate.now();
        LocalDate start30 = today.minusDays(30);

        List<Booking> recentBookings = bookingService.findRecent(start30, today, 10);

        List<Object[]> topListingsRaw = bookingService.topListingsByBookingsBetween(start30, today, 5);
        List<TopListingRow> topListings = topListingsRaw.stream()
                .map(r -> new TopListingRow((Listing) r[0], ((Number) r[1]).longValue()))
                .collect(Collectors.toList());

        // Chiffre d’affaires 12 derniers mois (pour un chart)
        List<MonthAmount> ca12m = buildRevenueLast12Months();
        model.addAttribute("totalClients", totalClients);
        model.addAttribute("totalListings", totalListings);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("totalReviews", totalReviews);
        model.addAttribute("totalFavoris", totalFavoris);
        model.addAttribute("caTotal", caTotal);

        model.addAttribute("nbAttente", nbAttente);
        model.addAttribute("nbConfirme", nbConfirme);
        model.addAttribute("nbAnnule", nbAnnule);

        model.addAttribute("recentBookings", recentBookings);
        model.addAttribute("topListings", topListings);
        model.addAttribute("ca12m", ca12m);

        return "admin/dashboard"; 
    }


    @GetMapping("/api/revenue-12m")
    @ResponseBody
    public List<MonthAmount> apiRevenue12m() {
        return buildRevenueLast12Months();
    }
   
    public String getAllListings(Model model) {
        List<Listing> listings = listingService.findAll();
        model.addAttribute("listings", listings);
        return "listing/listAdmin";
    }

    @GetMapping("/api/stats-by-status")
    @ResponseBody
    public Map<String, Long> apiStatsByStatus(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate start = (from != null) ? from : LocalDate.now().minusDays(30);
        LocalDate end   = (to   != null) ? to   : LocalDate.now();

        Map<String, Long> map = new LinkedHashMap<>();
        map.put("EN_ATTENTE", bookingService.countByStatutBetween(StatutReservation.EN_ATTENTE, start, end));
        map.put("CONFIRMEE",  bookingService.countByStatutBetween(StatutReservation.CONFIRMEE,  start, end));
        map.put("ANNULEE",    bookingService.countByStatutBetween(StatutReservation.ANNULEE,    start, end));
        return map;
    }

    // ====== Helpers ======
    private long safeCount(SupplierEx<Long> supplier) {
        try { return Optional.ofNullable(supplier.get()).orElse(0L); }
        catch (Exception e) { return 0L; }
    }

    private List<MonthAmount> buildRevenueLast12Months() {
        YearMonth curr = YearMonth.now();
        List<MonthAmount> list = new ArrayList<>(12);
        for (int i = 11; i >= 0; i--) {
            YearMonth ym = curr.minusMonths(i);
            LocalDate from = ym.atDay(1);
            LocalDate to = ym.atEndOfMonth();
            Double amount = Optional.ofNullable(paiementService.sumPaidBetween(from, to))
                                    .orElseGet(() -> bookingService.sumMontantByStatutBetween(
                                            StatutReservation.CONFIRMEE, from, to));
            list.add(new MonthAmount(ym, amount != null ? amount : 0d));
        }
        return list;
    }

    public record MonthAmount(YearMonth month, double amount) { }
    public record TopListingRow(Listing listing, long bookings) { }

    @FunctionalInterface
    private interface SupplierEx<T> { T get() throws Exception; }
    
    
    @GetMapping("logements")

    public String list(Model model,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false) Integer minPrice,
                       @RequestParam(required = false) Integer maxPrice,
                       @RequestParam(required = false) Integer capacity,
                       @RequestParam(required = false) Boolean durable,
                       @RequestParam(required = false) String sort,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Listing> result = listingService.listAdmin(q, minPrice, maxPrice, capacity, durable, sort, pageable);

        model.addAttribute("listings", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("totalCount", result.getTotalElements());
        return "listing/listAdmin";
    }

    @GetMapping("/modifier/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Listing> opt = listingService.findById(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("error", "Logement introuvable.");
            return "redirect:/admin/logements";
        }
        model.addAttribute("listing", opt.get());
        return "listing/editAdmin";
    }

    @PostMapping("/modifier/{id}")
    public String update(@PathVariable Long id,
                         @Validated @ModelAttribute("listing") Listing form, 
                         BindingResult br,
                         RedirectAttributes ra,
                         Model model) {
        if (br.hasErrors()) {
            return "listing/editAdmin";
        }

        ListingUpdateDTO dto = new ListingUpdateDTO(
                form.getTitre(),
                form.getDescription(),
                form.getPrixParNuit(),
                form.getCapacite(),
                form.getTypeLogement(),
                form.getDurable(),
                form.getDateDebutDisponibilite(),
                form.getDateFinDisponibilite(),
                form.getAdresse()
        );

        listingService.update(id, dto);
        ra.addFlashAttribute("success", "Logement modifié avec succès.");
        return "redirect:/admin/logements";
    }

    @PostMapping("/logements/supprimer/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            listingService.deleteById(id);
            ra.addFlashAttribute("success", "Logement supprimé.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/logements";
    }

    @PostMapping("/logements/publier/{id}")
    public String publier(@PathVariable Long id, RedirectAttributes ra) {
        try {
            listingService.publish(id);
            ra.addFlashAttribute("success", "Logement publié.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/logements";
    }

    @PostMapping("/logements/depublier/{id}")
    public String depublier(@PathVariable Long id, RedirectAttributes ra) {
        try {
            listingService.depublish(id);
            ra.addFlashAttribute("success", "Logement dépublié.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/logements";
    }

    @PostMapping("/toggle-publication/{id}")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Listing l = listingService.togglePublication(id);
            ra.addFlashAttribute("success", l.getPublie() ? "Logement publié." : "Logement dépublié.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/logements";
    }
}
