# Opdracht: auteurs met berichten ophalen

In deze opdracht volg je een verzoek door de applicatie: van de controller naar de database en weer terug.

## Voorbereiding

1. Start de applicatie in **debugmodus** met het `dev`-profiel. Volg hiervoor de README. Let op: dit profiel maakt het databaseschema bij het opstarten opnieuw aan.
2. Open `AuthorController` en zet een breakpoint op de eerste regel van `getAuthorsIncludeMessages()`.
3. Voer het verzoek **Get all authors including their messages** uit in `src/test/AuthorController.http`.

## Vragen

### Controller

1. Welke URL en HTTP-methode horen bij `getAuthorsIncludeMessages()`? Welke annotaties vertellen je dat?
2. Wat geeft `authorService.getAll()` terug aan de controller? Bekijk de inhoud in de debugger.

### Service en repository

3. Gebruik **Step Into** om `getAll()` te volgen. Welke methode van de repository wordt aangeroepen?
4. Bekijk de query bij deze repositorymethode. Welke gegevens worden opgehaald?

### Response

5. In `AuthorService.getAll()` wordt `authorMapper.toAuthorWithMessagesResponses(...)` aangeroepen. Wat doet deze methode? Vergelijk in de debugger één `Author` uit de repository met de bijbehorende `AuthorWithMessagesResponse`.
6. Bekijk de uiteindelijke JSON-response. Welke informatie over een auteur en een bericht zie je terug? Welke informatie uit `Author` zie je niet?

**Denkvraag:** vergelijk `getAuthorsIncludeMessages()` met `getAuthors()` in dezelfde controller. Wat valt je op aan hun implementatie en aan de responses?

**Resultaat:** teken met pijlen hoe het verzoek door de applicatie loopt, vanaf de controller tot en met de response. Schrijf bij elke stap de naam van de methode die je bent tegengekomen.

## Programmeeropdracht: één auteur met berichten ophalen

Voeg een endpoint toe om één auteur inclusief berichten op te halen: `GET /api/authors/{id}/includeMessages`.

1. Voeg een methode toe aan `AuthorController` en laat deze het verzoek doorgeven aan `AuthorService`.
2. Haal de auteur met het opgegeven ID **inclusief berichten** op via `AuthorRepository`. Bekijk de bestaande query met `LEFT JOIN FETCH` en zorg dat ook een auteur zonder berichten gevonden wordt.
3. Geef bij succes HTTP-status `200 OK` en een `AuthorWithMessagesResponse` terug. Gebruik `AuthorMapper`: de response bevat het ID, de naam en de berichtteksten, maar geen wachtwoord. Een auteur zonder berichten heeft een lege lijst.
4. Geef voor een onbekend ID een `404 Not Found` met de bestaande foutafhandeling. Laat de bestaande endpoints ongewijzigd.
5. Voeg het verzoek toe aan `src/test/AuthorController.http`. Maak tests voor een auteur met berichten, een auteur zonder berichten en een onbekend ID.

**Op te leveren:** de aangepaste code, tests en het HTTP-verzoek. Beschrijf kort hoe het nieuwe verzoek door de lagen loopt.
