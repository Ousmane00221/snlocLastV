package com.snloc.service;

import com.snloc.entity.Client;
import com.snloc.entity.Message;

import java.util.List;
import java.util.Optional;

public interface MessageService {
    List<Message> findAll();
    Optional<Message> findById(Long id);
    Message save(Message message);
    void deleteById(Long id);
	long countByClient(Client client);

}
