# FoodFlow - Backend

API REST Spring Boot pour la plateforme de gestion de commandes de restaurant.

## Prérequis

- Java 21
- MySQL ou MariaDB (XAMPP), base `foodflow_db`, utilisateur `root` sans mot de passe
- Maven (via le wrapper `mvnw` fourni)

## Lancer le serveur

```
.\mvnw.cmd spring-boot:run
```

Le serveur écoute sur le port 8081.

## Structure

- `domain` : entités JPA et Singleton de configuration (CO-05)
- `repository` : accès aux données
- `service` : logique métier
- `controller` : points d'entrée HTTP, sans logique métier
- `dto` : objets échangés avec le front-end
- `security` : jetons JWT et filtre d'authentification (NF-04)
- `config` : sécurité, CORS, données initiales, photos des plats
