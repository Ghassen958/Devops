package tn.esprit.backend.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProjetDetailleMapper {

    private final ProjetRepository projetRepository;

    public ProjetDetailleDTO toDto(ProjetDetaille projetDetaille) {
        if (projetDetaille == null) {
            return null;
        }
        Long projetId = projetDetaille.getProjet() != null ? projetDetaille.getProjet().getId() : null;
        return ProjetDetailleDTO.builder()
                .id(projetDetaille.getId())
                .description(projetDetaille.getDescription())
                .technologie(projetDetaille.getTechnologie())
                .coutProvisoire(projetDetaille.getCoutProvisoire())
                .dateDebut(projetDetaille.getDateDebut())
                .projetId(projetId)
                .build();
    }

    public List<ProjetDetailleDTO> toDtoList(List<ProjetDetaille> projetsDetailles) {
        if (projetsDetailles == null) {
            return Collections.emptyList();
        }
        return projetsDetailles.stream()
                .map(this::toDto)
                .toList();
    }

    public ProjetDetaille toEntity(ProjetDetailleDTO dto) {
        if (dto == null) {
            return null;
        }
        return ProjetDetaille.builder()
                .id(dto.getId())
                .description(dto.getDescription())
                .technologie(dto.getTechnologie())
                .coutProvisoire(dto.getCoutProvisoire())
                .dateDebut(dto.getDateDebut())
                .projet(resolveProjet(dto.getProjetId()))
                .build();
    }

    public void updateEntityFromDto(ProjetDetailleDTO dto, ProjetDetaille existing) {
        if (dto == null || existing == null) {
            return;
        }
        existing.setDescription(dto.getDescription());
        existing.setTechnologie(dto.getTechnologie());
        existing.setCoutProvisoire(dto.getCoutProvisoire());
        existing.setDateDebut(dto.getDateDebut());
        existing.setProjet(resolveProjet(dto.getProjetId()));
    }

    private Projet resolveProjet(Long projetId) {
        if (projetId == null) {
            return null;
        }
        return projetRepository.findById(projetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Projet introuvable avec l'id : " + projetId));
    }
}
