package com.snloc.service;

import com.snloc.entity.Hote;
import com.snloc.entity.User;

import java.util.List;
import java.util.Optional;

public interface HoteService {
    List<Hote> findAll();
    Optional<Hote> findById(Long id);
    Hote save(Hote hote);
    void deleteById(Long id);
    Optional<Hote> findByUser(User user);

    boolean existsByUser(User user);
}
