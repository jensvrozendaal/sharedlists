# Configuratie Gids

## Environment Variables Instellen

Deze applicatie gebruikt environment variables voor gevoelige gegevens zoals wachtwoorden en secrets.

### Lokale Ontwikkeling (Windows)

1. Kopieer `.env.example` naar een nieuw bestand (niet committen!)
2. Vul de juiste waarden in

**Optie 1: PowerShell (per sessie)**
```powershell
$env:DB_PASSWORD="jouw_wachtwoord"
$env:DB_USERNAME="postgres"
$env:JWT_SECRET="jouw_jwt_secret"
$env:SPRING_PROFILES_ACTIVE="local"
```

**Optie 2: IntelliJ IDEA Run Configuration**
1. Ga naar `Run` → `Edit Configurations`
2. Selecteer je Spring Boot applicatie
3. Voeg toe aan `Environment variables`:
   ```
   DB_PASSWORD=jouw_wachtwoord;DB_USERNAME=postgres;JWT_SECRET=jouw_jwt_secret;SPRING_PROFILES_ACTIVE=local
   ```

**Optie 3: Windows Systeemvariabelen (permanent)**
1. Zoek naar "Omgevingsvariabelen bewerken" in Windows
2. Voeg de variabelen toe onder "Gebruikersvariabelen"

### Productie (Linux/Docker)

**Via command line:**
```bash
export DB_PASSWORD="jouw_wachtwoord"
export DB_USERNAME="postgres"
export JWT_SECRET="jouw_jwt_secret"
export SPRING_PROFILES_ACTIVE="prod"
```

**Via Docker:**
```bash
docker run -e DB_PASSWORD="..." -e DB_USERNAME="..." -e JWT_SECRET="..." -e SPRING_PROFILES_ACTIVE="prod" ...
```

**Via docker-compose.yml:**
```yaml
environment:
  - DB_PASSWORD=${DB_PASSWORD}
  - DB_USERNAME=${DB_USERNAME}
  - JWT_SECRET=${JWT_SECRET}
  - SPRING_PROFILES_ACTIVE=prod
```

### Gradle Run met Environment Variables

```bash
# Windows PowerShell
$env:SPRING_PROFILES_ACTIVE="local"; $env:DB_PASSWORD="..."; ./gradlew bootRun

# Linux/Mac
SPRING_PROFILES_ACTIVE=local DB_PASSWORD="..." ./gradlew bootRun
```

## Profielen

- **local**: Gebruikt `panel.jensvanrozendaal.nl:5432` voor database
- **prod**: Gebruikt `10.0.0.2:5432` voor database  
- **netlab**: Gebruikt `192.168.179.201:5432` voor database

Selecteer profiel via: `SPRING_PROFILES_ACTIVE=local` (of `prod`, `netlab`)

## Beveiliging

⚠️ **BELANGRIJK:** 
- Commit NOOIT echte wachtwoorden of secrets naar Git
- Voeg `.env` toe aan `.gitignore` (al gedaan)
- Gebruik sterke, unieke JWT secrets in productie
- Verander standaard wachtwoorden

## JWT Secret Genereren

Gebruik een van deze methoden voor een veilige JWT secret:

**PowerShell:**
```powershell
-join ((48..57) + (65..90) + (97..122) | Get-Random -Count 64 | ForEach-Object {[char]$_})
```

**Linux/Mac:**
```bash
openssl rand -hex 32
```

**Online (gebruik alleen voor development):**
- https://www.grc.com/passwords.htm

