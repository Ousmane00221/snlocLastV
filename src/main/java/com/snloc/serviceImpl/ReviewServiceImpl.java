package com.snloc.serviceImpl;

import com.snloc.entity.Client;
import com.snloc.entity.Review;
import com.snloc.repository.ReviewRepository;
import com.snloc.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    @Override
    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    @Override
    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    public void deleteById(Long id) {
        reviewRepository.deleteById(id);
    }@Override
    public long countByClient(Client client) {
        return reviewRepository.countByClient(client);
    }

	@Override
	public long count() {
		// TODO Auto-generated method stub
		return reviewRepository.count();
	}


}
