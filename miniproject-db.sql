-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1:3306
-- Généré le : dim. 09 fév. 2025 à 20:26
-- Version du serveur : 8.2.0
-- Version de PHP : 8.2.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `miniproject-db`
--

-- --------------------------------------------------------

--
-- Structure de la table `demande_reservation`
--

DROP TABLE IF EXISTS `demande_reservation`;
CREATE TABLE IF NOT EXISTS `demande_reservation` (
  `date_du_demande` datetime(6) DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `prof_id` bigint DEFAULT NULL,
  `salle_id` bigint DEFAULT NULL,
  `statut` enum('approuve','enAttente','refuse') DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK28lw0ilwtgautygb5qwv457fb` (`prof_id`),
  KEY `FKbexdeea5xbr4n7hjbml6i0kv2` (`salle_id`)
) ENGINE=InnoDB AUTO_INCREMENT=140 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `demande_reservation`
--



-- --------------------------------------------------------

--
-- Structure de la table `descriptions_salle`
--

DROP TABLE IF EXISTS `descriptions_salle`;
CREATE TABLE IF NOT EXISTS `descriptions_salle` (
  `capacite` int NOT NULL,
  `disponibilite` bit(1) DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `salle_id` bigint DEFAULT NULL,
  `type_salle` enum('mecanique','optique','thermodynamique') DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKrhbo28s280bwpv9v93bfr8liy` (`salle_id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `descriptions_salle`
--

INSERT INTO `descriptions_salle` (`capacite`, `disponibilite`, `id`, `salle_id`, `type_salle`) VALUES
(27, b'0', 13, 17, 'mecanique'),
(40, b'0', 14, 18, 'optique'),
(17, b'1', 16, 20, 'thermodynamique'),
(10, b'1', 17, 21, 'thermodynamique'),
(14, b'1', 18, 22, 'mecanique'),
(20, b'1', 19, 23, 'mecanique'),
(23, b'1', 21, 25, 'optique');

-- --------------------------------------------------------

--
-- Structure de la table `materiel_salle`
--

DROP TABLE IF EXISTS `materiel_salle`;
CREATE TABLE IF NOT EXISTS `materiel_salle` (
  `diponibilite du materiel` bit(1) DEFAULT NULL,
  `quantite` int NOT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `salle_id` bigint NOT NULL,
  `nom_du_materiel` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKdk4l2auklwy01ag92akjocnd5` (`salle_id`)
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `materiel_salle`
--

INSERT INTO `materiel_salle` (`diponibilite du materiel`, `quantite`, `id`, `salle_id`, `nom_du_materiel`) VALUES
(b'1', 3, 23, 18, 'chaise'),
(b'1', 0, 27, 20, 'ordinateur'),
(b'1', 3, 29, 17, 'ordinateur'),
(b'1', 1, 30, 17, 'projecteur'),
(b'1', 1, 32, 18, 'projecteur'),
(b'1', 2, 33, 18, 'ventillete'),
(b'1', 3, 34, 18, 'spectroscope'),
(b'1', 5, 35, 20, 'calorimetre'),
(b'1', 12, 36, 20, 'sphere'),
(b'1', 4, 37, 21, 'chaise'),
(b'1', 4, 38, 21, 'calorimetre'),
(b'1', 5, 39, 21, 'thermometre'),
(b'1', 5, 40, 22, 'ordinateur'),
(b'1', 5, 41, 22, 'chaise'),
(b'1', 3, 42, 22, 'projecteur'),
(b'1', 3, 43, 23, 'calorimetre'),
(b'1', 4, 44, 23, 'conducteurs'),
(b'1', 3, 45, 25, 'spectroscope'),
(b'1', 3, 46, 25, 'ordinateur');

-- --------------------------------------------------------

--
-- Structure de la table `personne`
--

DROP TABLE IF EXISTS `personne`;
CREATE TABLE IF NOT EXISTS `personne` (
  `date_de_naissance` date DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `som` bigint DEFAULT NULL,
  `telephone` bigint DEFAULT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `cin` varchar(255) DEFAULT NULL,
  `code_postal` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `grade` varchar(255) DEFAULT NULL,
  `mot_de_passe` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `nom_du_banque` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) DEFAULT NULL,
  `ville` varchar(255) DEFAULT NULL,
  `responsabilite` enum('Adjoint','ChefDepartement','Professeur') DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `personne`
--

INSERT INTO `personne` (`date_de_naissance`, `id`, `som`, `telephone`, `adresse`, `cin`, `code_postal`, `email`, `grade`, `mot_de_passe`, `nom`, `nom_du_banque`, `prenom`, `ville`, `responsabilite`) VALUES
('1980-09-20', 1, 3000, 123456789, '123 Rue Université', 'D123456', '75001', 'prof@university.com', 'Professeur', '$2a$10$0azZufHiE6mNzDw9vrRS9O7pqxk9I7Z0vqdyHuxWufLGEJ3eGIA32', 'Dupont', 'Banque Université', 'Jean', 'Paris', 'Professeur'),
('1987-09-20', 2, 5000, 987654321, '456 Avenue Université', 'M654321', '69001', 'chef@university.com', 'Chef Département', '$2a$10$plepT3.5Swje9K7K.u.FWusZvIGtqvdBTUb8pf8yh.7OlDGPgXQDC', 'Martin', 'Banque Lyon', 'Pierre', 'Lyon', 'ChefDepartement'),
('1971-04-20', 3, 4000, 1122334455, '789 Boulevard Université', 'D987654', '13001', 'adjoint@university.com', 'Adjoint', '$2a$10$Iuf344pa5kVeatlwi2cNNujEcXqjZaeXaQnMf4VL1lBsNcsNMTTZC', 'Durand', 'Banque Marseille', 'Marie', 'Marseille', 'Adjoint'),
('1985-07-20', 4, 7777, 123456789, '123 Rue Maroc', 'D123456', '75001', 'aziz@mostafa.com', 'Professeur', '$2a$10$JSe7UAKAIF2r0iiOOLx8I./VL5KX8MXB7NBgZKpVn2rq7q89YPnWm', 'Azizi', NULL, 'Mostafa', 'Oujda', 'Professeur'),
('1985-07-20', 5, 7777, 127456789, '123 Rue oujda', 'D123457', '60000', 'mazouz@sanae.com', 'Professeur', '$2a$10$K6PF2Hl0VQNMeuhbwxzBe.KuTQ79HTU7G6ATrFXbBtsDiWrkyr1UK', 'mazouz', NULL, 'sanae', 'Oujda', 'Professeur'),
('1980-09-20', 6, 7777, 127456789, '123 Rue lazaret', 'D123457', '60000', 'elkhouaja@mohammed.com', 'Professeur', '$2a$10$TOl0B526WwPPJKcCR2dY3uRF47HHAmZ50gLSxXFl1glMiFDVjLjh2', 'elkhouaja', NULL, 'mohammed', 'Oujda', 'Professeur');

-- --------------------------------------------------------

--
-- Structure de la table `salle`
--

DROP TABLE IF EXISTS `salle`;
CREATE TABLE IF NOT EXISTS `salle` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `numero_de_salle` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Déchargement des données de la table `salle`
--

INSERT INTO `salle` (`id`, `numero_de_salle`) VALUES
(17, 9),
(18, 11),
(20, 7),
(21, 6),
(22, 14),
(23, 3),
(25, 2);

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `demande_reservation`
--
ALTER TABLE `demande_reservation`
  ADD CONSTRAINT `FK28lw0ilwtgautygb5qwv457fb` FOREIGN KEY (`prof_id`) REFERENCES `personne` (`id`),
  ADD CONSTRAINT `FKbexdeea5xbr4n7hjbml6i0kv2` FOREIGN KEY (`salle_id`) REFERENCES `salle` (`id`);

--
-- Contraintes pour la table `descriptions_salle`
--
ALTER TABLE `descriptions_salle`
  ADD CONSTRAINT `FKsy0jq0ejfl7pd37gpg1ute665` FOREIGN KEY (`salle_id`) REFERENCES `salle` (`id`);

--
-- Contraintes pour la table `materiel_salle`
--
ALTER TABLE `materiel_salle`
  ADD CONSTRAINT `FKdk4l2auklwy01ag92akjocnd5` FOREIGN KEY (`salle_id`) REFERENCES `salle` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
