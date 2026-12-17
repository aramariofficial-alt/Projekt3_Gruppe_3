# Projekt3_Gruppe_3 – Bilabonnement

Internt webbaseret system til Bilabonnement A/S. Systemet understøtter tre brugergrupper: dataregistrering, skade og udbedring samt forretningsudviklere.

Teknologi: Java 21, Spring Boot, Thymeleaf, JDBC og MySQL.

## Forudsætninger

- MySQL Server, der kører på `localhost:3306`
- MySQL Workbench
- IntelliJ IDEA med Java 21

## 1. Gendan databasen

Begge scripts ligger i `src/main/resources/`. Kør dem som `F26A` (eller root) i denne rækkefølge:

1. `database.SQL` (DDL): opretter databasen `projekt3_gruppe_3_db` og dens tabeller.
2. `dml.sql` (DML): indsætter testdata.

Sådan gør du i MySQL Workbench:

1. Åbn din lokale MySQL-forbindelse (bruger `F26A` eller root).
2. Vælg *File → Open SQL Script…* og åbn `database.SQL`.
3. Kør hele scriptet med lyn-ikonet (*Execute*).
4. Gentag trin 2–3 med `dml.sql`.

Bemærk: `database.SQL` sletter og genopretter databasen. Vil du nulstille data, så kør begge scripts igen i samme rækkefølge.

## 2. Start applikationen

1. Klon projektet fra GitHub: `https://github.com/aramariofficial-alt/Projekt3_Gruppe_3.git`
2. Åbn projektmappen i IntelliJ, og vent, til Maven har hentet afhængighederne.
3. Kør `Projekt3Gruppe3Application` (i `src/main/java/dk/kea/projekt3_gruppe_3/`).
4. Åbn http://localhost:8080 i browseren.

Databaseforbindelsen står i `src/main/resources/application.properties` (bruger `F26A`, password `1234`). 

## 3. Log ind

| Brugernavn | Password | Adgang |
|---|---|---|
| `demo` | `demo` | Demobruger med adgang til alle tre områder |
| `datareg` | `1234` | Dataregistrering |
| `skade` | `1234` | Skade og udbedring |
| `forretning` | `1234` | Forretningsudvikler |

## 4. Kør testene

Højreklik på `src/test/java` i IntelliJ, og vælg *Run 'All Tests'*. Nogle tests bruger databasen, så den skal være gendannet først (trin 1).

## Fejlfinding

- **`Unknown database 'projekt3_gruppe_3_db'`**: `database.SQL` er ikke kørt.
- **`command denied to user 'F26A'`**: F26A mangler adgang til databasen. Se *Hvis F26A mangler adgang* nedenfor.
- **`Access denied for user 'F26A'`**: brugeren F26A findes med et andet password end `1234`.
- **`Port 8080 was already in use`**: en anden kopi af applikationen kører allerede. Stop den, og start igen.

### Hvis F26A mangler adgang

Kun nødvendigt, hvis brugeren `F26A` ikke er oprettet med `ALL PRIVILEGES` som beskrevet i opgaven. Log ind som **root** i MySQL Workbench, og kør:

```sql
CREATE USER IF NOT EXISTS 'F26A'@'localhost' IDENTIFIED BY '1234';
CREATE USER IF NOT EXISTS 'F26A'@'%' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON projekt3_gruppe_3_db.* TO 'F26A'@'localhost';
GRANT ALL PRIVILEGES ON projekt3_gruppe_3_db.* TO 'F26A'@'%';
FLUSH PRIVILEGES;
```

MySQL skelner mellem `'F26A'@'localhost'` og `'F26A'@'%'`, og applikationen logger ind som localhost-brugeren, hvis den findes. Derfor dækkes begge.
