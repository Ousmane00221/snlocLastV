package com.snloc.serviceImpl;

import com.snloc.entity.Client;
import com.snloc.entity.User;
import com.snloc.repository.ClientRepository;
import com.snloc.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Override
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    @Override
    public Optional<Client> findById(Long id) {
        return clientRepository.findById(id);
    }

    @Override
    public Client save(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public void deleteById(Long id) {
        clientRepository.deleteById(id);
    }
    @Override
    public Optional<Client> findByUser(User user) {
        return clientRepository.findByUser(user);
    }

	@Override
	public Optional<Client> findByUserEmail(String email) {
		// TODO Auto-generated method stub
		return clientRepository.findByUserEmail(email);
	}

	@Override
	public void deleteAll() {
		// TODO Auto-generated method stub
		clientRepository.deleteAll();
	}

	@Override
	public long count() {
		// TODO Auto-generated method stub
		return clientRepository.count();
	}

}
