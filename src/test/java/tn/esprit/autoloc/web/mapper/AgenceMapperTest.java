package tn.esprit.autoloc.web.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AgenceMapperTest {

    private final AgenceMapper mapper = Mappers.getMapper(AgenceMapper.class);

    @Test
    void toDtoCopieLesAttributs() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("AutoLoc Centre");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("71000000");
        agence.setEffectif(3);

        AgenceDTO dto = mapper.toDto(agence);

        assertThat(dto.getIdAgence()).isEqualTo(1L);
        assertThat(dto.getNom()).isEqualTo("AutoLoc Centre");
        assertThat(dto.getVille()).isEqualTo("Tunis");
        assertThat(dto.getAdresse()).isEqualTo("Avenue Habib Bourguiba");
        assertThat(dto.getTelephone()).isEqualTo("71000000");
        assertThat(dto.getEffectif()).isEqualTo(3);
    }

    @Test
    void toEntityCopieLesAttributsSansRelations() {
        AgenceDTO dto = AgenceDTO.builder()
                .nom("AutoLoc Lac")
                .ville("Tunis")
                .effectif(2)
                .build();

        Agence agence = mapper.toEntity(dto);

        assertThat(agence.getIdAgence()).isNull();
        assertThat(agence.getNom()).isEqualTo("AutoLoc Lac");
        assertThat(agence.getVille()).isEqualTo("Tunis");
        assertThat(agence.getEffectif()).isEqualTo(2);
        assertThat(agence.getEmployes()).isEmpty();
    }

    @Test
    void convertitLesListes() {
        Agence a1 = new Agence();
        a1.setNom("A1");
        Agence a2 = new Agence();
        a2.setNom("A2");

        List<AgenceDTO> dtos = mapper.toDtoList(List.of(a1, a2));
        List<Agence> agences = mapper.toEntityList(dtos);

        assertThat(dtos).extracting(AgenceDTO::getNom).containsExactly("A1", "A2");
        assertThat(agences).extracting(Agence::getNom).containsExactly("A1", "A2");
    }

    @Test
    void retourneNullPourUneEntreeNull() {
        assertThat(mapper.toDto(null)).isNull();
        assertThat(mapper.toEntity(null)).isNull();
        assertThat(mapper.toDtoList(null)).isNull();
        assertThat(mapper.toEntityList(null)).isNull();
    }
}
