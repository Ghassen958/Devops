package tn.esprit.backend.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.entity.Entreprise;

import java.util.Collections;
import java.util.List;

@Component
public class EntrepriseMapper {

    public EntrepriseDTO toDto(Entreprise entreprise) {
        if (entreprise == null) {
            return null;
        }
        return EntrepriseDTO.builder()
                .id(entreprise.getId())
                .nom(entreprise.getNom())
                .adresse(entreprise.getAdresse())
                .build();
    }

    public List<EntrepriseDTO> toDtoList(List<Entreprise> entreprises) {
        if (entreprises == null) {
            return Collections.emptyList();
        }
        return entreprises.stream()
                .map(this::toDto)
                .toList();
    }

    public Entreprise toEntity(EntrepriseDTO dto) {
        if (dto == null) {
            return null;
        }
        return Entreprise.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .adresse(dto.getAdresse())
                .build();
    }

    public void updateEntityFromDto(EntrepriseDTO dto, Entreprise existing) {
        if (dto == null || existing == null) {
            return;
        }
        existing.setNom(dto.getNom());
        existing.setAdresse(dto.getAdresse());
    }
}
