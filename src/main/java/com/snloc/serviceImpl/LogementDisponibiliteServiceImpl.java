package com.snloc.serviceImpl;

import com.snloc.entity.LogementDisponibilite;
import com.snloc.repository.LogementDisponibiliteRepository;
import com.snloc.service.LogementDisponibiliteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LogementDisponibiliteServiceImpl implements LogementDisponibiliteService {

    @Autowired
    private LogementDisponibiliteRepository repository;

    @Override
    public List<LogementDisponibilite> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<LogementDisponibilite> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public LogementDisponibilite save(LogementDisponibilite disponibilite) {
        return repository.save(disponibilite);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
