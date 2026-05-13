package com.snloc.repository;

import com.snloc.entity.Client;
import com.snloc.entity.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
	Optional<Client> findByUser(User user);
    Optional<Client> findByUserEmail(String email);
    Optional<Client> findByUser_Id(Long userId);

}

