package org.example.repository;

import org.example.model.Salle;
import java.util.List;
import java.util.Map;

public interface SalleRepository {
    Salle save(Salle salle);
    Salle findById(Long id);
    List<Salle> findAll();
    List<Salle> findByCriteria(Map<String, Object> criteria);
}
