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
import static org.mockito.Mockito.verify;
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
    void entrepriseEndpointsUseDtoAndHandleErrors() throws Exception {
        Entreprise entity = Entreprise.builder().id(1L).nom("Esprit").adresse("Tunis").build();
        EntrepriseDTO dto = EntrepriseDTO.builder().id(1L).nom("Esprit").adresse("Tunis").build();

        when(entrepriseMapper.toEntity(any())).thenReturn(Entreprise.builder().nom("Esprit").adresse("Tunis").build());
        when(entrepriseService.addEntreprise(any())).thenReturn(entity);
        when(entrepriseMapper.toDto(entity)).thenReturn(dto);
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entity);
        when(entrepriseService.getEntrepriseById(99L)).thenReturn(null);
        when(entrepriseService.updateEntreprise(entity)).thenReturn(entity);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entity));
        when(entrepriseMapper.toDtoList(any())).thenReturn(List.of(dto));

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Esprit\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"SansId\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"nom\":\"Inconnue\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));

        mockMvc.perform(delete("/entreprise/delete/1"))
                .andExpect(status().isOk());
        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void equipeEndpointsUseDtoAndHandleErrors() throws Exception {
        Equipe entity = Equipe.builder().id(2L).nom("DevOps").specialite("CI/CD").build();
        EquipeDTO dto = EquipeDTO.builder().id(2L).nom("DevOps").specialite("CI/CD")
                .entrepriseId(1L).projetIds(List.of(3L)).build();

        when(equipeMapper.toEntity(any())).thenReturn(Equipe.builder().nom("DevOps").specialite("CI/CD").build());
        when(equipeService.addEquipe(any())).thenReturn(entity);
        when(equipeService.getEquipeById(2L)).thenReturn(entity);
        when(equipeService.getEquipeById(99L)).thenReturn(null);
        when(equipeService.updateEquipe(entity)).thenReturn(entity);
        when(equipeService.getAllEquipes()).thenReturn(List.of(entity));
        when(equipeService.getEquipesByEntreprise(1L)).thenReturn(List.of(entity));
        when(equipeService.assignEquipeToEntreprise(2L, 1L)).thenReturn(entity);
        when(equipeService.assignEquipeToProjet(2L, 3L)).thenReturn(entity);
        when(equipeMapper.toDto(entity)).thenReturn(dto);
        when(equipeMapper.toDtoList(any())).thenReturn(List.of(dto));

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"DevOps\",\"specialite\":\"CI/CD\",\"entrepriseId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":2,\"nom\":\"DevOps\",\"specialite\":\"CI/CD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"NoId\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"nom\":\"Missing\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/equipe/get/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("DevOps"));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));

        mockMvc.perform(get("/equipe/by-entreprise/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entrepriseId").value(1));

        mockMvc.perform(put("/equipe/assign-entreprise/2/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepriseId").value(1));

        mockMvc.perform(put("/equipe/assign-projet/2/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetIds[0]").value(3));

        mockMvc.perform(delete("/equipe/delete/2"))
                .andExpect(status().isOk());
        verify(equipeService).deleteEquipe(2L);
    }

    @Test
    void projetEndpointsUseDtoAndHandleErrors() throws Exception {
        Projet projet = Projet.builder().id(3L).sujet("SonarQube").build();
        ProjetDTO projetDto = ProjetDTO.builder().id(3L).sujet("SonarQube").build();

        when(projetMapper.toEntity(any())).thenReturn(Projet.builder().sujet("SonarQube").build());
        when(projetService.addProjet(any())).thenReturn(projet);
        when(projetService.getProjetById(3L)).thenReturn(projet);
        when(projetService.getProjetById(99L)).thenReturn(null);
        when(projetService.updateProjet(projet)).thenReturn(projet);
        when(projetService.getAllProjets()).thenReturn(List.of(projet));
        when(projetMapper.toDto(projet)).thenReturn(projetDto);
        when(projetMapper.toDtoList(any())).thenReturn(List.of(projetDto));

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"SonarQube\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":3,\"sujet\":\"SonarQube\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("SonarQube"));

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"NoId\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"sujet\":\"Missing\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/projet/get/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("SonarQube"));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3));

        mockMvc.perform(delete("/projet/delete/3"))
                .andExpect(status().isOk());
        verify(projetService).deleteProjet(3L);
    }

    @Test
    void projetDetailleEndpointsUseDtoAndHandleErrors() throws Exception {
        Projet projet = Projet.builder().id(3L).sujet("SonarQube").build();
        ProjetDetaille pd = ProjetDetaille.builder().id(4L).description("Audit").technologie("Java 21")
                .coutProvisoire(500.0).dateDebut(LocalDate.of(2026, 5, 1)).projet(projet).build();
        ProjetDetailleDTO pdDto = ProjetDetailleDTO.builder().id(4L).description("Audit").technologie("Java 21")
                .coutProvisoire(500.0).dateDebut(LocalDate.of(2026, 5, 1)).projetId(3L).build();

        when(projetDetailleMapper.toEntity(any())).thenReturn(ProjetDetaille.builder().description("Audit").build());
        when(projetDetailleService.addProjetDetaille(any())).thenReturn(pd);
        when(projetDetailleService.getProjetDetailleById(4L)).thenReturn(pd);
        when(projetDetailleService.getProjetDetailleById(99L)).thenReturn(null);
        when(projetDetailleService.updateProjetDetaille(pd)).thenReturn(pd);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(pd));
        when(projetDetailleService.getProjetDetaillesByProjet(3L)).thenReturn(List.of(pd));
        when(projetDetailleService.assignProjetDetailleToProjet(4L, 3L)).thenReturn(pd);
        when(projetDetailleMapper.toDto(pd)).thenReturn(pdDto);
        when(projetDetailleMapper.toDtoList(any())).thenReturn(List.of(pdDto));

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Audit\",\"technologie\":\"Java 21\",\"coutProvisoire\":500.0,\"dateDebut\":\"2026-05-01\",\"projetId\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4));

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":4,\"description\":\"Audit\",\"technologie\":\"Java 21\",\"coutProvisoire\":500.0,\"dateDebut\":\"2026-05-01\",\"projetId\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetId").value(3));

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"NoId\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"description\":\"Missing\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/projet-detaille/get/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Audit"));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4));

        mockMvc.perform(get("/projet-detaille/by-projet/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projetId").value(3));

        mockMvc.perform(put("/projet-detaille/assign-projet/4/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projetId").value(3));

        mockMvc.perform(delete("/projet-detaille/delete/4"))
                .andExpect(status().isOk());
        verify(projetDetailleService).deleteProjetDetaille(4L);
    }
}
