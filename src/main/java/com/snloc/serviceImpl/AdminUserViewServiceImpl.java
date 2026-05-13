package com.snloc.serviceImpl;

import com.snloc.entity.*;
import com.snloc.repository.*;
import com.snloc.service.AdminUserViewService;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminUserViewServiceImpl implements AdminUserViewService {

    private final UserRepository userRepo;
    private final ClientRepository clientRepo;
    private final HoteRepository hoteRepo;
    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;

    public AdminUserViewServiceImpl(UserRepository userRepo, ClientRepository clientRepo,
                                    HoteRepository hoteRepo, BookingRepository bookingRepo,
                                    ReviewRepository reviewRepo) {
        this.userRepo = userRepo; this.clientRepo = clientRepo; this.hoteRepo = hoteRepo;
        this.bookingRepo = bookingRepo; this.reviewRepo = reviewRepo;
    }

    @Override public User getUser(Long userId) {
        return userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
    }
    @Override public Optional<Client> getClientByUserId(Long userId) { return clientRepo.findByUser_Id(userId); }
    @Override public Optional<Hote> getHoteByUserId(Long userId) { return hoteRepo.findByUser_Id(userId); }

    @Override
    public List<Booking> getRecentBookingsForUser(Long userId, int limit) {
        return bookingRepo.findByClient_User_IdOrderByDateDebutDesc(userId, PageRequest.of(0, limit));
    }
    @Override
    public List<Review> getRecentReviewsForUser(Long userId, int limit) {
        return reviewRepo.findByClient_User_IdOrderByDateAvisDesc(userId, PageRequest.of(0, limit));
    }
}
