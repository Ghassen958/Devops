package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.mapper.EquipeMapper;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
public class EquipeController {

    private final IEquipeService equipeService;
    private final EquipeMapper equipeMapper;

    @PostMapping("/add")
    public EquipeDTO addEquipe(@RequestBody EquipeDTO equipeDTO) {
        Equipe equipe = equipeMapper.toEntity(equipeDTO);
        equipe.setId(null);
        return equipeMapper.toDto(equipeService.addEquipe(equipe));
    }

    @PutMapping("/update")
    public EquipeDTO updateEquipe(@RequestBody EquipeDTO equipeDTO) {
        if (equipeDTO.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'identifiant de l'equipe est requis");
        }
        Equipe existing = equipeService.getEquipeById(equipeDTO.getId());
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Equipe introuvable avec l'id : " + equipeDTO.getId());
        }
        equipeMapper.updateEntityFromDto(equipeDTO, existing);
        return equipeMapper.toDto(equipeService.updateEquipe(existing));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public EquipeDTO getEquipeById(@PathVariable Long id) {
        return equipeMapper.toDto(equipeService.getEquipeById(id));
    }

    @GetMapping("/all")
    public List<EquipeDTO> getAllEquipes() {
        return equipeMapper.toDtoList(equipeService.getAllEquipes());
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<EquipeDTO> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeMapper.toDtoList(equipeService.getEquipesByEntreprise(entrepriseId));
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public EquipeDTO assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeMapper.toDto(equipeService.assignEquipeToEntreprise(equipeId, entrepriseId));
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public EquipeDTO assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeMapper.toDto(equipeService.assignEquipeToProjet(equipeId, projetId));
    }
}
