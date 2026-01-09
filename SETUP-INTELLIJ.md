# IntelliJ IDEA Setup voor Environment Variables

## Stap-voor-stap: Environment Variables Instellen

1. **Open Run Configuration:**
   - Klik rechtsboven op de run configuration dropdown (naast de groene play knop)
   - Selecteer "Edit Configurations..."

2. **Voeg Environment Variables toe:**
   - Zoek het veld "Environment variables"
   - Klik op het mappje icoon rechts ervan
   - Voeg de volgende variabelen toe:

   ```
   DB_URL=jdbc:postgresql://panel.jensvanrozendaal.nl:5432/sharedlists_db
   DB_USERNAME=postgres
   DB_PASSWORD=SterkWW@Postgres
   JWT_SECRET=01417d3ed58599310a49154539a03ad4
   JWT_EXPIRATION=360000
   SPRING_PROFILES_ACTIVE=local
   ```

   **Of als één regel (gescheiden met ;):**
   ```
   DB_URL=jdbc:postgresql://panel.jensvanrozendaal.nl:5432/sharedlists_db;DB_USERNAME=postgres;DB_PASSWORD=SterkWW@Postgres;JWT_SECRET=01417d3ed58599310a49154539a03ad4;JWT_EXPIRATION=360000;SPRING_PROFILES_ACTIVE=local
   ```

3. **Klik "Apply" en "OK"**

4. **Start de applicatie**

## Alternatief: PowerShell voor één keer

Als je vanaf de command line wilt draaien:

```powershell
$env:DB_URL="jdbc:postgresql://panel.jensvanrozendaal.nl:5432/sharedlists_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="SterkWW@Postgres"
$env:JWT_SECRET="01417d3ed58599310a49154539a03ad4"
$env:JWT_EXPIRATION="360000"
$env:SPRING_PROFILES_ACTIVE="local"
./gradlew bootRun
```

## Waarom werkt .env niet automatisch?

Spring Boot leest `.env` bestanden niet standaard. Dit is een conventie voor Docker/Docker Compose, maar niet voor Spring Boot zelf.

