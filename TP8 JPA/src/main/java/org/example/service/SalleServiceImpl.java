package org.example.service;

import org.example.model.Salle;
import org.example.repository.SalleRepository;
import org.example.util.PaginationResult;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleServiceImpl implements SalleService {

    private final EntityManager em;
    private final SalleRepository salleRepository;

    public SalleServiceImpl(EntityManager em, SalleRepository salleRepository) {
        this.em = em;
        this.salleRepository = salleRepository;
    }

    @Override
    public Salle createSalle(Salle salle) {
        return salleRepository.save(salle);
    }

    @Override
    public Salle findSalleById(Long id) {
        return salleRepository.findById(id);
    }

    @Override
    public List<Salle> findAllSalles() {
        return salleRepository.findAll();
    }

    @Override
    public List<Salle> findSallesByCriteria(Map<String, Object> criteria) {
        return salleRepository.findByCriteria(criteria);
    }

    @Override
    public PaginationResult<Salle> findSallesWithPagination(int page, int size) {
        List<Salle> allSalles = salleRepository.findAll();
        int totalElements = allSalles.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        List<Salle> paginatedSalles = allSalles.subList((page - 1) * size, Math.min(page * size, totalElements));

        return new PaginationResult<>(paginatedSalles, totalPages, page, size, totalElements);
    }

    @Override
    public List<Salle> findAvailableSalles(LocalDateTime start, LocalDateTime end) {
        return em.createQuery(
                "SELECT s FROM Salle s WHERE s.id NOT IN (" +
                        "SELECT r.salle.id FROM Reservation r WHERE r.dateDebut < :end AND r.dateFin > :start" +
                        ")", Salle.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }
}
