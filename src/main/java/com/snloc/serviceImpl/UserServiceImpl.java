package com.snloc.serviceImpl;



import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.snloc.entity.Client;
import com.snloc.entity.User;
import com.snloc.entity.VerificationToken;
import com.snloc.repository.ClientRepository;
import com.snloc.repository.UserRepository;
import com.snloc.repository.VerificationTokenRepository;
import com.snloc.service.EmailService;
import com.snloc.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private VerificationTokenRepository tokenRepository;
    @Autowired private EmailService emailService;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ClientRepository clientRepository;
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }
    @Override
    public void deleteAll() {
       userRepository.deleteAll();
    }
    @Override
    public void save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        if ("CLIENT".equalsIgnoreCase(savedUser.getRole())) {
            Client client = new Client();
            client.setUser(savedUser);
            client.setNom(savedUser.getNom());
            client.setPrenom(savedUser.getPrenom());
            client.setTelephone(savedUser.getTelephone());
            clientRepository.save(client);
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(15);

        VerificationToken vt = new VerificationToken(token, expiration, savedUser);
        tokenRepository.save(vt);

        String verificationLink = "http://www.universejour.com/verify?token=" + token;
        String contenu = genererContenuVerification(verificationLink, savedUser.getNom()+" "+savedUser.getPrenom());
        emailService.sendHtmlEmail(savedUser.getEmail(), "Vérifiez votre email", contenu);
    }
    @Override
    @Transactional
    public void saveWithVerification(User user) {
        User savedUser = userRepository.save(user);

        tokenRepository.findByUser(savedUser).ifPresent(token -> {
            tokenRepository.delete(token);
         
        });

        String token = UUID.randomUUID().toString();
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(15);
        VerificationToken vt = new VerificationToken(token, expiration, savedUser);
        tokenRepository.save(vt);

        // Envoi de l'email
        String verificationLink = "http://www.universejour.com/verify?token=" + token;
        String contenu = genererContenuVerification2(verificationLink, savedUser.getNom()+" "+savedUser.getPrenom());
        emailService.sendHtmlEmail(savedUser.getEmail(), "Vérifiez votre email", contenu);

    }


    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    @Override
    public void activateUser(User user) {
        user.setEnabled(true);
        userRepository.save(user);
    }
    
    
    private String genererContenuVerification2(String link, String email) {
        return """
        <!DOCTYPE html>
        <html lang="fr">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Vérification de votre adresse email</title>
        </head>
        <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin:0; padding:0;">
            <table align="center" width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden; margin:20px auto; box-shadow: 0 0 10px rgba(0,0,0,0.1);">
                <tr style="background-color: #0d6efd; color: white;">
                    <td style="padding:20px; text-align:center;">
                        <h1>UniverSejour</h1>
                    </td>
                </tr>
                <tr>
                    <td style="padding:30px;">
                      
                        <p>Bonjour <strong>%s</strong>,</p>
                        <p>Vous avez souhaité modifier votre adresse email.</p>
                        <p>Pour finaliser l'opération et réactiver à votre espace personnel, veuillez confirmer votre adresse email en cliquant sur le bouton ci-dessous :</p>
                        <p style="text-align: center; margin:30px 0;">
                            <a href="%s" style="background-color: #0d6efd; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight:bold;">
                                Vérifier mon email
                            </a>
                        </p>
                        <p>Si vous n'êtes pas à l'origine de cette demande, vous pouvez ignorer ce message en toute sécurité.</p>
                        <p>A très bientôt sur <strong>UniverSejour</strong> !</p>
                        <br>
                        <p>L'équipe UniverSejour</p>
                    </td>
                </tr>
                <tr style="background-color: #f4f4f4; text-align:center;">
                    <td style="padding:15px; font-size:12px; color: #666;">
                        &copy; 2025 UniverSejour - Tous droits réservés
                    </td>
                </tr>
            </table>
        </body>
        </html>
        """.formatted(email, link);
    }


    private String genererContenuVerification(String link, String email) {
        return """
        <!DOCTYPE html>
        <html lang="fr">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Vérification de votre adresse email</title>
        </head>
        <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin:0; padding:0;">
            <table align="center" width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden; margin:20px auto; box-shadow: 0 0 10px rgba(0,0,0,0.1);">
                <tr style="background-color: #0d6efd; color: white;">
                    <td style="padding:20px; text-align:center;">
                        <h1>UniverSejour</h1>
                        <p>Votre satisfaction, notre trésor</p>
                    </td>
                </tr>
                <tr>
                    <td style="padding:30px;">
                        <h2>Bienvenue sur UniverSejour !</h2>
                        <p>Bonjour <strong>%s</strong>,</p>
                        <p>Merci d'avoir choisi <strong>UniverSejour</strong>. Nous sommes ravis de vous compter parmi nos clients.</p>
                        <p>Pour finaliser votre inscription et accéder à votre espace personnel, veuillez confirmer votre adresse email en cliquant sur le bouton ci-dessous :</p>
                        <p style="text-align: center; margin:30px 0;">
                            <a href="%s" style="background-color: #0d6efd; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight:bold;">
                                Vérifier mon email
                            </a>
                        </p>
                        <p>Si vous n'êtes pas à l'origine de cette demande, vous pouvez ignorer ce message en toute sécurité.</p>
                        <p>A très bientôt sur <strong>UniverSejour</strong> !</p>
                        <br>
                        <p>L'équipe UniverSejour</p>
                    </td>
                </tr>
                <tr style="background-color: #f4f4f4; text-align:center;">
                    <td style="padding:15px; font-size:12px; color: #666;">
                        &copy; 2025 UniverSejour - Tous droits réservés
                    </td>
                </tr>
            </table>
        </body>
        </html>
        """.formatted(email, link);
    }

    @Override
    public void envoyerTokenChangementEmail(User user) {
    	 User savedUser = userRepository.save(user);
     
        tokenRepository.findByUser(savedUser).ifPresent(token -> {
            tokenRepository.delete(token);
         
        });

        String token = UUID.randomUUID().toString();
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(15);

        VerificationToken vt = new VerificationToken(token, expiration, user);
        tokenRepository.save(vt);

        String verificationLink = "http://www.universejour.com/verifyNewEmail?token=" + token;
        String contenu = genererContenuVerification2(verificationLink, savedUser.getNom()+" "+savedUser.getPrenom());

        emailService.sendHtmlEmail(user.getNouvelEmail(), "Vérifiez votre nouvelle adresse email", contenu);
    }
    @Override
    public void envoyerTokenResetPassword(User user) {
    	 User savedUser = userRepository.save(user);
    
         tokenRepository.findByUser(savedUser).ifPresent(token -> {
             tokenRepository.delete(token);
          
         });
        String token = UUID.randomUUID().toString();
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(30);
        VerificationToken vt = new VerificationToken(token, expiration, user);
        tokenRepository.save(vt);

        String lien = "https://www.universejour.com/reset-password?token=" + token;
        String contenu = genererContenuVerification3(lien, user.getEmail());
        emailService.sendHtmlEmail(user.getEmail(), "Réinitialisation du mot de passe", contenu);
    }

    private String genererContenuVerification3(String link, String email) {
        return """
        <!DOCTYPE html>
        <html lang="fr">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Vérification de votre adresse email</title>
        </head>
        <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin:0; padding:0;">
            <table align="center" width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden; margin:20px auto; box-shadow: 0 0 10px rgba(0,0,0,0.1);">
                <tr style="background-color: #0d6efd; color: white;">
                    <td style="padding:20px; text-align:center;">
                        <h1>UniverSejour</h1>
                        <p>Votre satisfaction, notre trésor</p>
                    </td>
                </tr>
                <tr>
                    <td style="padding:30px;">
                       
                        <p>Bonjour <strong>%s</strong>,</p>
                        <p>Vous avez demandé à réinitialiser votre mot de passe</p>
                        <p>Pour finaliser l'opération veuillez cliquer sur le bouton ci-dessous :</p>
                        <p style="text-align: center; margin:30px 0;">
                            <a href="%s" style="background-color: #0d6efd; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight:bold;">
                                Réinitialiser Mot de Passe
                            </a>
                        </p>
                        <p>Si vous n'êtes pas à l'origine de cette demande, vous pouvez ignorer ce message en toute sécurité.</p>
                        <p>A très bientôt sur <strong>UniverSejour</strong> !</p>
                        <br>
                        <p>L'équipe UniverSejour</p>
                    </td>
                </tr>
                <tr style="background-color: #f4f4f4; text-align:center;">
                    <td style="padding:15px; font-size:12px; color: #666;">
                        &copy; 2025 UniverSejour - Tous droits réservés
                    </td>
                </tr>
            </table>
        </body>
        </html>
        """.formatted(email, link);
    }
@Override
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
@Override
@Transactional
public void envoyerTokenVerification(User user) {
    User savedUser = userRepository.findByEmail(user.getEmail()).orElse(user);

    tokenRepository.findByUser(savedUser).ifPresent(tokenRepository::delete);

    // Nouveau token (15 min)
    String token = UUID.randomUUID().toString();
    LocalDateTime expiration = LocalDateTime.now().plusMinutes(15);
    VerificationToken vt = new VerificationToken(token, expiration, savedUser);
    tokenRepository.save(vt);

    String verificationLink = "http://www.universejour.com/verify?token=" + token;
    String contenu = genererContenuVerification(
            verificationLink,
            savedUser.getNom() + " " + savedUser.getPrenom()
    );
    emailService.sendHtmlEmail(savedUser.getEmail(), "Vérifiez votre email", contenu);
}

@Override
@Transactional
public void saveAndActivateAdmin(User admin) {
    // Rôle + activation
    admin.setRole("ADMIN");
    admin.setEnabled(true);

    admin.setPassword(passwordEncoder.encode(admin.getPassword()));

    userRepository.save(admin);
}
}
