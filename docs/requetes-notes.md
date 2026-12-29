# Requêtes keyword et JPQL (`@Query`)

## 1. Requêtes keyword (requêtes dérivées du nom de la méthode)

| Besoin | Repository / méthode | Endpoint (`/api/...`) |
|---|---|---|
| Contrats d'un client (nom, prénom) | `IContratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)` | `GET /contrats/client?nom=&prenom=` |
| Réservations d'un client pour un véhicule, date de fin entre deux dates, tri par date de fin décroissante | `IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, dateMin, dateMax)` | `GET /reservations/client/{idClient}/vehicule/{idVehicule}?dateMin=&dateMax=` |
| Agences ayant un contrat dont le montant total dépasse un montant | `IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)` | `GET /agences/contrats-superieurs?montant=` |

Lecture des noms : `Reservation` → `Client` → `Nom` suit les associations (jointures générées par Spring Data) ;
`Between` inclut les deux bornes ; `Distinct` évite qu'une agence apparaisse une fois par contrat
(agence → véhicules → réservations → contrat).

## 2. Requêtes JPQL (`@Query`)

| Besoin | Repository / méthode | Endpoint (`/api/...`) |
|---|---|---|
| Véhicules disponibles pour une ville, une catégorie et une période | `IVehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)` | `GET /vehicules/disponibles?ville=&categorie=&dateDebut=&dateFin=` |
| Chiffre d'affaires par agence | `IAgenceRepository.calculerChiffreAffairesParAgence()` → `ChiffreAffairesAgenceDTO` | `GET /agences/chiffre-affaires` |
| Contrats arrivant à échéance sous N heures | `IContratRepository.findContratsArrivantAEcheance(aujourdhui, limite)` | `GET /contrats/echeance?heures=N` |
| Top 5 des clients par nombre de réservations | `IClientRepository.findClientsParNombreReservations(Pageable)` → `ClientReservationsDTO` | `GET /clients/top-reservations` |

Choix :

- **Véhicules disponibles** : la ville est celle de l'agence du véhicule. Une réservation chevauche la période
  si `r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut` ; le `NOT EXISTS` exclut ces véhicules.
  Une réservation **annulée** ne bloque pas le véhicule, et un véhicule **en maintenance** n'est jamais disponible.
  Un véhicule `LOUE` aujourd'hui peut être disponible pour une période future.
- **Chiffre d'affaires** : expression constructeur `SELECT new ...ChiffreAffairesAgenceDTO(...)` ; les `LEFT JOIN`
  et `COALESCE(SUM(...), 0)` gardent les agences sans contrat (chiffre d'affaires 0). Tri décroissant.
- **Échéance sous N heures** : l'échéance est la date de fin de la réservation (`LocalDate`). Le service calcule
  la limite `maintenant + N heures` puis la requête retient les dates de fin entre aujourd'hui et ce jour,
  hors réservations annulées ou terminées. N doit être strictement positif (sinon 400).
- **Top 5** : JPQL n'a pas de `LIMIT` ; le service passe `PageRequest.of(0, 5)` (SQL généré :
  `fetch first ? rows only`). Ordre : nombre de réservations décroissant, puis identifiant du client.

Les paramètres invalides (date de fin avant la date de début, catégorie inconnue, N ≤ 0) renvoient 400 avec le
corps d'erreur habituel `{statut, message, horodatage}`.

## 3. Tests

Collection `postman/AutoLoc-Requetes-Keyword-JPQL.postman_collection.json` (`baseUrl = http://localhost:8081`) :
les requêtes 01 à 19 créent un jeu de données propre (valeurs aléatoires à chaque run), 20 à 33 testent les
7 requêtes avec des assertions `pm.test`. Lancer avec **Run collection** (vérifiée avec newman : 34 requêtes,
53 assertions).

Captures d'écran à fournir (Postman ou Swagger `http://localhost:8081/api/swagger-ui/index.html`) :
requêtes 20, 22, 24, 26, 29, 30 et 33, ainsi que le récapitulatif du Runner.
