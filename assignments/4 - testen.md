# Opdracht: testen

In de vorige opdrachten heb je verzoeken gevolgd en code aangepast. Nu onderzoek je hoe je met geautomatiseerde tests controleert of die code doet wat je verwacht. Een test geeft niet alleen aan *dat* iets werkt, maar ook welk gedrag je belangrijk vindt.

## Leerdoelen

Na deze opdracht kun je:

- een test lezen en indelen in voorbereiding, uitvoering en controle;
- uitleggen wat unit-, integratie- en end-to-endtests in deze applicatie testen;
- een dependency vervangen door een mock en uitleggen wat je daarmee wel en niet controleert;
- zelf tests schrijven voor zowel geldige invoer als foutgevallen.

## Voorbereiding

1. Zorg dat je het project kunt bouwen met de Maven wrapper en de Java-versie uit `pom.xml`.
2. Open `src/test/java/com/nhlstenden/ict/demoles1`. Hier staan de geautomatiseerde tests. De `.http`-bestanden in `src/test` zijn bedoeld om handmatig verzoeken uit te voeren.
3. Draai de unit-tests:

   ```bash
   ./mvnw -Dtest=AuthorServiceUnitTests test
   ```

4. Voor de integratie- en end-to-endtests moet Docker draaien. Testcontainers start daarvoor een afzonderlijke PostgreSQL-container; je hoeft de applicatie of de lokale `dev`-database niet zelf te starten. Draai:

   ```bash
   ./mvnw -Dtest=AuthorServiceIntegrationTests,AuthorControllerEndToEndTests test
   ```

   De eerste keer kan het downloaden van de database-image even duren. Lees bij een fout ook de eerste oorzaak in de uitvoer: een test kan bijvoorbeeld niet starten als Docker niet beschikbaar is.

Je kunt één testmethode uitvoeren met:

```bash
./mvnw -Dtest=AuthorServiceUnitTests#createRejectsMismatchedOrNullPasswords test
```

In IntelliJ kun je ook op het groene pijltje naast een testklasse of testmethode klikken. Bekijk na het uitvoeren hoeveel tests geslaagd of mislukt zijn. Maven schrijft de testresultaten ook naar `target/surefire-reports`.

## 1. Wat is een goede test?

Een test bestaat vaak uit drie stappen:

1. **Arrange**: maak de benodigde gegevens en situatie klaar.
2. **Act**: voer de actie uit die je wilt onderzoeken.
3. **Assert**: controleer of het resultaat overeenkomt met de verwachting.

Open `AuthorServiceUnitTests` en bekijk `createRejectsMismatchedOrNullPasswords`.

1. Welke regels zijn de voorbereiding, de actie en de controle? Let op: deze test controleert meerdere situaties.
2. Wat controleert `assertThrows`? Wat gebeurt er met de test als er geen uitzondering wordt gegooid?
3. Waarom is een duidelijke testnaam handig als een test mislukt?
4. Wat is het verschil tussen een test die zelf controleert of de uitkomst klopt en een verzoek dat je handmatig met een `.http`-bestand uitvoert?

Een geslaagde test bewijst alleen wat de test daadwerkelijk controleert. Denk daarom na over zowel het gewenste resultaat als ongewenste bijwerkingen.

## 2. Unit-tests en mocks

Een **unit-test** onderzoekt een klein onderdeel, bijvoorbeeld een servicemethode. In `AuthorServiceUnitTests` wordt `AuthorService` rechtstreeks aangemaakt. De repository en mapper zijn Mockito-mocks: vervangers waarvan je het gedrag en de aanroepen kunt controleren. Er wordt geen Spring-applicatie of database gestart.

1. Wat doen `@ExtendWith(MockitoExtension.class)` en `@Mock`?
2. Wat gebeurt er in `@BeforeEach`? Waarom is het nuttig dat iedere test met een schone situatie begint?
3. De test controleert een `PasswordMismatchException`. Controleert die daarmee ook of een auteur werkelijk in PostgreSQL is opgeslagen? Waarom wel of niet?
4. Wat zou je met Mockito kunnen controleren om zeker te weten dat de service bij een verkeerd wachtwoord geen opdracht tot opslaan geeft?

### Zelf proberen

Breid `createRejectsMismatchedOrNullPasswords` uit met een controle dat de repository niet wordt aangeroepen. Gebruik bijvoorbeeld `verifyNoInteractions(authorRepository)` na de bestaande controles; voeg de benodigde static import toe.

1. Draai de test en controleer dat deze slaagt.
2. Maak de controle tijdelijk bewust fout, bijvoorbeeld door na de acties te verwachten dat `save` is aangeroepen. Bekijk de foutmelding en zoek welke verwachting niet klopt.
3. Herstel de juiste controle en draai de test opnieuw.

Deze controle laat zien dat de **mock** niet is aangeroepen. Ze bewijst niet rechtstreeks wat er in een echte database staat.

## 3. Integratietests

Een **integratietest** onderzoekt of onderdelen samen goed werken. In `AuthorServiceIntegrationTests` worden Spring, de echte repositories en een PostgreSQL-testcontainer samen gebruikt. De service wordt rechtstreeks aangeroepen; er wordt geen HTTP-verzoek verstuurd.

Bekijk `getAllReturnsAuthorsWithMessagesAfterTransactionEnds`.

1. Welke gegevens worden voorbereid? Waarom worden er zowel een auteur met als een auteur zonder berichten gemaakt?
2. Welke methode is de actie? Welke verwachtingen worden gecontroleerd?
3. Waarom is het belangrijk dat de test de berichten ook na afloop van de servicetransactie kan lezen?
4. Wat doen `@BeforeEach` en `clearDatabase()`? Waarom worden eerst de berichten en daarna de auteurs verwijderd?
5. Welk probleem met een repositoryquery of JPA-relatie kan deze test vinden dat een unit-test met alleen mocks mogelijk mist?

Bekijk ook `passwordMismatchDoesNotCreateOrUpdateAuthor`. Hoe controleert deze test met een echte database dat ongeldige invoer niets aanmaakt of wijzigt?

## 4. End-to-endtests

Een **end-to-endtest** volgt een verzoek door meerdere lagen. `AuthorControllerEndToEndTests` start de applicatie op een willekeurige poort en gebruikt een HTTP-client en een PostgreSQL-testcontainer. Zo worden onder andere routing, validatie, service, repository en response samen getest.

Bekijk `invalidRequestsReturnProblemDetailsWithoutCreatingAuthors`.

1. Welke twee soorten ongeldige invoer worden getest? Waar in de applicatie worden ze afgehandeld?
2. Welke HTTP-status, contenttype en gegevens in de foutresponse worden gecontroleerd?
3. Hoe controleert de test dat de ongeldige verzoeken geen auteur hebben aangemaakt?
4. Wat kan deze test ontdekken dat de unit-test uit onderdeel 2 niet ontdekt? Wat is het nadeel van deze bredere test?
5. Vergelijk met `authorLifecycleThroughHttp`: waarom wordt de `Location`-header gecontroleerd?

De termen unit-, integratie- en end-to-endtest beschrijven vooral de *reikwijdte* van een test. Een bredere test controleert meer samenwerking, maar is meestal langzamer en een fout kan op meer plaatsen zitten.

## 5. Programmeeropdracht: test het aanmaken van berichten

Schrijf zelf tests voor de bestaande `MessageService.create` en het endpoint `POST /api/messages`. Verander de productiecode niet om de tests te laten slagen, tenzij je een echte fout vindt en kunt uitleggen.

### A. Unit-tests voor de service

Maak `MessageServiceUnitTests` in hetzelfde package als de service en gebruik `AuthorServiceUnitTests` als voorbeeld.

1. Maak mocks van `AuthorRepository`, `MessageRepository` en `MessageMapper` en geef deze mee aan de constructor van `MessageService`.
2. Test dat bij een bestaand auteur-ID de service een bericht met de opgegeven tekst en auteur aan de berichtenrepository doorgeeft. Laat de mock voor `findById` een bestaande auteur teruggeven. Controleer met Mockito de opgeslagen `Message` en controleer het resultaat van de service.
3. Test dat bij een onbekend auteur-ID een `ResourceNotFoundException` ontstaat en dat de berichtenrepository niet wordt aangeroepen. Laat `findById` hiervoor een lege `Optional` teruggeven.

Gebruik `when(...).thenReturn(...)` om mockgedrag in te stellen en bijvoorbeeld een `ArgumentCaptor` om de tekst en auteur van het opgeslagen bericht te controleren. Voor het resultaat van `save` kun je de mock het doorgegeven bericht laten teruggeven. Stel ook de `MessageMapper`-mock zo in dat `toMessageResponse(...)` voor het opgeslagen bericht een verwachte `MessageResponse` teruggeeft; controleer dat de service die response teruggeeft.

### B. Test via HTTP en database

Voeg aan `AuthorControllerEndToEndTests` een test toe voor een ongeldig bericht:

1. Maak eerst via `POST /api/authors` een geldige auteur aan en gebruik het teruggegeven ID.
2. Stuur via `POST /api/messages` een bericht met een lege tekst voor die auteur.
3. Controleer `400 Bad Request`, het contenttype `application/problem+json` en dat de foutresponse een fout voor `text` bevat.
4. Haal de berichten op via `GET /api/messages` en controleer dat de lijst leeg is. Zo controleer je ook dat het ongeldige verzoek niets heeft opgeslagen.

Gebruik de bestaande `request`-helper en het patroon van `invalidRequestsReturnProblemDetailsWithoutCreatingAuthors`. Draai je nieuwe unit-testklasse en de end-to-endtest. Voor de laatste moet Docker draaien.

## Op te leveren

- De aangepaste en nieuwe tests, met de namen van de testmethoden die je hebt uitgevoerd.
- Een korte uitleg per nieuwe test: wat is de voorbereiding, de actie en de controle (Arrange, Act, Assert)?
- Een korte vergelijking: wat controleert je unit-test met mocks, en wat controleert je HTTP-test met een echte database extra?
- Een voorbeeld van de foutmelding die je bij onderdeel 2 bewust hebt veroorzaakt en een uitleg waarom de test faalde.