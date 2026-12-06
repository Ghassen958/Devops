package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.mapper.EntrepriseMapper;
import tn.esprit.backend.mapper.EquipeMapper;
import tn.esprit.backend.mapper.ProjetDetailleMapper;
import tn.esprit.backend.mapper.ProjetMapper;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapperTests {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeMapper equipeMapper;

    @InjectMocks
    private ProjetDetailleMapper projetDetailleMapper;

    private final EntrepriseMapper entrepriseMapper = new EntrepriseMapper();
    private final ProjetMapper projetMapper = new ProjetMapper();

    @Test
    void entrepriseMapperShouldMapDtoAndEntity() {
        Entreprise entity = Entreprise.builder().id(1L).nom("Esprit").adresse("Ariana").build();
        EntrepriseDTO dto = entrepriseMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(1L, dto.getId());
        assertEquals("Esprit", dto.getNom());
        assertEquals("Ariana", dto.getAdresse());

        Entreprise mapped = entrepriseMapper.toEntity(dto);
        assertEquals("Esprit", mapped.getNom());
        assertEquals("Ariana", mapped.getAdresse());
    }

    @Test
    void entrepriseMapperShouldHandleNullsEmptyListsAndUpdate() {
        assertNull(entrepriseMapper.toDto(null));
        assertNull(entrepriseMapper.toEntity(null));
        assertTrue(entrepriseMapper.toDtoList(null).isEmpty());
        assertTrue(entrepriseMapper.toDtoList(Collections.emptyList()).isEmpty());
        assertEquals(1, entrepriseMapper.toDtoList(List.of(Entreprise.builder().id(1L).nom("A").build())).size());

        Entreprise existing = Entreprise.builder().id(1L).nom("Old").adresse("OldAddr").build();
        entrepriseMapper.updateEntityFromDto(null, existing);
        entrepriseMapper.updateEntityFromDto(EntrepriseDTO.builder().nom("X").build(), null);
        assertEquals("Old", existing.getNom());

        entrepriseMapper.updateEntityFromDto(EntrepriseDTO.builder().nom("New").adresse("NewAddr").build(), existing);
        assertEquals("New", existing.getNom());
        assertEquals("NewAddr", existing.getAdresse());
    }

    @Test
    void projetMapperShouldMapDtoAndEntity() {
        Projet entity = Projet.builder().id(2L).sujet("CI/CD").build();
        ProjetDTO dto = projetMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(2L, dto.getId());
        assertEquals("CI/CD", dto.getSujet());

        Projet mapped = projetMapper.toEntity(dto);
        assertEquals(2L, mapped.getId());
        assertEquals("CI/CD", mapped.getSujet());
    }

    @Test
    void projetMapperShouldHandleNullsEmptyListsAndUpdate() {
        assertNull(projetMapper.toDto(null));
        assertNull(projetMapper.toEntity(null));
        assertTrue(projetMapper.toDtoList(null).isEmpty());
        assertTrue(projetMapper.toDtoList(Collections.emptyList()).isEmpty());
        assertEquals(1, projetMapper.toDtoList(List.of(Projet.builder().id(1L).sujet("P").build())).size());

        Projet existing = Projet.builder().id(1L).sujet("Old").build();
        projetMapper.updateEntityFromDto(null, existing);
        projetMapper.updateEntityFromDto(ProjetDTO.builder().sujet("X").build(), null);
        assertEquals("Old", existing.getSujet());

        projetMapper.updateEntityFromDto(ProjetDTO.builder().sujet("New").build(), existing);
        assertEquals("New", existing.getSujet());
    }

    @Test
    void equipeMapperShouldResolveRelationsAndPreserveProjetsOnPartialUpdate() {
        Entreprise entreprise = Entreprise.builder().id(10L).nom("Tech").build();
        Projet projet = Projet.builder().id(20L).sujet("DevOps").build();
        Equipe existing = Equipe.builder()
                .id(5L)
                .nom("Old")
                .specialite("Java")
                .entreprise(entreprise)
                .projets(new ArrayList<>(List.of(projet)))
                .build();

        EquipeDTO dto = equipeMapper.toDto(existing);
        assertEquals(10L, dto.getEntrepriseId());
        assertEquals(List.of(20L), dto.getProjetIds());

        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(entreprise));
        EquipeDTO updateDto = EquipeDTO.builder()
                .id(5L)
                .nom("New")
                .specialite("Cloud")
                .entrepriseId(10L)
                .projetIds(null)
                .build();

        equipeMapper.updateEntityFromDto(updateDto, existing);
        assertEquals("New", existing.getNom());
        assertEquals("Cloud", existing.getSpecialite());
        assertEquals(1, existing.getProjets().size());
        assertEquals(20L, existing.getProjets().get(0).getId());
    }

    @Test
    void equipeMapperShouldHandleNullsListsDuplicatesAndUpdateWithProjets() {
        assertNull(equipeMapper.toDto(null));
        assertNull(equipeMapper.toEntity(null));
        assertTrue(equipeMapper.toDtoList(null).isEmpty());
        assertTrue(equipeMapper.toDtoList(Collections.emptyList()).isEmpty());

        Equipe withoutRelations = Equipe.builder().id(1L).nom("Solo").specialite("QA").build();
        withoutRelations.setEntreprise(null);
        withoutRelations.setProjets(null);
        EquipeDTO soloDto = equipeMapper.toDto(withoutRelations);
        assertNull(soloDto.getEntrepriseId());
        assertTrue(soloDto.getProjetIds().isEmpty());
        assertEquals(1, equipeMapper.toDtoList(List.of(withoutRelations)).size());

        Projet p1 = Projet.builder().id(100L).sujet("P1").build();
        when(projetRepository.findById(100L)).thenReturn(Optional.of(p1));

        EquipeDTO createDto = EquipeDTO.builder()
                .nom("Team")
                .specialite("Dev")
                .entrepriseId(null)
                .projetIds(Arrays.asList(100L, null, 100L))
                .build();
        Equipe created = equipeMapper.toEntity(createDto);
        assertNull(created.getEntreprise());
        assertEquals(1, created.getProjets().size());
        verifyNoInteractions(entrepriseRepository);

        equipeMapper.updateEntityFromDto(null, created);
        equipeMapper.updateEntityFromDto(createDto, null);
        EquipeDTO clearDto = EquipeDTO.builder()
                .nom("Updated")
                .specialite("Ops")
                .entrepriseId(null)
                .projetIds(Collections.emptyList())
                .build();
        equipeMapper.updateEntityFromDto(clearDto, created);
        assertEquals("Updated", created.getNom());
        assertTrue(created.getProjets().isEmpty());
    }

    @Test
    void equipeMapperShouldThrowNotFoundWhenEntrepriseOrProjetMissing() {
        EquipeDTO dto = EquipeDTO.builder().nom("Team").specialite("QA").entrepriseId(99L).build();
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> equipeMapper.toEntity(dto));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

        when(projetRepository.findById(404L)).thenReturn(Optional.empty());
        EquipeDTO missingProjetDto = EquipeDTO.builder()
                .nom("Team")
                .specialite("QA")
                .projetIds(List.of(404L))
                .build();
        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> equipeMapper.toEntity(missingProjetDto));
        assertEquals(HttpStatus.NOT_FOUND, ex2.getStatusCode());
    }

    @Test
    void projetDetailleMapperShouldResolveProjetAndRejectMissingProjet() {
        Projet projet = Projet.builder().id(3L).sujet("Kubernetes").build();
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));

        ProjetDetailleDTO dto = ProjetDetailleDTO.builder()
                .description("Cluster setup")
                .technologie("K8s")
                .coutProvisoire(1500.0)
                .dateDebut(LocalDate.of(2026, 1, 15))
                .projetId(3L)
                .build();

        ProjetDetaille entity = projetDetailleMapper.toEntity(dto);
        assertNotNull(entity.getProjet());
        assertEquals(3L, entity.getProjet().getId());

        ProjetDetailleDTO mappedBack = projetDetailleMapper.toDto(entity);
        assertEquals(3L, mappedBack.getProjetId());

        when(projetRepository.findById(404L)).thenReturn(Optional.empty());
        ProjetDetailleDTO invalidDto = ProjetDetailleDTO.builder().projetId(404L).build();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> projetDetailleMapper.toEntity(invalidDto));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void projetDetailleMapperShouldHandleNullsListsAndUpdate() {
        assertNull(projetDetailleMapper.toDto(null));
        assertNull(projetDetailleMapper.toEntity(null));
        assertTrue(projetDetailleMapper.toDtoList(null).isEmpty());
        assertTrue(projetDetailleMapper.toDtoList(Collections.emptyList()).isEmpty());

        ProjetDetaille withoutProjet = ProjetDetaille.builder().id(1L).description("D").build();
        assertNull(projetDetailleMapper.toDto(withoutProjet).getProjetId());
        assertEquals(1, projetDetailleMapper.toDtoList(List.of(withoutProjet)).size());

        ProjetDetailleDTO noProjetDto = ProjetDetailleDTO.builder().description("D2").projetId(null).build();
        ProjetDetaille created = projetDetailleMapper.toEntity(noProjetDto);
        assertNull(created.getProjet());

        projetDetailleMapper.updateEntityFromDto(null, created);
        projetDetailleMapper.updateEntityFromDto(noProjetDto, null);

        Projet p = Projet.builder().id(7L).sujet("P7").build();
        when(projetRepository.findById(7L)).thenReturn(Optional.of(p));
        ProjetDetailleDTO updateDto = ProjetDetailleDTO.builder()
                .description("Updated")
                .technologie("Java")
                .coutProvisoire(999.0)
                .dateDebut(LocalDate.of(2026, 3, 1))
                .projetId(7L)
                .build();
        projetDetailleMapper.updateEntityFromDto(updateDto, created);
        assertEquals("Updated", created.getDescription());
        assertEquals(7L, created.getProjet().getId());
    }
}
