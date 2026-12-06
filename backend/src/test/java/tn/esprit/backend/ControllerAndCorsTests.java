package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.config.CorsConfig;
import tn.esprit.backend.controller.EntrepriseController;
import tn.esprit.backend.controller.EquipeController;
import tn.esprit.backend.controller.ProjetController;
import tn.esprit.backend.controller.ProjetDetailleController;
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
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        EntrepriseController.class,
        EquipeController.class,
        ProjetController.class,
        ProjetDetailleController.class
})
@Import(CorsConfig.class)
class ControllerAndCorsTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IEntrepriseService entrepriseService;
    @MockitoBean
    private EntrepriseMapper entrepriseMapper;

    @MockitoBean
    private IEquipeService equipeService;
    @MockitoBean
    private EquipeMapper equipeMapper;

    @MockitoBean
    private IProjetService projetService;
    @MockitoBean
    private ProjetMapper projetMapper;

    @MockitoBean
    private IProjetDetailleService projetDetailleService;
    @MockitoBean
    private ProjetDetailleMapper projetDetailleMapper;

    @Test
    void corsAllowsConfiguredFrontendOriginAndRejectsOthers() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of());
        when(entrepriseMapper.toDtoList(any())).thenReturn(List.of());

        mockMvc.perform(options("/entreprise/all")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));

        mockMvc.perform(options("/entreprise/all")
                        .header("Origin", "https://untrusted.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void entrepriseEndpointsUseDto() throws Exception {
        Entreprise entity = Entreprise.builder().id(1L).nom("Esprit").adresse("Tunis").build();
        EntrepriseDTO dto = EntrepriseDTO.builder().id(1L).nom("Esprit").adresse("Tunis").build();

        when(entrepriseMapper.toEntity(any())).thenReturn(Entreprise.builder().nom("Esprit").adresse("Tunis").build());
        when(entrepriseService.addEntreprise(any())).thenReturn(entity);
        when(entrepriseMapper.toDto(entity)).thenReturn(dto);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entity));
        when(entrepriseMapper.toDtoList(any())).thenReturn(List.of(dto));

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void equipeAssignEndpointsReturnDto() throws Exception {
        Equipe entity = Equipe.builder().id(2L).nom("DevOps").specialite("CI/CD").build();
        EquipeDTO dto = EquipeDTO.builder().id(2L).nom("DevOps").specialite("CI/CD")
                .entrepriseId(1L).projetIds(List.of(3L)).build();

        when(equipeService.assignEquipeToEntreprise(2L, 1L)).thenReturn(entity);
        when(equipeService.assignEquipeToProjet(2L, 3L)).thenReturn(entity);
        when(equipeMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(put("/equipe/assign-entreprise/2/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepriseId").value(1));

        mockMvc.perform(put("/equipe/assign-projet/2/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetIds[0]").value(3));
    }

    @Test
    void projetAndProjetDetailleEndpointsUseDto() throws Exception {
        Projet projet = Projet.builder().id(3L).sujet("SonarQube").build();
        ProjetDTO projetDto = ProjetDTO.builder().id(3L).sujet("SonarQube").build();
        when(projetService.getProjetById(3L)).thenReturn(projet);
        when(projetMapper.toDto(projet)).thenReturn(projetDto);

        mockMvc.perform(get("/projet/get/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("SonarQube"));

        ProjetDetaille pd = ProjetDetaille.builder().id(4L).description("Audit").technologie("Java 21")
                .coutProvisoire(500.0).dateDebut(LocalDate.of(2026, 5, 1)).projet(projet).build();
        ProjetDetailleDTO pdDto = ProjetDetailleDTO.builder().id(4L).description("Audit").technologie("Java 21")
                .coutProvisoire(500.0).dateDebut(LocalDate.of(2026, 5, 1)).projetId(3L).build();
        when(projetDetailleService.assignProjetDetailleToProjet(4L, 3L)).thenReturn(pd);
        when(projetDetailleMapper.toDto(pd)).thenReturn(pdDto);

        mockMvc.perform(put("/projet-detaille/assign-projet/4/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetId").value(3));
    }
}
