package org.example.service;

import org.example.model.Salle;
import org.example.util.PaginationResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleService {
    Salle createSalle(Salle salle);
    Salle findSalleById(Long id);
    List<Salle> findAllSalles();
    List<Salle> findSallesByCriteria(Map<String, Object> criteria);
    PaginationResult<Salle> findSallesWithPagination(int page, int size);
    List<Salle> findAvailableSalles(LocalDateTime start, LocalDateTime end);
}
