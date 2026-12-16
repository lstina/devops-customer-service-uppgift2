# Customer Service - DevOps uppgift 2

Projektet ingår i kursuppgiften Teamarbete & drift och bygger vidare på kundtjänsten från DevOps uppgift 1 och Backend 2.

Kundtjänsten använder Java 25, Spring Boot och MySQL. Den har ett REST-API för registrering, inloggning, profiländring och kontoradering. Före en kontoradering frågar kundtjänsten bokningstjänsten om kunden har aktiva bokningar.

## Branchstrategi och arbetsflöde via pull requests

Arbetet planeras med GitHub Issues och följs upp på en Kanban-tavla med kolumnerna Todo, In Progress, Review och Done.

Ändringar görs på separata feature-branches och mergas till main via pull requests. PR-mallen innehåller frågor om vad som ändrats, varför och hur det har testats. En PR som slutför ett ärende kopplas till det med `Closes #nummer`.

`main` är skyddad. GitHub kräver en pull request, att PR-grenen är uppdaterad mot `main` och att jobbet `test` är grönt före merge. Skyddet gäller även repoägaren och blockerar direkt push, force-push och radering av `main`. Uppgiften genomförs individuellt med lärarens undantag från kravet på code review. Därför krävs noll godkännanden.

## Merge-konflikt

En avsiktlig merge-konflikt skapades genom att två feature-branches ändrade samma rubrik i README.md.

När PR #11 mergades till main uppstod en konflikt i PR #12.

Konflikten löstes lokalt genom att köra `git merge origin/main`, kombinera de två rubrikerna och ta bort konfliktmarkörerna. Därefter markerades filen som löst med `git add README.md`.

- [PR #11](https://github.com/lstina/devops-customer-service-uppgift2/pull/11)
- [PR #12 med konfliktlösningen](https://github.com/lstina/devops-customer-service-uppgift2/pull/12) mergades som commit `6805966` efter [grön CI](https://github.com/lstina/devops-customer-service-uppgift2/actions/runs/49743886498).

## CI med GitHub Actions

CI-flödet i `.github/workflows/ci.yml` körs automatiskt vid push till `main` och vid pull requests mot `main`. Det använder Ubuntu, Java 25 med Temurin och kommandot `sh ./mvnw -B test`.

Enhetstestet kontrollerar att en kund med aktiva bokningar inte kan raderas. Det använder Mockito och behöver varken MySQL eller en körande bokningstjänst.

I [PR #9](https://github.com/lstina/devops-customer-service-uppgift2/pull/9) ändrades en assertion avsiktligt. GitHub blockerade merge när den obligatoriska kontrollen `test` blev röd. [Misslyckad CI-körning](https://github.com/lstina/devops-customer-service-uppgift2/actions/runs/49740044764)

## Driftsättning på Railway

Railway-tjänsten `devops-customer-service-uppgift2` är kopplad till det här repots `main` och byggs med projektets Dockerfile. Automatisk driftsättning är konfigurerad med **Wait for CI**. När en PR mergas kör GitHub Actions CI på den nya commiten på `main`. Railway väntar på att den körningen ska bli grön innan bygget startar.

Commit `6805966` har en [grön CI-körning på main](https://github.com/lstina/devops-customer-service-uppgift2/actions/runs/49745019410) och en lyckad [Railway-deployment i GitHubs deploymenthistorik](https://github.com/lstina/devops-customer-service-uppgift2/deployments). För att verifiera nästa automatiska driftsättning följs samma commit-id från merge och grön CI på `main` till en aktiv deployment i Railway. Drift och loggar visas i Railway under redovisningen.

## Loggning

Kundtjänsten använder SLF4J för följande logghändelser.

- `INFO` när en kund registreras.
- `WARN` när en kontoradering nekas på grund av aktiva bokningar.
- `ERROR` när bokningstjänsten inte går att nå eller ger ett oväntat svar.

- `INFO` verifierades i Railway vid registrering av en påhittad kund. Kundtjänsten svarade med HTTP `201 Created`.
- `WARN` verifierades lokalt med H2 i minnet och en tillfällig bokningsstub som svarade `true`. Raderingsförsöket gav HTTP `409 Conflict`.
- `ERROR` verifierades lokalt genom att stoppa stubben och upprepa raderingsförsöket. Det gav HTTP `503 Service Unavailable`.

Kunden fanns kvar efter båda lokala raderingsförsöken. De kontrollerade loggmeddelandena innehöll inga kunduppgifter eller hemligheter.

## Hälsokontroll

Spring Boot Actuator ger en hälsokontroll på `/actuator/health`. Railway använder `/actuator/health` som healthcheck. Den driftsatta tjänsten svarade med HTTP `200` och status `UP`. Actuator exponerar endast hälsokontrollen via HTTP och döljer komponent- och databasdetaljer.

Den [publika hälsokontrollen](https://devops-customer-service-uppgift2-production.up.railway.app/actuator/health) är tillgänglig utan inloggning.

Railways publika domän leder till Actuator på port `8082`. Kund-API:t lyssnar på port `8083` och är bundet till `127.0.0.1` i containern. Ett publikt anrop till `/api/customers/1` gav HTTP `404`, medan motsvarande anrop inifrån containern gav HTTP `200`.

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
