    package app.services;

    import app.dao.PaintingDAO;
    import app.dtos.savedpaintings.SavedPaintingDTO;
    import app.entities.Painting;
    import jakarta.persistence.EntityManagerFactory;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;

    import java.util.List;

    //DEnne klasse gemmer fetchede billeder fra Rijksmuseum i DB og checker om de findes i forvejen
    public class SaveFetchedPaintingsService {
        private static final Logger logger = LoggerFactory.getLogger(SaveFetchedPaintingsService.class);
        private final PaintingDAO paintingDAO;

        public SaveFetchedPaintingsService(EntityManagerFactory emf) {
            this.paintingDAO = new PaintingDAO(emf);
        }

                // Gemmer nye malerier. Findes maleriet allerede, men mangler billede, opdateres det
        public int saveAllNewPaintings(List<SavedPaintingDTO> paintings) {
            int savedCount = 0;
            int updatedCount = 0;

            for (SavedPaintingDTO dto : paintings) {
                Painting existing = paintingDAO.findByExternalId(dto.getExternalId());

                if (existing == null) {
                    paintingDAO.create(toEntity(dto));
                    savedCount++;
                } else if (isMissingUrl(existing, dto)) {
                    existing.setUrl(dto.getUrl());
                    paintingDAO.update(existing);
                    updatedCount++;
                }
            }
            logger.info("Gemte {} nye og opdaterede {} malerier ud af {} hentede",
                    savedCount, updatedCount, paintings.size());
            return savedCount + updatedCount;
        }

        // Laver en DTO om til en entitet, der kan gemmes
        private Painting toEntity(SavedPaintingDTO dto) {
            Painting painting = new Painting();
            painting.setExternalId(dto.getExternalId());
            painting.setTitle(dto.getTitle());
            painting.setArtist(dto.getArtist());
            painting.setUrl(dto.getUrl());
            painting.setYear(dto.getYear());
            return painting;
        }

        // Mangler det gemte maleri et billede, som vi nu har fundet?
        private boolean isMissingUrl(Painting existing, SavedPaintingDTO dto) {
            return existing.getUrl() == null && dto.getUrl() != null;
        }
    }
