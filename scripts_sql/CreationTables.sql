CREATE TABLE Producteur(
    id_producteur NUMBER(10),
    nom_producteur VARCHAR(30),
    adresse_producteur VARCHAR(50),
    latitude NUMBER(10,2),
    longitude NUMBER(10,2),
    email_producteur VARCHAR(30),
    CONSTRAINT pk_producteur PRIMARY Key (id_producteur),
    CONSTRAINT nn_nom CHECK (nom_producteur is not NULL),
    CONSTRAINT nn_adresse CHECK (adresse_producteur is not NULL),
    CONSTRAINT chk_latitude CHECK (-90<=latitude AND latitude<=90),
    CONSTRAINT chk_longitude CHECK (-180<=longitude AND longitude<=180),
    CONSTRAINT nn_email CHECK (email_producteur is not NULL));
    

CREATE TABLE Activite(
    typeact VARCHAR(30),
    CONSTRAINT pk_act PRIMARY KEY (typeact),
    CONSTRAINT chk_type CHECK (typeact IN ('agriculteur','éleveur','fromager')));
    
CREATE TABLE APourActivite(
    id_producteur NUMBER(10),
    typeact VARCHAR(30),
    CONSTRAINT pk_apact PRIMARY KEY (id_producteur,typeact),
    CONSTRAINT fk_idprod FOREIGN KEY (id_producteur) REFERENCES Producteur(id_producteur),
    CONSTRAINT fk_typeact FOREIGN KEY (typeact) REFERENCES Activite(typeact));
    
CREATE TABLE Dispo(
    id_dispo NUMBER(10),
    date_d DATE,
    date_f DATE,
    CONSTRAINT pk_dispo PRIMARY KEY (id_dispo),
    CONSTRAINT nn_dated CHECK (date_d is not NULL),
    CONSTRAINT nn_datef CHECK (date_f is not NULL),
    CONSTRAINT chk_date CHECK (date_d < date_f));
    
CREATE TABLE Article(
    id_article NUMBER(10),
    CONSTRAINT pk_article PRIMARY KEY (id_article));
    

CREATE TABLE Produit(
    id_produit NUMBER(10),
    nom_produit VARCHAR(30),
    categorie_prod VARCHAR(30),
    description_prod VARCHAR(50),
    bio NUMBER(1),
    origineGeo VARCHAR(50),
    id_producteur NUMBER(10),
    promo NUMBER(1),
    CONSTRAINT pk_produit PRIMARY KEY (id_produit),
    CONSTRAINT nn_nomp CHECK (nom_produit is not NULL),
    CONSTRAINT chk_cat CHECK (categorie_prod IN ('fromage','boisson','céréale','légumineuse','fruit sec','huile')),
    CONSTRAINT nn_description CHECK (description_prod is not NULL),
    CONSTRAINT chk_bio CHECK (bio IN (0,1)),
    CONSTRAINT chk_origine CHECK (origineGeo is not NULL),
    CONSTRAINT fk_idproducteur FOREIGN KEY (id_producteur) REFERENCES Producteur(id_producteur),
    CONSTRAINT fk_idproduit FOREIGN KEY (id_produit) REFERENCES Article(id_article));
    
    
CREATE TABLE EstDispo(
    id_produit NUMBER(10),
    id_dispo NUMBER(10),
    CONSTRAINT pk_estdispo PRIMARY KEY (id_produit, id_dispo),
    CONSTRAINT fk_idproduit2 FOREIGN KEY (id_produit) REFERENCES Produit(id_produit),
    CONSTRAINT fk_iddispo FOREIGN KEY (id_dispo) REFERENCES Dispo(id_dispo));
    
CREATE TABLE NomLabel(
    nom_label VARCHAR(30),
    CONSTRAINT pk_label PRIMARY KEY (nom_label));
    
CREATE TABLE APourLabel(
    id_produit NUMBER(10),
    nom_label VARCHAR(30),
    CONSTRAINT pk_apourlabel PRIMARY KEY (id_produit, nom_label),
    CONSTRAINT fk_idproduit3 FOREIGN KEY (id_produit) REFERENCES Produit(id_produit),
    CONSTRAINT fk_nomlabel FOREIGN KEY (nom_label) REFERENCES NomLabel(nom_label));
    
CREATE TABLE Allergene(
    allergene VARCHAR(50),
    CONSTRAINT pk_allergene PRIMARY KEY (allergene));
    
CREATE TABLE APourAllergene(
    id_produit NUMBER(10),
    allergene VARCHAR(50),
    CONSTRAINT pk_apourallergene PRIMARY KEY (id_produit,allergene),
    CONSTRAINT fk_idproduit4 FOREIGN KEY (id_produit) REFERENCES Produit(id_produit),
    CONSTRAINT fk_allergene FOREIGN KEY (allergene) REFERENCES Allergene(allergene));
    
CREATE TABLE ProduitPC(
    id_produitpc NUMBER(10),
    poids NUMBER(10),
    prix_vente NUMBER(10,2),
    prix_achat NUMBER(10,2),
    CONSTRAINT pk_produitpc PRIMARY KEY (id_produitpc),
    CONSTRAINT chk_poids CHECK (poids > 0),
    CONSTRAINT chk_prixvente CHECK (prix_vente >0),
    CONSTRAINT chk_prixachat CHECK (prix_achat >0),
    CONSTRAINT fk_idproduitpc FOREIGN KEY (id_produitpc) REFERENCES Produit(id_produit));
    
CREATE TABLE ProduitVrac(
    id_produitvrac NUMBER(10),
    prix_ventekg NUMBER(10,2),
    prix_achatkg NUMBER(10,2),
    CONSTRAINT pk_produitvrac PRIMARY KEY (id_produitvrac),
    CONSTRAINT chk_prixv CHECK (prix_ventekg > 0),
    CONSTRAINT chk_prixa CHECK (prix_achatkg > 0),
    CONSTRAINT fk_idproduitvrac FOREIGN KEY (id_produitvrac) REFERENCES Produit(id_produit));
    
CREATE TABLE Contenant(
    id_contenant NUMBER(10),
    prix_contenant NUMBER(10,2),
    capacite NUMBER(10,2),
    caractere VARCHAR(30),
    type_cont VARCHAR(30), 
    CONSTRAINT pk_contenant PRIMARY KEY (id_contenant),
    CONSTRAINT chk_prix CHECK (prix_contenant > 0),
    CONSTRAINT chk_capacite CHECK (capacite > 0),
    CONSTRAINT chk_caractere CHECK (caractere IN ('réutilisable','jetable')),
    CONSTRAINT chk_typecont CHECK (type_cont IN ('bocaux','sachet craft','sachet en tissu','papier ciré')),
    CONSTRAINT fk_idcontenant FOREIGN KEY (id_contenant) REFERENCES Article(id_article));
    
CREATE TABLE EstContenu(
    id_produitvrac NUMBER(10),
    id_contenant NUMBER(10), 
    CONSTRAINT pk_estcontenu PRIMARY KEY (id_produitvrac, id_contenant),
    CONSTRAINT fk_idproduitvrac2 FOREIGN KEY (id_produitvrac) REFERENCES ProduitVrac(id_produitvrac),
    CONSTRAINT fk_idcontenant2 FOREIGN KEY (id_contenant) REFERENCES Contenant(id_contenant));
    

CREATE TABLE Lot(
    id_lot NUMBER(10),
    id_article NUMBER(10),
    quantite NUMBER(10,2),
    date_reception DATE,
    type_p VARCHAR(30),
    date_peremption DATE,
    promo NUMBER(1),
    CONSTRAINT pk_idlot PRIMARY KEY (id_lot,id_article),
    CONSTRAINT fk_id_article FOREIGN KEY (id_article) REFERENCES Article(id_article),
    CONSTRAINT chk_quantite CHECK (quantite >=0),
    CONSTRAINT nn_date_reception CHECK (date_reception is not null),
    CONSTRAINT chk_type_p CHECK (type_p IN ('DLUO', 'DLC','Contenant')),
    CONSTRAINT chk_promo CHECK (promo IN (0,1)));

CREATE TABLE Perte(
    id_article NUMBER(10),
    id_lot NUMBER(10),
    id_perte NUMBER(10),
    date_perte DATE,
    nature_perte VARCHAR(100),
    quantite_perte NUMBER(10,2),
    CONSTRAINT pk_id_perte PRIMARY KEY (id_perte,id_article,id_lot),
    CONSTRAINT fk_id_article_lot FOREIGN KEY (id_article,id_lot) REFERENCES Lot(id_article,id_lot),
    CONSTRAINT nn_date_perte CHECK (date_perte is not null),
    CONSTRAINT nn_nature_perte CHECK (nature_perte is not null),
    CONSTRAINT chk_quantite_perte CHECK (quantite_perte >= 0));
    


CREATE TABLE IdClient (
    id_client NUMBER(10),
    CONSTRAINT pk_id_Client PRIMARY KEY (id_client));

CREATE TABLE Client (
    email_client VARCHAR(320),
    nom_client VARCHAR(30),
    prenom_client VARCHAR(30),
    numero_client VARCHAR(20),
    id_client NUMBER(10),
    CONSTRAINT pk_emailclient PRIMARY KEY (email_client),
    CONSTRAINT fk_client_idc FOREIGN KEY (id_client) REFERENCES IdClient(id_client),
    CONSTRAINT nn_nomclient CHECK (nom_client is NOT NULL),
    CONSTRAINT nn_prenomclient CHECK (prenom_client is not null),
    CONSTRAINT nn_numeroclient CHECK (numero_client is not null));


CREATE TABLE AdresseClient (
    adresse_client VARCHAR(255),
    CONSTRAINT pk_adresseclient PRIMARY KEY (adresse_client));

CREATE TABLE Commande (
    id_commande NUMBER(10),
    id_client NUMBER(10),
    date_com DATE,
    heure_com TIMESTAMP,
    statut_com VARCHAR(255),
    mode_paiement VARCHAR(255),
    mode_recuperation VARCHAR(255),
    date_recuperation DATE,
    statut_paiement VARCHAR(255),
    CONSTRAINT pk_idcommande PRIMARY KEY (id_commande),
    CONSTRAINT fk_idclient FOREIGN KEY (id_client) REFERENCES IdClient (id_client),
    CONSTRAINT nn_date_com CHECK (date_com is not null),
    CONSTRAINT nn_heure_com CHECK (heure_com is not null),
    CONSTRAINT chk_statutCom CHECK (statut_com IN ('En préparation', 'Prête', 'En livraison', 'Récupérée/Livrée', 'Annulée')),
    CONSTRAINT chk_mode_paiement CHECK (mode_paiement IN ('En ligne', 'En boutique')),
    CONSTRAINT chk_mode_recuperation CHECK (mode_recuperation IN ('Retrait','Livraison')),
    CONSTRAINT nn_date_recuperation CHECK (date_recuperation is not NULL),
    CONSTRAINT chk_statut_paiement CHECK (statut_paiement IN ('Payée', 'Non payée')));


CREATE TABLE Ligne (
    id_ligne NUMBER(10),
    id_commande NUMBER(10),
    id_article NUMBER(10),
    quantite_ligne NUMBER(10,2),
    prix_unit NUMBER(10,2),
    sous_total NUMBER(10,2),
    CONSTRAINT pk_idLigne PRIMARY KEY (id_ligne,id_commande),
    CONSTRAINT fk_idCommandeLigne FOREIGN KEY (id_commande) REFERENCES Commande(id_commande),
    CONSTRAINT fk_idarticle FOREIGN KEY (id_article) REFERENCES Article(id_article),
    CONSTRAINT chk_quantiteligne CHECK (quantite_ligne>0),
    CONSTRAINT chk_prixunit CHECK (prix_unit>0),
    CONSTRAINT chk_soustot CHECK (sous_total >0));

CREATE TABLE IdDetermine(
    id_client NUMBER(10),
    email_client VARCHAR(320),
    CONSTRAINT pk_iddetermine PRIMARY KEY (id_client,email_client),
    CONSTRAINT fk_idclient2 FOREIGN KEY (id_client) REFERENCES IdClient(id_client),
    CONSTRAINT fk_emailclient FOREIGN KEY (email_client) REFERENCES Client(email_client));
    
CREATE TABLE APourAdresse(
    email_client VARCHAR(320),
    adresse_client VARCHAR(255),
    CONSTRAINT pk_apouradresse PRIMARY KEY (email_client,adresse_client),
    CONSTRAINT fk_emailclient2 FOREIGN KEY (email_client) REFERENCES Client(email_client),
    CONSTRAINT fk_adresseclient FOREIGN KEY (adresse_client) REFERENCES AdresseClient(adresse_client));
    

    