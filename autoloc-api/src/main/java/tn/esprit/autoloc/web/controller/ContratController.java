package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDTO;

import java.util.List;

@Tag(name = "Contrats", description = "Gestion des contrats de location")
@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @Operation(summary = "Créer un contrat")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratDTO dto) {
        return contratMapper.toDto(contratService.create(contratMapper.toEntity(dto)));
    }

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    @Operation(summary = "Rechercher les contrats d'un client par nom et prénom")
    @GetMapping("/recherche/client/{nom}/{prenom}")
    public List<ContratDTO> findByClientNomPrenom(@PathVariable String nom, @PathVariable String prenom) {
        return contratMapper.toDtoList(contratService.findByClientNomPrenom(nom, prenom));
    }

    @Operation(
            summary = "Contrats dont la date de fin de réservation est dans le délai indiqué en heures",
            description = "La date de fin étant stockée sans heure (LocalDate), elle est interprétée à minuit."
    )
    @GetMapping("/echeance/{heures}")
    public List<ContratDTO> findEcheancesDansHeures(@PathVariable long heures) {
        return contratMapper.toDtoList(contratService.findEcheancesDansHeures(heures));
    }

    @Operation(summary = "Consulter un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public ContratDTO findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public ContratDTO update(@Parameter(description = "Identifiant du contrat") @PathVariable Long id,
                             @Valid @RequestBody ContratDTO dto) {
        return contratMapper.toDto(contratService.update(id, contratMapper.toEntity(dto)));
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        contratService.deleteById(id);
    }
}