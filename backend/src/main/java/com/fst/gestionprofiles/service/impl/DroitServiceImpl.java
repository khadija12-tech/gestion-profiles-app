package com.fst.gestionprofiles.service.impl;

import com.fst.gestionprofiles.entity.Droit;
import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.repository.DroitRepository;
import com.fst.gestionprofiles.repository.ProfileRepository;
import com.fst.gestionprofiles.service.DroitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DroitServiceImpl implements DroitService {

    @Autowired
    private DroitRepository droitRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public Droit createDroit(Droit droit) {
        return droitRepository.save(droit);
    }

    @Override
    public Droit updateDroit(Long id, Droit droitDetails) {
        Droit droit = getDroitById(id);
        droit.setNom(droitDetails.getNom());
        droit.setDescription(droitDetails.getDescription());
        return droitRepository.save(droit);
    }

    @Override
    @Transactional
    public void deleteDroit(Long id) {
        for (Profile profile : profileRepository.findAll()) {
            if (profile.getDroits().removeIf(d -> d.getId().equals(id))) {
                profileRepository.save(profile);
            }
        }
        droitRepository.deleteById(id);
    }

    @Override
    public Droit getDroitById(Long id) {
        return droitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Droit non trouvé avec l'id : " + id));
    }

    @Override
    public List<Droit> getAllDroits() {
        return droitRepository.findAll();
    }
}
