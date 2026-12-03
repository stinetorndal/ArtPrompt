package app.dtos.rijksmuseum;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

//Mellemste niveau: et digitalt objekt med en liste af adresser
public class DigitalObjectDTO {

    @JsonProperty("access_point")
    private List<AccessPointDTO> accessPoint;

    //Finder den første adresse, der er et billede. Giver null, hvis der ingen er
    public String findImageUrl() {
        if (accessPoint == null) {
            return null;
        }
        for (AccessPointDTO point : accessPoint) {
            if (point.isImage()) {
                return point.getId();
            }
        }
        return null;
    }
}