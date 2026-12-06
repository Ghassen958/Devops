package tn.esprit.backend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class EquipeMapper {

    private final EntrepriseRepository entrepriseRepository;
    private final ProjetRepository projetRepository;

    public EquipeDTO toDto(Equipe equipe) {
        if (equipe == null) {
            return null;
        }
        Long entrepriseId = equipe.getEntreprise() != null ? equipe.getEntreprise().getId() : null;
        List<Long> projetIds = equipe.getProjets() != null
                ? equipe.getProjets().stream()
                        .filter(Objects::nonNull)
                        .map(Projet::getId)
                        .collect(java.util.stream.Collectors.toCollection(ArrayList::new))
                : new ArrayList<>();

        return EquipeDTO.builder()
                .id(equipe.getId())
                .nom(equipe.getNom())
                .specialite(equipe.getSpecialite())
                .entrepriseId(entrepriseId)
                .projetIds(projetIds)
                .build();
    }

    public List<EquipeDTO> toDtoList(List<Equipe> equipes) {
        if (equipes == null) {
            return Collections.emptyList();
        }
        return equipes.stream()
                .map(this::toDto)
                .toList();
    }

    public Equipe toEntity(EquipeDTO dto) {
        if (dto == null) {
            return null;
        }
        return Equipe.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .specialite(dto.getSpecialite())
                .entreprise(resolveEntreprise(dto.getEntrepriseId()))
                .projets(resolveProjets(dto.getProjetIds()))
                .build();
    }

    public void updateEntityFromDto(EquipeDTO dto, Equipe existing) {
        if (dto == null || existing == null) {
            return;
        }
        existing.setNom(dto.getNom());
        existing.setSpecialite(dto.getSpecialite());
        existing.setEntreprise(resolveEntreprise(dto.getEntrepriseId()));
        if (dto.getProjetIds() != null) {
            existing.setProjets(resolveProjets(dto.getProjetIds()));
        }
    }

    private Entreprise resolveEntreprise(Long entrepriseId) {
        if (entrepriseId == null) {
            return null;
        }
        return entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entreprise introuvable avec l'id : " + entrepriseId));
    }

    private List<Projet> resolveProjets(List<Long> projetIds) {
        List<Projet> projets = new ArrayList<>();
        if (projetIds == null || projetIds.isEmpty()) {
            return projets;
        }
        for (Long projetId : projetIds) {
            if (projetId != null) {
                Projet projet = projetRepository.findById(projetId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Projet introuvable avec l'id : " + projetId));
                if (!projets.contains(projet)) {
                    projets.add(projet);
                }
            }
        }
        return projets;
    }
}
