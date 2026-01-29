package com.polytech.commandes.repository;

import com.polytech.commandes.entity.Commande;
import com.polytech.commandes.entity.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByClientId(Long clientId);

    List<Commande> findByStatus(Status status);

    List<Commande> findByDateCommandeAfter(LocalDateTime date);
}
