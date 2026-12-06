package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.mapper.ProjetMapper;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

@RestController
@RequestMapping("/projet")
@AllArgsConstructor
public class ProjetController {

    private final IProjetService projetService;
    private final ProjetMapper projetMapper;

    @PostMapping("/add")
    public ProjetDTO addProjet(@RequestBody ProjetDTO projetDTO) {
        Projet projet = projetMapper.toEntity(projetDTO);
        projet.setId(null);
        return projetMapper.toDto(projetService.addProjet(projet));
    }

    @PutMapping("/update")
    public ProjetDTO updateProjet(@RequestBody ProjetDTO projetDTO) {
        if (projetDTO.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'identifiant du projet est requis");
        }
        Projet existing = projetService.getProjetById(projetDTO.getId());
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Projet introuvable avec l'id : " + projetDTO.getId());
        }
        projetMapper.updateEntityFromDto(projetDTO, existing);
        return projetMapper.toDto(projetService.updateProjet(existing));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDTO getProjetById(@PathVariable Long id) {
        return projetMapper.toDto(projetService.getProjetById(id));
    }

    @GetMapping("/all")
    public List<ProjetDTO> getAllProjets() {
        return projetMapper.toDtoList(projetService.getAllProjets());
    }
}
