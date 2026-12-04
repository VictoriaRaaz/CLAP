CREATE DATABASE  IF NOT EXISTS `clap_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `clap_db`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: clap_db
-- ------------------------------------------------------
-- Server version	9.5.0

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
-- Table structure for table `categoria`
--

DROP TABLE IF EXISTS `categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categoria` (
  `id_categoria` int NOT NULL AUTO_INCREMENT,
  `nombre_categoria` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion_categoria` text COLLATE utf8mb4_unicode_ci,
  `imagen_portada_categoria` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `icono` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `id_categoria_padre` int DEFAULT NULL,
  PRIMARY KEY (`id_categoria`),
  KEY `categoria_padre_fk` (`id_categoria_padre`),
  CONSTRAINT `categoria_padre_fk` FOREIGN KEY (`id_categoria_padre`) REFERENCES `categoria` (`id_categoria`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categoria`
--

LOCK TABLES `categoria` WRITE;
/*!40000 ALTER TABLE `categoria` DISABLE KEYS */;
INSERT INTO `categoria` VALUES (1,'Compras','Moda, menaje y más',NULL,NULL,NULL),(2,'Servicios','Profesionales para tu día a día',NULL,NULL,NULL),(3,'Bienestar','Salud, belleza y cuidado personal',NULL,NULL,NULL),(4,'Salud','Clínicas, especialistas y centros médicos',NULL,NULL,NULL),(5,'Mascotas','Todo para tus animales de compañía',NULL,NULL,NULL),(6,'Ocio','Restaurantes, actividades y más',NULL,NULL,NULL),(7,'Ropa',NULL,NULL,NULL,1),(8,'Muebles',NULL,NULL,NULL,1),(9,'Menaje',NULL,NULL,NULL,1),(10,'Floristerías',NULL,NULL,NULL,1),(11,'Merchandising',NULL,NULL,NULL,1),(13,'Ropa mujer',NULL,NULL,NULL,7),(14,'Ropa hombre',NULL,NULL,NULL,7),(15,'Electricistas',NULL,NULL,NULL,2),(16,'Fontaneros',NULL,NULL,NULL,2),(17,'Reparación de equipos informáticos',NULL,NULL,NULL,2),(18,'Centros estéticos',NULL,NULL,NULL,3),(19,'Spas',NULL,NULL,NULL,3),(20,'Peluquerías',NULL,NULL,NULL,3),(21,'Dentistas',NULL,NULL,NULL,4),(22,'Dermatólogos',NULL,NULL,NULL,4),(23,'Psicólogos',NULL,NULL,NULL,4),(24,'Tiendas de mascotas',NULL,NULL,NULL,5),(25,'Peluquerías caninas',NULL,NULL,NULL,5),(26,'Veterinarios',NULL,NULL,NULL,5),(27,'Restaurantes',NULL,NULL,NULL,6),(28,'Museos',NULL,NULL,NULL,6);
/*!40000 ALTER TABLE `categoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `favorito`
--

DROP TABLE IF EXISTS `favorito`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `favorito` (
  `id_usuario` int NOT NULL,
  `id_negocio` int NOT NULL,
  PRIMARY KEY (`id_usuario`,`id_negocio`),
  KEY `favorito_negocio_fk` (`id_negocio`),
  CONSTRAINT `favorito_negocio_fk` FOREIGN KEY (`id_negocio`) REFERENCES `negocio` (`id_negocio`) ON DELETE CASCADE,
  CONSTRAINT `favorito_usuario_fk` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `favorito`
--

LOCK TABLES `favorito` WRITE;
/*!40000 ALTER TABLE `favorito` DISABLE KEYS */;
/*!40000 ALTER TABLE `favorito` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `negocio`
--

DROP TABLE IF EXISTS `negocio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `negocio` (
  `id_negocio` int NOT NULL AUTO_INCREMENT,
  `nombre_negocio` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descripcion` text COLLATE utf8mb4_unicode_ci,
  `direccion` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `telefono` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `web` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `horario` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `parking` tinyint(1) DEFAULT NULL,
  `acceso_pmr` tinyint(1) DEFAULT NULL,
  `imagen_portada` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `longitud` decimal(19,15) DEFAULT NULL,
  `latitud` decimal(19,15) DEFAULT NULL,
  PRIMARY KEY (`id_negocio`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `negocio`
--

LOCK TABLES `negocio` WRITE;
/*!40000 ALTER TABLE `negocio` DISABLE KEYS */;
INSERT INTO `negocio` VALUES (1,'Via Felice','Via Felice es una boutique de moda femenina con décadas de experiencia en el sector. Destaca por el prestigio de sus firmas y por ofrecer un servicio personalizado de alta calidad a quienes aman la moda y buscan un estilo único y exclusivo.','C. Arena, 12, 35002 Las Palmas de Gran Canaria, Las Palmas','928 37 23 15','https://viafeliceshop.com','L-V: 10:00-13:30 y 17:00-20:00; S: 10:00-13:30; D: Cerrado',0,1,NULL,-15.416681900000000,28.105656800000000),(2,'Mezzo Bespoke','En Mezzo Bespoke, ofrecen una amplia selección de tejidos de las marcas internacionales más prestigiosas, creando prendas versátiles y ligeras que le permitirán expresarse con elegancia en cualquier ocasión.','Calle Viera y Clavijo, 11, 35002 Las Palmas de Gran Canaria, Las Palmas','630 66 69 10','https://mezzobespoke.com','L-J: 09:30-17:30; V: 09:30-16:00; S-D: Cerrado',0,0,NULL,-15.418055800000000,28.106800200000000),(3,'Haddock Store','Haddock Store es una tienda multimarca de ropa masculina de calidad.','C. Travieso, 11, 35002 Las Palmas de Gran Canaria, Las Palmas','828053456','http://haddockstore.com/','L-V: 10:30-13:00 y 16:00-20:30; S: 10:30-15:00; D: Cerrado',0,1,NULL,-15.416381300000000,28.105007000000000),(4,'Roes','Roes Moda Masculina es una tienda física y online de ropa para hombre. Cuentan con un amplio catálogo: ropa casual, trajes de novio, varios complementos, calzado, ropa a medida?','Calle Viera y Clavijo, 16, 35002 Las Palmas de Gran Canaria, Las Palmas','928432628','http://www.roes.es/','L-V: 10:00-13:30 y 16:30-20:00; S: 10:00-13:30; D: Cerrado',0,1,NULL,-15.417737400000000,28.106489000000000),(5,'La Oca','La Oca es una tienda de muebles y decoración en donde encontrarás una exposición de ambientes impecables y bonitos que te inspirarán para construir la casa de tus sueños.','P.º las Canteras, 81, 35010 Las Palmas de Gran Canaria, Las Palmas','928263514','https://www.laoca.es/canarias','L-D: 11:00-20:00',0,0,NULL,-15.439457500000000,28.135988600000000),(6,'Muy Mucho','Explora los muebles y accesorios de cocina de Muy Mucho, tu tienda de decoración y complementos del hogar a precios asequibles.','C. Francisco Gourié, 20, 35002 Las Palmas de Gran Canaria, Las Palmas','928559870','https://gruponumero1.com/marcas/muy-mucho/','L-S: 10:00-21:30; D: Cerrado',0,1,NULL,-15.415332600000000,28.105518600000000),(7,'Técnicas Chaar','Se especializan en una amplia gama de servicios eléctricos, incluyendo cableado, instalación de cuadros eléctricos, iluminación y mucho más. Ya sea que necesites servicios para una vivienda particular o para una empresa, cuentan con una amplia experiencia en el sector que les permite asesorarte en cada paso del proceso.','P.º los Mártires, 10, 3º A, 35018 Tamaraceite, Las Palmas','679721074','https://tecnicaschaar.com/','L-V: 08:00-16:00; S-D: Cerrado',NULL,NULL,NULL,-15.474201700000000,28.097959900000000),(8,'Desatascos Jumbo','Desatascos Jumbo cuenta con más de 45 años de experiencia en el sector de la fontanería, especializados en desatascos en general, localización de obstáculos, limpieza de fosas sépticas? Es la empresa de referencia por excelencia en el sector.','C. Fernando Guanarteme, 198, 35010 Las Palmas de Gran Canaria, Las Palmas','638748731','https://www.desatascosjumbo.com/','Abierto 24h.',0,NULL,NULL,-15.443619900000000,28.127073800000000),(9,'PC Atlántico','En PC Atlántico, ofrecen una Solución Tecnológica Total. Se enfocan en la excelencia en la reparación de ordenadores y dispositivos móviles, destacándose por su experiencia, rapidez y atención personalizada.','C. Buenos Aires, 15, 35002 Las Palmas de Gran Canaria, Las Palmas','653478255','http://www.pcatlantico.es/','L-J: 09:00-13:00 y 16:00-19:30; V: 09:00-13:00; S: 10:00-14:00; D: Cerrado',0,1,NULL,-15.418519800000000,28.107624600000000),(10,'Mendoza Xclusive','Mendoza Xclusive es un salón unisex innovador de Mendoza Peluqueros. Se trata de un lugar dónde el cliente no viene a disfrutar sólo de los servicios, sino a vivir una experiencia que active todos sus sentidos, disfrutando de cada espacio que compone nuestro salón. Cuentan con una terraza al aire libre y sala de espera especial con unos ventanales en su interior con las mejores vistas al mar y una zona de terapia craneal con música relajante y sillones de masajes.','Las Palmeras Golf, Calle Dr. Alfonso Chiscano Díaz, Planta 1 Local 2, 35019 Las Palmas de Gran Canaria, Las Palmas','928911319','http://www.mendozapeluqueros.es/','L-V: 10:00-18:00; S-D: Cerrado',NULL,1,NULL,-15.444580000000000,28.124904000000000),(11,'Smile Care','Clínica dental Smilecare en la calle Juan Rejón (Zona Puerto).','C. Juan Rejón, 107, 35008 Las Palmas de Gran Canaria, Las Palmas','928470393','https://dentistalaspalmassmilecare.com/','L-V: 10:00-14:00 y 16:00-19:00; S-D: Cerrado',0,1,NULL,-15.423256200000000,28.149769500000000),(12,'Pets Canarias','Pets Canarias es una tienda de animales online y offline que ofrece también el servicio de peluquería canina.','P.º Tomás Morales, 86, 35004 Las Palmas de Gran Canaria, Las Palmas','683400915','http://www.petscanarias.com/','L-V: 10:00-20:00; S: 10:00-13:30; D: Cerrado',0,1,NULL,-15.424352300000000,28.113840300000000),(13,'La BaRRa','Bar y restaurante ubicado en el Centro Comercial Las Ramblas. Tras transformarse desde el antiguo Mister Ribs, ofrece un concepto renovado centrado en la cocina de mercado, tapas, raciones y carnes al grill.','Centro Comercial Las Ramblas, Loc 43, 35019 Las Palmas de Gran Canaria, Las Palmas','928364309',NULL,'Mar-J: 12:30-23:00; V-S: 12:30-24:00; L y D: Cerrado',1,1,NULL,-15.449209400000000,28.113567900000000);
/*!40000 ALTER TABLE `negocio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `negocio_categoria`
--

DROP TABLE IF EXISTS `negocio_categoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `negocio_categoria` (
  `id_negocio` int NOT NULL,
  `id_categoria` int NOT NULL,
  PRIMARY KEY (`id_negocio`,`id_categoria`),
  KEY `negocio_categoria_categoria_fk` (`id_categoria`),
  CONSTRAINT `negocio_categoria_categoria_fk` FOREIGN KEY (`id_categoria`) REFERENCES `categoria` (`id_categoria`) ON DELETE CASCADE,
  CONSTRAINT `negocio_categoria_negocio_fk` FOREIGN KEY (`id_negocio`) REFERENCES `negocio` (`id_negocio`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `negocio_categoria`
--

LOCK TABLES `negocio_categoria` WRITE;
/*!40000 ALTER TABLE `negocio_categoria` DISABLE KEYS */;
INSERT INTO `negocio_categoria` VALUES (5,8),(6,9),(1,13),(2,14),(3,14),(4,14),(7,15),(8,16),(9,17),(10,20),(11,21),(12,24),(12,25),(13,27);
/*!40000 ALTER TABLE `negocio_categoria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `id_usuario` int NOT NULL AUTO_INCREMENT,
  `nombre_usuario` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `correo` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contrasena` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rol` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'USUARIO',
  PRIMARY KEY (`id_usuario`),
  UNIQUE KEY `correo` (`correo`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-04 10:28:18
