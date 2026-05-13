package com.snloc.serviceImpl;

import com.snloc.entity.Hote;
import com.snloc.entity.User;
import com.snloc.repository.HoteRepository;
import com.snloc.service.HoteService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HoteServiceImpl implements HoteService {

    @Autowired
    private HoteRepository hoteRepository;

    @Override
    public List<Hote> findAll() {
        return hoteRepository.findAll();
    }

    @Override
    public Optional<Hote> findById(Long id) {
        return hoteRepository.findById(id);
    }

    @Override
    public Hote save(Hote hote) {
        return hoteRepository.save(hote);
    }

    @Override
    public void deleteById(Long id) {
        hoteRepository.deleteById(id);
    }
    @Override
    public Optional<Hote> findByUser(User user) {
        if (user == null) return Optional.empty();
        return hoteRepository.findByUser(user);
    }

    @Override
    public boolean existsByUser(User user) {
        return findByUser(user).isPresent();
    }
    
}
