package com.snloc.serviceImpl;

import com.snloc.entity.Client;
import com.snloc.entity.Document;
import com.snloc.repository.DocumentRepository;
import com.snloc.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentRepository repository;

    @Override
    public List<Document> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Document> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Document save(Document doc) {
        return repository.save(doc);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
    @Override
    public long countByClient(Client client) {
        return  repository.countByClient(client);
    }
}
