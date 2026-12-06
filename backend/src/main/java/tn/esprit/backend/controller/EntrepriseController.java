package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.mapper.EntrepriseMapper;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
public class EntrepriseController {

    private final IEntrepriseService entrepriseService;
    private final EntrepriseMapper entrepriseMapper;

    @PostMapping("/add")
    public EntrepriseDTO addEntreprise(@RequestBody EntrepriseDTO entrepriseDTO) {
        Entreprise entreprise = entrepriseMapper.toEntity(entrepriseDTO);
        entreprise.setId(null);
        return entrepriseMapper.toDto(entrepriseService.addEntreprise(entreprise));
    }

    @PutMapping("/update")
    public EntrepriseDTO updateEntreprise(@RequestBody EntrepriseDTO entrepriseDTO) {
        if (entrepriseDTO.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'identifiant de l'entreprise est requis");
        }
        Entreprise existing = entrepriseService.getEntrepriseById(entrepriseDTO.getId());
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Entreprise introuvable avec l'id : " + entrepriseDTO.getId());
        }
        entrepriseMapper.updateEntityFromDto(entrepriseDTO, existing);
        return entrepriseMapper.toDto(entrepriseService.updateEntreprise(existing));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public EntrepriseDTO getEntrepriseById(@PathVariable Long id) {
        return entrepriseMapper.toDto(entrepriseService.getEntrepriseById(id));
    }

    @GetMapping("/all")
    public List<EntrepriseDTO> getAllEntreprises() {
        return entrepriseMapper.toDtoList(entrepriseService.getAllEntreprises());
    }
}
