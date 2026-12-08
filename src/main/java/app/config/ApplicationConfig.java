package app.config;

import app.controllers.*;
import app.dao.UserDAO;
import app.dtos.MessageDTO;
import app.exceptions.ApiException;
import app.mappers.SavedPaintingMapper;
import app.routes.Route;
import app.utils.RequestUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import app.services.*;
import io.javalin.Javalin;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


//Konfigurerer og opretter Javalin-server + starter den og returnerer app-instans
// Afhængighedskæden: EMF -> DAO -> Service -> Controller -> Route
public class ApplicationConfig {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationConfig.class);

    public static Javalin startServer(int port) {

        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        UserDAO userDAO = new UserDAO(emf);
        UserService userService = new UserService(userDAO);
        UserController userController = new UserController(userService);

        PromptService promptService = new PromptService(emf);
        PromptWordController promptWordController = new PromptWordController(promptService, new PromptWordAdminService(emf));

        UnsplashService unsplashService = new UnsplashService();
        UnsplashController unsplashController = new UnsplashController(unsplashService);

        SavedImageService savedImageService = new SavedImageService(emf);
        SavedImageController savedImageController = new SavedImageController(savedImageService);

        NoteService noteService = new NoteService(emf);
        NoteController noteController = new NoteController(noteService);

        RijksmuseumService rijksmuseumService = new RijksmuseumService();
        SavedPaintingMapper savedPaintingMapper = new SavedPaintingMapper();
        PaintingsFetcherService fetcherService = new PaintingsFetcherService(rijksmuseumService);
        SaveFetchedPaintingsService saveFetchedPaintingsService = new SaveFetchedPaintingsService(emf);
        RijksmuseumController rijksmuseumController = new RijksmuseumController(
                rijksmuseumService,
                savedPaintingMapper,
                fetcherService,
                saveFetchedPaintingsService
        );

        SavedPaintingService savedPaintingService = new SavedPaintingService(emf);
        SavedPaintingController savedPaintingController = new SavedPaintingController(savedPaintingService);

        PaintingCatalogService paintingCatalogService = new PaintingCatalogService(emf);
        PaintingController paintingController = new PaintingController(paintingCatalogService);

        SecurityController securityController = new SecurityController();

        RateLimitController rateLimitController = new RateLimitController();

        HealthController healthController = new HealthController(emf);

        Route route = new Route(
                userController,
                promptWordController,
                unsplashController,
                savedImageController,
                noteController,
                rijksmuseumController,
                savedPaintingController,
                healthController,
                paintingController
                );

        // 2. Opret Javalin
        Javalin app = Javalin.create(config -> {
            config.router.apiBuilder(route.getRoutes());
            config.bundledPlugins.enableRouteOverview("/api/v1/routes");
            // CORS: giver frontenden lov til at kalde API'et fra en anden adresse.
            // localhost:5173 er under udvikling, artprompt.torndalchristensen.dk er den deployede frontend
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(rule -> {
                    rule.allowHost("http://localhost:5173", "https://artprompt.torndalchristensen.dk");
                });
            });
            // Svarer pænt på OPTIONS-requests til alle routes (preflight)
            config.bundledPlugins.enableHttpAllowedMethodsOnRoutes();
        });

        // 3. Global Rate Limiting på alle API'routes
        app.before("/api/*", rateLimitController::handleRateLimit);

        // 4. Tilknyt sikkerhedscheck efter oprettelsen af app
        app.beforeMatched(securityController::authenticate);
        app.beforeMatched(securityController::authorize);


        // Globale exception handling
        app.exception(ApiException.class, (e, ctx) -> {
            ctx.status(e.getCode());
            ctx.json(new MessageDTO(e.getMessage()));
        });
        app.exception(JsonProcessingException.class, (e, ctx) ->{
           logger.warn("Ugyldigt JSON-format fra IP: {} på rute {}", RequestUtil.getClientIp(ctx), ctx.path());
           ctx.status(400);
            ctx.json(new MessageDTO("Ugyldigt JSON-format"));
        });
        // Fanger alle uventede exceptions og logger dem med fuldt stacktrace
        app.exception(Exception.class, (e, ctx) -> {
            logger.error("Uventet serverfejl på rute {}: ", ctx.path(), e);
            ctx.status(500);
            ctx.json(new MessageDTO("Der opstod en intern serverfejl"));
        });

        return app.start(port);
    }

    public static void stopServer(Javalin app) {
        if (app != null) {
            app.stop();
        }
    }
}