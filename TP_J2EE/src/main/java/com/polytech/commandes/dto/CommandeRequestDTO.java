package com.polytech.commandes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandeRequestDTO {
    private Long clientId;
    private List<LigneRequest> lignes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LigneRequest {
        private Long produitId;
        private Integer quantite;
    }
}
