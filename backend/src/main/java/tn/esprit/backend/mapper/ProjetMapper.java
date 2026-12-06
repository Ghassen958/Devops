package tn.esprit.backend.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.entity.Projet;

import java.util.Collections;
import java.util.List;

@Component
public class ProjetMapper {

    public ProjetDTO toDto(Projet projet) {
        if (projet == null) {
            return null;
        }
        return ProjetDTO.builder()
                .id(projet.getId())
                .sujet(projet.getSujet())
                .build();
    }

    public List<ProjetDTO> toDtoList(List<Projet> projets) {
        if (projets == null) {
            return Collections.emptyList();
        }
        return projets.stream()
                .map(this::toDto)
                .toList();
    }

    public Projet toEntity(ProjetDTO dto) {
        if (dto == null) {
            return null;
        }
        return Projet.builder()
                .id(dto.getId())
                .sujet(dto.getSujet())
                .build();
    }

    public void updateEntityFromDto(ProjetDTO dto, Projet existing) {
        if (dto == null || existing == null) {
            return;
        }
        existing.setSujet(dto.getSujet());
    }
}
