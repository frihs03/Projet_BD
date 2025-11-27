-- ============================================================================
-- CATALOGUE DES PRODUITS
-- ============================================================================

START TRANSACTION;

select p.id_produit,
       p.nom_produit,
       l.quantite,
       l.dlc,
       poids.prix_vente,
       v.prix_ventekg
from produit p, article a, lot l, poidsproduit poids, produitvrac v
where p.id_produit = a.id_article
      and l.id_article = a.id_article
      and poids.id_produitpc = p.id_produit
      and v.id_produitvrac = p.id_produit;
COMMIT;

-- ============================================================================
-- PASSAGE D'UNE COMMANDE PAR UN CLIENT
-- ============================================================================
-- Variables fournies par java :
-- @id_client
-- @id_article
-- @quantite
-- @mode_paiement

START TRANSACTION;

/*
Verification de la disponibilité de chaque produit
L'idée est d'avoir une valeur qui soit 0 ou 1 ; 1 si dispo et 0 sinon
On fera donc la vérification en java avec ce nombre.
*/
select COUNT(*)
from produit p, dispo d, estdispo e
where p.id_produit = @id_article 
      and p.id_produit = e.id_produit 
      and d.id_dispo = e.id_dispo
      and CURDATE() BETWEEN d.date_d and d.date_f
FOR UPDATE;

/*
Verification du stock de chaque produit
On selectionne la quantité et en java on vérifie si elle est > celle demandee
*/
select SUM(l.quantite)
from lots l
where l.id_article = @id_article 
for update;

/*
Recupération du prix unitaire pour calcul du sous total
*/
-- Java lit prix_unit et calcule @montant = prix_unit * @quantite

-- Produit pc
select p.prix_vente
from PoidsProduit p
where p.id_produitpc = @id_article;

-- Produit vrac
select p.prix_ventekg
from Produitvrac p
where p.id_produitvrac = @id_article;

/*
Création de la commande
*/
INSERT INTO Commande(id_client, date_com, heure_com, statut_com, mode_paiement)
VALUES(@id_client, CURDATE(), CURTIME(), 'En préparation', @mode_paiement);

SET @id_commande = LAST_INSERT_ID();

/*
Déduction des quantités dans les lots (FIFO)
*/
-- Java exécute cette requête, boucle sur les résultats, et fait les UPDATE correspondants.

select l.id_lot, quantite
from lots l
where l.id_article = @id_article
ordered by l.date_reception ASC
for update;

-- Dans la boucle Java :
--   - si quantite_lot >= quantite_restante :
--       UPDATE Lot SET quantite = quantite - quantite_restante
--       INSERT Ligne(...)
--       break
--   - sinon :
--       UPDATE Lot SET quantite = 0
--       INSERT Ligne pour quantite_lot
--       quantite_restante -= quantite_lot

/*
Insertion des lignes de commande
*/
-- Java calcule :
--   sous_total = prix_unitaire * quantite_ligne
--   id_ligne généré côté Java

-- Exemple Java :
-- INSERT INTO Ligne(id_ligne, id_commande, id_article, quantite_ligne, prix_unit, sous_total)
-- VALUES(@id_ligne, @id_commande, @id_article, @qte, @prix_unit, @prix_unit * @qte);

-- ============================================================================
-- Si aucune erreur rencontrée --> on valide la transaction
-- ============================================================================

COMMIT;






















































































