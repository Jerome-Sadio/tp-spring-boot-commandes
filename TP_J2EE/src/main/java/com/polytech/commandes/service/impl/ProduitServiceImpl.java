package com.polytech.commandes.service.impl;

import com.polytech.commandes.dto.ProduitDTO;
import com.polytech.commandes.entity.Produit;
import com.polytech.commandes.exception.ResourceNotFoundException;
import com.polytech.commandes.repository.ProduitRepository;
import com.polytech.commandes.service.ProduitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;

    @Override
    public ProduitDTO createProduit(ProduitDTO produitDTO) {
        Produit produit = mapToEntity(produitDTO);
        Produit saved = produitRepository.save(produit);
        return mapToDTO(saved);
    }

    @Override
    public ProduitDTO getProduitById(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit not found with id: " + id));
        return mapToDTO(produit);
    }

    @Override
    public List<ProduitDTO> getAllProduits() {
        return produitRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ProduitDTO updateProduit(Long id, ProduitDTO produitDTO) {
        Produit existing = produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit not found with id: " + id));

        existing.setNom(produitDTO.getNom());
        existing.setPrix(produitDTO.getPrix());
        existing.setStock(produitDTO.getStock());

        Produit updated = produitRepository.save(existing);
        return mapToDTO(updated);
    }

    @Override
    public void deleteProduit(Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ResourceNotFoundException("Produit not found with id: " + id);
        }
        produitRepository.deleteById(id);
    }

    private ProduitDTO mapToDTO(Produit produit) {
        return ProduitDTO.builder()
                .id(produit.getId())
                .nom(produit.getNom())
                .prix(produit.getPrix())
                .stock(produit.getStock())
                .build();
    }

    private Produit mapToEntity(ProduitDTO dto) {
        return Produit.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .prix(dto.getPrix())
                .stock(dto.getStock())
                .build();
    }
}
