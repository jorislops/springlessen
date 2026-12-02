# Opdracht: maak een auteur aan

Een goede start is de methode **`AuthorController.createAuthor`**. Daarmee kun je één verzoek volgen van HTTP tot database en terug. De nadruk ligt op **voorspellen, uitvoeren en verklaren**.

## Startopdracht

Start de applicatie in debugmodus met het `dev`-profiel, zoals beschreven in de README. Let op: dit profiel maakt het databaseschema bij het opstarten opnieuw aan.

Stuur daarna dit verzoek, bijvoorbeeld via IntelliJ of `curl`:

```bash
curl -i -X POST http://localhost:8080/api/authors \
  -H 'Content-Type: application/json' \
  -d '{
    "firstname": "Ada",
    "lastname": "Lovelace",
    "password": "voorbeeld123",
    "passwordConfirm": "voorbeeld123"
  }'
```

Zet een breakpoint in `AuthorController.createAuthor`. Onderzoek welke waarden de variabelen krijgen terwijl je met **Step Over** en **Step Into** door de code loopt.

## 1. Van HTTP naar Java

1. Hoe bepaalt Spring dat dit verzoek bij `createAuthor` terechtkomt? Welke rol spelen `@RestController`, `@RequestMapping` en `@PostMapping`?
2. Wat doet `@RequestBody`? Hoe wordt de JSON omgezet naar een `CreateAuthorRequest`?
3. `CreateAuthorRequest` is een Java `record`. Wat is een record en waarom zou je dit hier gebruiken?
4. Wat gebeurt er als je een veld uit de JSON weglaat? En wat als je JSON ongeldig is? Bereikt het verzoek dan de controller?

## 2. Validatie en foutafhandeling

5. In de controller staat **`@Valid`**. Wat doet die annotatie? Welke regels worden daardoor gecontroleerd?
6. Wat is het verschil tussen `@NotBlank` en `@Length`? Bedenk een invoer waarbij je dat verschil ziet.
7. Stuur een verzoek met een lege voornaam. Welke HTTP-status en foutmelding krijg je? Wordt de breakpoint in `createAuthor` geraakt?
8. Waar wordt die validatiefout omgezet naar een HTTP-response? Onderzoek `ValidationExceptionHandler` en het object `ProblemDetail`.
9. Geef `password` en `passwordConfirm` geldige maar verschillende waarden. Via welke code ontstaat nu de fout? Wat is het verschil met de validatie van de voornaam?
10. Waarom zou je de wachtwoordcontrole in de service plaatsen in plaats van alleen in de controller?

## 3. DTO's en mapping

11. Wat is een DTO? Waarom gebruikt deze applicatie een `CreateAuthorRequest` in plaats van rechtstreeks een `Author` als request te accepteren?
12. Waar en hoe wordt de `CreateAuthorRequest` omgezet naar een `Author`?
13. `AuthorMapper` is een interface. Waar komt de implementatie vandaan? Zoek na het bouwen naar `AuthorMapperImpl` onder `target/generated-sources/annotations`.
14. Welke velden worden naar de entity overgenomen? Wat gebeurt er met `passwordConfirm`?
15. Waarom is er naast `CreateAuthorRequest` ook een `AuthorResponse`? Welke velden staan in de response en welke ontbreken?
16. Wat zou het risico zijn als de controller de volledige `Author`-entity rechtstreeks terugstuurt?

## 4. Spring, service en database

17. De controller maakt zelf geen `AuthorService` aan met `new`. Hoe krijgt hij toch een service? Onderzoek de constructor en de annotaties.
18. Welke taak heeft de controller en welke taak heeft de service? Wat levert die scheiding op?
19. Hoe kan `authorRepository.save(author)` werken terwijl `AuthorRepository` alleen een interface is?
20. Wat betekenen `@Entity`, `@Id` en `@GeneratedValue` op `Author`? Wanneer zie je tijdens het debuggen voor het eerst een ID?
21. Wat doet `@Transactional` bij `AuthorService.create`? Wat verwacht je dat er gebeurt als er binnen de transactie een fout optreedt?
22. Onderzoek wat er met het wachtwoord gebeurt voordat de auteur wordt opgeslagen. Is dat geschikt voor een echte applicatie? Onderbouw je antwoord met code.

## 5. De response en vervolgonderzoek

23. Waarom geeft de controller `201 Created` terug in plaats van `200 OK`? Wat staat er in de `Location`-header?
24. Gebruik die `Location` voor een GET-verzoek. Volg ook dit verzoek door de controller, service en repository.
25. Bekijk `AuthorControllerEndToEndTests`. Welke onderdelen worden daar samen getest? Bedenk een ontbrekende test voor een ongeldig verzoek.

**Op te leveren:** maak een eenvoudig stroomdiagram van `HTTP-verzoek → controller → mapper → service → repository → database → HTTP-response`. 

## Programmeeropdracht: auteur en berichten in één keer aanmaken

Voeg een nieuw endpoint toe waarmee een gebruiker met één HTTP-verzoek een auteur en zijn berichten aanmaakt: `POST /api/authors/withMessages`. Het bestaande endpoint voor het aanmaken van alleen een auteur blijft werken.

Gebruik bijvoorbeeld dit verzoek:

```json
{
  "firstname": "Ada",
  "lastname": "Lovelace",
  "password": "voorbeeld123",
  "passwordConfirm": "voorbeeld123",
  "messages": [
    { "text": "Mijn eerste bericht" },
    { "text": "Mijn tweede bericht" }
  ]
}
```

1. Maak een request-DTO voor de auteur en de berichten. Pas dezelfde validatieregels toe als bij het bestaande aanmaken van een auteur en een bericht. De berichtenlijst is verplicht, maar mag leeg zijn. Valideer ook ieder bericht in de lijst; een bericht bevat hier geen `authorId`, omdat de auteur nog wordt aangemaakt.
2. Voeg een methode toe aan `AuthorController` en een methode aan `AuthorService`. Controleer de wachtwoordbevestiging op dezelfde manier als bij het bestaande endpoint.
3. Sla de auteur en alle berichten op binnen **één transactie**. Koppel elk bericht aan de nieuwe auteur. Onderzoek welke kant van de JPA-relatie de koppeling beheert en of de huidige relatie automatisch berichten opslaat. Zorg dat bij een fout geen gedeeltelijk resultaat achterblijft.
4. Geef bij succes `201 Created` terug, met een `Location`-header naar `/api/authors/{id}` en een `AuthorWithMessagesResponse` met de aangemaakte auteur en berichtteksten. Geef geen wachtwoord terug.
5. Voeg het verzoek toe aan `src/test/AuthorController.http`. Controleer na het aanmaken ook via `GET /api/authors/includeMessages` of de auteur en berichten zijn opgeslagen.
6. Voeg tests toe voor een auteur met meerdere berichten en met een lege lijst. Test ook ongeldige berichttekst en verschillende wachtwoorden: de API moet een passende foutresponse geven en er mag niets worden opgeslagen. Test daarnaast dat de transactie terugrolt als het opslaan van een bericht mislukt.

**Op te leveren:** de aangepaste code, tests en het HTTP-verzoek. Licht kort toe hoe je de relatie en de transactie hebt ingericht.
