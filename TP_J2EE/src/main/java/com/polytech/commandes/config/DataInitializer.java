package com.polytech.commandes.config;

import com.polytech.commandes.entity.*;
import com.polytech.commandes.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Configuration
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer {

    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Clients
            Client c1 = Client.builder().nom("Alice Dupont").email("alice@test.com").build();
            Client c2 = Client.builder().nom("Bob Martin").email("bob@test.com").build();
            clientRepository.saveAll(Arrays.asList(c1, c2));

            // Produits
            Produit p1 = Produit.builder().nom("Laptop Dell").prix(new BigDecimal("1200.00")).stock(10).build();
            Produit p2 = Produit.builder().nom("Mouse Logitech").prix(new BigDecimal("25.50")).stock(50).build();
            Produit p3 = Produit.builder().nom("Keyboard HP").prix(new BigDecimal("45.00")).stock(30).build();
            produitRepository.saveAll(Arrays.asList(p1, p2, p3));

            // Commande
            Commande cmd = new Commande();
            cmd.setClient(c1);
            cmd.setDateCommande(LocalDateTime.now());
            cmd.setStatus(Status.CREATED);

            LigneCommande l1 = new LigneCommande();
            l1.setProduit(p1);
            l1.setQuantite(1);
            l1.setPrixUnitaire(p1.getPrix());
            l1.setCommande(cmd);

            LigneCommande l2 = new LigneCommande();
            l2.setProduit(p2);
            l2.setQuantite(2);
            l2.setPrixUnitaire(p2.getPrix());
            l2.setCommande(cmd); // Fixed: setCommande was missing in standard entity logic if not bidirectional
                                 // management handled carefully

            // Note: Since we use CascadeType.ALL in Commande, we can just set lines and
            // save command
            cmd.setLignes(Arrays.asList(l1, l2));

            commandeRepository.save(cmd);

            System.out.println("Data initialization completed.");
        };
    }
}
