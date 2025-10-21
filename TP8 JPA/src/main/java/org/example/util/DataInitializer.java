package org.example.util;

import org.example.model.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;

public class DataInitializer {

    private final EntityManagerFactory emf;
    private final Random random = new Random();

    public DataInitializer(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void initializeData() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Equipement[] equipements = createEquipements(em);
            Utilisateur[] utilisateurs = createUtilisateurs(em);
            Salle[] salles = createSalles(em, equipements);
            createReservations(em, utilisateurs, salles);

            em.getTransaction().commit();
            System.out.println("Données initialisées avec succès !");
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    private Equipement[] createEquipements(EntityManager em) {
        Equipement e1 = new Equipement();
        e1.setNom("Projecteur");
        e1.setDescription("Projecteur HD");
        em.persist(e1);

        Equipement e2 = new Equipement();
        e2.setNom("Tableau blanc");
        e2.setDescription("Tableau blanc magnétique");
        em.persist(e2);

        return new Equipement[]{e1, e2};
    }

    private Utilisateur[] createUtilisateurs(EntityManager em) {
        Utilisateur u1 = new Utilisateur();
        u1.setNom("Dupont");
        u1.setPrenom("Jean");
        u1.setEmail("jean.dupont@example.com");
        em.persist(u1);

        Utilisateur u2 = new Utilisateur();
        u2.setNom("Durand");
        u2.setPrenom("Marie");
        u2.setEmail("marie.durand@example.com");
        em.persist(u2);

        return new Utilisateur[]{u1, u2};
    }

    private Salle[] createSalles(EntityManager em, Equipement[] equipements) {
        Salle s1 = new Salle();
        s1.setNom("Salle 101");
        s1.setCapacite(10);
        s1.getEquipements().add(equipements[0]);
        em.persist(s1);

        Salle s2 = new Salle();
        s2.setNom("Salle 102");
        s2.setCapacite(20);
        s2.getEquipements().add(equipements[0]);
        s2.getEquipements().add(equipements[1]);
        em.persist(s2);

        return new Salle[]{s1, s2};
    }

    private void createReservations(EntityManager em, Utilisateur[] utilisateurs, Salle[] salles) {
        Reservation r1 = new Reservation();
        r1.setSalle(salles[0]);
        r1.setUtilisateur(utilisateurs[0]);
        r1.setDateDebut(LocalDateTime.now().plusDays(1));
        r1.setDateFin(LocalDateTime.now().plusDays(1).plusHours(2));
        em.persist(r1);

        Reservation r2 = new Reservation();
        r2.setSalle(salles[1]);
        r2.setUtilisateur(utilisateurs[1]);
        r2.setDateDebut(LocalDateTime.now().plusDays(2));
        r2.setDateFin(LocalDateTime.now().plusDays(2).plusHours(3));
        em.persist(r2);
    }
}
