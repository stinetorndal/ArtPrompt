package app.controllers;

import app.dtos.promptword.PromptWordDTO;
import app.entities.PromptCategory;
import app.services.PromptService;
import app.utils.RequestUtil;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import app.dtos.promptword.NewPromptWordDTO;
import app.exceptions.ApiException;
import app.services.PromptWordAdminService;

import java.util.List;

//Denne klasse håndterer kategori-prompts-forespørgsler
public class PromptWordController {
    private static final Logger logger = LoggerFactory.getLogger(PromptWordController.class);
    private final PromptService promptService;
    private final PromptWordAdminService promptWordAdminService;

    public PromptWordController(PromptService promptService, PromptWordAdminService promptWordAdminService) {
        this.promptService = promptService;
        this.promptWordAdminService = promptWordAdminService;
    }

    public void getCategories(Context ctx) {
        List<PromptCategory> categories = promptService.getAllCategories();
        ctx.status(200).json(categories);
    }

    //Henter brugervalg fra URL (query parameters) og genererer DTO ud fra valg
    public void getRandomPrompt(Context ctx) {

        PromptCategory cat1 = RequestUtil.getEnumQueryParam(ctx, "cat1", PromptCategory.class);
        PromptCategory cat2 = RequestUtil.getEnumQueryParam(ctx, "cat2", PromptCategory.class);

        PromptWordDTO dto = promptService.generatePromptWordDTO(cat1, cat2);
        logger.info("Genererede prompt-ord for kategorierne {} og {}", cat1.name(), cat2.name());
        ctx.status(200).json(dto);
    }

    //Admin tilføjer et nyt ord. Kun ADMIN har adgang (styres i Route)
    public void addWord(Context ctx) {
        NewPromptWordDTO input;
        try {
            input = ctx.bodyAsClass(NewPromptWordDTO.class);
            //catch fordi hvis admin prøver unknown category, kastes der 400 isf serverfejl 500
        } catch (Exception e) {
            logger.warn("Kunne ikke læse nyt ord fra body: {}", e.getMessage());
            throw new ApiException(400, "Ugyldig kategori eller forkert JSON");
        }
        NewPromptWordDTO result = promptWordAdminService.addWord(input);
        ctx.status(201).json(result);
    }
}
