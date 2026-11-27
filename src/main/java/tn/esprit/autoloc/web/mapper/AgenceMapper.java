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
     * Les relations ne font pas partie du DTO : elles sont ignorées
     * et se gèrent via les endpoints d'affectation dédiés.
     */
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    Agence toEntity(AgenceDTO agenceDTO);

    List<AgenceDTO> toDtoList(List<Agence> agences);

    List<Agence> toEntityList(List<AgenceDTO> agenceDTOs);
}
