# SharedLists API

Een Spring Boot REST API voor het beheren van gedeelde groepen met functies voor groepsbeheer, chat, polls en kalender items.

## Beschrijving

SharedLists API is een backend applicatie gebouwd met Spring Boot 3.5.5 en Java 21. De applicatie biedt functionaliteit voor:

- **Gebruikersbeheer** met JWT authenticatie
- **Groepenbeheer** met rollen en permissies
- **Chat functionaliteit** binnen groepen
- **Polls** voor groepsleden
- **Kalender items** en kalender polls
- **RESTful API** endpoints voor alle functionaliteit

## Technologieën

- Java 21
- Spring Boot 3.5.5
- Spring Data JPA
- Spring Security met JWT authenticatie
- H2 Database (development/testing)
- PostgreSQL (productie)
- Gradle (build tool)
- Lombok
- JUnit & Spring Test (testing)
- Jacoco (code coverage)
- SonarQube (code quality)
- Docker

## Vereisten

- Java 21 of hoger
- Gradle 8.x (of gebruik de meegeleverde Gradle wrapper)
- PostgreSQL (voor productie omgeving)

## Installatie

1. Clone de repository:
```bash
git clone https://git.fhict.nl/I558771/sharedlists.git
cd sharedlists
```

2. Build het project:
```bash
./gradlew build
```

3. Run de applicatie (met H2 in-memory database):
```bash
./gradlew bootRun
```

## Configuratie

De applicatie ondersteunt verschillende profielen:

- `local` - Lokale ontwikkeling met H2 database
- `integration` - Integratie tests
- `prod` - Productie omgeving met PostgreSQL
- `netlab` - Netlab omgeving

Stel het actieve profiel in via `application.properties` of als command line argument:
```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

## API Endpoints

De API is beschikbaar op `http://localhost:8080/api/v1/`

Hoofdeindpunten:
- `/api/v1/groups` - Groepenbeheer
- `/api/v1/chat` - Chat functionaliteit
- `/api/v1/polls` - Polls beheer
- `/api/v1/calendar` - Kalender items
- `/api/v1/calendar-polls` - Kalender polls

## Testing

Run alle tests:
```bash
./gradlew test
```

Run tests met coverage rapport:
```bash
./gradlew test jacocoTestReport
```

## Docker

Build Docker image:
```bash
docker build -t sharedlists-api .
```

## CI/CD

Het project gebruikt GitLab CI/CD met de volgende stages:
- Build
- Test
- Integration Test
- Code Quality (SonarQube)

## Auteur

Jens van Rozendaal

## Versie

1.0.0

## Licentie

Dit is een educatief project voor Fontys Hogeschool ICT.
