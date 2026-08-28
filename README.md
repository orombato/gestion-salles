# Gestion des Salles de Classe

Application CRUD Java EE (JSP/Servlets + Hibernate 6 + MySQL 8) pour gerer
Professeurs, Salles et Occupations (prof + salle + date/heure).

## Etat d'avancement

- [x] Phase 1 - Socle : pom.xml, entites JPA, hibernate.cfg.xml, HibernateUtil, web.xml
- [ ] Phase 2 - DAO : ProfDAO, SalleDAO, OccuperDAO
- [ ] Phase 3 - Servlets : ProfServlet, SalleServlet, OccuperServlet
- [ ] Phase 4 - Vues JSP
- [ ] Phase 5 - Build & deploiement

Les fichiers marques `TODO` dans le code seront remplaces au fur et a mesure
des phases suivantes (fournis par Claude dans la conversation).

## Prerequis

- JDK 17+ (21 OK aussi, changer `maven.compiler.release` dans le pom.xml)
- Maven 3.9+
- MySQL 8.0.x
- Tomcat **10.1.x** (Jakarta EE 10 - pas 10.0.x, en fin de vie)

## 1. Creer la base de donnees

```sql
CREATE DATABASE IF NOT EXISTS gestion_salles
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'prof_user'@'localhost' IDENTIFIED BY 'ChangeMe123!';
GRANT ALL PRIVILEGES ON gestion_salles.* TO 'prof_user'@'localhost';
FLUSH PRIVILEGES;
```

## 2. Adapter les identifiants

Fichier `src/main/resources/hibernate.cfg.xml` : verifie/adapte
`hibernate.connection.url`, `username` et `password` s'ils different de la
base creee ci-dessus.

## 3. Compiler

```bash
mvn clean compile
```

Doit renvoyer `BUILD SUCCESS`. C'est suffisant pour valider la Phase 1 (le
projet ne sera deployable qu'a partir de la Phase 3, une fois les Servlets
ecrits).

## Arborescence

Voir le code source de chaque fichier pour le detail. Structure generale :

```
src/main/java/com/gestion/model/    -> entites JPA (Prof, Salle, Occuper)
src/main/java/com/gestion/dao/      -> acces donnees (Hibernate)
src/main/java/com/gestion/servlet/  -> controleurs (@WebServlet)
src/main/resources/                 -> hibernate.cfg.xml
src/main/webapp/                    -> JSP + web.xml
```
