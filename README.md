# Gestion des Profils, Droits & Utilisateurs (Spring Boot + React)

Application orientée service et sécurisée avec contrôle d'accès basé sur les rôles (RBAC).

## Stack Technique
- **Backend :** Spring Boot 3.3.5, PostgreSQL, Spring Security (JWT + BCrypt), Jersey (REST), GraphQL
- **Frontend :** React (Vite)

## Démarrage Rapide

### 1. Base de données PostgreSQL
```sql
CREATE USER springuser WITH PASSWORD 'spring123';
CREATE DATABASE gestion_profiles_db OWNER springuser;
cat << 'EOF' > README.md
# Gestion des Profils, Droits & Utilisateurs (Spring Boot + React)

Application orientée service et sécurisée avec contrôle d'accès basé sur les rôles (RBAC).

## Stack Technique
- **Backend :** Spring Boot 3.3.5, PostgreSQL, Spring Security (JWT + BCrypt), Jersey (REST), GraphQL
- **Frontend :** React (Vite)

## Démarrage Rapide

### 1. Base de données PostgreSQL
    CREATE USER springuser WITH PASSWORD 'spring123';
    CREATE DATABASE gestion_profiles_db OWNER springuser;

### 2. Backend (http://localhost:8080)
    cd backend
    mvn clean spring-boot:run

### 3. Frontend (http://localhost:5173)
    cd frontend
    npm install
    npm run dev

Compte par défaut : admin / admin123
