/* FONCTIONNALITÉ 3 — Clôture d’une commande
   Cette transaction réalise :
   1) Mise à jour du mode de récupération
   2) Mise à jour du statut de la commande
   3) Mise à jour du paiement si retrait en boutique
   4) Calcul des frais de livraison (mode livraison)
   5) Estimation de la date de livraison
   6) Gestion du stock selon la stratégie FIFO
   7) Enregistrement de la date effective de retrait/livraison
   */


/* 1) MISE À JOUR DU MODE DE RÉCUPÉRATION
   Mode choisi par le client :
       - 'Retrait'
       - 'Livraison'*/

UPDATE commande
SET mode_recuperation = :modeRecuperation
WHERE id_commande = :idCommande;



/* 2) RÉCUPÉRER LE STATUT ACTUEL DE LA COMMANDE (VERROUILLÉ)
   Permet d’éviter les conflits de concurrence.*/

SELECT statut_com, mode_recuperation
FROM commande
WHERE id_commande = :idCommande
FOR UPDATE;



/*3) MISE À JOUR DU STATUT DE LA COMMANDE SELON TRANSITION
   Transitions autorisées :
     En préparation → Prête
     Prête → (Retrait) → Récupérée/Livrée
     Prête → (Livraison) → En livraison
     En livraison → Récupérée/Livrée*/

UPDATE commande
SET statut_com = :nouveauStatut
WHERE id_commande = :idCommande;



/*4) SI MODE RETRAIT → METTRE LE PAIEMENT À "Payé"
   (Lorsqu'on passe au statut Récupérée/Livrée)*/

UPDATE commande
SET statut_paiement = 'Payé'
WHERE id_commande = :idCommande
AND mode_recuperation = 'Retrait'
AND statut_com = 'Récupérée/Livrée';



/*5) RÉCUPÉRER LE MONTANT TOTAL DES ARTICLES*/

SELECT SUM(sous_total) AS montant_total_articles
FROM ligne
WHERE id_commande = :idCommande;



/*6) RÉCUPÉRER L’ADRESSE DU CLIENT (POUR LA LIVRAISON) */

SELECT adresse_client
FROM apouradresse A
JOIN iddetermine I ON A.email_client = I.email_client
WHERE I.id_client = :idClient;



/*7) CALCUL DU POIDS TOTAL DE LA COMMANDE
   - PC → poids = quantité × poids_unitaire
   - VRAC → poids = quantité */

SELECT 
    L.id_article,
    L.quantite_ligne,
    (SELECT poids 
        FROM poidsproduit P
        WHERE P.id_produitpc = L.id_article
          AND P.prix_vente = L.prix_unit) AS poids_pc,
    (SELECT 1 FROM produitvrac V WHERE V.id_produitvrac = L.id_article) AS est_vrac
FROM ligne L
WHERE L.id_commande = :idCommande;



/*8) CALCUL DU MONTANT TOTAL FINAL (ARTICLES + FRAIS) */

-- Le montant total final est calculé côté Java :
-- montant_final = montant_articles + frais_livraison



/*9) RÉCUPÉRER LA DATE HEURE_COM POUR ESTIMER LA LIVRAISON */

SELECT heure_com
FROM commande
WHERE id_commande = :idCommande;



/* ============================================================
   10) ENREGISTRER LA DATE ESTIMÉE DE LIVRAISON (ou retrait)
       - France       → +2 jours
       - DOM-TOM      → +5 jours
       - International → +7 jours
   ============================================================ */

UPDATE commande
SET date_recuperation = :dateLivraisonEstimee
WHERE id_commande = :idCommande;



/*11) GESTION DU STOCK — STRATÉGIE FIFO
   Déduction des quantités lot par lot :
   - On prend les lots les plus anciens (date_reception ASC) */

SELECT id_lot, quantite
FROM lot
WHERE id_article = :idArticle
ORDER BY date_reception ASC;


UPDATE lot
SET quantite = quantite - :qtePrise
WHERE id_lot = :idLot
AND id_article = :idArticle;

/*ANNULER COMMANDE*/

/*1) VÉRIFIER L’EXISTENCE DE LA COMMANDE + VERROUILLAGE
   Permet d'éviter qu’un autre utilisateur modifie la commande.*/

SELECT statut_com
FROM commande
WHERE id_commande = :idCommande
FOR UPDATE;


/*2) VÉRIFIER QUE LA COMMANDE EST ANNULABLE
   Une commande n’est annulable QUE si son statut = 'En préparation'. */

-- Vérification métier (contrôlée en Java):
-- statut_com = 'En préparation'



/*3) RÉCUPÉRER LES LIGNES DE COMMANDE
   On doit remettre CHAQUE article dans son stock.*/

SELECT id_article, quantite_ligne
FROM ligne
WHERE id_commande = :idCommande;



/*4) RECRÉDITER LE STOCK (OPÉRATION INVERSE DU FIFO)
   Règle :
     - Lors d’une ANNULATION → on remet les articles dans les lots
       du plus récent au plus ancien (ordre DESC) */

SELECT id_lot, quantite
FROM lot
WHERE id_article = :idArticle
ORDER BY date_reception DESC;

UPDATE lot
SET quantite = quantite + :quantiteRemise
WHERE id_lot = :idLot
AND id_article = :idArticle;



/*5) METTRE LE STATUT DE LA COMMANDE À "Annulée" */

UPDATE commande
SET statut_com = 'Annulée'
WHERE id_commande = :idCommande;



/* FIN FONCTIONNALITÉ 3 */