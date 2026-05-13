package com.snloc.service;

import com.snloc.entity.Client;
import com.snloc.entity.Review;
import java.util.List;
import java.util.Optional;

public interface ReviewService {
    List<Review> findAll();
    Optional<Review> findById(Long id);
    Review save(Review review);
    void deleteById(Long id);long countByClient(Client client);
	long count(); 

}
