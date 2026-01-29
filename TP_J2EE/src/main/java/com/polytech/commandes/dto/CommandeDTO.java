package com.polytech.commandes.dto;

import com.polytech.commandes.entity.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeDTO {
    private Long id;
    private LocalDateTime dateCommande;
    private Status status;
    private ClientDTO client;
    private List<LigneCommandeDTO> lignes;
    private Double montantTotal; // Computed field
}
