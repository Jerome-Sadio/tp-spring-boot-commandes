# Application de Gestion de Commandes

**Institut Polytechnique de Saint Louis**  
**Auteur :** JEROME SADIO  
**Email :** Sadio.jerome@ugb.edu.sn

---

## Description

Application Spring Boot REST API pour la gestion de commandes clients. Le système permet de gérer :
- Les produits (CRUD)
- Les clients (CRUD)
- Les commandes avec validation de stock et calcul de total

---

##  Architecture

```
com.polytech.commandes
├── entity/              # Entités JPA
├── repository/          # Repositories Spring Data
├── service/             # Couche métier
│   └── impl/
├── controller/          # API REST
├── dto/                 # Data Transfer Objects
├── exception/           # Gestion des exceptions
├── config/              # Configuration Spring
└── CommandesApplication.java
```

---

##  Démarrage Rapide

### Prérequis

- **Java 17** ou supérieur
- **Maven 3.6+**

### Installation

```bash
# Cloner le projet (ou décompresser l'archive)
cd TP_J2EE

# Compiler le projet
mvn clean install

# Lancer l'application en mode développement
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

L'application démarre sur `http://localhost:8080`

---

## Profils Spring

### Profil `dev` (Développement)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

- Base de données H2 en mémoire
- Console H2 activée : `http://localhost:8080/h2-console`
- Données de test pré-chargées
- Logs détaillés

### Profil `test` (Tests)

```bash
mvn test -Dspring.profiles.active=test
```

- Base de données H2 en mémoire
- Pas de données de test

### Profil `prod` (Production)

Variables d'environnement requises :

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:postgresql://localhost:5432/commandes
export DB_USERNAME=postgres
export DB_PASSWORD=votre_mot_de_passe
export SERVER_PORT=8080

mvn spring-boot:run
```

---

## Documentation API (Swagger)

Une fois l'application lancée, accédez à la documentation Swagger :

### Swagger UI
**URL :** `http://localhost:8080/swagger-ui.html`

### API Docs (JSON)
**URL :** `http://localhost:8080/api-docs`

---

## Exemples d'Utilisation

### 1. Créer un Client

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "nom": "Ibrahima Ndiaye",
    "email": "ibrahima.ndiaye@example.sn"
  }'
```

### 2. Créer un Produit

```bash
curl -X POST http://localhost:8080/api/produits \
  -H "Content-Type: application/json" \
  -d '{
    "nom": "Laptop Dell",
    "prix": 500000,
    "stock": 10
  }'
```

### 3. Créer une Commande

```bash
curl -X POST http://localhost:8080/api/commandes \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": 1,
    "lignes": [
      {
        "produitId": 1,
        "quantite": 2
      }
    ]
  }'
```

### 4. Valider une Commande

```bash
curl -X PATCH http://localhost:8080/api/commandes/1/valider
```

### 5. Lister tous les Produits

```bash
curl http://localhost:8080/api/produits
```

### 6. Produits avec Stock Faible

```bash
curl http://localhost:8080/api/produits/stock-faible?seuil=10
```

---

## Endpoints Disponibles

### Produits (`/api/produits`)

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/produits` | Créer un produit |
| GET | `/api/produits` | Lister tous les produits |
| GET | `/api/produits/{id}` | Récupérer un produit |
| PUT | `/api/produits/{id}` | Modifier un produit |
| DELETE | `/api/produits/{id}` | Supprimer un produit |
| GET | `/api/produits/stock-faible` | Produits avec stock faible |

### Clients (`/api/clients`)

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/clients` | Créer un client |
| GET | `/api/clients` | Lister tous les clients |
| GET | `/api/clients/{id}` | Récupérer un client |
| PUT | `/api/clients/{id}` | Modifier un client |
| DELETE | `/api/clients/{id}` | Supprimer un client |

### Commandes (`/api/commandes`)

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| POST | `/api/commandes` | Créer une commande |
| GET | `/api/commandes` | Lister toutes les commandes |
| GET | `/api/commandes/{id}` | Récupérer une commande |
| GET | `/api/commandes/client/{id}` | Commandes d'un client |
| GET | `/api/commandes/status/{status}` | Commandes par statut |
| PATCH | `/api/commandes/{id}/valider` | Valider une commande |
| PATCH | `/api/commandes/{id}/annuler` | Annuler une commande |

---

## Règles Métier Implémentées

### Validation de Stock
- **Création de commande :** Vérifie que le stock est suffisant
- **Validation de commande :** Déduit le stock des produits

### Calcul de Total
- Le total de la commande est calculé automatiquement
- `Total = Σ (quantité × prix unitaire)`

### Statuts de Commande
- `CREATED` : Commande créée (stock non déduit)
- `VALIDATED` : Commande validée (stock déduit)
- `CANCELLED` : Commande annulée (stock restauré si elle était validée)

---

## Modèle de Données

### Relations
- `Client` 1..N `Commande`
- `Commande` 1..N `LigneCommande`
- `Produit` 1..N `LigneCommande`

---

## Technologies Utilisées

- **Spring Boot 3.2.1**
- **Spring Data JPA**
- **Spring Web**
- **Spring Validation**
- **H2 Database** (dev/test)
- **PostgreSQL** (prod)
- **Lombok**
- **SpringDoc OpenAPI** (Swagger)

---

## Données de Test (Profil Dev)

En mode développement, les données suivantes sont automatiquement chargées :

### Clients
- Amadou Diallo (amadou.diallo@example.sn)
- Fatou Sall (fatou.sall@example.sn)
- Mamadou Ba (mamadou.ba@example.sn)

### Produits
- Ordinateur Portable HP (450 000 FCFA, stock: 25)
- Souris Sans Fil Logitech (15 000 FCFA, stock: 100)
- Clavier Mécanique RGB (35 000 FCFA, stock: 50)
- Écran 24 pouces Dell (120 000 FCFA, stock: 15)
- Casque Audio Bluetooth (25 000 FCFA, stock: 8)

### Commande
Une commande exemple est créée pour le client Amadou Diallo.

---

## Débogage

### H2 Console (Profil Dev)

1. Accéder à : `http://localhost:8080/h2-console`
2. Paramètres de connexion :
   - **JDBC URL :** `jdbc:h2:mem:commandes_dev`
   - **Username :** `sa`
   - **Password :** _(vide)_

---

## Build du JAR

```bash
# Compiler et créer le JAR
mvn clean package

# Lancer le JAR
java -jar target/commandes-1.0.0.jar --spring.profiles.active=dev
```

---

