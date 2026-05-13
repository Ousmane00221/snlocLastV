package com.snloc.controller;


import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.snloc.entity.User;
import com.snloc.entity.VerificationToken;
import com.snloc.repository.VerificationTokenRepository;
import com.snloc.security.JwtUtil;
import com.snloc.service.EmailService;
import com.snloc.service.UserService;
import com.snloc.serviceImpl.UserDetailsServiceImpl;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class AuthController {

    @Autowired private UserService userService;
    @Autowired private VerificationTokenRepository tokenRepository;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsServiceImpl userDetailsService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired
    private EmailService emailService;
    @GetMapping("/creerCompte")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "signup"; 
    }

    @PostMapping("/creerCompte")
    public String register(@ModelAttribute User user, Model model) {
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Cet e-mail est déjà utilisé. Veuillez en choisir un autre.");
        
       
            return "signup"; 
        }
       
        List<String> adminEmails = List.of("drameousmane309@gmail.com", "llocalhost49@gmail.com","ndeyeaissatoutoure45@gmail.com","drameousmane4092@gmail.com");

        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("CLIENT");
        }


        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            if (!adminEmails.contains(user.getEmail())) {
                user.setRole("CLIENT");
               String sujet="Tentative de création de compte ADMIN";
                String body = "Tentative de création d'un compte ADMIN par : " + user.getNom() + " " + user.getPrenom() +
                        "\nEmail : " + user.getEmail() +
                        "\n\n" ;
          
          emailService.sendEmail("contact@tekinfini.com", sujet, body);
        
            }
        }


        userService.save(user);
        model.addAttribute("message", "Vérifiez votre e-mail pour activer le compte.");
        return "login";
    }


    @GetMapping("/verify")
    @Transactional
    public String verify(@RequestParam String token, Model model) {
        VerificationToken vt = tokenRepository.findByToken(token).orElse(null);

        if (vt == null || vt.getExpiration().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "Lien invalide ou expiré.");
            return "login";
        }

        User user = vt.getUser();
        userService.activateUser(user); 
        model.addAttribute("message", "Compte activé. Vous pouvez maintenant vous connecter.");
        return "login";
    }

    @GetMapping("/seconnecter")
    public String loginForm(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "emailUpdated", required = false) String emailUpdated,
                            Model model,
                            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails != null) {
            String role = userDetails.getAuthorities().iterator().next().getAuthority();
            switch (role) {
                case "ROLE_ADMIN":
                    return "redirect:/admin/dashboard";
                case "ROLE_USER":
                    return "redirect:/employe/dashboard";
                case "ROLE_CLIENT":
                    return "redirect:/client/dashboard";
                default:
                    return "redirect:/";
            }
        }

        if (error != null) model.addAttribute("error", "Email ou mot de passe incorrect");
        if (emailUpdated != null) model.addAttribute("message", "Votre email a été mis à jour. Veuillez vérifier votre boîte mail.");

        return "login";
    }


    @PostMapping("/seconnecter")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletResponse response,
                        Model model) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (!userDetails.isEnabled()) {
                model.addAttribute("error", "Votre compte n'est pas encore activé. Vérifiez vos e-mails.");
                return "login";
            }

            String token = jwtUtil.generateToken(userDetails.getUsername());
            Cookie cookie = new Cookie("token", token);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(86400); // 1 jour
            response.addCookie(cookie);

            String role = userDetails.getAuthorities().iterator().next().getAuthority();
            switch (role) {
                case "ROLE_ADMIN":
                    return "redirect:/admin/dashboard";
                case "ROLE_USER":
                    return "redirect:/employe/dashboard";
                case "ROLE_CLIENT":
                    return "redirect:/client/dashboard";
                default:
                    return "redirect:/";
            }


        } catch (DisabledException e) {
            model.addAttribute("error", "Votre compte n'est pas encore activé. Vérifiez vos e-mails.");
            return "login";
        } catch (AuthenticationException e) {
            model.addAttribute("error", "Email ou mot de passe incorrect");
            return "login";
        }

    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Supprime le cookie
        response.addCookie(cookie);

        return "redirect:/seconnecter?logout";
    }
 
    
    @Transactional
    @PostMapping("/client/updateEmail")
    public String updateEmail(@RequestParam String nouvelEmail, Principal principal, RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(principal.getName());
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable.");
            return "redirect:/client/dashboard";
        }

        if (userService.existsByEmail(nouvelEmail)) {
            redirectAttributes.addFlashAttribute("error", "Cet e-mail est déjà utilisé par un autre compte.");
            return "redirect:/client/dashboard";
        }

        user.setNouvelEmail(nouvelEmail);
        userService.envoyerTokenChangementEmail(user);

        redirectAttributes.addFlashAttribute("message", "Un email de vérification a été envoyé à votre nouvelle adresse. La mise à jour sera effective après confirmation.");
        return "redirect:/client/dashboard";
    }
    @GetMapping("/verifyNewEmail")
    @Transactional
    public String verifyNewEmail(@RequestParam String token, RedirectAttributes redirectAttributes) {
        VerificationToken vt = tokenRepository.findByToken(token).orElse(null);
        if (vt == null || vt.getExpiration().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("error", "Lien de vérification invalide ou expiré.");
            return "redirect:/seconnecter";
        }

        User user = vt.getUser();
        if (user.getNouvelEmail() != null) {
            user.setEmail(user.getNouvelEmail());
            user.setNouvelEmail(null);
            userService.activateUser(user);
            tokenRepository.delete(vt);
            redirectAttributes.addFlashAttribute("message", "Votre nouvelle adresse email a été confirmée avec succès. Merci de vous reconnecter");
        }

        return "redirect:/seconnecter?emailUpdated";
    }

    @GetMapping("/motdepasse-oublie")
    public String showForgotPasswordForm() {
        return "forgotten-password";  
    }

    @PostMapping("/motdepasse-oublie")
    public String processForgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(email);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Aucun compte associé à cet email.");
            return "redirect:/motdepasse-oublie";
        }

        userService.envoyerTokenResetPassword(user);
        redirectAttributes.addFlashAttribute("message", "Un email contenant un lien de réinitialisation vous a été envoyé.");
        return "redirect:/seconnecter";
    }
    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password"; 
    }

    @PostMapping("/reset-password")
    @Transactional
    public String processResetPassword(@RequestParam String token,
                                       @RequestParam String newPassword,
                                       RedirectAttributes redirectAttributes) {
        VerificationToken vt = tokenRepository.findByToken(token).orElse(null);
        if (vt == null || vt.getExpiration().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("error", "Lien expiré ou invalide.");
            return "redirect:/seconnecter";
        }

        User user = vt.getUser();
        userService.updatePassword(user, newPassword);
        tokenRepository.delete(vt);
        redirectAttributes.addFlashAttribute("message", "Mot de passe réinitialisé avec succès.");
        return "redirect:/seconnecter";
    }

    @PostMapping("/resend-verification")
    @Transactional
    public String resendVerification(@RequestParam String email, RedirectAttributes ra) {
        User user = userService.findByEmail(email);
        if (user == null) {
            ra.addFlashAttribute("error", "Aucun compte associé à cet email.");
            return "redirect:/seconnecter";
        }
        if (user.isEnabled()) {
            ra.addFlashAttribute("message", "Ce compte est déjà activé.");
            return "redirect:/seconnecter";
        }

        userService.envoyerTokenVerification(user);

        ra.addFlashAttribute("message", "Un nouvel e-mail de vérification vient d’être envoyé.");
        return "redirect:/seconnecter";
    }

    @PostMapping("/creer-admin")
    @Transactional
    public String createAdmin(@RequestParam String nom,
                              @RequestParam String prenom,
                              @RequestParam String email,
                              @RequestParam String password,
                              RedirectAttributes ra) {
        if (userService.existsByEmail(email)) {
            ra.addFlashAttribute("error", "Un compte existe déjà avec cet e-mail.");
            return "redirect:/seconnecter";
        }
        User admin = new User();
        admin.setNom(nom);
        admin.setPrenom(prenom);
        admin.setEmail(email);
        admin.setPassword(password); 
        userService.saveAndActivateAdmin(admin); 
        ra.addFlashAttribute("message", "Compte administrateur créé avec succès.");
        return "redirect:/seconnecter";
    }

}
