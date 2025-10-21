package org.example.test;

import org.example.model.*;
import org.example.repository.ReservationRepository;
import org.example.repository.SalleRepository;
import org.example.service.ReservationService;
import org.example.service.SalleService;
import org.example.util.PaginationResult;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestScenarios {

    private final EntityManagerFactory emf;
    private final SalleService salleService;
    private final ReservationService reservationService;

    public TestScenarios(EntityManagerFactory emf, SalleService salleService, ReservationService reservationService) {
        this.emf = emf;
        this.salleService = salleService;
        this.reservationService = reservationService;
    }

    public void runAllTests() {
        System.out.println("\n=== EXÉCUTION DES SCÉNARIOS DE TEST ===\n");

        testRechercheDisponibilite();
        testRechercheMultiCriteres();
        testPagination();
        testOptimisticLocking();
        testCachePerformance();
    }

    private void testRechercheDisponibilite() {
        System.out.println("--- Test de recherche de disponibilité ---");
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusHours(2);
        List<Salle> salles = salleService.findAvailableSalles(start, end);
        System.out.println("Salles disponibles : " + salles.size());
    }

    private void testRechercheMultiCriteres() {
        System.out.println("--- Test de recherche multi-critères ---");
        Map<String, Object> criteria = new HashMap<>();
        criteria.put("capacite", 15);
        List<Salle> salles = salleService.findSallesByCriteria(criteria);
        System.out.println("Salles trouvées : " + salles.size());
    }

    private void testPagination() {
        System.out.println("--- Test de pagination ---");
        PaginationResult<Salle> result = salleService.findSallesWithPagination(1, 1);
        System.out.println("Total pages : " + result.getTotalPages());
        System.out.println("Current page : " + result.getCurrentPage());
        System.out.println("Page size : " + result.getPageSize());
        System.out.println("Total elements : " + result.getTotalElements());
    }

    private void testOptimisticLocking() {
        System.out.println("--- Test de verrouillage optimiste ---");
        EntityManager em1 = emf.createEntityManager();
        EntityManager em2 = emf.createEntityManager();

        try {
            em1.getTransaction().begin();
            Salle salle1 = em1.find(Salle.class, 1L);
            salle1.setNom("Salle 101 Modifiée");

            em2.getTransaction().begin();
            Salle salle2 = em2.find(Salle.class, 1L);
            salle2.setNom("Salle 101 Modifiée 2");
            em2.getTransaction().commit();

            em1.getTransaction().commit();
        } catch (OptimisticLockException e) {
            System.out.println("Verrouillage optimiste détecté !");
        } finally {
            if (em1.getTransaction().isActive()) {
                em1.getTransaction().rollback();
            }
            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }
            em1.close();
            em2.close();
        }
    }

    private void testCachePerformance() {
        System.out.println("--- Test de performance du cache ---");
        long startTime = System.currentTimeMillis();
        salleService.findSalleById(1L);
        long endTime = System.currentTimeMillis();
        System.out.println("Temps de chargement initial : " + (endTime - startTime) + "ms");

        startTime = System.currentTimeMillis();
        salleService.findSalleById(1L);
        endTime = System.currentTimeMillis();
        System.out.println("Temps de chargement depuis le cache : " + (endTime - startTime) + "ms\n");
    }
}
