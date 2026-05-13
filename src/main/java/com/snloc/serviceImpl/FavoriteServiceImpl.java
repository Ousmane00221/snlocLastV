package com.snloc.serviceImpl;

import com.snloc.entity.Client;
import com.snloc.entity.Favorite;
import com.snloc.entity.Listing;
import com.snloc.repository.FavoriteRepository;
import com.snloc.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Override
    public List<Favorite> findAll() {
        return favoriteRepository.findAll();
    }

    @Override
    public Optional<Favorite> findById(Long id) {
        return favoriteRepository.findById(id);
    }

    @Override
    public Favorite save(Favorite favorite) {
        return favoriteRepository.save(favorite);
    }

    @Override
    public void deleteById(Long id) {
        favoriteRepository.deleteById(id);
    }
    @Override
    public void addFavorite(Client client, Listing listing) {
        if (!favoriteRepository.existsByClientAndListing(client, listing)) {
            Favorite favorite = new Favorite();
            favorite.setClient(client);
            favorite.setListing(listing);
            favoriteRepository.save(favorite);
        }
    }
    @Override
    public void removeFavorite(Client client, Listing listing) {
        Optional<Favorite> fav = favoriteRepository.findByClientAndListing(client, listing);
        fav.ifPresent(favoriteRepository::delete);
    }

    @Override
    public List<Favorite> findByClient(Client client) {
        return favoriteRepository.findByClient(client);
    }
    @Override
    public long countByClient(Client client) {
        return favoriteRepository.countByClient(client);
    }

	@Override
	public long count() {
		// TODO Auto-generated method stub
		return favoriteRepository.count();
	}


}
