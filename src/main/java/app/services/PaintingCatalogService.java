package app.services;

import app.dao.PaintingDAO;
import app.dtos.rijksmuseum.ArtistDTO;
import app.dtos.savedpaintings.SavedPaintingDTO;
import app.entities.ArtistCategory;
import app.entities.Painting;
import app.mappers.SavedPaintingMapper;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//Denne klasse håndterer kataloget med alle malerier fra Rijksmuseum:
//tilfældige malerier og listen over kunstnere. Kræver ikke login
public class PaintingCatalogService {
    private static final Logger logger = LoggerFactory.getLogger(PaintingCatalogService.class);
    private final PaintingDAO paintingDAO;
    private final SavedPaintingMapper savedPaintingMapper;

    public PaintingCatalogService(EntityManagerFactory emf) {
        this.paintingDAO = new PaintingDAO(emf);
        this.savedPaintingMapper = new SavedPaintingMapper();
    }

    // Henter et tilfældigt udvalg af malerier. Er artist null, vælges fra alle kunstnere
    public List<SavedPaintingDTO> getRandomPaintings(int limit, ArtistCategory artist) {
        List<Painting> paintings = findPaintings(artist);
        Collections.shuffle(paintings);

        List<SavedPaintingDTO> dtos = new ArrayList<>();
        int count = Math.min(limit, paintings.size());
        for (int i = 0; i < count; i++) {
            dtos.add(savedPaintingMapper.fromCatalogPainting(paintings.get(i)));
        }

        logger.info("Returnerede {} tilfældige malerier fra databasen", dtos.size());
        return dtos;
    }

    // Laver listen over alle kunstnere til frontendens dropdown
    public List<ArtistDTO> getArtists() {
        List<ArtistDTO> artists = new ArrayList<>();
        for (ArtistCategory artist : ArtistCategory.values()) {
            artists.add(new ArtistDTO(artist.name(), artist.getApiQuery()));
        }
        return artists;
    }

    // Henter malerier af én kunstner, eller alle malerier, hvis artist er null
    private List<Painting> findPaintings(ArtistCategory artist) {
        if (artist == null) {
            return new ArrayList<>(paintingDAO.findAll());
        }
        return new ArrayList<>(paintingDAO.findByArtist(artist.getApiQuery()));
    }
}