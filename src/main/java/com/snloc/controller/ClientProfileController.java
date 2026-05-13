package com.snloc.controller;

import com.snloc.entity.Client;
import com.snloc.entity.User;
import com.snloc.repository.UserRepository;
import com.snloc.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Controller
public class ClientProfileController {

    @Autowired private UserRepository userRepository;
    @Autowired private ClientService clientService;

    @GetMapping("/profil")
    public String profil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("client", client);
        return "client/profile"; 
    }

    @GetMapping("/profil/modifier")
    public String editProfil(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();
        model.addAttribute("userForm", user);  
        model.addAttribute("clientForm", client);
        return "client/profile_edit";         
    }
    @PostMapping("/profil/modifier")
    public String updateProfil(
            @AuthenticationPrincipal UserDetails userDetails,
            @ModelAttribute("userForm") @Validated User userForm,
            @ModelAttribute("clientForm") @Validated Client clientForm,
            Model model) {

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Client client = clientService.findByUser(user).orElseThrow();

        user.setPrenom(userForm.getPrenom());
        user.setNom(userForm.getNom());
        user.setEmail(userForm.getEmail());

        client.setTelephone(clientForm.getTelephone());
        client.setNom(userForm.getNom());
        client.setPrenom(userForm.getPrenom());

        userRepository.save(user);
        clientService.save(client);

      
        return "redirect:/profil";
    }
}
