package com.fst.gestionprofiles.service;

import com.fst.gestionprofiles.entity.Utilisateur;
import java.util.List;

public interface UtilisateurService {
    Utilisateur createUtilisateur(Utilisateur utilisateur);
    Utilisateur updateUtilisateur(Long id, Utilisateur utilisateur);
    void deleteUtilisateur(Long id);
    Utilisateur getUtilisateurById(Long id);
    Utilisateur getUtilisateurByUsername(String username);
    List<Utilisateur> getAllUtilisateurs();
    Utilisateur assignProfileToUtilisateur(Long utilisateurId, Long profileId);
    Utilisateur removeProfileFromUtilisateur(Long utilisateurId, Long profileId);
}
