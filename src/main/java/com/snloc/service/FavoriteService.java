package com.snloc.service;

import com.snloc.entity.Client;
import com.snloc.entity.Favorite;
import com.snloc.entity.Listing;

import java.util.List;
import java.util.Optional;

public interface FavoriteService {
    List<Favorite> findAll();
    Optional<Favorite> findById(Long id);
    Favorite save(Favorite favorite);
    void deleteById(Long id);
	void addFavorite(Client client, Listing listing);
	void removeFavorite(Client client, Listing listing);
	List<Favorite> findByClient(Client client);
	long countByClient(Client client);
    long count();

}
