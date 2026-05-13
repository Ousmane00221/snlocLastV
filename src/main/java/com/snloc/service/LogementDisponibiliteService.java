package com.snloc.service;

import com.snloc.entity.LogementDisponibilite;

import java.util.List;
import java.util.Optional;

public interface LogementDisponibiliteService {
    List<LogementDisponibilite> findAll();
    Optional<LogementDisponibilite> findById(Long id);
    LogementDisponibilite save(LogementDisponibilite disponibilite);
    void deleteById(Long id);
}
