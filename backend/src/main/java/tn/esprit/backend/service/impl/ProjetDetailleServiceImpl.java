package tn.esprit.backend.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@Service
@AllArgsConstructor
public class ProjetDetailleServiceImpl implements IProjetDetailleService {

    private final ProjetDetailleRepository projetDetailleRepository;
    private final ProjetRepository projetRepository;

    @Override
    @Transactional
    public ProjetDetaille addProjetDetaille(ProjetDetaille projetDetaille) {
        return initializeRelation(projetDetailleRepository.save(projetDetaille));
    }

    @Override
    @Transactional
    public ProjetDetaille updateProjetDetaille(ProjetDetaille projetDetaille) {
        return initializeRelation(projetDetailleRepository.save(projetDetaille));
    }

    @Override
    @Transactional
    public void deleteProjetDetaille(Long id) {
        projetDetailleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetDetaille getProjetDetailleById(Long id) {
        return projetDetailleRepository.findById(id)
                .map(this::initializeRelation)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetDetaille> getAllProjetsDetailles() {
        List<ProjetDetaille> list = projetDetailleRepository.findAll();
        list.forEach(this::initializeRelation);
        return list;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetDetaille> getProjetDetaillesByProjet(Long projetId) {
        List<ProjetDetaille> list = projetDetailleRepository.findByProjetId(projetId);
        list.forEach(this::initializeRelation);
        return list;
    }

    @Override
    @Transactional
    public ProjetDetaille assignProjetDetailleToProjet(Long projetDetailleId, Long projetId) {
        ProjetDetaille projetDetaille = projetDetailleRepository.findById(projetDetailleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "ProjetDetaille introuvable avec l'id : " + projetDetailleId));
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Projet introuvable avec l'id : " + projetId));
        projetDetaille.setProjet(projet);
        return initializeRelation(projetDetailleRepository.save(projetDetaille));
    }

    private ProjetDetaille initializeRelation(ProjetDetaille projetDetaille) {
        if (projetDetaille != null && projetDetaille.getProjet() != null) {
            projetDetaille.getProjet().getId();
        }
        return projetDetaille;
    }
}
