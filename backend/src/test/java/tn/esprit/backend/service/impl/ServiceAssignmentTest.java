package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ServiceAssignmentTest {

    @Test
    void assigningEquipeToEntrepriseReturnsNotFoundForMissingEquipe() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        when(equipes.findById(1L)).thenReturn(Optional.empty());

        EquipeServiceImpl service = new EquipeServiceImpl(equipes, entreprises, projets);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.assignEquipeToEntreprise(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(entreprises, projets);
    }

    @Test
    void assigningEquipeToEntrepriseReturnsNotFoundForMissingEntreprise() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        when(equipes.findById(1L)).thenReturn(Optional.of(new Equipe()));
        when(entreprises.findById(2L)).thenReturn(Optional.empty());

        EquipeServiceImpl service = new EquipeServiceImpl(equipes, entreprises, projets);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.assignEquipeToEntreprise(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(projets);
    }

    @Test
    void assigningEquipeToProjetReturnsNotFoundForMissingReferences() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        when(equipes.findById(1L)).thenReturn(Optional.empty());

        EquipeServiceImpl service = new EquipeServiceImpl(equipes, entreprises, projets);

        ResponseStatusException missingEquipe = assertThrows(
                ResponseStatusException.class,
                () -> service.assignEquipeToProjet(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, missingEquipe.getStatusCode());

        when(equipes.findById(1L)).thenReturn(Optional.of(new Equipe()));
        when(projets.findById(2L)).thenReturn(Optional.empty());

        ResponseStatusException missingProjet = assertThrows(
                ResponseStatusException.class,
                () -> service.assignEquipeToProjet(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, missingProjet.getStatusCode());
        verifyNoInteractions(entreprises);
    }

    @Test
    void assigningProjetDetailleReturnsNotFoundForMissingReferences() {
        ProjetDetailleRepository details = mock(ProjetDetailleRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        when(details.findById(1L)).thenReturn(Optional.empty());

        ProjetDetailleServiceImpl service = new ProjetDetailleServiceImpl(details, projets);

        ResponseStatusException missingDetail = assertThrows(
                ResponseStatusException.class,
                () -> service.assignProjetDetailleToProjet(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, missingDetail.getStatusCode());

        when(details.findById(1L)).thenReturn(Optional.of(new ProjetDetaille()));
        when(projets.findById(2L)).thenReturn(Optional.empty());

        ResponseStatusException missingProjet = assertThrows(
                ResponseStatusException.class,
                () -> service.assignProjetDetailleToProjet(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, missingProjet.getStatusCode());
    }
}
