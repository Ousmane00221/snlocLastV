package com.snloc.service;

import com.snloc.entity.Client;
import com.snloc.entity.User;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    List<Client> findAll();
    Optional<Client> findById(Long id);
    Client save(Client client);
    void deleteById(Long id);
    Optional<Client> findByUser(User user);
	Optional<Client> findByUserEmail(String email);
	void deleteAll();
	long count(); 
    

}
