package org.example;

import org.example.repository.ReservationRepository;
import org.example.repository.ReservationRepositoryImpl;
import org.example.repository.SalleRepository;
import org.example.repository.SalleRepositoryImpl;
import org.example.service.ReservationService;
import org.example.service.ReservationServiceImpl;
import org.example.service.SalleService;
import org.example.service.SalleServiceImpl;
import org.example.test.TestScenarios;
import org.example.util.DataInitializer;
import org.example.util.DatabaseMigrationTool;
import org.example.util.PerformanceReport;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("=== APPLICATION DE RÉSERVATION DE SALLES ===");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hibernate-performance");
        EntityManager em = emf.createEntityManager();

        try {
            SalleRepository salleRepository = new SalleRepositoryImpl(em);
            SalleService salleService = new SalleServiceImpl(em, salleRepository);

            ReservationRepository reservationRepository = new ReservationRepositoryImpl(em);
            ReservationService reservationService = new ReservationServiceImpl(em, reservationRepository);

            Scanner scanner = new Scanner(System.in);
            while (true) {0
                System.out.println("\nQue souhaitez-vous faire ?");
                System.out.println("1. Initialiser les données");
                System.out.println("2. Exécuter les scénarios de test");
                System.out.println("3. Exécuter la migration de la base de données");
                System.out.println("4. Générer un rapport de performance");
                System.out.println("0. Quitter");

                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        new DataInitializer(emf).initializeData();
                        break;
                    case 2:
                        new TestScenarios(emf, salleService, reservationService).runAllTests();
                        break;
                    case 3:
                        new DatabaseMigrationTool("jdbc:h2:mem:testdb", "sa", "").executeMigration();
                        break;
                    case 4:
                        new PerformanceReport(emf).runPerformanceTests();
                        break;
                    case 0:
                        System.out.println("Au revoir !");
                        return;
                    default:
                        System.out.println("Choix invalide.");
                }
            }
        } finally {
            em.close();
            emf.close();
        }
    }
}