package com.snloc.serviceImpl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.snloc.repository.UserRepository;
import com.snloc.entity.User;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

         return org.springframework.security.core.userdetails.User
        	    .withUsername(user.getEmail())
        	    .password(user.getPassword())
        	    .authorities("ROLE_" + user.getRole())
        	    .accountLocked(false)
        	    .accountExpired(false)
        	    .credentialsExpired(false)
        	    .disabled(!user.isEnabled()) 
        	    .build();

    }
}
