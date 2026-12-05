package com.fst.gestionprofiles.config;

import com.fst.gestionprofiles.entity.Droit;
import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.entity.Utilisateur;
import com.fst.gestionprofiles.repository.DroitRepository;
import com.fst.gestionprofiles.repository.ProfileRepository;
import com.fst.gestionprofiles.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private DroitRepository droitRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Droit readDroit = droitRepository.findByNom("READ_PROFILE")
                .orElseGet(() -> droitRepository.save(Droit.builder().nom("READ_PROFILE").description("Lire les profils").build()));
        Droit writeDroit = droitRepository.findByNom("WRITE_PROFILE")
                .orElseGet(() -> droitRepository.save(Droit.builder().nom("WRITE_PROFILE").description("Créer/Modifier les profils").build()));

        Profile adminProfile = profileRepository.findByNom("ROLE_ADMIN")
                .orElseGet(() -> profileRepository.save(Profile.builder()
                        .nom("ROLE_ADMIN")
                        .description("Administrateur système")
                        .droits(Set.of(readDroit, writeDroit))
                        .build()));

        if (!utilisateurRepository.existsByUsername("admin")) {
            Utilisateur admin = Utilisateur.builder()
                    .username("admin")
                    .email("admin@fst.ma")
                    .password(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .profiles(Set.of(adminProfile))
                    .build();
            utilisateurRepository.save(admin);
        }
    }
}
