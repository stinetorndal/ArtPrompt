package app.services;

import app.dao.PromptWordDAO;
import app.dtos.promptword.NewPromptWordDTO;
import app.entities.PromptWord;
import app.exceptions.ApiException;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//Denne klasse lader admin tilføje nye ord til kategorierne
public class PromptWordAdminService {
    private static final Logger logger = LoggerFactory.getLogger(PromptWordAdminService.class);
    private final PromptWordDAO promptWordDAO;

    public PromptWordAdminService(EntityManagerFactory emf) {
        this.promptWordDAO = new PromptWordDAO(emf);
    }

    //Opretter et nyt ord i en kategori, hvis det er gyldigt og ikke findes i forvejen
    public NewPromptWordDTO addWord(NewPromptWordDTO dto) {
        if (dto == null || dto.promptCategory() == null) {
            throw new ApiException(400, "Vælg en gyldig kategori");
        }
        String word = (dto.word() == null) ? "" : dto.word().trim();
        if (word.isEmpty()) {
            throw new ApiException(400, "Ordet må ikke være tomt");
        }
        if (promptWordDAO.doesWordAlreadyExistInCategory(dto.promptCategory(), word)) {
            logger.warn("Ordet '{}' findes allerede i kategorien {}", word, dto.promptCategory());
            throw new ApiException(409, "Ordet findes allerede i denne kategori");
        }
        PromptWord saved = promptWordDAO.create(new PromptWord(dto.promptCategory(), word));
        logger.info("Admin tilføjede ordet '{}' til kategorien {}", saved.getWord(), saved.getCategory());
        return new NewPromptWordDTO(saved.getCategory(), saved.getWord());
    }
}