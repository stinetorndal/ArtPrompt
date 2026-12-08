package app.dao;

import app.entities.PromptCategory;
import app.entities.PromptWord;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

//Denne klasse håndterer PromptWord-persistens
public class PromptWordDAO {
    private static final Logger logger = LoggerFactory.getLogger(PromptWordDAO.class);

    private final EntityManagerFactory emf;

    public PromptWordDAO(EntityManagerFactory emf) {
        this.emf = emf;
    }

    //getRandomWordByCategory
    //Henter alle ord fra databasen og bruger Random til at vælge vilkårligt
    public List<PromptWord> getWordByCategory(PromptCategory category) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(  //Vi leder efter et PromptWord-objekt
                            "SELECT p FROM PromptWord p WHERE p.category = :category", PromptWord.class)
                    .setParameter("category", category)
                    .getResultList();
        }
    }

    //Gemmer et nyt ord i Hetzner DB
    public PromptWord create(PromptWord promptWord) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            em.persist(promptWord);
            em.getTransaction().commit();
            return promptWord;
        }
    }

    //Tjekker om ordet allerede findes i kategorien. Store og små bogstaver tæller ikke
    public boolean doesWordAlreadyExistInCategory(PromptCategory category, String word) {
        try (EntityManager em = emf.createEntityManager()) {
            Long count = em.createQuery(
                    // count(p) tæller rækker isf at hente dem. Det er hurtigere, når jeg vil vide OM noget findes
                     "SELECT COUNT(p) FROM PromptWord p " +
                             "WHERE p.category = :category " +
                             "AND LOWER(p.word) = LOWER(:word)", Long.class)
                    .setParameter("category", category)
                    .setParameter("word", word)
                    .getSingleResult();
            return  count > 0;
            }
    }

}