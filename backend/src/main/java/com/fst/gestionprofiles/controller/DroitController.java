package com.fst.gestionprofiles.controller;

import com.fst.gestionprofiles.entity.Droit;
import com.fst.gestionprofiles.service.DroitService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Path("/droits")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DroitController {

    @Autowired
    private DroitService droitService;

    @GET
    public List<Droit> getAllDroits() {
        return droitService.getAllDroits();
    }

    @GET
    @Path("/{id}")
    public Droit getDroitById(@PathParam("id") Long id) {
        return droitService.getDroitById(id);
    }

    @POST
    public Response createDroit(Droit droit) {
        Droit created = droitService.createDroit(droit);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Droit updateDroit(@PathParam("id") Long id, Droit droit) {
        return droitService.updateDroit(id, droit);
    }

    @DELETE
    @Path("/{id}")
    public Response deleteDroit(@PathParam("id") Long id) {
        droitService.deleteDroit(id);
        return Response.noContent().build();
    }
}
