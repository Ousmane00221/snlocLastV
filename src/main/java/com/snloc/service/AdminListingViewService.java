package com.snloc.service;

import com.snloc.entity.Hote;
import com.snloc.entity.Listing;
import java.util.List;
import java.util.Map;

public interface AdminListingViewService {
    Hote getHote(Long hostId);
    List<Listing> findListingsByHost(Long hostId, String q);
    Map<Long, Long> countReservationsByListing(List<Listing> listings);
}
