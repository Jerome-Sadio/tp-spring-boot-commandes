package com.polytech.commandes.service;

import com.polytech.commandes.dto.CommandeDTO;
import com.polytech.commandes.dto.CommandeRequestDTO;
import java.util.List;

public interface CommandeService {
    CommandeDTO createCommande(CommandeRequestDTO request);

    CommandeDTO getCommandeById(Long id);

    List<CommandeDTO> getAllCommandes();

    CommandeDTO validateCommande(Long id); // Updates stock

    CommandeDTO cancelCommande(Long id);
}
