package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.autolocapi.domain.Agence;
import tn.esprit.autoloc.autolocapi.web.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    Optional<Agence> findByNom(String nom);
    List<Agence> findByVille(String ville);

    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(BigDecimal montant);

    @Query("""
            SELECT new tn.esprit.autoloc.autolocapi.web.dto.ChiffreAffairesAgenceDTO(
                a.idAgence, a.nom, COALESCE(SUM(c.montantTotal), 0))
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN v.reservations r
            LEFT JOIN r.contrat c
            GROUP BY a.idAgence, a.nom
            ORDER BY a.idAgence
            """)
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
