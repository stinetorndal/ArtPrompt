package app.controllers;

import app.dtos.savedpaintings.SavedPaintingDTO;
import app.entities.ArtistCategory;
import app.exceptions.ApiException;
import app.services.PaintingCatalogService;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

//Denne klasse håndterer kataloget med malerier: tilfældige malerier og listen over kunstnere.
//Kræver ikke login
public class PaintingController {
    private static final Logger logger = LoggerFactory.getLogger(PaintingController.class);
    private static final int RANDOM_LIMIT = 5;
    private final PaintingCatalogService catalogService;

    public PaintingController(PaintingCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    //Henter 5 tilfældige malerier. Med ?artist=HALS kun malerier af den kunstner
    public void getRandomPaintings(Context ctx) {
        ArtistCategory artist = parseArtist(ctx.queryParam("artist"));
        List<SavedPaintingDTO> paintings = catalogService.getRandomPaintings(RANDOM_LIMIT, artist);
        logger.info("Hentede {} tilfældige malerier", paintings.size());
        ctx.status(200).json(paintings);
    }

    //Sender listen over alle kunstnere til frontendens dropdown
    public void getArtists(Context ctx) {
        ctx.status(200).json(catalogService.getArtists());
    }

    //Laver ?artist=HALS om til en enum. Mangler den, gives null. Er den ugyldig, svares 400
    private ArtistCategory parseArtist(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ArtistCategory.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new ApiException(400, "Ugyldig kunstner: " + value);
        }
    }
}