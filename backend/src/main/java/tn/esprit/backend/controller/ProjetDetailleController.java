package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.mapper.ProjetDetailleMapper;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
public class ProjetDetailleController {

    private final IProjetDetailleService projetDetailleService;
    private final ProjetDetailleMapper projetDetailleMapper;

    @PostMapping("/add")
    public ProjetDetailleDTO addProjetDetaille(@RequestBody ProjetDetailleDTO projetDetailleDTO) {
        ProjetDetaille projetDetaille = projetDetailleMapper.toEntity(projetDetailleDTO);
        projetDetaille.setId(null);
        return projetDetailleMapper.toDto(projetDetailleService.addProjetDetaille(projetDetaille));
    }

    @PutMapping("/update")
    public ProjetDetailleDTO updateProjetDetaille(@RequestBody ProjetDetailleDTO projetDetailleDTO) {
        if (projetDetailleDTO.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "L'identifiant du projet detaille est requis");
        }
        ProjetDetaille existing = projetDetailleService.getProjetDetailleById(projetDetailleDTO.getId());
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "ProjetDetaille introuvable avec l'id : " + projetDetailleDTO.getId());
        }
        projetDetailleMapper.updateEntityFromDto(projetDetailleDTO, existing);
        return projetDetailleMapper.toDto(projetDetailleService.updateProjetDetaille(existing));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetailleDTO getProjetDetailleById(@PathVariable Long id) {
        return projetDetailleMapper.toDto(projetDetailleService.getProjetDetailleById(id));
    }

    @GetMapping("/all")
    public List<ProjetDetailleDTO> getAllProjetsDetailles() {
        return projetDetailleMapper.toDtoList(projetDetailleService.getAllProjetsDetailles());
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetailleDTO> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleMapper.toDtoList(projetDetailleService.getProjetDetaillesByProjet(projetId));
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetailleDTO assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return projetDetailleMapper.toDto(
                projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId));
    }
}
