# Opdracht: de architectuur verkennen

In deze opdracht ontdek je hoe de applicatie is opgebouwd en hoe de architectuurdiagrammen samenhangen met de Java-code.

## Voorbereiding

1. Open `docs/architecture/workspace.dsl` en bekijk de inhoud kort. Dit bestand beschrijft de architectuur met Structurizr DSL.
2. Open de [Structurizr Playground](https://playground.structurizr.com/) en plak de volledige inhoud van `workspace.dsl` daarin. 
Bekijk de diagrammen `SystemContext`, `Containers`, `Components` en `CreateMessage`. In de README staat ook hoe je de diagrammen lokaal kunt bekijken.
Mijn ervaring: de lokale weergaven m.b.v. van een IntelliJ plugin is niet zo goed als de [Structurizr Playground](https://playground.structurizr.com/). 

Voor deze opdracht hoef je de applicatie niet te starten.

## Vragen

### Het systeem en zijn omgeving

1. Bekijk `SystemContext`. Wie gebruikt het systeem en waarvoor?
2. Bekijk `Containers`. Uit welke twee onderdelen bestaat het systeem en hoe communiceren die met elkaar? Een *container* in een C4-diagram is een zelfstandig onderdeel van een systeem; dat hoeft geen Docker-container te zijn.

### Binnen de applicatie

3. Bekijk `Components`. Zoek `AuthorController`, `AuthorService` en `AuthorRepository` op in het diagram en in de Java-code. Welke taak heeft elk van deze onderdelen?
4. Welke component verzorgt volgens het diagram de omzetting van auteurgegevens? Zoek de bijbehorende interface in de code.
5. Wat doet `DataSeeder` volgens het diagram en wanneer is deze actief?

### Een verzoek volgen

6. Bekijk `CreateMessage`. Welke stappen worden uitgevoerd om een bericht aan te maken? Waarom wordt eerst een auteur opgezocht?
7. Zoek in de code de methode in `MessageController` en de methode in `MessageService` die bij deze stappen horen. Komt de volgorde in de code overeen met het diagram?
8. Vergelijk `CreateMessage` met `Components`. Wat laat het dynamische diagram zien dat je minder duidelijk ziet in het componentdiagram?

**Resultaat:** maak zelf een eenvoudig diagram voor het ophalen van auteurs met hun berichten. Begin bij de API-gebruiker en teken de belangrijkste stappen tot aan de database en terug. Gebruik de opdracht [Auteurs met berichten ophalen](3%20-%20auteurs-met-berichten-ophalen.md), het architectuurmodel en de code als hulpmiddelen.
