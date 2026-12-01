# Guide Simple du Code — Visualiseur du Pipeline Java EE

Ce fichier explique **simplement et en français facile** tout ce que contient notre projet, fichier par fichier, ainsi que **la partie exacte de chaque membre** (Membres 1 à 6) pour coder, comprendre et présenter l'application.

> **Équipe (2IDSD2 – Groupe 3) :** Omar Drira, Ouissal Sarkouh, Farah Trabelsi, Racem Trabelsi, Rim Sallemi, Yessine Sallemi.

---

## 1. L'idée du projet en 3 phrases

Notre application est un **site Web Java (Servlets + JSP + MySQL)** qui tourne sur **Apache Tomcat 10.1**.  
Quand on clique sur un bouton (par exemple *Tester GET*, *Tester Redirect* ou *Ajouter une certification*), l'application exécute vraiment le code côté serveur et **affiche à droite les 6 étapes traversées par la requête** (`Navigateur → Tomcat → Filtre → Servlet/Session → Base de données → JSP/Redirection`).  
Le projet est divisé en **2 volets** :
- **Volet A :** 4 boutons rapides pour comparer `GET`, `POST`, `Forward` et `Redirect + Session`.
- **Volet B :** Un vrai mini-système de gestion des certifications d'un étudiant (`Ajouter`, `Afficher`, `Modifier`, `Supprimer`) relié à MySQL.

---

## 2. Ce que contient notre code (expliqué simplement)

### A. Configuration et Base de données (à la racine et `db/`)
- **`pom.xml`** : La fiche d'identité Maven du projet. Elle dit à Java : *"Ce projet produit une application Web (`.war`), utilise Java 17, les bibliothèques Servlets/JSP/JSTL de Tomcat 10.1, et le pilote MySQL."*
- **`db/schema.sql`** : Le script SQL à lancer dans MySQL. Il crée la base `servlet_pipeline_db`, la table `certifications` et ajoute 4 certifications d'exemple au démarrage.
- **`src/main/webapp/WEB-INF/web.xml`** : Le fichier de configuration général de l'application Web. Il contient les informations globales partagées partout (`app.title`, `db.url`, `db.user`, `db.password`), la durée de vie d'une session (30 minutes) et la page d'accueil (`index.jsp`).

### B. Les Modèles (`src/main/java/com/pipeline/model/`) — *Les boîtes qui stockent les données*
- **`Certification.java`** : Représente **une certification** d'un étudiant (`id`, `studentName`, `title`, `issuer`, `obtainedDate`, `credentialCode`) avec ses getters/setters.
- **`PipelineStep.java`** : Représente **une étape** parmi les 6 affichées dans l'inspecteur (numéro `1..6`, nom de l'étape, composant traversé, heure, petit résumé et liste de détails).
- **`PipelineTrace.java`** : Représente **la photo complète d'une requête** : quelle méthode HTTP (`GET`/`POST`), quelle Servlet l'a traitée (`servletIdentityHash`), quel Thread Tomcat (`threadName`), quel `sessionId`, l'opération SQL faite, les paramètres reçus, les attributs `Request` / `Session`, la liste des 6 étapes (`steps`) et même `previousTrace` (pour comparer l'avant et l'après lors d'une redirection `302`).

### C. L'accès aux données (`src/main/java/com/pipeline/dao/`) — *Parler avec MySQL*
- **`DBConnection.java`** : Ouvre la connexion vers MySQL en lisant l'URL, l'utilisateur (`root`) et le mot de passe (vide ici) depuis `web.xml` via `ServletContext`.
- **`CertificationDAO.java`** : Contient toutes les requêtes SQL (avec `PreparedStatement` pour éviter les injections SQL) :
  - `findAll()` : récupère toutes les certifications (`SELECT`).
  - `findById(int id)` : récupère une seule certification (`SELECT ... WHERE id = ?`).
  - `insert(Certification)` : ajoute une certification (`INSERT`).
  - `update(Certification)` : modifie une certification (`UPDATE`).
  - `delete(int id)` : supprime une certification (`DELETE`).

### D. Le Filtre (`src/main/java/com/pipeline/filter/`) — *Le vigile à l'entrée*
- **`PipelineFilter.java`** : Intercepte automatiquement toutes les requêtes dirigées vers `/app`, `/dashboard`, `/scenarios` et `/certifications` **avant** qu'elles n'arrivent aux Servlets. Il fait 4 choses simples :
  1. Force l'encodage en `UTF-8` (pour ne pas casser les accents français).
  2. Note l'heure d'arrivée de la requête.
  3. Incrémente le compteur global de visites (`globalRequestCount` dans `ServletContext`) de manière sûre avec `synchronized (context)`.
  4. S'il y avait une trace enregistrée avant une redirection `302`, il la récupère depuis la session et la passe à la requête courante (`previousTrace`).

### E. Les Contrôleurs / Servlets (`src/main/java/com/pipeline/controller/`) — *Les cerveaux*
- **`DashboardServlet.java`** (`@WebServlet("/app")`) : C'est la porte d'entrée principale. Quand on ouvre l'application, il charge la liste des certifications depuis MySQL (sans faire planter le site si MySQL est éteint), lit le paramètre `@WebInitParam("defaultLimit")`, enregistre les 6 étapes et affiche `dashboard.jsp`.
- **`ScenarioServlet.java`** (`@WebServlet("/scenarios")`) : Gère les 4 scénarios du **Volet A** :
  - `doGet` → Scénario **1. GET** (paramètre visible dans l'URL).
  - `doPost` (`action=post`) → Scénario **2. POST** (paramètre caché dans le corps de la requête).
  - `doPost` (`action=forward`) → Scénario **3. Forward** (1 seule requête, URL inchangée, attribut `Request` conservé).
  - `doPost` (`action=redirect`) → Scénario **4. Redirect + Session** (envoie un `302`, l'attribut `Request` disparaît, mais la session garde l'étudiant et la trace du saut #1).
- **`CertificationServlet.java`** (`@WebServlet("/certifications")`) : Gère le CRUD du **Volet B** :
  - `doGet` (`action=detail`) → charge une certification par son `id` et l'envoie vers `certification-detail.jsp` avec `forward()`.
  - `doPost` (`create`, `update`, `delete`) → exécute l'opération dans `CertificationDAO`, met un message flash (`flashMessage`) et la trace en session, puis fait un `sendRedirect` vers `/app` (modèle **Post/Redirect/Get** pour éviter de renvoyer le formulaire si on actualise la page).

### F. L'outil de trace (`src/main/java/com/pipeline/util/`)
- **`PipelineHelper.java`** : Un petit utilitaire tout simple qui fabrique dans l'ordre les **6 étapes** (`1` à `6`) et recopie proprement les paramètres bruts du navigateur, les attributs `Request`, les attributs `Session` et les paramètres `ServletConfig` pour pouvoir les afficher dans la vue.

### G. L'interface Web (`src/main/webapp/`) — *Ce que voit l'utilisateur*
- **`index.jsp`** : Redirige proprement (côté serveur via `<jsp:forward page="/app" />`) vers la page d'accueil sans scriptlet Java.
- **`WEB-INF/views/dashboard.jsp`** : La page principale divisée en 2 colonnes : à gauche **Volet A** + **Volet B**, à droite **l'Inspecteur du Pipeline**.
- **`WEB-INF/views/certification-detail.jsp`** : La page qui permet de voir et modifier une certification existante.
- **`WEB-INF/views/fragments/pipeline-inspector.jspf`** : Le bloc réutilisable qui dessine les badges (*Singleton hash*, *Thread*, *SQL*), la comparaison avant/après `Redirect 302`, la liste des **6 étapes** et les **4 boîtes d'états** (*Paramètres bruts*, *Attributs Request*, *Attributs Session*, *ServletConfig*).
- **`assets/css/app.css`** : Le style visuel (couleurs, colonnes, tableaux, mise en surbrillance de l'étape active).
- **`assets/js/inspector.js`** : Quelques lignes de JavaScript qui font fonctionner les boutons **← Précédent**, **Suivant →**, **▶ Rejouer** (animation automatique toutes les 0,7 s) et le clic direct sur chaque étape.

---

## 3. Qui fait quoi et quoi expliquer ? (Pour chacun des 6 membres)

### Membre 1 — Introduction & Architecture Web Java
- **Tes fichiers dans le code :** Vue d'ensemble de `pom.xml`, `web.xml`, `index.jsp` et l'arborescence `model / dao / controller / views`.
- **Ce que tu expliques simplement :**
  - Le projet est une vraie application Web Java (et pas une fausse animation) hébergée dans **Apache Tomcat 10.1**.
  - Le navigateur (client) envoie des requêtes HTTP au serveur Tomcat, qui joue le rôle de **conteneur Web** : c'est lui qui gère nos Servlets, nos filtres et nos pages JSP.
  - Tu présentes brièvement les 2 volets de l'écran : **Volet A** (4 tests rapides) et **Volet B** (gestion des certifications) + le panneau d'inspection à droite.

### Membre 2 — Communication HTTP (Requête / Réponse, GET et POST)
- **Tes fichiers dans le code :**
  - Les deux premiers formulaires dans `dashboard.jsp` (`method="get"` et `method="post"`).
  - `ScenarioServlet.java` (`doGet` et `doPost` pour `action=post`).
  - L'étape 1 (*Émission*) et la boîte *Paramètres bruts* dans `pipeline-inspector.jspf`.
- **Ce que tu expliques simplement :**
  - Le Web fonctionne en **Requête → Réponse**.
  - Tu cliques sur **1. Tester GET** : tout le monde voit `?action=get&student=Omar+Drira` directement dans la barre d'adresse du navigateur. Pratique pour une recherche ou un partage de lien, mais pas discret.
  - Tu cliques sur **2. Tester POST** : la barre d'adresse reste propre (`/scenarios`), car les données voyagent cachées dans le **corps** de la requête HTTP.

### Membre 3 — Les Servlets (Définition, `@WebServlet`, HTML→Servlet, Cycle de vie)
- **Tes fichiers dans le code :**
  - Les balises `<form action=".../scenarios">` et `<form action=".../certifications">` dans `dashboard.jsp`.
  - L'annotation `@WebServlet(...)` et la méthode `init(ServletConfig)` dans `DashboardServlet.java` et `ScenarioServlet.java`.
- **Ce que tu expliques simplement :**
  - Une Servlet est une classe Java qui hérite de `HttpServlet` et répond aux requêtes du navigateur.
  - Grâce à `@WebServlet("/scenarios")`, Tomcat sait quelle Servlet appeler selon l'URL du formulaire HTML.
  - Le cycle de vie en 3 temps : Tomcat appelle `init()` **une seule fois** au début pour préparer la Servlet, puis appelle `service()` (qui redirige vers `doGet()` ou `doPost()`) à chaque clic, et enfin `destroy()` quand on arrête le serveur.

### Membre 4 — Multithreading, Request/Response, Scopes, Config/Context & Filters
- **Tes fichiers dans le code :**
  - `PipelineFilter.java` (filtre `@WebFilter`, encodage `UTF-8`, `synchronized (context)`).
  - `ScenarioServlet.java` (`action=forward` vs `action=redirect`).
  - `PipelineHelper.java` (capture du `identityHashCode`, du `Thread.currentThread().getName()`, de `ServletConfig` et des Scopes).
  - Les badges en haut et les 4 boîtes de scopes dans `pipeline-inspector.jspf`.
- **Ce que tu expliques simplement :**
  - **Multithreading :** En cliquant plusieurs fois, on voit dans l'inspecteur que le hash **`Singleton Servlet` reste toujours le même** (une seule instance en mémoire), alors que **`Thread Tomcat` change** (un thread par utilisateur). C'est pour cela qu'on utilise `synchronized (context)` pour le compteur global dans `PipelineFilter`.
  - **`HttpServletRequest` & `HttpServletResponse` :** `Request` lit les paramètres clients (`getParameter`) et porte des données (`setAttribute`) ; `Response` décide comment répondre (`forward` côté serveur vs `sendRedirect` côté client).
  - **Les 3 Scopes :** *Request* (vit 1 requête — perdu après un `Redirect 302`), *Session* (vit toute la visite de l'utilisateur), *Application / `ServletContext`* (partagé par tout le monde, comme `globalRequestCount` et `app.title`).
  - **`ServletConfig` vs `ServletContext` :** `ServletConfig` sert à configurer **une** Servlet (`defaultLimit`, `defaultDemoStudent`), tandis que `ServletContext` configure **toute** l'application (`web.xml`).
  - **Filter :** `PipelineFilter` passe avant la Servlet pour forcer l'UTF-8 et compter les requêtes sans répéter ce code dans chaque Servlet.

### Membre 5 — Cookies, Sessions (`HttpSession` / `JSESSIONID`) & JSP / EL
- **Tes fichiers dans le code :**
  - Scénario **4. Tester Redirect + Session** dans `ScenarioServlet.java` (`request.getSession(true)`, `session.setAttribute(...)`).
  - `flashMessage` et `redirectTrace` en session dans `CertificationServlet.java` et `PipelineFilter.java`.
  - Les fichiers JSP : `index.jsp`, `dashboard.jsp`, `certification-detail.jsp`, `pipeline-inspector.jspf` (balises `${...}`, `<c:forEach>`, `<c:if>`, `<c:remove>`).
- **Ce que tu expliques simplement :**
  - HTTP est **sans état** (le serveur oublie qui on est entre deux pages). Pour se souvenir de l'utilisateur, Tomcat crée une `HttpSession` identifiée par un cookie **`JSESSIONID`** (visible dans le bandeau en haut de l'écran).
  - Lorsqu'on clique sur **4. Tester Redirect + Session**, l'encadré orange prouve en direct que l'attribut `Request` de la requête #1 a été détruit lors du `302`, mais que les données dans `HttpSession` ont survécu sur la requête #2 !
  - **JSP & EL :** Au lieu d'écrire du HTML moche dans le code Java (`out.println("<html>...")`), la Servlet envoie simplement les objets à la page `.jsp` qui les affiche proprement avec `${...}` et JSTL (zéro scriptlet Java).

### Membre 6 — Architecture MVC, JDBC, DAO & Synthèse finale
- **Tes fichiers dans le code :**
  - `db/schema.sql`, `DBConnection.java`, `CertificationDAO.java` et `Certification.java`.
  - `CertificationServlet.java` (CRUD complet + Post/Redirect/Get).
  - `inspector.js` (bouton **▶ Rejouer** sur les 6 étapes).
- **Ce que tu expliques simplement :**
  - **Patron MVC dans notre code :**
    - **Model :** `Certification`, `PipelineTrace`, `PipelineStep` + `CertificationDAO`.
    - **View :** `dashboard.jsp`, `certification-detail.jsp`, `pipeline-inspector.jspf`.
    - **Controller :** `DashboardServlet`, `ScenarioServlet`, `CertificationServlet`.
  - **JDBC & DAO :** `DBConnection` ouvre la connexion MySQL, et `CertificationDAO` isole toutes les requêtes SQL (`PreparedStatement` + `ResultSet`) loin des contrôleurs et des vues.
  - **Synthèse live :** Tu ajoutes ou modifies une certification dans le **Volet B**, puis tu cliques sur **▶ Rejouer** pour montrer le voyage complet : *Navigateur → Tomcat → Filtre → Servlet/Session → SQL MySQL → Redirection → Affichage JSP*.
