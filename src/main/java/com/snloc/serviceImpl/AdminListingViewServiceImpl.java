package com.snloc.serviceImpl;

import com.snloc.entity.Hote;
import com.snloc.entity.Listing;
import com.snloc.repository.HoteRepository;
import com.snloc.repository.ListingRepository;
import com.snloc.service.AdminListingViewService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminListingViewServiceImpl implements AdminListingViewService {

    private final HoteRepository hoteRepo;
    private final ListingRepository listingRepo;

    public AdminListingViewServiceImpl(HoteRepository hoteRepo, ListingRepository listingRepo) {
        this.hoteRepo = hoteRepo; this.listingRepo = listingRepo;
    }

    @Override public Hote getHote(Long hostId) {
        return hoteRepo.findById(hostId).orElseThrow(() -> new IllegalArgumentException("Hôte introuvable"));
    }

    @Override
    public List<Listing> findListingsByHost(Long hostId, String q) {
        List<Listing> listings = listingRepo.findByHote_Id(hostId);
        if (q != null && !q.isBlank()) {
            final String s = q.toLowerCase();
            listings = listings.stream().filter(l ->
                (l.getTitre()!=null && l.getTitre().toLowerCase().contains(s)) ||
                (l.getAdresse()!=null && l.getAdresse().getVille()!=null && l.getAdresse().getVille().toLowerCase().contains(s)) ||
                (l.getAdresse()!=null && l.getAdresse().getVille()!=null && l.getAdresse().getVille().toLowerCase().contains(s))
            ).collect(Collectors.toList());
        }
        return listings;
    }

    @Override
    public Map<Long, Long> countReservationsByListing(List<Listing> listings) {
        Map<Long, Long> map = new HashMap<>();
        for (Listing l : listings) {
            long c = l.getReservations() != null ? l.getReservations().size() : 0;
            map.put(l.getId(), c);
        }
        return map;
    }
}
