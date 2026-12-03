package app.dtos.rijksmuseum;

//En kunstner, som frontenden kan vise i en dropdown.
//id er enum-navnet (fx HALS), name er det fulde navn (fx Frans Hals)
public record ArtistDTO(String id, String name) {
}