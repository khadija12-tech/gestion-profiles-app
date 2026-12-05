package com.fst.gestionprofiles.repository;

import com.fst.gestionprofiles.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByNom(String nom);
    boolean existsByNom(String nom);
}
