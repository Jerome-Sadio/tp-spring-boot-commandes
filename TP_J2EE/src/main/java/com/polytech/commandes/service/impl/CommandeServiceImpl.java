package com.polytech.commandes.service.impl;

import com.polytech.commandes.dto.ClientDTO;
import com.polytech.commandes.dto.CommandeDTO;
import com.polytech.commandes.dto.CommandeRequestDTO;
import com.polytech.commandes.dto.LigneCommandeDTO;
import com.polytech.commandes.dto.ProduitDTO;
import com.polytech.commandes.entity.Client;
import com.polytech.commandes.entity.Commande;
import com.polytech.commandes.entity.LigneCommande;
import com.polytech.commandes.entity.Produit;
import com.polytech.commandes.entity.Status;
import com.polytech.commandes.exception.InsufficientStockException;
import com.polytech.commandes.exception.ResourceNotFoundException;
import com.polytech.commandes.repository.ClientRepository;
import com.polytech.commandes.repository.CommandeRepository;
import com.polytech.commandes.repository.ProduitRepository;
import com.polytech.commandes.service.CommandeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommandeServiceImpl implements CommandeService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;

    @Override
    @Transactional
    public CommandeDTO createCommande(CommandeRequestDTO request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + request.getClientId()));

        Commande commande = new Commande();
        commande.setClient(client);
        commande.setDateCommande(LocalDateTime.now());
        commande.setStatus(Status.CREATED);

        List<LigneCommande> lignes = new ArrayList<>();

        for (CommandeRequestDTO.LigneRequest ligneReq : request.getLignes()) {
            Produit produit = produitRepository.findById(ligneReq.getProduitId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Produit not found with id: " + ligneReq.getProduitId()));

            // Check stock but do not deduct yet
            if (produit.getStock() < ligneReq.getQuantite()) {
                throw new InsufficientStockException("Insufficient stock for product: " + produit.getNom());
            }

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(ligneReq.getQuantite());
            ligne.setPrixUnitaire(produit.getPrix());
            ligne.setCommande(commande);
            lignes.add(ligne);
        }

        commande.setLignes(lignes);
        Commande saved = commandeRepository.save(commande);

        return mapToDTO(saved);
    }

    @Override
    public CommandeDTO getCommandeById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande not found with id: " + id));
        return mapToDTO(commande);
    }

    @Override
    public List<CommandeDTO> getAllCommandes() {
        return commandeRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CommandeDTO validateCommande(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande not found with id: " + id));

        if (commande.getStatus() != Status.CREATED) {
            throw new IllegalStateException("Only CREATED orders can be validated.");
        }

        // Deduct stock
        for (LigneCommande ligne : commande.getLignes()) {
            Produit produit = ligne.getProduit();
            if (produit.getStock() < ligne.getQuantite()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + produit.getNom() + " during validation.");
            }
            produit.setStock(produit.getStock() - ligne.getQuantite());
            produitRepository.save(produit);
        }

        commande.setStatus(Status.VALIDATED);
        Commande saved = commandeRepository.save(commande);
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public CommandeDTO cancelCommande(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande not found with id: " + id));

        // If already validated, restocking might be needed, but requirements don't
        // strictly specify cancellation logic for validated orders.
        // Assuming we can simple set to CANCELLED for now or implement restocking if
        // needed.
        // For simple requirements:
        commande.setStatus(Status.CANCELLED);
        return mapToDTO(commandeRepository.save(commande));
    }

    private CommandeDTO mapToDTO(Commande commande) {
        Double total = commande.getLignes().stream()
                .mapToDouble(l -> l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())).doubleValue())
                .sum();

        List<LigneCommandeDTO> lignesDTO = commande.getLignes().stream()
                .map(l -> LigneCommandeDTO.builder()
                        .id(l.getId())
                        .quantite(l.getQuantite())
                        .prixUnitaire(l.getPrixUnitaire())
                        .produit(ProduitDTO.builder()
                                .id(l.getProduit().getId())
                                .nom(l.getProduit().getNom())
                                .prix(l.getProduit().getPrix())
                                .stock(l.getProduit().getStock())
                                .build())
                        .build())
                .collect(Collectors.toList());

        return CommandeDTO.builder()
                .id(commande.getId())
                .dateCommande(commande.getDateCommande())
                .status(commande.getStatus())
                .client(ClientDTO.builder()
                        .id(commande.getClient().getId())
                        .nom(commande.getClient().getNom())
                        .email(commande.getClient().getEmail())
                        .build())
                .lignes(lignesDTO)
                .montantTotal(total)
                .build();
    }
}
