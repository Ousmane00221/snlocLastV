package com.snloc.repository;

import com.snloc.entity.Hote;
import com.snloc.entity.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HoteRepository extends JpaRepository<Hote, Long> {
    Optional<Hote> findByUser_Id(Long userId);

    Optional<Hote> findByUser(User user);
    Optional<Hote> findFirstByUserOrderByIdDesc(User user);

    Optional<Hote> findFirstByUser_IdOrderByIdDesc(Long userId);
}
