-- MySQL dump 10.13  Distrib 8.0.39, for Win64 (x86_64)
--
-- Host: localhost    Database: agri_db
-- ------------------------------------------------------
-- Server version	8.0.39

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `announcement`
--

DROP TABLE IF EXISTS `announcement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `announcement` (
  `created_at` datetime(6) DEFAULT NULL,
  `created_by_id` bigint NOT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `message` text,
  `title` varchar(255) NOT NULL,
  `visible_to` enum('ALL','FARMER','OFFICER') DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKit0v18dv8y7nqmo1a1u1x8gfs` (`created_by_id`),
  CONSTRAINT `FKit0v18dv8y7nqmo1a1u1x8gfs` FOREIGN KEY (`created_by_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `announcement`
--

LOCK TABLES `announcement` WRITE;
/*!40000 ALTER TABLE `announcement` DISABLE KEYS */;
INSERT INTO `announcement` VALUES ('2025-07-25 13:11:24.713408',4,2,'See you at noon exactly','Noon Meeting','FARMER'),('2025-07-25 13:40:06.931587',4,3,'We have new season upon us. We need our registers updated. Need your thoughts on this','New Season','ALL'),('2025-08-29 00:37:10.430839',4,5,'All officials are called for a meeting on inventory updates and next steps in procuring new machinery','Dry Season','OFFICER'),('2025-08-29 01:40:13.724585',3,6,'This dry season has killed much of our farm animals and produce. An emergency meeting is needed to address such issues','Dry season','FARMER'),('2025-08-29 02:07:25.836645',3,7,'You are hereby asked to avail yourselves on Sep 10th for board elections. Make sure to come in time','Elections meeting','OFFICER');
/*!40000 ALTER TABLE `announcement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_log`
--

DROP TABLE IF EXISTS `audit_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `performed_by_id` bigint DEFAULT NULL,
  `timestamp` datetime(6) DEFAULT NULL,
  `action` varchar(255) DEFAULT NULL,
  `target_entity` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKtlfhmsj9e5mftj6h8toecef5p` (`performed_by_id`),
  CONSTRAINT `FKtlfhmsj9e5mftj6h8toecef5p` FOREIGN KEY (`performed_by_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_log`
--

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `distribution`
--

DROP TABLE IF EXISTS `distribution`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `distribution` (
  `date_distributed` date DEFAULT NULL,
  `expected_return_date` date DEFAULT NULL,
  `quantity_given` double DEFAULT NULL,
  `returned` bit(1) DEFAULT NULL,
  `equipment_id` bigint DEFAULT NULL,
  `farmer_id` bigint DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `season_id` bigint DEFAULT NULL,
  `warehouse_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4nyq3jxmfo6mvbgmywqbqqq92` (`equipment_id`),
  KEY `FKps1fa0fb2tdpfg8wttjjalvg2` (`farmer_id`),
  KEY `FKcenoo8181vxgick0ofin36u22` (`season_id`),
  KEY `FK91g8ke9huihcbg6ld42r183ag` (`warehouse_id`),
  CONSTRAINT `FK4nyq3jxmfo6mvbgmywqbqqq92` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `FK91g8ke9huihcbg6ld42r183ag` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`),
  CONSTRAINT `FKcenoo8181vxgick0ofin36u22` FOREIGN KEY (`season_id`) REFERENCES `season` (`id`),
  CONSTRAINT `FKps1fa0fb2tdpfg8wttjjalvg2` FOREIGN KEY (`farmer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `distribution`
--

LOCK TABLES `distribution` WRITE;
/*!40000 ALTER TABLE `distribution` DISABLE KEYS */;
INSERT INTO `distribution` VALUES ('2025-07-01',NULL,50,NULL,1,1,1,1,1),('2025-07-03',NULL,30,NULL,2,1,2,1,1),('2025-07-05','2025-07-20',1,_binary '',3,1,3,1,2),('2025-07-10','2025-07-25',1,_binary '\0',3,1,4,1,2),('2025-09-05','2025-09-25',1,_binary '',3,1,5,2,1),('2025-07-02',NULL,40,NULL,1,2,6,1,1),('2025-07-04',NULL,25,NULL,2,2,7,1,1),('2025-07-06','2025-07-18',1,_binary '',3,2,8,1,2),('2025-07-12','2025-07-22',1,_binary '\0',3,2,9,1,2),('2025-07-15',NULL,10,NULL,1,2,10,1,1);
/*!40000 ALTER TABLE `distribution` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `equipment`
--

DROP TABLE IF EXISTS `equipment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `equipment` (
  `is_reusable` tinyint(1) DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category` enum('FERTILIZER','PLOUGH','SEED','SPRAYER','TRACTOR','MACHINERY','PESTICIDE','TOOL') DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `unit` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `equipment`
--

LOCK TABLES `equipment` WRITE;
/*!40000 ALTER TABLE `equipment` DISABLE KEYS */;
INSERT INTO `equipment` VALUES (0,1,'SEED','Certified hybrid maize seeds','Maize Seeds','kg'),(0,2,'FERTILIZER','Top dressing fertilizer','DAP Fertilizer','kg'),(1,3,'PLOUGH','Re-usable manual plough','Plough','unit'),(0,4,'SEED','Certified bean seeds, drought resistant variety','Bean Seeds','kg'),(0,5,'SEED','Hybrid sorghum seeds suitable for semi-arid areas','Sorghum Seeds','kg'),(0,6,'FERTILIZER','Nitrogen-based fertilizer for crop growth','Urea Fertilizer','kg'),(0,7,'FERTILIZER','Organic compost manure for soil health','Organic Manure','kg'),(1,8,'MACHINERY','Reusable motorized water pump','Water Pump','unit'),(1,9,'MACHINERY','Tractor for ploughing and harrowing','Tractor','unit'),(0,10,'PESTICIDE','Herbicide for weed control in maize farms','Maize Herbicide','litre'),(0,11,'PESTICIDE','Insecticide to control locusts and aphids','General Insecticide','litre'),(1,12,'TOOL','Handheld hoe for land preparation','Hoe','unit'),(1,13,'TOOL','Knapsack sprayer for pesticides and herbicides','Sprayer','unit');
/*!40000 ALTER TABLE `equipment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `equipment_request`
--

DROP TABLE IF EXISTS `equipment_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `equipment_request` (
  `requested_at` date DEFAULT NULL,
  `approved_by_id` bigint DEFAULT NULL,
  `equipment_id` bigint DEFAULT NULL,
  `farmer_id` bigint DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `purpose` varchar(255) DEFAULT NULL,
  `ward` varchar(100) DEFAULT NULL,
  `approved` bit(1) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_equipment_request_farmer` (`farmer_id`),
  KEY `idx_equipment_request_equipment` (`equipment_id`),
  KEY `idx_equipment_request_approved_by` (`approved_by_id`),
  KEY `idx_equipment_request_requested_at` (`requested_at`),
  CONSTRAINT `FK3ixht6f4a3rbrwoijfax9obpp` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `FKmi2jdvviiaidulnutwwp8f4np` FOREIGN KEY (`approved_by_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKtnd2k6lcnxmx2iagh84fudds8` FOREIGN KEY (`farmer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `equipment_request`
--

LOCK TABLES `equipment_request` WRITE;
/*!40000 ALTER TABLE `equipment_request` DISABLE KEYS */;
INSERT INTO `equipment_request` VALUES ('2025-06-10',NULL,1,2,4,'For maize planting season','Lake View',_binary ''),('2025-06-12',4,2,2,5,'For fertilizer application','Lake View',_binary ''),('2025-06-13',4,3,2,6,'Ploughing land before rains','Lake View',_binary '\0'),('2025-07-28',NULL,1,2,7,'Planting maize for season','Lake View',_binary ''),('2025-01-15',NULL,1,2,8,'Planting maize for long rains season','Lake View',_binary '\0'),('2025-01-10',4,2,2,9,'Fertilizer for maize crop','Lake View',_binary ''),('2025-01-05',4,3,2,10,'Land preparation for planting','Lake View',_binary '\0'),('2025-08-21',NULL,1,2,11,'Requesting maize seeds for planting','Lake View',_binary '\0'),('2025-08-21',NULL,2,6,12,'Fertilizer to boost yields','Viwandani',_binary '\0'),('2025-08-21',NULL,3,9,13,'Plough required for land preparation','Naivasha East',_binary '\0'),('2025-08-28',3,2,1,14,'I need this for my potatoes ','Mai Mahiu',_binary ''),('2025-08-28',3,3,1,15,'I need to use it to weed off last seasons maize stalk','Mai Mahiu',_binary ''),('2025-08-28',5,1,1,16,'I need maize seeds for planting','Mai Mahiu',_binary ''),('2025-08-29',3,8,1,17,'This is needed for vegetable irrigation during this dry season','Mai Mahiu',_binary ''),('2025-08-29',NULL,12,1,18,'We need for digging','Mai Mahiu',_binary ''),('2025-08-29',NULL,4,1,19,'We need these for planting our beans','Mai Mahiu',NULL),('2025-08-29',NULL,8,1,20,'I am requesting the water for irrigation of my 10 acre maize','Mai Mahiu',NULL);
/*!40000 ALTER TABLE `equipment_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedback`
--

DROP TABLE IF EXISTS `feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedback` (
  `approved` tinyint(1) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `farmer_id` bigint DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `season_id` bigint DEFAULT NULL,
  `content` text,
  PRIMARY KEY (`id`),
  KEY `FK595lceg2fc583sv4olt00twmv` (`farmer_id`),
  KEY `FKchc575vvuhk3uyfgtjfjhh802` (`season_id`),
  CONSTRAINT `FK595lceg2fc583sv4olt00twmv` FOREIGN KEY (`farmer_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKchc575vvuhk3uyfgtjfjhh802` FOREIGN KEY (`season_id`) REFERENCES `season` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedback`
--

LOCK TABLES `feedback` WRITE;
/*!40000 ALTER TABLE `feedback` DISABLE KEYS */;
INSERT INTO `feedback` VALUES (1,'2025-07-25 19:29:13.606084',2,4,1,'Received fertilizer on time. Yield improved.'),(1,'2025-07-25 19:29:13.606084',2,5,2,'Equipment arrived late. Please improve timing.'),(0,'2025-07-25 19:29:13.606084',2,6,3,'Appreciate the new plough. It was efficient.'),(1,'2025-08-28 23:52:08.884796',2,7,3,'                        We are trying to get the country government to give us generators to pump water for vegetables. We havent gotten any feedback so far but we are hopeful.'),(1,'2025-08-29 00:05:19.211911',1,8,3,'                        We have procured ploughs for preparing land today'),(1,'2025-08-29 00:46:29.005106',1,9,3,'The pump requested for has been delivered                     '),(0,'2025-08-29 15:13:26.458690',1,10,3,'We got beans seeds early on       ');
/*!40000 ALTER TABLE `feedback` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','<< Flyway Baseline >>','BASELINE','<< Flyway Baseline >>',NULL,'root','2025-08-11 14:58:56',0,1),(2,'2','add first last name to users','SQL','V2__add_first_last_name_to_users.sql',1162054908,'root','2025-08-20 23:26:19',92,1),(3,'3','populate first last names','SQL','V3__populate_first_last_names.sql',165531922,'root','2025-08-20 23:26:19',12,1),(4,'4','make first last name not null.sql','SQL','V4__make_first_last_name_not_null.sql.sql',1324094467,'root','2025-08-20 23:26:20',712,1),(5,'5','seed inventory and warehouses','SQL','V5__seed_inventory_and_warehouses.sql',1217564283,'root','2025-08-20 23:26:20',104,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `inventory`
--

DROP TABLE IF EXISTS `inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory` (
  `quantity_available` double DEFAULT NULL,
  `equipment_id` bigint DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `last_updated` datetime(6) DEFAULT NULL,
  `season_id` bigint DEFAULT NULL,
  `warehouse_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_equipment_per_inventory` (`equipment_id`),
  KEY `FKhvqthuocfn41inpxiqj2hbos1` (`equipment_id`),
  KEY `FK51fjp8vjmo7tj75mylbnrjy0q` (`season_id`),
  KEY `FKix9yxgetau1y25hhnv42gsiok` (`warehouse_id`),
  CONSTRAINT `FK51fjp8vjmo7tj75mylbnrjy0q` FOREIGN KEY (`season_id`) REFERENCES `season` (`id`),
  CONSTRAINT `FKhvqthuocfn41inpxiqj2hbos1` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `FKix9yxgetau1y25hhnv42gsiok` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `inventory`
--

LOCK TABLES `inventory` WRITE;
/*!40000 ALTER TABLE `inventory` DISABLE KEYS */;
INSERT INTO `inventory` VALUES (999,1,1,'2025-08-28 20:48:51.052694',1,1),(309,2,2,'2025-08-28 20:39:29.257284',1,1),(11,3,3,'2025-08-29 03:02:36.129348',1,2),(800,4,5,'2025-08-28 22:15:29.000000',1,1),(600,5,6,'2025-08-28 22:15:29.000000',2,1),(400,6,8,'2025-08-28 22:15:29.000000',1,1),(700,7,9,'2025-08-28 22:15:29.000000',1,1),(4,8,11,'2025-08-29 01:04:18.864832',3,2),(3,9,12,'2025-08-28 22:15:29.000000',3,2),(20,12,13,'2025-08-28 22:15:29.000000',3,2),(25,13,14,'2025-08-28 22:15:29.000000',1,2),(200,10,15,'2025-08-28 22:15:29.000000',1,1),(150,11,16,'2025-08-28 22:15:29.000000',2,1);
/*!40000 ALTER TABLE `inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `season`
--

DROP TABLE IF EXISTS `season`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `season` (
  `end_date` int DEFAULT NULL,
  `start_date` int DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` enum('DRY_SEASON','LONG_RAINS','OFF_SEASON','SHORT_RAINS') DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `season`
--

LOCK TABLES `season` WRITE;
/*!40000 ALTER TABLE `season` DISABLE KEYS */;
INSERT INTO `season` VALUES (5,3,1,'LONG_RAINS'),(12,9,2,'SHORT_RAINS'),(8,6,3,'DRY_SEASON'),(2,1,4,'OFF_SEASON');
/*!40000 ALTER TABLE `season` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `role` enum('ADMIN','FARMER','OFFICER') NOT NULL,
  `username` varchar(255) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `ward` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'mbueno@gmail.com','$2a$10$SmOmg7EfOqeYTsEY0Q20u.pOqMW8ptIfGSJbFgFLZFFDZmR1HiRrG','+254706624095','FARMER','mbueno','Michael','Mbueno','Mai Mahiu'),(2,'ndenoh@example.com','$2b$12$ufCAp2UXisHg6wg26KqZJOd51m8I0OyDHrI/jR8o2OxE74HRVLUXS','+254704995000','FARMER','ndenoh','Nicholas','ndenoh','Lake View'),(3,'kavuti@gmail.com','$2a$10$su9OjhXciZYFeGYxiiXVdOVDWiH2D1AdP.mpJaSqP9dpXsUD3mYWu','+254759982200','OFFICER','kavuti','Kevin','Kavuti',''),(4,'admin@agri.com','$2a$12$Lr9VlpaPxxwMhuKijKqZzOdL8lfk9UrvUJByCX2eFwzF07V1KCCdC','+245745454545','ADMIN','SysAdmin','System','SysAdmin',NULL),(5,'mwaniki@gmail.com','$2a$10$vw.32hHsUxKyieQGQC.jS.Pank7R/EOia0Ea42/bqEYLok/icQAJO','+254704995540','OFFICER','mwaniki','Martin','mwaniki',NULL),(6,'edward@gmail.com','$2a$10$ujStgp5ejKTmovay5XDoTeDtULtSlGQzinZuvhk1mRRWcV2sLX40C','+254700082240','FARMER','edward','Job','Edward','Viwandani'),(7,'johnstone@gmail.com','$2a$10$X1U9ois7PMrZL.7glce1euogC0KY378SlJU8I82ITMcyZUiun7Szi','+254706000100','OFFICER','johnstone','Mutuku','Johnstone',NULL),(8,'malik@gmail.com','$2a$10$2g.muZ.e1KZkVHYszUuZMeUdFvmz5DfFcmfDyJRNHcZEKKhn0CBmK','+254798765432','OFFICER','musau','Malik','Musau',NULL),(9,'maya@gmail.com','$2a$10$mC2UN5iWpQoVYO0yVKSKRO1/qGAE7/5QGBUUp//wUdJzDreDLcoZO','+254704990000','FARMER','maya','Maya','Angelou','Naivasha East'),(10,'kasee@gmail.com','$2a$10$lq/pT9Dno75fxmLl9IaK2uMdyk8NXM9IXdYwm0M4z0ntjypkK4Ln.','+254712312312','FARMER','kasee','Patrick','Kasee','Mai Mahiu'),(11,'frank@gmail.com','$2a$10$ShPG.XU7LQaCUCFP7xThtOzTlnWpk8eB9Z5lXLK0ko4os1DFv1x9y','+254744424095','FARMER','mukulino','Frank','Mukulino',NULL),(12,'judy@gmail.com','$2a$10$1SfuPXPFWr99uWfbiOEn4uUBdvtCnmXFuzloaq8huKgt1e6o25KvS','+254712345222','FARMER','jude','Judy','Nzioki',NULL),(13,'jamala@gmail.com','$2a$10$CMYMiNMr6O4qyF30rPlF9edNtmW51eLI8g8RFwSJJGr8VMo13Mj8G','+254700000000','FARMER','mwabili','Mwabili','Jamala',NULL);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `warehouse`
--

DROP TABLE IF EXISTS `warehouse`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `warehouse` (
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `created_by_id` bigint DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  `location` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK5afsyijpp50x66p7nkt2wil8h` (`created_by_id`),
  CONSTRAINT `FK5afsyijpp50x66p7nkt2wil8h` FOREIGN KEY (`created_by_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `warehouse`
--

LOCK TABLES `warehouse` WRITE;
/*!40000 ALTER TABLE `warehouse` DISABLE KEYS */;
INSERT INTO `warehouse` VALUES (-0.3031,36.08,4,1,'Nakuru Town','Nakuru Central Warehouse'),(-0.7167,36.431,4,2,'Naivasha','Naivasha Sub-County Warehouse');
/*!40000 ALTER TABLE `warehouse` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-09-16 15:52:14
