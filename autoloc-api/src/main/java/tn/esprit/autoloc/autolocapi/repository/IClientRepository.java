package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.web.dto.ClientNombreReservationsDTO;

import java.util.List;
import java.util.Optional;

@Repository
public interface IClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmail(String email);
    Optional<Client> findByNumPermis(String numPermis);
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
    boolean existsByEmail(String email);
    boolean existsByNumPermis(String numPermis);

    @Query("""
            SELECT new tn.esprit.autoloc.autolocapi.web.dto.ClientNombreReservationsDTO(
                c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Client c JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC, c.idClient
            """)
    List<ClientNombreReservationsDTO> classerParNombreReservations(Pageable limite);
}
