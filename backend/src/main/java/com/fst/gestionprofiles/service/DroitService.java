package com.fst.gestionprofiles.service;

import com.fst.gestionprofiles.entity.Droit;
import java.util.List;

public interface DroitService {
    Droit createDroit(Droit droit);
    Droit updateDroit(Long id, Droit droit);
    void deleteDroit(Long id);
    Droit getDroitById(Long id);
    List<Droit> getAllDroits();
}
