package com.fst.gestionprofiles.service.impl;

import com.fst.gestionprofiles.entity.Droit;
import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.entity.Utilisateur;
import com.fst.gestionprofiles.repository.DroitRepository;
import com.fst.gestionprofiles.repository.ProfileRepository;
import com.fst.gestionprofiles.repository.UtilisateurRepository;
import com.fst.gestionprofiles.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private DroitRepository droitRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Override
    public Profile createProfile(Profile profile) {
        return profileRepository.save(profile);
    }

    @Override
    public Profile updateProfile(Long id, Profile profileDetails) {
        Profile profile = getProfileById(id);
        profile.setNom(profileDetails.getNom());
        profile.setDescription(profileDetails.getDescription());
        return profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void deleteProfile(Long id) {
        for (Utilisateur user : utilisateurRepository.findAll()) {
            if (user.getProfiles().removeIf(p -> p.getId().equals(id))) {
                utilisateurRepository.save(user);
            }
        }
        profileRepository.deleteById(id);
    }

    @Override
    public Profile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile non trouvé avec l'id : " + id));
    }

    @Override
    public List<Profile> getAllProfiles() {
        return profileRepository.findAll();
    }

    @Override
    public Profile addDroitToProfile(Long profileId, Long droitId) {
        Profile profile = getProfileById(profileId);
        Droit droit = droitRepository.findById(droitId)
                .orElseThrow(() -> new RuntimeException("Droit non trouvé avec l'id : " + droitId));
        profile.getDroits().add(droit);
        return profileRepository.save(profile);
    }

    @Override
    public Profile removeDroitFromProfile(Long profileId, Long droitId) {
        Profile profile = getProfileById(profileId);
        profile.getDroits().removeIf(d -> d.getId().equals(droitId));
        return profileRepository.save(profile);
    }
}
