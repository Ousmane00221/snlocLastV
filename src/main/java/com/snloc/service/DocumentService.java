package com.snloc.service;

import com.snloc.entity.Client;
import com.snloc.entity.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentService {
    List<Document> findAll();
    Optional<Document> findById(Long id);
    Document save(Document doc);
    void deleteById(Long id);
	long countByClient(Client client);

}
