package app.entities;

public enum ArtistCategory {
    APPEL("Karel Appel"),
    AVERCAMP("Hendrick Avercamp"),
    BOL("Ferdinand Bol"),
    BOLLONGIER("Hans Bollongier"),
    BREITNER("George Hendrik Breitner"),
    BRUEGHEL("Jan Brueghel"),
    DOU("Gerrit Dou"),
    GOYEN("Jan van Goyen"),
    RUYSCH("Rachel Ruysch"),
    HALS("Frans Hals"),
    HOOCH("Pieter de Hooch"),
    ISRAELS("Jozef Israëls"),
    KOSON("Ohara Koson"),
    LEEN("Willem van Leen"),
    LEYSTER("Judith Leyster"),
    MARIS("Jacob Maris"),
    MAUVE("Anton Mauve"),
    MESDAG("Hendrik Willem Mesdag"),
    REMBRANDT("Rembrandt van Rijn"),
    RUISDAEL("Jacob Isaacksz van Ruisdael"),
    SAFTLEVEN("Herman Saftleven"),
    STEEN("Jan Havicksz. Steen"),
    TOOROP("Jan Toorop"),
    VAN_GOGH("Vincent van Gogh"),
    VELDE("Willem van de Velde (II)"),
    VERMEER("Johannes Vermeer"),
    WITSEN("Willem Witsen");

    //Konstruktør og getter fordi mine enum-værdier og Rikjsmuseums API ikke er de samme
    //Og for at undgå if else, toLowerCase mv
    private final String apiQuery;

    ArtistCategory(String apiQuery) {
        this.apiQuery = apiQuery;
    }

    public String getApiQuery() {
        return apiQuery;
    }
}

