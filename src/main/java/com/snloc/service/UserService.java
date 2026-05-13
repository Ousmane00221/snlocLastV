package com.snloc.service;

import java.util.List;

import com.snloc.entity.User;


public interface UserService {
    void save(User user);
    User findByEmail(String email);
    boolean existsByEmail(String email);
void activateUser(User user);
void saveWithVerification(User user);
void envoyerTokenChangementEmail(User user);
void envoyerTokenResetPassword(User user);
void updatePassword(User user, String newPassword);
List<User> findAll();
void envoyerTokenVerification(User user);     
void saveAndActivateAdmin(User admin);       
void deleteAll();


}
