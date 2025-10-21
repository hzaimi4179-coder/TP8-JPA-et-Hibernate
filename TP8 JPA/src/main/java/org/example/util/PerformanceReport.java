package org.example.util;

import org.hibernate.Session;
import org.hibernate.stat.Statistics;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class PerformanceReport {

    private final EntityManagerFactory emf;
    private final Map<String, TestResult> results = new HashMap<>();

    public PerformanceReport(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public void runPerformanceTests() {
        System.out.println("Exécution des tests de performance...");

        resetStatistics();

        testPerformance("Recherche de salles disponibles", () -> {
            EntityManager em = emf.createEntityManager();
            try {
                LocalDateTime start = LocalDateTime.now().plusDays(1);
                LocalDateTime end = start.plusHours(2);

                return em.createQuery(
                        "SELECT s FROM org.example.model.Salle s WHERE s.id NOT IN (" +
                                "SELECT r.salle.id FROM org.example.model.Reservation r WHERE r.dateDebut < :end AND r.dateFin > :start" +
                                ")", org.example.model.Salle.class)
                        .setParameter("start", start)
                        .setParameter("end", end)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        generateReport();
    }

    private void resetStatistics() {
        EntityManager em = emf.createEntityManager();
        try {
            Session session = em.unwrap(Session.class);
            session.getSessionFactory().getStatistics().clear();
        } finally {
            em.close();
        }
    }

    private void testPerformance(String testName, Supplier<Object> test) {
        long startTime = System.currentTimeMillis();
        Object result = test.get();
        long endTime = System.currentTimeMillis();

        EntityManager em = emf.createEntityManager();
        try {
            Statistics stats = em.unwrap(Session.class).getSessionFactory().getStatistics();
            results.put(testName, new TestResult(endTime - startTime, stats, result));
        } finally {
            em.close();
        }
    }

    private void generateReport() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("performance_report.txt"))) {
            writer.println("=== RAPPORT DE PERFORMANCE ===");
            writer.println("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("=================================");

            for (Map.Entry<String, TestResult> entry : results.entrySet()) {
                writer.println("\nTest: " + entry.getKey());
                writer.println(entry.getValue());
                writer.println("----------------------------------");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class TestResult {
        private final long executionTime;
        private final Statistics stats;
        private final Object result;

        public TestResult(long executionTime, Statistics stats, Object result) {
            this.executionTime = executionTime;
            this.stats = stats;
            this.result = result;
        }

        @Override
        public String toString() {
            return "Temps d\'exécution: " + executionTime + "ms\n" +
                    "Nombre de requêtes: " + stats.getQueryExecutionCount() + "\n" +
                    "Entités chargées: " + stats.getEntityLoadCount() + "\n" +
                    "Hits du cache: " + stats.getSecondLevelCacheHitCount() + "\n" +
                    "Miss du cache: " + stats.getSecondLevelCacheMissCount();
        }
    }
}
