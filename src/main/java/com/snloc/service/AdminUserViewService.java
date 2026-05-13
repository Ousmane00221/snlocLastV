package com.snloc.service;

import com.snloc.entity.*;
import java.util.List;
import java.util.Optional;

public interface AdminUserViewService {
    User getUser(Long userId);
    Optional<Client> getClientByUserId(Long userId);
    Optional<Hote> getHoteByUserId(Long userId);
    List<Booking> getRecentBookingsForUser(Long userId, int limit);
    List<Review> getRecentReviewsForUser(Long userId, int limit);
}
