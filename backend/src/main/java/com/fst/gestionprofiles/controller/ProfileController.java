package com.fst.gestionprofiles.controller;

import com.fst.gestionprofiles.entity.Profile;
import com.fst.gestionprofiles.service.ProfileService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/profiles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GET
    public List<Profile> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GET
    @Path("/{id}")
    public Profile getProfileById(@PathParam("id") Long id) {
        return profileService.getProfileById(id);
    }

    @POST
    public Response createProfile(Profile profile) {
        Profile created = profileService.createProfile(profile);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Profile updateProfile(@PathParam("id") Long id, Profile profile) {
        return profileService.updateProfile(id, profile);
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProfile(@PathParam("id") Long id) {
        profileService.deleteProfile(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{profileId}/droits/{droitId}")
    public Profile addDroitToProfile(@PathParam("profileId") Long profileId,
                                     @PathParam("droitId") Long droitId) {
        return profileService.addDroitToProfile(profileId, droitId);
    }

    @DELETE
    @Path("/{profileId}/droits/{droitId}")
    public Profile removeDroitFromProfile(@PathParam("profileId") Long profileId,
                                          @PathParam("droitId") Long droitId) {
        return profileService.removeDroitFromProfile(profileId, droitId);
    }
}
