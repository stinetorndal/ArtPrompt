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

//Yderste niveau: én post i subject_of. Kan indeholde et digitalt billede
public class SubjectOfDTO {

    @JsonProperty("digitally_carried_by")
    private List<DigitalObjectDTO> digitallyCarriedBy;

    //Spørger hvert digitalt objekt, om det har et billede
    public String findImageUrl() {
        if (digitallyCarriedBy == null) {
            return null;
        }
        for (DigitalObjectDTO digitalObject : digitallyCarriedBy) {
            String url = digitalObject.findImageUrl();
            if (url != null) {
                return url;
            }
        }
        return null;
    }
}
