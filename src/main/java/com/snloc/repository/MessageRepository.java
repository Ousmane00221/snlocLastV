package com.snloc.repository;

import com.snloc.entity.Client;
import com.snloc.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
	long countByClient(Client client);

}
