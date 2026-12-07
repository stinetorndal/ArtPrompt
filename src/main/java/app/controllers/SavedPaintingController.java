package app.controllers;

import app.dtos.savedpaintings.SavedPaintingDTO;
import app.services.SavedPaintingService;
import app.utils.RequestUtil;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

//Denne klasse håndterer bruger ift malerier fra databasen, fetchet fra Rijksmuseum
public class SavedPaintingController {

    private static final Logger logger = LoggerFactory.getLogger(SavedPaintingController.class);
    private final SavedPaintingService savedPaintingService;

    public SavedPaintingController(SavedPaintingService savedPaintingService) {
        this.savedPaintingService = savedPaintingService;
    }
    //Gemmer malerie fra Rijksmuseum(i DB). Bruger kommer fra token, userId i body ignoreres
    public void savePainting(Context ctx) {

        SavedPaintingDTO inputDTO = ctx.bodyAsClass(SavedPaintingDTO.class);

        inputDTO.setUserId(RequestUtil.getAuthenticatedUserId(ctx));
        SavedPaintingDTO resultDTO = savedPaintingService.savePaintingForUser(inputDTO);

        logger.info("Gemte billede for bruger ID: {}", resultDTO.getUserId());
        ctx.status(201).json(resultDTO);
    }

    //Henter de billeder, given bruger har gemt
    public void getSavedPaintingsByUser(Context ctx) {
        Long userId = RequestUtil.getLongPathParam(ctx, "userId");
        RequestUtil.ensureOwnerIsAdminOrUser(ctx, userId);
        List<SavedPaintingDTO> paintingDTOs = savedPaintingService.getSavedPaintingsByUserId(userId);
        logger.info("Hentede {} gemte billeder for bruger ID: {}", paintingDTOs.size(), userId);

        ctx.status(200).json(paintingDTOs);
    }
    //Sletter et gemt maleri. Kun ejeren eller en admin må slette den
    public void deletePainting(Context ctx) {
        Long id = RequestUtil.getLongPathParam(ctx, "id");
        Long ownerId = savedPaintingService.getOwnerId(id);
        RequestUtil.ensureOwnerIsAdminOrUser(ctx, ownerId);
        savedPaintingService.deletePainting(id);
        logger.info("Slettede gemt maleri med ID: {}", id);
        ctx.status(204);
    }

}
