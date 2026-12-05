package com.fst.gestionprofiles.security;

import com.fst.gestionprofiles.entity.Droit;
import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.entity.Utilisateur;
import com.fst.gestionprofiles.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé : " + username));

        Set<GrantedAuthority> authorities = new HashSet<>();
        for (Profile profile : utilisateur.getProfiles()) {
            authorities.add(new SimpleGrantedAuthority(profile.getNom()));
            for (Droit droit : profile.getDroits()) {
                authorities.add(new SimpleGrantedAuthority(droit.getNom()));
            }
        }

        return new User(
                utilisateur.getUsername(),
                utilisateur.getPassword(),
                utilisateur.isEnabled(),
                true, true, true,
                authorities
        );
    }
}
