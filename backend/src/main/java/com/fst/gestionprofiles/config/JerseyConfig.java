package com.fst.gestionprofiles.config;

import com.fst.gestionprofiles.controller.AuthController;
import com.fst.gestionprofiles.controller.DroitController;
import com.fst.gestionprofiles.controller.ProfileController;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(AuthController.class);
        register(ProfileController.class);
        register(DroitController.class);
    }
}
