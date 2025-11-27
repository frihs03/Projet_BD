/*Fonctionnalité 2*/

/*1) Identifier tous les produits dont la date de péremption ou DLUO approche (dans les 7 jours) et générer une liste d’alertes pour les gérants*/

/*Produits à DLUO < 7 jours*/
SELECT PRODUIT.NOM_PRODUIT, LOT.TYPE_P, LOT.DATE_PEREMPTION 
                            FROM LOT, ARTICLE, PRODUIT 
                            WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE 
                            AND ARTICLE.ID_ARTICLE = PRODUIT.ID_PRODUIT 
                            AND LOT.TYPE_P = 'DLUO' 
                            AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7
                            AND LOT.QUANTITE > 0;


/*Produits à DLC < 7 jours*/

SELECT PRODUIT.NOM_PRODUIT, LOT.TYPE_P, LOT.DATE_PEREMPTION 
                            FROM LOT, ARTICLE, PRODUIT 
                            WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE 
                            AND ARTICLE.ID_ARTICLE = PRODUIT.ID_PRODUIT 
                            AND LOT.TYPE_P = 'DLC' 
                            AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
                            AND LOT.QUANTITE >0;
                            
                            
/*2) Proposer une réduction automatique de prix (30% par exemple) et mettre à jour les prix en conséquence*/

/*@remise est une variable de ModifierPrix.java permettant de savoir quelle réduction on applique*/

/*Appliquer la promotion aux produits en préconditionné */

UPDATE PRODUITPC SET PRODUITPC.PRIX_VENTE =PRODUITPC.PRIX_VENTE * @remise
                            WHERE PRODUITPC.ID_PRODUITPC IN ( 
                            SELECT PRODUIT.ID_PRODUIT 
                            FROM LOT, PRODUIT 
                            WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE 
                            AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
                            AND PRODUIT.PROMO = 0
                            );
                            
/*Appliquer la promotion aux produits en vrac*/

UPDATE PRODUITVRAC SET PRODUITVRAC.PRIX_VENTEKG =PRODUITVRAC.PRIX_VENTEKG * @remise
                            WHERE PRODUITVRAC.ID_PRODUITVRAC IN ( 
                            SELECT PRODUIT.ID_PRODUIT 
                            FROM LOT, PRODUIT 
                            WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE 
                            AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
                            AND PRODUIT.PROMO = 0
                            );           
                            
/* L'attribut promo dans la table Produit permet de savoir si on a appliqué une promotion à un produit
Après avoir modifié le prix du produit, il faut donc mettre produit.promo = 1*/

/*On commence par sélectionner tous les produits modifiés qui ont promo=0*/

SELECT PRODUIT.ID_PRODUIT, PRODUIT.PROMO 
                            FROM LOT, PRODUIT 
                            WHERE PRODUIT.ID_PRODUIT = LOT.ID_ARTICLE 
                            AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7
                            AND PRODUIT.PROMO = 0;
   
/*Ensuite, on met à jour l'attribut promo pour chaque id_produit (variable @id_produit)*/

UPDATE PRODUIT SET PROMO = 1 WHERE ID_PRODUIT = @id_produit;

/*2) bis) Annuler la réduction pour les produits à qui on a appliqué une promotion mais qui n'ont plus de lots
dont la date de péremption approche*/

/*Annuler la promotion pour les produits en préconditionné*/

UPDATE PRODUITPC SET PRODUITPC.PRIX_VENTE = PRODUITPC.PRIX_VENTE / @remise
            	    WHERE PRODUITPC.ID_PRODUITPC IN ( 
            	    SELECT PRODUIT.ID_PRODUIT 
            	    FROM PRODUIT 
            	    WHERE PRODUIT.PROMO = 1 
            	    AND NOT EXISTS ( 
            	   		   SELECT 1 
            	           FROM LOT 
            	           WHERE LOT.ID_ARTICLE = PRODUIT.ID_PRODUIT 
            	           AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
            	      ) 
            	    );
                            
                            
/*Annuler la promotion pour les produits en vrac*/

UPDATE PRODUITVRAC SET PRODUITVRAC.PRIX_VENTEKG = PRODUITVRAC.PRIX_VENTEKG / @remise
            	    WHERE PRODUITVRAC.ID_PRODUITVRAC IN ( 
            	    SELECT PRODUIT.ID_PRODUIT 
            	    FROM PRODUIT 
            	    WHERE PROUPDATE PRODUIT SET PROMO = 0 WHERE ID_PRODUIT = ?DUIT.PROMO = 1 
            	    AND NOT EXISTS ( 
            	           SELECT 1 
            	           FROM LOT 
            	           WHERE LOT.ID_ARTICLE = PRODUIT.ID_PRODUIT 
            	           AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
            	       ) 
            	    );     
            	    /

/*Il faut maintenant mettre promo=0 pour tous ces produits. On procède de la même manière que précédemment*/

/*On commence par sélectionner tous les produits modifiés qui ont promo=1*/

SELECT PRODUIT.ID_PRODUIT, PRODUIT.PROMO 
                FROM PRODUIT 
                WHERE PRODUIT.PROMO = 1 
               	AND NOT EXISTS ( 
                      SELECT 1 
                      FROM LOT, ARTICLE 
                      WHERE LOT.ID_ARTICLE = ARTICLE.ID_ARTICLE 
                        AND ARTICLE.ID_ARTICLE= PRODUIT.ID_PRODUIT 
                        AND LOT.DATE_PEREMPTION BETWEEN TRUNC(SYSDATE) AND TRUNC(SYSDATE) + 7 
                  );   
                  
/*Ensuite, on met à jour l'attribut promo pour chaque id_produit (variable @id_produit)*/
 
UPDATE PRODUIT SET PROMO = 0 WHERE ID_PRODUIT = @id_produit;
 
                                           
