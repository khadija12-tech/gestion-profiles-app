package com.fst.gestionprofiles.service;

import com.fst.gestionprofiles.entity.Profile;
import java.util.List;

public interface ProfileService {
    Profile createProfile(Profile profile);
    Profile updateProfile(Long id, Profile profile);
    void deleteProfile(Long id);
    Profile getProfileById(Long id);
    List<Profile> getAllProfiles();
    Profile addDroitToProfile(Long profileId, Long droitId);
    Profile removeDroitFromProfile(Long profileId, Long droitId);
}
