# Opdracht: auteurs met berichten ophalen

In deze opdracht volg je een verzoek door de applicatie: van de controller naar de database en weer terug.

## Voorbereiding

1. Start de applicatie in **debugmodus** met het `dev`-profiel. Volg hiervoor de README. Let op: dit profiel maakt het databaseschema bij het opstarten opnieuw aan.
2. Open `AuthorController` en zet een breakpoint op de eerste regel van `getAuthorsIncludeMessages()`.
3. Voer het verzoek **Get all authors including their messages** uit in `src/test/AuthorController.http`.

## Vragen

### Controller

1. Welke URL en HTTP-methode horen bij `getAuthorsIncludeMessages()`? Welke annotaties vertellen je dat?
2. Wat zit er in de variabele `authors` nadat `authorService.getAll()` is uitgevoerd? Bekijk de inhoud in de debugger.

### Service en repository

3. Gebruik **Step Into** om `getAll()` te volgen. Welke methode van de repository wordt aangeroepen?
4. Bekijk de query bij deze repositorymethode. Welke gegevens worden opgehaald?

### Response

5. Wat doet `authorMapper.toAuthorWithMessagesResponses(authors)`? Vergelijk in de debugger één `Author` met de bijbehorende `AuthorWithMessagesResponse`.
6. Bekijk de uiteindelijke JSON-response. Welke informatie over een auteur en een bericht zie je terug? Welke informatie uit `Author` zie je niet?

**Denkvraag:** vergelijk `getAuthorsIncludeMessages()` met `getAuthors()` in dezelfde controller. Wat valt je op aan hun implementatie en aan de responses?

**Resultaat:** teken met pijlen hoe het verzoek door de applicatie loopt, vanaf de controller tot en met de response. Schrijf bij elke stap de naam van de methode die je bent tegengekomen.
