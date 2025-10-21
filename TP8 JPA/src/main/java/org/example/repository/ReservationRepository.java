package org.example.repository;

import org.example.model.Reservation;
import java.util.List;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Reservation findById(Long id);
    List<Reservation> findAll();
}
