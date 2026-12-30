package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.web.dto.ReservationDTO;
import tn.esprit.autoloc.autolocapi.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final DisponibiliteVehiculeValidator disponibiliteValidator;

    @Override
    public ReservationDTO create(ReservationDTO reservationDTO) {
        if (reservationDTO.getIdReservation() != null) {
            throw new IllegalArgumentException(
                    "Une nouvelle réservation ne doit pas avoir d'identifiant");
        }
        disponibiliteValidator.verifierDates(reservationDTO.getDateDebut(), reservationDTO.getDateFin());
        Reservation reservation = reservationMapper.toEntity(reservationDTO);
        disponibiliteValidator.verifierDisponibilite(reservation.getVehicule(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(), null);
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toDTO(saved);
    }

    @Override
    public ReservationDTO findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return reservationMapper.toDTO(reservation);
    }

    @Override
    public List<ReservationDTO> findAll() {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservationMapper.toDTOList(reservations);
    }

    @Override
    public ReservationDTO update(Long id, ReservationDTO reservationDTO) {
        Reservation existant = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        disponibiliteValidator.verifierDates(reservationDTO.getDateDebut(), reservationDTO.getDateFin());
        Reservation fromDTO = reservationMapper.toEntity(reservationDTO);
        disponibiliteValidator.verifierDisponibilite(fromDTO.getVehicule(), fromDTO.getDateDebut(),
                fromDTO.getDateFin(), fromDTO.getStatut(), id);

        existant.setDateDebut(reservationDTO.getDateDebut());
        existant.setDateFin(reservationDTO.getDateFin());
        existant.setStatut(reservationDTO.getStatut());
        existant.setVehicule(fromDTO.getVehicule());
        existant.setClient(fromDTO.getClient());
        Reservation updated = reservationRepository.save(existant);
        return reservationMapper.toDTO(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> findByClientEtVehicule(
            Long clientId,
            Long vehiculeId,
            LocalDate dateFinMin,
            LocalDate dateFinMax) {
        if (dateFinMax.isBefore(dateFinMin)) {
            throw new IllegalArgumentException("La date maximale doit être supérieure ou égale à la date minimale");
        }
        List<Reservation> reservations =
                reservationRepository.findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateFinMin, dateFinMax);
        return reservationMapper.toDTOList(reservations);
    }
}
