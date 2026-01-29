package com.polytech.commandes.controller;

import com.polytech.commandes.dto.CommandeDTO;
import com.polytech.commandes.dto.CommandeRequestDTO;
import com.polytech.commandes.service.CommandeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@Tag(name = "Commandes", description = "API de gestion des commandes")
public class CommandeController {

    private final CommandeService commandeService;

    @PostMapping
    @Operation(summary = "Créer une commande")
    public ResponseEntity<CommandeDTO> createCommande(@RequestBody CommandeRequestDTO request) {
        return new ResponseEntity<>(commandeService.createCommande(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une commande par ID")
    public ResponseEntity<CommandeDTO> getCommandeById(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.getCommandeById(id));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les commandes")
    public ResponseEntity<List<CommandeDTO>> getAllCommandes() {
        return ResponseEntity.ok(commandeService.getAllCommandes());
    }

    @PostMapping("/{id}/validate")
    @Operation(summary = "Valider une commande (Déclenche la mise à jour du stock)")
    public ResponseEntity<CommandeDTO> validateCommande(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.validateCommande(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Annuler une commande")
    public ResponseEntity<CommandeDTO> cancelCommande(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.cancelCommande(id));
    }
}
