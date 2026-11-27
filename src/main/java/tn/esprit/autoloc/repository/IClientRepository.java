package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;

public interface IClientRepository extends JpaRepository<Client, Long> {

    boolean existsByEmail(String email);

    boolean existsByNumPermis(String numPermis);

    List<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);
}
