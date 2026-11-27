package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;

import java.util.List;

/**
 * Mapper MapStruct entre l'entité Agence et son DTO.
 * L'implémentation (AgenceMapperImpl) est générée à la compilation
 * et enregistrée comme bean Spring grâce à componentModel = "spring".
 */
@Mapper(componentModel = "spring")
public interface AgenceMapper {

    AgenceDTO toDto(Agence agence);

    /**
     * L'identifiant est généré par la base, l'effectif est calculé par le service
     * et les relations se gèrent via les endpoints d'affectation dédiés.
     */
    @Mapping(target = "idAgence", ignore = true)
    @Mapping(target = "effectif", ignore = true)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    Agence fromDto(AgenceDTO agenceDTO);

    List<AgenceDTO> toDtoList(List<Agence> agences);

    List<Agence> fromDtoList(List<AgenceDTO> agenceDTOs);
}
