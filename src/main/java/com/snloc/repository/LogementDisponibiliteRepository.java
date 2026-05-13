package com.snloc.repository;

import com.snloc.entity.LogementDisponibilite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LogementDisponibiliteRepository extends JpaRepository<LogementDisponibilite, Long> {
}
