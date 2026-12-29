package tn.esprit.autoloc.autolocapi.service;

import tn.esprit.autoloc.autolocapi.web.dto.AgenceDTO;
import tn.esprit.autoloc.autolocapi.web.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {
    AgenceDTO create(AgenceDTO agenceDTO);
    AgenceDTO findById(Long id);
    List<AgenceDTO> findAll();
    AgenceDTO update(Long id, AgenceDTO agenceDTO);
    void deleteById(Long id);

    List<AgenceDTO> findByMontantContratSuperieur(BigDecimal montant);

    List<ChiffreAffairesAgenceDTO> findChiffreAffairesParAgence();
}
