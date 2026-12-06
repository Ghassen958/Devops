package tn.esprit.backend.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IEquipeService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class EquipeServiceImpl implements IEquipeService {

    private final EquipeRepository equipeRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final ProjetRepository projetRepository;

    @Override
    @Transactional
    public Equipe addEquipe(Equipe equipe) {
        Equipe saved = equipeRepository.save(equipe);
        return initializeRelations(saved);
    }

    @Override
    @Transactional
    public Equipe updateEquipe(Equipe equipe) {
        Equipe saved = equipeRepository.save(equipe);
        return initializeRelations(saved);
    }

    @Override
    @Transactional
    public void deleteEquipe(Long id) {
        equipeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipe getEquipeById(Long id) {
        return equipeRepository.findById(id)
                .map(this::initializeRelations)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipe> getAllEquipes() {
        List<Equipe> equipes = equipeRepository.findAll();
        equipes.forEach(this::initializeRelations);
        return equipes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipe> getEquipesByEntreprise(Long entrepriseId) {
        List<Equipe> equipes = equipeRepository.findByEntrepriseId(entrepriseId);
        equipes.forEach(this::initializeRelations);
        return equipes;
    }

    @Override
    @Transactional
    public Equipe assignEquipeToEntreprise(Long equipeId, Long entrepriseId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipe introuvable avec l'id : " + equipeId));
        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Entreprise introuvable avec l'id : " + entrepriseId));
        equipe.setEntreprise(entreprise);
        return initializeRelations(equipeRepository.save(equipe));
    }

    @Override
    @Transactional
    public Equipe assignEquipeToProjet(Long equipeId, Long projetId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipe introuvable avec l'id : " + equipeId));
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Projet introuvable avec l'id : " + projetId));
        if (equipe.getProjets() == null) {
            equipe.setProjets(new ArrayList<>());
        }
        boolean alreadyAssigned = equipe.getProjets().stream()
                .anyMatch(p -> Objects.equals(p.getId(), projet.getId()));
        if (!alreadyAssigned) {
            equipe.getProjets().add(projet);
        }
        return initializeRelations(equipeRepository.save(equipe));
    }

    private Equipe initializeRelations(Equipe equipe) {
        if (equipe == null) {
            return null;
        }
        if (equipe.getEntreprise() != null) {
            equipe.getEntreprise().getId();
        }
        if (equipe.getProjets() != null) {
            equipe.getProjets().size();
        }
        return equipe;
    }
}
