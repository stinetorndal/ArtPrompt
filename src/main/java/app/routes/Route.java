package app.routes;

import app.controllers.*;

import io.javalin.apibuilder.EndpointGroup;

import static io.javalin.apibuilder.ApiBuilder.path;
import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.post;
import static io.javalin.apibuilder.ApiBuilder.put;
import static io.javalin.apibuilder.ApiBuilder.delete;

//Her ligger alle routes og controllerne instantieres, applikationens vejkort
//Route er bindeled mellem controller og Javalin-server
public class Route {

    private final UserController userController;
    private final PromptWordController promptWordController;
    private final UnsplashController unsplashController;
    private final SavedImageController savedImageController;
    private final NoteController noteController;
    private final RijksmuseumController rijksmuseumController;
    private final SavedPaintingController savedPaintingController;
    private final HealthController healthController;
    private final PaintingController paintingController;

    public Route(UserController userController, PromptWordController promptWordController,
                 UnsplashController unsplashController, SavedImageController savedImageController,
                 NoteController noteController, RijksmuseumController rijksmuseumController,
                 SavedPaintingController savedPaintingController, HealthController healthController,
                 PaintingController paintingController) {
        this.userController = userController;
        this.promptWordController = promptWordController;
        this.unsplashController = unsplashController;
        this.savedImageController = savedImageController;
        this.noteController = noteController;
        this.rijksmuseumController = rijksmuseumController;
        this.savedPaintingController = savedPaintingController;
        this.healthController = healthController;
        this.paintingController = paintingController;
    }

    public EndpointGroup getRoutes() {
        return () -> {
            //Welcome
            get("/", ctx -> ctx.result("Welcome to ArtPrompt API"), Role.ANYONE);
            get("/health", healthController::check, Role.ANYONE);

            path("/api/v1", () -> {

                //auth-endpoints = email+login
                path("/auth", () -> { //standard for Authentication = email + pw. Javalin sætter flg sammen:
                    post("/register", userController::register, Role.ANYONE);
                    post("/login", userController::login, Role.ANYONE);
                });

                // Prompt endpoints
                path("/prompts", () -> {
                    get("/categories", promptWordController::getCategories, Role.ANYONE);
                    get("/random", promptWordController::getRandomPrompt, Role.ANYONE);
                    post("/words", promptWordController::addWord, Role.ADMIN);
                });

                // Unsplash endpoints
                path("/unsplash", () -> {
                    get("/color", unsplashController::getPicturesByColor, Role.ANYONE);
                });

                //SavedImage endpoints
                path("/images", () -> {
                    post("/save", savedImageController::saveImage, Role.USER, Role.ADMIN);
                    get("/user/{userId}", savedImageController::getSavedImagesByUser, Role.USER, Role.ADMIN);
                    delete("/{id}", savedImageController::deleteImage, Role.USER, Role.ADMIN);
                });

                //Note endpoints
                path("/notes", () -> {
                    post("/save", noteController::saveNote, Role.USER, Role.ADMIN);
                    get("/user/{userId}", noteController::getSavedNotesByUser, Role.USER, Role.ADMIN);
                    put("/{id}", noteController::updateNote, Role.USER, Role.ADMIN);
                    delete("/{id}", noteController::deleteNote, Role.USER, Role.ADMIN);
                });

                // Rijksmuseum endpoints
                //fetch-all SKAL være POST. GET må kun hente, ikke ændre og her gemmes i DB = post
                path("/rijksmuseum", () -> {
                    get("/artist", rijksmuseumController::getPaintingsByArtist, Role.ADMIN);
                    post("/fetch-all", rijksmuseumController::fetchAllConcurrently, Role.ADMIN);
                });

                // paintings endpoint - offentligt endpoint, henter malerier fra DB
                path("/paintings", () -> {
                    get("/random", paintingController::getRandomPaintings, Role.ANYONE);
                    get("/artists", paintingController::getArtists, Role.ANYONE);
                });
                //SavedPainting endpoints
                path("/paintings", () -> {
                    post("/save", savedPaintingController::savePainting, Role.USER, Role.ADMIN);
                    get("/user/{userId}", savedPaintingController::getSavedPaintingsByUser, Role.USER, Role.ADMIN);
                    delete("/{id}", savedPaintingController::deletePainting, Role.USER, Role.ADMIN);
                });
            });
        };
    }
}
