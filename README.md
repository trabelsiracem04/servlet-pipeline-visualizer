# Visualiseur Interactif du Pipeline des Servlets Java EE

> **Fiche projet applicatif • Écosystème Java EE / Jakarta EE (Servlets, Filters, JSP, MVC, JDBC/DAO)**  
> **Année Universitaire :** 2026–2027 • **Groupe :** `2IDSD2 – Groupe 3`  
> **Équipe de :** Omar Drira  
> **Membres :** Ouissal Sarkouh, Farah Trabelsi, Racem Trabelsi, Rim Sallemi, Yessine Sallemi

---

## 1. Objectif du projet

Ce projet est une application Web pédagogique interactive déployée sur **Apache Tomcat 10.1**. Au lieu de simuler des animations fictives, l'application **trace sa propre exécution en temps réel** pour rendre visibles les mécanismes internes habituellement cachés côté serveur :

1. Routage des requêtes HTTP (`GET` / `POST`) par le conteneur Web (**Apache Tomcat**).
2. Modèle **Singleton + Multithreading** des Servlets (réutilisation d'une instance unique partagée entre plusieurs *threads* du serveur).
3. Interception par **Filter** (`PipelineFilter`) : encodage `UTF-8`, horodatage et compteur global.
4. Manipulation de `HttpServletRequest` (paramètres bruts en lecture seule) et `HttpServletResponse` (`Forward` vs `Redirect`).
5. Gestion des portées (**Scopes**) : `Request`, `Session` (`HttpSession` / `JSESSIONID`) et `Application` (`ServletContext`), ainsi que `ServletConfig`.
6. Persistance **JDBC + DAO** sur **MySQL** via une application complète de gestion **CRUD des certifications d'un étudiant**.
7. Rendu selon le patron **MVC** avec **JSP** et **Expression Language (EL) / JSTL** (sans scriptlets Java).

---

## 2. Fonctionnement en deux volets

### Volet A — 4 Scénarios de démonstration (`ScenarioServlet`)
L'utilisateur déclenche d'un clic quatre scénarios comparatifs :

| Scénario | Méthode & Navigation | Ce que le visualiseur met en évidence |
|---|---|---|
| **1. Requête GET** | `GET` → `Forward` | Paramètres visibles en clair dans l'URL (`?action=get&student=...`) et extraits via `request.getParameter(...)`. |
| **2. Requête POST** | `POST` → `Forward` | Données encapsulées dans le corps de la requête HTTP ; barre d'adresse propre. |
| **3. Forward interne** | `POST` → `RequestDispatcher.forward()` | **1 seule requête HTTP**, URL du navigateur inchangée (`/scenarios`), les attributs `Request` restent accessibles dans la JSP. |
| **4. Redirect & Session** | `POST` → `response.sendRedirect()` | **2 requêtes HTTP** (`302 Found` + `GET`), destruction des attributs temporaires de la 1re requête, conservation des données utilisateur via `HttpSession` (`JSESSIONID`). |

### Volet B — Gestion CRUD des certifications d'un étudiant (`CertificationServlet`)
Application complète reliée à MySQL via `CertificationDAO` :

- **Create (`POST`)** : ajout d'une certification via formulaire → `INSERT` SQL → **Post/Redirect/Get** (`sendRedirect`) vers `/app`.
- **Read (`GET`)** : affichage de la liste complète ou du détail d'une certification → `SELECT` SQL → `Forward` vers la JSP.
- **Update (`POST`)** : modification d'une certification existante identifiée par `id` → `UPDATE` SQL → redirection vers `/app`.
- **Delete (`POST`)** : suppression par `id` → `DELETE` SQL → redirection vers `/app`.

Après chaque action CRUD, l'inspecteur permet de **rejouer pas à pas** les 6 étapes du pipeline qui viennent de s'exécuter.

---

## 3. Pipeline en 6 étapes et Inspecteur d'état

À chaque requête, `PipelineHelper` enregistre les 6 maillons de la chaîne :

```text
[1. Navigateur Client]
        │  Requête HTTP (GET/POST, paramètres bruts)
        ▼
[2. Conteneur Web (Apache Tomcat)]
        │  Instance unique de Servlet (Singleton hash) + Thread actif du pool
        ▼
[3. Filtre de Requête (PipelineFilter)]
        │  Encodage UTF-8 + horodatage + compteur global synchronisé (Application)
        ▼
[4. Servlet Contrôleur & HttpSession]
        │  Paramètres bruts (lecture seule) vs Attributs dynamiques (Request/Session)
        ▼
[5. Couche DAO & Base de données MySQL]
        │  Opération CRUD (INSERT / SELECT / UPDATE / DELETE) via PreparedStatement
        ▼
[6. Navigation & Rendu (JSP / Redirect)]
           Forward interne (1 requête) OU Redirect 302 (2e requête + perte Request scope)
```

---

## 4. Choix techniques recommandés (Stack)

> **Serveur recommandé :** **Apache Tomcat 10.1** (Jakarta EE 10 / Servlet 6.0, package `jakarta.servlet.*`) avec compilation cible **Java 17** (compatible JDK 17, 21 et Java 25 LTS).  
> *Note : Si le cours impose **Tomcat 9**, il suffit de remplacer les imports `jakarta.servlet.*` par `javax.servlet.*` et d'adapter `pom.xml` + `web.xml` (version `4.0`).*

| Couche | Technologie | Rôle |
|---|---|---|
| Langage & Build | Java (cible Java 17) • Maven (`war`) | Structure standard compatible VS Code, IntelliJ et Eclipse |
| Serveur | Apache Tomcat 10.1 | Exécution des Servlets, Filters et JSP |
| API Web | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0 | Contrôleurs, filtres et vues sans scriptlets |
| Persistance | JDBC + MySQL (`mysql-connector-j`) | Stockage des certifications (`db/schema.sql`) |

---

## 5. Structure du projet

```text
Servelets_projet_java/
├── README.md
├── pom.xml                                        # Configuration Maven (WAR + Jakarta EE + MySQL)
├── db/
│   └── schema.sql                                 # Script SQL MySQL (table certifications + données de test)
└── src/main/
    ├── java/com/pipeline/
    │   ├── model/
    │   │   ├── Certification.java                 # Entité métier (Volet B)
    │   │   ├── PipelineStep.java                  # Instantané d'une étape du pipeline (1..6)
    │   │   └── PipelineTrace.java                 # Trace complète (supporte 2 sauts pour Redirect)
    │   ├── dao/
    │   │   ├── DBConnection.java                  # Connexion JDBC lue depuis ServletContext
    │   │   └── CertificationDAO.java              # CRUD JDBC classique (PreparedStatement + ResultSet)
    │   ├── filter/
    │   │   └── PipelineFilter.java                # @WebFilter sur les routes (UTF-8, compteur, Redirect)
    │   ├── controller/
    │   │   ├── DashboardServlet.java              # @WebServlet("/app") + ServletConfig/Context
    │   │   ├── ScenarioServlet.java               # @WebServlet("/scenarios") Volet A
    │   │   └── CertificationServlet.java          # @WebServlet("/certifications") Volet B
    │   └── util/
    │       └── PipelineHelper.java                # Construit simplement les 6 étapes et snapshots
    └── webapp/
        ├── index.jsp                              # Forward interne sans scriptlet vers /app
        ├── assets/
        │   ├── css/app.css                        # Feuille de style du panneau & inspecteur
        │   └── js/inspector.js                    # Stepper interactif (Précédent / Suivant / Rejouer)
        └── WEB-INF/
            ├── web.xml                            # <context-param> BDD & configuration session
            └── views/
                ├── dashboard.jsp                  # Panneau principal (Volet A + Volet B + Inspecteur)
                ├── certification-detail.jsp       # Vue détail / édition d'une certification
                └── fragments/
                    └── pipeline-inspector.jspf    # Fragment JSP réutilisable de l'inspecteur 6 étapes
```

---

## 6. Répartition des 6 membres lors de la soutenance

| Membre | Partie du plan de cours | Lien direct avec l'application |
|---|---|---|
| **Membre 1** | Intro + Architecture Web Java (`Partie I & II`) | Présentation globale du Visualiseur et rôle d'Apache Tomcat. |
| **Membre 2** | Communication HTTP (`Partie III`) | Démonstration en direct du **Volet A : GET vs POST** et inspection des requêtes/réponses. |
| **Membre 3** | Servlets : définition, `@WebServlet`, HTML→Servlet, cycle de vie (`Partie IV, 1–4`) | Annotations des Servlets (`ScenarioServlet`, `CertificationServlet`) et méthode `init()`. |
| **Membre 4** | Servlets : Multithreading, `Request`, `Response`, Scopes, `Config`/`Context`, `Filters` (`Partie IV, 5–10`) | **Cœur du pipeline :** hash Singleton vs nom du Thread, paramètres vs attributs, `Forward` vs `Redirect`, `PipelineFilter` et `ServletConfig`/`ServletContext`. |
| **Membre 5** | Cookies, Sessions & JSP (`Partie V & VI, 1–3`) | Démonstration du scénario **Redirect + Session (`JSESSIONID`)** et explication des vues JSP / EL. |
| **Membre 6** | MVC, JDBC, DAO, Synthèse & Conclusion (`Partie VI 4–6, VII, VIII, IX`) | Démonstration du **Volet B (CRUD)** relié à MySQL (`CertificationDAO`) et relecture complète des 6 étapes. |

---

## 7. Démarrage rapide (VS Code + Apache Tomcat 10.1)

1. **Base de données MySQL** : exécuter `db/schema.sql` dans MySQL pour créer `servlet_pipeline_db` et la table `certifications`.
2. **Identifiants JDBC** : `src/main/webapp/WEB-INF/web.xml` est préconfiguré pour l'utilisateur `root` sans mot de passe (`db.password` vide) sur le port `3306`.
3. **Serveur recommandé** : **Apache Tomcat 10.1** (Jakarta Servlet 6.0, compatible Java 17/21/25).
4. **Lancement depuis VS Code** : installer *Extension Pack for Java* + *Community Server Connectors* (ou compiler avec Maven `mvn package` puis déployer `target/servlet-pipeline.war` dans `tomcat/webapps/`), démarrer Tomcat 10.1 et ouvrir `http://localhost:8080/servlet-pipeline/app`.
