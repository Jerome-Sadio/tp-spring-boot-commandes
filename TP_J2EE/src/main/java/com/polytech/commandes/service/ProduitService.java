package com.polytech.commandes.service;

import com.polytech.commandes.dto.ProduitDTO;
import java.util.List;

public interface ProduitService {
    ProduitDTO createProduit(ProduitDTO produitDTO);

    ProduitDTO getProduitById(Long id);

    List<ProduitDTO> getAllProduits();

    ProduitDTO updateProduit(Long id, ProduitDTO produitDTO);

    void deleteProduit(Long id);
}
