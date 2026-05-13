package com.snloc.repository;

import com.snloc.entity.Experience;
import com.snloc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {
    List<Experience> findByHote(User hote);
}
