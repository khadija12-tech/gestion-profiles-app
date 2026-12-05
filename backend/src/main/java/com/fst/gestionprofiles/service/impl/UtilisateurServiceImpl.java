package com.fst.gestionprofiles.service.impl;

import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.entity.Utilisateur;
import com.fst.gestionprofiles.repository.ProfileRepository;
import com.fst.gestionprofiles.repository.UtilisateurRepository;
import com.fst.gestionprofiles.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurServiceImpl implements UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        return utilisateurRepository.save(utilisateur);
    }

    @Override
    public Utilisateur updateUtilisateur(Long id, Utilisateur utilisateurDetails) {
        Utilisateur utilisateur = getUtilisateurById(id);
        utilisateur.setUsername(utilisateurDetails.getUsername());
        utilisateur.setEmail(utilisateurDetails.getEmail());
        utilisateur.setEnabled(utilisateurDetails.isEnabled());
        if (utilisateurDetails.getPassword() != null && !utilisateurDetails.getPassword().isBlank()) {
            utilisateur.setPassword(passwordEncoder.encode(utilisateurDetails.getPassword()));
        }
        return utilisateurRepository.save(utilisateur);
    }

    @Override
    public void deleteUtilisateur(Long id) {
        utilisateurRepository.deleteById(id);
    }

    @Override
    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'id : " + id));
    }

    @Override
    public Utilisateur getUtilisateurByUsername(String username) {
        return utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + username));
    }

    @Override
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    @Override
    public Utilisateur assignProfileToUtilisateur(Long utilisateurId, Long profileId) {
        Utilisateur utilisateur = getUtilisateurById(utilisateurId);
        Profile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile non trouvé avec l'id : " + profileId));
        utilisateur.getProfiles().add(profile);
        return utilisateurRepository.save(utilisateur);
    }

    @Override
    public Utilisateur removeProfileFromUtilisateur(Long utilisateurId, Long profileId) {
        Utilisateur utilisateur = getUtilisateurById(utilisateurId);
        utilisateur.getProfiles().removeIf(p -> p.getId().equals(profileId));
        return utilisateurRepository.save(utilisateur);
    }
}
