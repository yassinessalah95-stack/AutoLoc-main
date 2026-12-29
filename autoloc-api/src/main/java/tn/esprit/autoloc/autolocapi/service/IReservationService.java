package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.ReservationDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    ReservationDTO create(ReservationDTO reservationDTO);
    ReservationDTO findById(Long id);
    List<ReservationDTO> findAll();
    ReservationDTO update(Long id, ReservationDTO reservationDTO);
    void deleteById(Long id);

    List<ReservationDTO> findByClientEtVehicule(
            Long clientId,
            Long vehiculeId,
            LocalDate dateFinMin,
            LocalDate dateFinMax);
}
