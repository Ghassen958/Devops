package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    private Equipe equipe;
    private Entreprise entreprise;
    private Projet projet;

    @BeforeEach
    void setUp() {
        equipe = new Equipe();
        equipe.setId(1L);

        entreprise = new Entreprise();
        entreprise.setId(10L);

        projet = new Projet();
        projet.setId(100L);
    }

    @Test
    void addEquipe_shouldSaveAndReturnEquipe() {
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.addEquipe(equipe);

        assertSame(equipe, result);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void addEquipe_shouldInitializePopulatedRelations() {
        Equipe fullEquipe = Equipe.builder()
                .nom("Team A")
                .specialite("Cloud")
                .entreprise(entreprise)
                .projets(new ArrayList<>(List.of(projet)))
                .build();
        when(equipeRepository.save(fullEquipe)).thenReturn(fullEquipe);

        Equipe result = equipeService.addEquipe(fullEquipe);

        assertSame(fullEquipe, result);
        assertSame(entreprise, result.getEntreprise());
        assertEquals(1, result.getProjets().size());
        verify(equipeRepository).save(fullEquipe);
    }

    @Test
    void updateEquipe_shouldSaveAndReturnEquipe() {
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.updateEquipe(equipe);

        assertSame(equipe, result);
        verify(equipeRepository).save(equipe);
    }

    @Test
    void addAndUpdateEquipe_shouldHandleNullRelationsAndNullResult() {
        Equipe withoutRelations = Equipe.builder().id(1L).nom("Team B").specialite("Backend").build();
        withoutRelations.setEntreprise(null);
        withoutRelations.setProjets(null);
        when(equipeRepository.save(withoutRelations)).thenReturn(withoutRelations);

        assertSame(withoutRelations, equipeService.updateEquipe(withoutRelations));

        when(equipeRepository.save(null)).thenReturn(null);
        assertNull(equipeService.addEquipe(null));
    }

    @Test
    void deleteEquipe_shouldDeleteById() {
        equipeService.deleteEquipe(1L);

        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_shouldReturnEquipeWhenFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));

        Equipe result = equipeService.getEquipeById(1L);

        assertSame(equipe, result);
    }

    @Test
    void getEquipeById_shouldReturnNullWhenNotFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.empty());

        Equipe result = equipeService.getEquipeById(1L);

        assertNull(result);
    }

    @Test
    void getEquipeById_shouldInitializeRelations() {
        equipe.setEntreprise(entreprise);
        equipe.setProjets(new ArrayList<>());

        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));

        Equipe result = equipeService.getEquipeById(1L);

        assertSame(entreprise, result.getEntreprise());
        assertNotNull(result.getProjets());
    }

    @Test
    void getAllEquipes_shouldReturnAllEquipes() {
        Equipe equipe2 = new Equipe();
        equipe2.setId(2L);

        when(equipeRepository.findAll())
                .thenReturn(List.of(equipe, equipe2));

        List<Equipe> result = equipeService.getAllEquipes();

        assertEquals(2, result.size());
        assertSame(equipe, result.get(0));
        assertSame(equipe2, result.get(1));
    }

    @Test
    void getAllEquipes_shouldHandleEmptyList() {
        when(equipeRepository.findAll()).thenReturn(Collections.emptyList());

        List<Equipe> result = equipeService.getAllEquipes();

        assertTrue(result.isEmpty());
    }

    @Test
    void getEquipesByEntreprise_shouldReturnMatchingEquipes() {
        when(equipeRepository.findByEntrepriseId(10L))
                .thenReturn(List.of(equipe));

        List<Equipe> result = equipeService.getEquipesByEntreprise(10L);

        assertEquals(1, result.size());
        assertSame(equipe, result.get(0));
    }

    @Test
    void getEquipesByEntreprise_shouldHandleEmptyList() {
        when(equipeRepository.findByEntrepriseId(10L))
                .thenReturn(Collections.emptyList());

        List<Equipe> result = equipeService.getEquipesByEntreprise(10L);

        assertTrue(result.isEmpty());
    }

    @Test
    void assignEquipeToEntreprise_shouldAssignEntreprise() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L))
                .thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertSame(entreprise, result.getEntreprise());
        verify(equipeRepository).save(equipe);
    }

    @Test
    void assignEquipeToEntreprise_shouldThrowWhenEquipeNotFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToEntreprise(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(entrepriseRepository);
    }

    @Test
    void assignEquipeToEntreprise_shouldThrowWhenEntrepriseNotFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToEntreprise(1L, 10L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void assignEquipeToProjet_shouldInitializeNullProjectList() {
        equipe.setProjets(null);

        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(projetRepository.findById(100L))
                .thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 100L);

        assertNotNull(result.getProjets());
        assertEquals(1, result.getProjets().size());
        assertSame(projet, result.getProjets().get(0));
    }

    @Test
    void assignEquipeToProjet_shouldAddProjectToExistingList() {
        equipe.setProjets(new ArrayList<>());

        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(projetRepository.findById(100L))
                .thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 100L);

        assertEquals(1, result.getProjets().size());
        assertSame(projet, result.getProjets().get(0));
    }

    @Test
    void assignEquipeToProjet_shouldNotAddDuplicateProject() {
        equipe.setProjets(new ArrayList<>());
        equipe.getProjets().add(projet);

        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(projetRepository.findById(100L))
                .thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(1L, 100L);

        assertEquals(1, result.getProjets().size());
    }

    @Test
    void assignEquipeToProjet_shouldThrowWhenEquipeNotFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToProjet(1L, 100L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(projetRepository);
    }

    @Test
    void assignEquipeToProjet_shouldThrowWhenProjetNotFound() {
        when(equipeRepository.findById(1L))
                .thenReturn(Optional.of(equipe));
        when(projetRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> equipeService.assignEquipeToProjet(1L, 100L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(equipeRepository, never()).save(any());
    }
}
