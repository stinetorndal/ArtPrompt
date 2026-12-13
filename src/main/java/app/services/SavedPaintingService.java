package app.services;

import app.dao.SavedPaintingDAO;
import app.dao.UserDAO;
import app.dtos.savedpaintings.SavedPaintingDTO;
import app.entities.SavedPainting;
import app.entities.User;
import app.exceptions.ApiException;
import app.mappers.SavedPaintingMapper;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

//Denne klasse håndterer brugerens gemte malerier: gem et maleri og hent mine gemte malerier.
//Kataloget med alle malerier ligger i PaintingCatalogService
public class SavedPaintingService {
    private static final Logger logger = LoggerFactory.getLogger(SavedPaintingService.class);
    private final SavedPaintingDAO savedPaintingDAO;
    private final UserDAO userDAO;
    private final SavedPaintingMapper savedPaintingMapper;

    public SavedPaintingService(EntityManagerFactory emf) {
        this.savedPaintingDAO = new SavedPaintingDAO(emf);
        this.userDAO = new UserDAO(emf);
        this.savedPaintingMapper = new SavedPaintingMapper();
    }

    //slår bruger op via dto, opretter entitet, gemmer i DAO, returnerer savedPaintingDTO
    public SavedPaintingDTO savePaintingForUser(SavedPaintingDTO dto) {
        User user = userDAO.findById(dto.getUserId());
        if (user == null) {
            logger.warn("Der findes ikke en bruger med det ID {}", dto.getUserId());
            throw new ApiException(404, "Brugeren blev ikke fundet med ID: " + dto.getUserId());
        }
        // Sikkerhedsventil: Check om maleriet allerede er gemt af denne bruger
        boolean alreadySaved = savedPaintingDAO.hasPaintingAlreadyBeenSavedByThisUserId(
                dto.getExternalId(),
                dto.getUserId()
        );
        if (alreadySaved) {
            logger.warn("Forsøg på at gemme dublet; externalId '{}' er allerede gemt for user ID {}",
                    dto.getExternalId(), dto.getUserId());
            // 409 betyder "findes allerede"
            throw new ApiException(409, "Dette maleri er allerede gemt på din liste.");
        }
        SavedPainting paintingToSave = savedPaintingMapper.toEntity(dto, user);

        SavedPainting savedEntity = savedPaintingDAO.create(paintingToSave);
        return savedPaintingMapper.toDTO(savedEntity);
    }

    //Henter liste af entiteter fra DAO og mapper dem
    public List<SavedPaintingDTO> getSavedPaintingsByUserId(Long userId) {
        List<SavedPainting> paintings = savedPaintingDAO.findPaintingsByUserId(userId);
        List<SavedPaintingDTO> dtos = new ArrayList<>();
        for (SavedPainting painting : paintings) {
            dtos.add(savedPaintingMapper.toDTO(painting));
        }
        return dtos;
    }

    //Finder ejeren af et gemt maleri, så controlleren kan tjekke adgang
    public Long getOwnerId(Long id){
        return findPaintingOrThrow(id).getUser().getId();
    }
    //Sletter et gemt maleri
    public void deletePainting(Long id) {
        findPaintingOrThrow(id);
        savedPaintingDAO.delete(id);
    }

    //Henter maleriet eller kaster 404, hvis det ikke findes
    private SavedPainting findPaintingOrThrow(Long id) {
        SavedPainting painting = savedPaintingDAO.findById(id);
        if (painting == null) {
            throw new ApiException(404, "Billedet blev ikke fundet med ID: " + id);
        }
        return painting;
    }
}