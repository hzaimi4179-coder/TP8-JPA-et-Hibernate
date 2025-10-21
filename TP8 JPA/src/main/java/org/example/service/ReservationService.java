package org.example.service;

import org.example.model.Reservation;
import java.util.List;

public interface ReservationService {
    Reservation createReservation(Reservation reservation);
    Reservation findReservationById(Long id);
    List<Reservation> findAllReservations();
}
