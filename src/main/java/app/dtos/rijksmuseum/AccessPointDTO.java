package app.dtos.rijksmuseum;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

//Inderste niveau i Rijksmuseums billede-data. id er adressen, fx til billedet
public class AccessPointDTO {

    @JsonProperty("id")
    private String id;

    //Er dette et billede? Rijksmuseum lægger billeder på en iiif-adresse
    public boolean isImage() {
        return id != null && id.contains("iiif");
    }
}