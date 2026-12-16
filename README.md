# Customer Service - DevOps uppgift 2

Projektet ingår i kursuppgiften Teamarbete & drift och bygger vidare på kundtjänsten från DevOps uppgift 1 och Backend 2.

Kundtjänsten använder Java 25, Spring Boot och MySQL. Den har ett REST-API för registrering, inloggning, profiländring och kontoradering. Före en kontoradering frågar kundtjänsten bokningstjänsten om kunden har aktiva bokningar.

## Branchstrategi och arbetsflöde via pull requests

Arbetet planeras med GitHub Issues och följs upp på en Kanban-tavla med kolumnerna Todo, In Progress, Review och Done.

Ändringar görs på separata feature-branches och mergas till main via pull requests. PR-mallen innehåller frågor om vad som ändrats, varför och hur det har testats. Ändringarna och CI-resultatet kontrolleras före merge. En PR som slutför ett ärende kopplas till det med `Closes #nummer`.

## Merge-konflikt

En avsiktlig merge-konflikt skapades genom att två feature-branches ändrade samma rubrik i README.md.

När PR #11 mergades till main uppstod en konflikt i PR #12.

Konflikten löstes lokalt genom att köra `git merge origin/main`, kombinera de två rubrikerna och ta bort konfliktmarkörerna. Därefter markerades filen som löst med `git add README.md`.

- [PR #11](https://github.com/lstina/devops-customer-service-uppgift2/pull/11)
- [PR #12](https://github.com/lstina/devops-customer-service-uppgift2/pull/12)

## CI med GitHub Actions

CI-flödet i `.github/workflows/ci.yml` körs automatiskt vid push till `main` och vid pull requests mot `main`. Det använder Ubuntu, Java 25 med Temurin och kommandot `sh ./mvnw -B test`.

Enhetstestet kontrollerar att en kund med aktiva bokningar inte kan raderas. Det använder Mockito och behöver varken MySQL eller en körande bokningstjänst.

## Loggning

Kundtjänsten använder SLF4J och loggar tre händelser:

- `INFO` när en kund registreras.
- `WARN` när en kontoradering nekas på grund av aktiva bokningar.
- `ERROR` när bokningstjänsten inte går att nå eller ger ett oväntat svar.

Alla tre nivåer verifierades lokalt med påhittade kunduppgifter och en mock av bokningstjänsten. De kontrollerade loggmeddelandena innehöll inga kund-id:n, kontaktuppgifter, lösenord eller interna feldetaljer.

## Hälsokontroll

Spring Boot Actuator ger en hälsokontroll på `/actuator/health`. Vid lokal testning svarade den med HTTP 200 och status `UP`. Komponent- och databasdetaljer var dolda.

## Starta och testa lokalt

Använd Java 25 och en separat lokal MySQL-databas. Ange följande miljövariabler i den lokala körkonfigurationen i IntelliJ:

| Variabel | Värde |
|---|---|
| `SPRING_DATASOURCE_URL` | JDBC-adressen till den lokala databasen |
| `SPRING_DATASOURCE_USERNAME` | Databasens användare |
| `SPRING_DATASOURCE_PASSWORD` | Databasens lösenord |
| `BOOKING_SERVICE_URL` | Bokningstjänstens adress om den skiljer sig från `http://127.0.0.1:8080` |

Håll lösenordet utanför Git. Starta `CustomerServiceApplication` i IntelliJ. Kundtjänsten använder `127.0.0.1:8082` som standard. Öppna `http://127.0.0.1:8082/actuator/health` för att kontrollera att tjänsten är igång.

Kör enhetstestet från projektroten i Windows:

```powershell
.\mvnw.cmd -B test
```
