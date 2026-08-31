# Project Management Tool (PMT)

PMT est une plateforme de gestion de projet collaboratif destinée aux équipes de développement logiciel.

## Installation et démarrage rapide

### 1. Cloner le projet

```bash
git clone [https://github.com/axd42/Project_Management_Tool.git](https://github.com/axd42/Project_Management_Tool.git)
cd Project_Management_Tool

```

### 2. Configurer les variables d'environnement

> [!IMPORTANT]
> Créez un fichier `.env` à la racine du projet :

```env
MAIL_USERNAME=toto@gmail.com
MAIL_PASSWORD=app-password-gmail(voir ci-dessous)

```

Le mot de passe Gmail doit être un mot de passe d'application (pas le mot de passe de boite mail). Pour en générer un : [https://support.google.com/accounts/answer/185833](https://support.google.com/accounts/answer/185833?sjid=16590514742763846583-EU)

### 3. Lancer l'application

```bash
docker compose up --build

```

L'application est accessible sur :

* **Frontend:** http://localhost
* **Backend:** http://localhost:8080/api
* **PostgreSQL:** `localhost:5432` (`pmt_db`)

---

## (Optionnel) Tests

### Backend

```bash
cd backend
docker compose up -d db
./mvnw verify

```

Le rapport de couverture Jacoco est généré dans `backend/target/site/jacoco/index.html`

### Frontend

```bash
cd frontend
npm test -- --watch=false --coverage

```

Le rapport de couverture est généré dans `frontend/coverage/`

```

```