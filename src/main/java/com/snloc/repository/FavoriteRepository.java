package com.snloc.repository;

import com.snloc.entity.Client;
import com.snloc.entity.Favorite;
import com.snloc.entity.Listing;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
	boolean existsByClientAndListing(Client client, Listing listing);
	Optional<Favorite> findByClientAndListing(Client client, Listing listing);

	List<Favorite> findByClient(Client client);
	long countByClient(Client client);

}
