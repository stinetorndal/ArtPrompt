package app.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Painting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;

    // Skal bruges til at vise thumbnail i frontend
    private String url;
    private String artist;
    private String title;
    private int year;

    public Painting(Long id, String externalId, String url, String artist, String title, int year) {
        this.id = id;
        this.externalId = externalId;
        this.url = url;
        this.artist = artist;
        this.title = title;
        this.year = year;
    }
}