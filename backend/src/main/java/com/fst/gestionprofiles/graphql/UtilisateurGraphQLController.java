package com.fst.gestionprofiles.graphql;

import com.fst.gestionprofiles.entity.Utilisateur;
import com.fst.gestionprofiles.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
public class UtilisateurGraphQLController {

    @Autowired
    private UtilisateurService utilisateurService;

    @QueryMapping
    public List<Utilisateur> utilisateurs() {
        return utilisateurService.getAllUtilisateurs();
    }

    @QueryMapping
    public Utilisateur utilisateurById(@Argument Long id) {
        return utilisateurService.getUtilisateurById(id);
    }

    @QueryMapping
    public Utilisateur utilisateurByUsername(@Argument String username) {
        return utilisateurService.getUtilisateurByUsername(username);
    }

    @MutationMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'WRITE_PROFILE')")
    public Utilisateur createUtilisateur(@Argument Map<String, Object> input) {
        Utilisateur user = Utilisateur.builder()
                .username((String) input.get("username"))
                .email((String) input.get("email"))
                .password((String) input.get("password"))
                .enabled(input.get("enabled") == null || (Boolean) input.get("enabled"))
                .build();
        return utilisateurService.createUtilisateur(user);
    }

    @MutationMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'WRITE_PROFILE')")
    public Utilisateur updateUtilisateur(@Argument Long id, @Argument Map<String, Object> input) {
        Utilisateur user = Utilisateur.builder()
                .username((String) input.get("username"))
                .email((String) input.get("email"))
                .password((String) input.get("password"))
                .enabled(input.get("enabled") == null || (Boolean) input.get("enabled"))
                .build();
        return utilisateurService.updateUtilisateur(id, user);
    }

    @MutationMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'DELETE_USER')")
    public Boolean deleteUtilisateur(@Argument Long id) {
        utilisateurService.deleteUtilisateur(id);
        return true;
    }

    @MutationMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'WRITE_PROFILE')")
    public Utilisateur assignProfileToUtilisateur(@Argument Long utilisateurId, @Argument Long profileId) {
        return utilisateurService.assignProfileToUtilisateur(utilisateurId, profileId);
    }

    @MutationMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'WRITE_PROFILE')")
    public Utilisateur removeProfileFromUtilisateur(@Argument Long utilisateurId, @Argument Long profileId) {
        return utilisateurService.removeProfileFromUtilisateur(utilisateurId, profileId);
    }
}
