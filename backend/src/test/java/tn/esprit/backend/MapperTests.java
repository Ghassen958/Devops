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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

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
    void projetMapperShouldMapDtoAndEntity() {
        Projet entity = Projet.builder().id(2L).sujet("CI/CD").build();
        ProjetDTO dto = projetMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals(2L, dto.getId());
        assertEquals("CI/CD", dto.getSujet());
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
    void equipeMapperShouldThrowNotFoundWhenEntrepriseMissing() {
        EquipeDTO dto = EquipeDTO.builder().nom("Team").specialite("QA").entrepriseId(99L).build();
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> equipeMapper.toEntity(dto));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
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
}
