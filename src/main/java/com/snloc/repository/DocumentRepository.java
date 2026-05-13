package com.snloc.repository;

import com.snloc.entity.Client;
import com.snloc.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
	long countByClient(Client client);

}
