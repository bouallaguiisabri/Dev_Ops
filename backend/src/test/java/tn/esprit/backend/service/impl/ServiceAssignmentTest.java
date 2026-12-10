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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ServiceAssignmentTest {

    @Test
    void assigningEquipeToEntrepriseSavesAssociation() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        when(equipes.findById(1L)).thenReturn(Optional.of(equipe));
        when(entreprises.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipes.save(equipe)).thenReturn(equipe);

        Equipe result = new EquipeServiceImpl(equipes, entreprises, projets)
                .assignEquipeToEntreprise(1L, 2L);

        assertSame(equipe, result);
        assertSame(entreprise, equipe.getEntreprise());
        verify(equipes).save(equipe);
    }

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
    void assigningEquipeToProjetSavesAssociation() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        Equipe equipe = new Equipe();
        Projet projet = new Projet();
        when(equipes.findById(1L)).thenReturn(Optional.of(equipe));
        when(projets.findById(2L)).thenReturn(Optional.of(projet));
        when(equipes.save(equipe)).thenReturn(equipe);

        Equipe result = new EquipeServiceImpl(equipes, entreprises, projets)
                .assignEquipeToProjet(1L, 2L);

        assertSame(equipe, result);
        assertSame(projet, equipe.getProjets().get(0));
        verify(equipes).save(equipe);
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
    void assigningProjetDetailleToProjetSavesAssociation() {
        ProjetDetailleRepository details = mock(ProjetDetailleRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        ProjetDetaille detail = new ProjetDetaille();
        Projet projet = new Projet();
        when(details.findById(1L)).thenReturn(Optional.of(detail));
        when(projets.findById(2L)).thenReturn(Optional.of(projet));
        when(details.save(detail)).thenReturn(detail);

        ProjetDetaille result = new ProjetDetailleServiceImpl(details, projets)
                .assignProjetDetailleToProjet(1L, 2L);

        assertSame(detail, result);
        assertSame(projet, detail.getProjet());
        verify(details).save(detail);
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
