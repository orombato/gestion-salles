# Guide de démarrage - Gestion des Salles de Classe

## 🚀 Lancer le projet (méthode recommandée)

Place-toi d'abord dans le dossier du projet :

```bash
cd /home/fify/Documents/gestion-salles
```

Puis **lance le serveur Jetty embarqué** (1 seule commande, pas besoin d'installer Tomcat) :

```bash
mvn org.eclipse.jetty.ee10:jetty-ee10-maven-plugin:12.0.16:run
```

Attends ~5 à 10 secondes que ces 5 lignes apparaissent :

```
[Schema] Table 'prof' presente - OK
[Schema] Table 'salle' presente - OK
[Schema] Table 'occuper' presente - OK
Application 'Gestion des Salles' demarree - Hibernate initialise.
[INFO] Started ServerConnector ... {0.0.0.0:8081}
```

Ensuite ouvre ton navigateur à cette adresse :

👉 **http://localhost:8081/**

---

## ⏹️ Arrêter le serveur

Dans le terminal où tu as lancé la commande Maven :

```
Appuie sur  Ctrl + C
```

---

## 📋 Toutes les commandes utiles

| Besoin | Commande |
|---|---|
| **Démarrer** le serveur Jetty | `mvn org.eclipse.jetty.ee10:jetty-ee10-maven-plugin:12.0.16:run` |
| **Nettoyer** le cache Maven **puis** démarrer | `mvn clean org.eclipse.jetty.ee10:jetty-ee10-maven-plugin:12.0.16:run` |
| **Compiler** seulement (vérifier que le code Java est bon) | `mvn compile` |
| Générer un fichier **`.war`** (pour le déployer sur un vrai Tomcat) | `mvn clean package` → fichier : `target/gestion-salles-1.0.war` |
| Vérifier si un **port est déjà utilisé** (8080 ou 8081) | `ss -ltn \| grep -E ':8080|:8081'` |
| Libérer un port occupé (force-kill du process) | `fuser -k 8081/tcp` |
| Démarrer MySQL (si ce n'est pas fait) | `sudo systemctl start mysql` |
| Vérifier le statut de MySQL | `sudo systemctl status mysql` |

---

## 🔧 Rappel de la configuration du projet

| Élément | Valeur |
|---|---|
| **Serveur web** | Jetty 12.0.16 (Jakarta Servlet 6.0) |
| **Port HTTP** | `8081` |
| **URL de l'application** | `http://localhost:8081/` (contexte `/`)|
| **Base de données** | MySQL 8.0, base `gestion_salles` |
| **JDBC URL** | `jdbc:mysql://localhost:3306/gestion_salles?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8` |
| **Utilisateur SQL** | `fify` |
| **Fichier de config Hibernate** | `src/main/resources/hibernate.cfg.xml` |
| **ORM** | Hibernate 6.6.55.Final |
| **Création des tables** | Automatique par Hibernate (`hbm2ddl.auto=update`) |
| **Packaging** | WAR (fichier `.war` pour déploiement sur Tomcat 10.1+) |

---

## ⚠️ Rafraîchissement des modifications

| Type de fichier | Redémarrer Maven ? |
|---|---|
| **JSP / CSS / JavaScript** | ❌ Non — Jetty sert directement les fichiers modifiés |
| **Java (Servlet, DAO, modèle)** | ✅ Oui — stop `Ctrl+C` puis relance la commande Maven |

---

## 🏗️ Ordre recommandé pour tester l'appli

1. **Professeurs** → Ajouter 1 ou 2 professeurs
2. **Salles** → Ajouter 1 ou 2 salles
3. **Occupations** → Créer une occupation (nécessite au moins 1 prof ET 1 salle existants)
4. **Suppression** → Tester le bouton « Supprimer » avec la modale personnalisée
