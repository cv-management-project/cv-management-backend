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
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
),
(
    2,
    'Dupont',
    'Sophie',
    'sophie.dupont@example.com',
    'https://sophiedupont.dev',
    '2000-09-22',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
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
(3, 'Bernard', 'Lucas', 'lucas.bernard@example.com', 'https://lucasbernard.dev', '1999-03-12', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(4, 'Petit', 'Emma', 'emma.petit@example.com', NULL, '2001-07-25', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(5, 'Robert', 'Hugo', 'hugo.robert@example.com', 'https://hugorobert.dev', '1997-11-08', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(6, 'Richard', 'Chloe', 'chloe.richard@example.com', NULL, '2000-02-19', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(7, 'Durand', 'Nathan', 'nathan.durand@example.com', 'https://nathandurand.dev', '1998-06-30', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(8, 'Dubois', 'Lea', 'lea.dubois@example.com', NULL, '2002-01-15', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(9, 'Moreau', 'Enzo', 'enzo.moreau@example.com', NULL, '1999-09-21', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(10, 'Laurent', 'Jade', 'jade.laurent@example.com', 'https://jadelaurent.dev', '2001-04-03', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(11, 'Simon', 'Gabriel', 'gabriel.simon@example.com', NULL, '1996-12-11', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(12, 'Michel', 'Ines', 'ines.michel@example.com', NULL, '2000-08-17', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldLJZdL17lhWy'),
(13, 'Lefebvre', 'Adam', 'adam.lefebvre@example.com', 'https://adamlefebvre.dev', '1998-05-26', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(14, 'Leroy', 'Sarah', 'sarah.leroy@example.com', NULL, '2002-10-09', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(15, 'Roux', 'Louis', 'louis.roux@example.com', NULL, '1997-02-14', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(16, 'David', 'Manon', 'manon.david@example.com', 'https://manondavid.dev', '2001-06-05', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(17, 'Bertrand', 'Arthur', 'arthur.bertrand@example.com', NULL, '1999-12-28', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(18, 'Morel', 'Camille', 'camille.morel@example.com', NULL, '2000-03-18', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(19, 'Fournier', 'Mathis', 'mathis.fournier@example.com', 'https://mathisfournier.dev', '1998-08-22', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(20, 'Girard', 'Lina', 'lina.girard@example.com', NULL, '2002-04-16', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(21, 'Bonnet', 'Paul', 'paul.bonnet@example.com', NULL, '1996-07-07', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(22, 'Dupuis', 'Eva', 'eva.dupuis@example.com', 'https://evadupuis.dev', '2001-11-13', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(23, 'Lambert', 'Noah', 'noah.lambert@example.com', NULL, '1999-01-29', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(24, 'Fontaine', 'Mila', 'mila.fontaine@example.com', NULL, '2002-09-04', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(25, 'Rousseau', 'Ethan', 'ethan.rousseau@example.com', 'https://ethanrousseau.dev', '1997-05-20', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(26, 'Vincent', 'Lola', 'lola.vincent@example.com', NULL, '2001-02-08', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(27, 'Muller', 'Theo', 'theo.muller@example.com', NULL, '1998-10-31', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(28, 'Lefevre', 'Alice', 'alice.lefevre@example.com', 'https://alicelefevre.dev', '2000-06-12', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(29, 'Faure', 'Maxime', 'maxime.faure@example.com', NULL, '1997-09-15', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(30, 'Andre', 'Clara', 'clara.andre@example.com', NULL, '2002-12-02', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(31, 'Mercier', 'Antoine', 'antoine.mercier@example.com', 'https://antoinemercier.dev', '1996-04-24', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
(32, 'Blanc', 'Juliette', 'juliette.blanc@example.com', NULL, '2001-08-19', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');