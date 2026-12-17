-- ==========================================
-- PERSONNES
-- ==========================================

INSERT INTO persons (
    id, last_name, first_name, email, website, birth_date, password
) VALUES
(
    1,
    'Martin',
    'Thomas',
    'thomas.martin@example.com',
    'https://thomasmartin.dev',
    '1998-05-14',
    '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'
),
(
    2,
    'Dupont',
    'Sophie',
    'sophie.dupont@example.com',
    'https://sophiedupont.dev',
    '2000-09-22',
    '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'
);

-- ==========================================
-- ACTIVITES DE THOMAS MARTIN
-- ==========================================

INSERT INTO activities (
    id, activity_year, nature, title, description, website, person_id
) VALUES
(
    1, 2025, 'EXPERIENCE',
    'Développeur Java chez TechSolutions',
    'Développement d''applications backend avec Spring Boot et PostgreSQL.',
    'https://techsolutions.example.com',
    1
),
(
    2, 2024, 'FORMATION',
    'Master Informatique',
    'Formation spécialisée en génie logiciel et architectures distribuées.',
    NULL,
    1
),
(
    3, 2024, 'PROJET',
    'Application de gestion des tâches',
    'Conception et développement d''une application web avec Spring Boot et Vue.js.',
    'https://github.com/example/task-manager',
    1
),
(
    4, 2023, 'EXPERIENCE',
    'Stagiaire développeur web',
    'Participation au développement d''une application de gestion interne.',
    NULL,
    1
),
(
    5, 2022, 'AUTRE',
    'Participation à un Hackathon',
    'Participation à un hackathon consacré aux solutions numériques innovantes.',
    NULL,
    1
);

-- ==========================================
-- ACTIVITES DE SOPHIE DUPONT
-- ==========================================

INSERT INTO activities (
    id, activity_year, nature, title, description, website, person_id
) VALUES
(
    6, 2025, 'EXPERIENCE',
    'Développeuse frontend chez WebAgency',
    'Développement d''interfaces utilisateur avec Vue.js et Bootstrap.',
    'https://webagency.example.com',
    2
),
(
    7, 2024, 'FORMATION',
    'Licence Informatique',
    'Formation en développement logiciel, bases de données et algorithmique.',
    NULL,
    2
),
(
    8, 2024, 'PROJET',
    'Plateforme de réservation en ligne',
    'Création d''une plateforme web avec Vue.js et une API REST.',
    'https://github.com/example/booking-platform',
    2
),
(
    9, 2023, 'EXPERIENCE',
    'Stagiaire développeuse frontend',
    'Réalisation de composants réutilisables et intégration de maquettes.',
    NULL,
    2
),
(
    10, 2022, 'AUTRE',
    'Certification développement web',
    'Obtention d''une certification en développement web moderne.',
    NULL,
    2
);

-- ==========================================
-- 30 PERSONNES SUPPLEMENTAIRES
-- ==========================================

INSERT INTO persons (
    id, last_name, first_name, email, website, birth_date, password
) VALUES
(3, 'Bernard', 'Lucas', 'lucas.bernard@example.com', 'https://lucasbernard.dev', '1999-03-12', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(4, 'Petit', 'Emma', 'emma.petit@example.com', NULL, '2001-07-25', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(5, 'Robert', 'Hugo', 'hugo.robert@example.com', 'https://hugorobert.dev', '1997-11-08', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(6, 'Richard', 'Chloe', 'chloe.richard@example.com', NULL, '2000-02-19', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(7, 'Durand', 'Nathan', 'nathan.durand@example.com', 'https://nathandurand.dev', '1998-06-30', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(8, 'Dubois', 'Lea', 'lea.dubois@example.com', NULL, '2002-01-15', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(9, 'Moreau', 'Enzo', 'enzo.moreau@example.com', NULL, '1999-09-21', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(10, 'Laurent', 'Jade', 'jade.laurent@example.com', 'https://jadelaurent.dev', '2001-04-03', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(11, 'Simon', 'Gabriel', 'gabriel.simon@example.com', NULL, '1996-12-11', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(12, 'Michel', 'Ines', 'ines.michel@example.com', NULL, '2000-08-17', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(13, 'Lefebvre', 'Adam', 'adam.lefebvre@example.com', 'https://adamlefebvre.dev', '1998-05-26', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(14, 'Leroy', 'Sarah', 'sarah.leroy@example.com', NULL, '2002-10-09', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(15, 'Roux', 'Louis', 'louis.roux@example.com', NULL, '1997-02-14', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(16, 'David', 'Manon', 'manon.david@example.com', 'https://manondavid.dev', '2001-06-05', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(17, 'Bertrand', 'Arthur', 'arthur.bertrand@example.com', NULL, '1999-12-28', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(18, 'Morel', 'Camille', 'camille.morel@example.com', NULL, '2000-03-18', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(19, 'Fournier', 'Mathis', 'mathis.fournier@example.com', 'https://mathisfournier.dev', '1998-08-22', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(20, 'Girard', 'Lina', 'lina.girard@example.com', NULL, '2002-04-16', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(21, 'Bonnet', 'Paul', 'paul.bonnet@example.com', NULL, '1996-07-07', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(22, 'Dupuis', 'Eva', 'eva.dupuis@example.com', 'https://evadupuis.dev', '2001-11-13', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(23, 'Lambert', 'Noah', 'noah.lambert@example.com', NULL, '1999-01-29', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(24, 'Fontaine', 'Mila', 'mila.fontaine@example.com', NULL, '2002-09-04', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(25, 'Rousseau', 'Ethan', 'ethan.rousseau@example.com', 'https://ethanrousseau.dev', '1997-05-20', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(26, 'Vincent', 'Lola', 'lola.vincent@example.com', NULL, '2001-02-08', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(27, 'Muller', 'Theo', 'theo.muller@example.com', NULL, '1998-10-31', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(28, 'Lefevre', 'Alice', 'alice.lefevre@example.com', 'https://alicelefevre.dev', '2000-06-12', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(29, 'Faure', 'Maxime', 'maxime.faure@example.com', NULL, '1997-09-15', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(30, 'Andre', 'Clara', 'clara.andre@example.com', NULL, '2002-12-02', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(31, 'Mercier', 'Antoine', 'antoine.mercier@example.com', 'https://antoinemercier.dev', '1996-04-24', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(32, 'Blanc', 'Juliette', 'juliette.blanc@example.com', NULL, '2001-08-19', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'),
(33, 'Admin', 'Test', 'admin@example.com', NULL, '2000-01-01', '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq');

INSERT INTO persons (
    id, last_name, first_name, email, website, birth_date, password
)
SELECT
    x,
    CONCAT('Nom', x),
    CONCAT('Prenom', x),
    CONCAT('user', x, '@example.com'),
    NULL,
    DATEADD('DAY', -MOD(x, 10000), DATE '2004-01-01'),
    '$2a$10$bmOyM7FTWyowPZdPDbzVv.oBwIWyz9yXI60KuX9yrGwGFuff3RHBq'
FROM SYSTEM_RANGE(34, 100033);

INSERT INTO activities (
    id, activity_year, nature, title, description, website, person_id
)
SELECT
    x - 23,
    2015 + MOD(x, 11),
    CASE MOD(x, 4)
        WHEN 0 THEN 'EXPERIENCE'
        WHEN 1 THEN 'FORMATION'
        WHEN 2 THEN 'PROJET'
        ELSE 'AUTRE'
    END,
    CONCAT('Activite ', x),
    NULL,
    NULL,
    x
FROM SYSTEM_RANGE(34, 100033);

-- ==========================================
-- ACTIVITES DES COMPTES DE DEMONSTRATION
-- ==========================================

INSERT INTO activities (
    id, activity_year, nature, title, description, website, person_id
) VALUES
(
    100011, 2025, 'EXPERIENCE',
    'Administrateur systèmes et réseaux chez InfraCloud',
    'Supervision de serveurs Linux, automatisation des déploiements et gestion des sauvegardes.',
    'https://infracloud.example.com',
    33
),
(
    100012, 2023, 'FORMATION',
    'Master Réseaux et Sécurité',
    'Spécialisation en sécurité des systèmes d''information et en administration cloud.',
    NULL,
    33
),
(
    100013, 2023, 'PROJET',
    'Tableau de bord de supervision',
    'Développement d''un tableau de bord de suivi des serveurs avec Spring Boot et Grafana.',
    'https://github.com/example/monitoring-dashboard',
    33
),
(
    100014, 2022, 'EXPERIENCE',
    'Technicien support informatique',
    'Assistance aux utilisateurs, gestion du parc informatique et des comptes.',
    NULL,
    33
),
(
    100015, 2021, 'AUTRE',
    'Certification Linux Professional Institute',
    'Obtention de la certification LPIC-1 en administration Linux.',
    NULL,
    33
),
(
    100016, 2025, 'EXPERIENCE',
    'Data analyst chez DataVision',
    'Analyse de données clients et création de rapports interactifs avec Python et Power BI.',
    'https://datavision.example.com',
    30
),
(
    100017, 2024, 'FORMATION',
    'Master Science des données',
    'Formation en statistiques, apprentissage automatique et bases de données.',
    NULL,
    30
),
(
    100018, 2024, 'PROJET',
    'Prédiction de la fréquentation des transports',
    'Modèle de prévision de la fréquentation d''un réseau de bus à partir de données ouvertes.',
    'https://github.com/example/transport-forecast',
    30
),
(
    100019, 2023, 'EXPERIENCE',
    'Stagiaire analyste de données',
    'Nettoyage de données et automatisation de tableaux de bord pour le service marketing.',
    NULL,
    30
),
(
    100020, 2022, 'AUTRE',
    'Bénévole à l''association Code pour Tous',
    'Animation d''ateliers d''initiation à la programmation pour des lycéens.',
    NULL,
    30
);

ALTER TABLE persons ALTER COLUMN id RESTART WITH 100034;
ALTER TABLE activities ALTER COLUMN id RESTART WITH 100021;
