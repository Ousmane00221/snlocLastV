package com.snloc.serviceImpl;

import com.snloc.entity.Client;
import com.snloc.entity.Message;
import com.snloc.repository.MessageRepository;
import com.snloc.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageRepository repository;

    @Override
    public List<Message> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Message> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Message save(Message message) {
        return repository.save(message);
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
