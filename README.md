# [guessword]

Ein tägliches Wortratespiel auf Deutsch, gebaut mit Spring Boot. Jeden Tag gibt es ein neues Fünf-Buchstaben-Wort, das in sechs Versuchen erraten werden muss. Vergangene Tage lassen sich über ein Archiv nachspielen.

Das Projekt ist ein Übungsprojekt und vom Spiel *Wordle* inspiriert. Es steht in keiner Verbindung zur New York Times.

![Screenshot](s.png)

## Funktionen

- Tageswort, das jeden Tag um Mitternacht (Europe/Berlin) festgelegt wird
- Archiv: vergangene Tage können nachgespielt werden
- Auswertung der Tipps auf dem Server. Das Lösungswort verlässt den Server nie, der Browser bekommt nur die Bewertung der Buchstaben
- Richtige Behandlung doppelter Buchstaben (zum Beispiel Lösung `ABBEY`, Tipp `BOBBY`)
- Nur Wörter aus einer Wortliste sind als Tipp erlaubt
- Deutsche Besonderheiten: Umlaute als eigene Buchstaben, Normalisierung der Eingaben (Großbuchstaben, Unicode)

## Technik

- Java 21
- Spring Boot 4 (Web MVC, Validation, Thymeleaf)
- Spring Data JPA mit H2 (Dateidatenbank)
- Flyway für das Datenbankschema und die Wortlisten
- JUnit 5 und AssertJ für Tests
- Frontend mit HTML, CSS und JavaScript ohne Framework

## Starten

Voraussetzung ist ein installiertes JDK 21 (JAVA_HOME zeigt auf JDK 21).


```
./mvnw spring-boot:run
```

Unter Windows in PowerShell:

```
.\mvnw.cmd spring-boot:run
```

Danach ist die Seite unter `http://localhost:8080` auffindbar. Die Datenbank liegt als Datei im Ordner `data` und wird beim ersten Start von Flyway angelegt und befüllt. Die H2-Konsole ist unter `http://localhost:8080/h2-console` erreichbar (JDBC-URL siehe `application.properties`).

Tests ausführen:

```
./mvnw test
```

## Aufbau

```
src/main/java/.../
├── web/           Controller und Fehlerbehandlung (HTTP-Schicht)
├── dto/           Datenformate der API (Request, Response)
├── exceptions/    Eigene Exceptions für Fehlerfälle   
├── service/       Spiellogik: Tageswort, Tipp-Auswertung, Normalisierung
└── persistence/   Entities und Repositories (Datenbank)

src/main/resources/
├── db/migration/  Flyway-Migrationen (Schema und Wortlisten)
├── templates/     Thymeleaf-Seite (index)
└── static/        CSS und JavaScript
```

## API

| Methode | Pfad | Beschreibung |
|---|---|---|
| POST | `/api/games/{date}/guess` | Tipp für einen Tag abgeben, Antwort ist die Bewertung der fünf Buchstaben |
| GET | `/api/archive` | Liste der Tage, die gespielt werden können |

Beispiel:

```
POST /api/games/2026-12-01/guess
{"word": "MUSIK"}

200 OK
{"letters": ["CORRECT", "ABSENT", "PRESENT", "ABSENT", "ABSENT"], "solved": false}
```

Mögliche Zustände eines Buchstabens: `CORRECT` (im Wort, an richtiger Stelle), `PRESENT` (im Wort, aber an anderer Stelle), `ABSENT` (nicht im Wort).

## Entscheidungen

- **Auswertung auf dem Server.** Würde der Browser das Lösungswort kennen, könnte man es im Quelltext nachlesen.
- **Zwei Wortlisten.** Als Tipp ist jedes Wort aus der Liste der gültigen Wörter erlaubt, als Lösung kommen nur die Wörter aus einer kleineren, bekannteren Auswahl in Frage.
- **Flyway statt automatischer Schema-Erzeugung.** Das Schema liegt als versionierte SQL-Dateien im Projekt, Hibernate prüft es nur (`ddl-auto=validate`). Regeln wie `UNIQUE` und `CHECK` sichern in der Datenbank ab, dass ein Wort nur einmal vorkommt und ein Tag nur ein Tageswort hat.
- **Neue Wörter nur für den heutigen Tag.** Für vergangene Tage ohne Wort wird keines nachträglich vergeben, damit sich das Archiv nicht verändert und niemand mit erfundenen Daten Wörter verbrauchen kann.
- **Normalisierung.** Eingaben werden in Großbuchstaben und in eine einheitliche Unicode-Form (NFC) gebracht, damit zum Beispiel ein zusammengesetztes `Ä` richtig verglichen wird. Der Buchstabe `ß` in Wörtern wird vorab durch `ẞ` ersetzt, um die Länge des Wortes zu erhalten, da in bestimmten Formaten  `ß` als Großbuchstabe zu `SS` wird.

## Wortlisten

Die Liste der erlaubten Tipps basiert auf [enz/german-wordlist](https://github.com/enz/german-wordlist) und steht unter der Lizenz CC0 1.0. Sie wurde für dieses Projekt bearbeitet:

- in Großbuchstaben umgewandelt (Unicode-Normalisierung NFC)
- nur Wörter mit genau fünf Buchstaben aus A–Z, Ä, Ö, Ü behalten (Wörter mit Akzenten wie `É` entfallen)
- Doppelte entfernt

Die Liste der Lösungswörter ist eine kleine, separate, von Hand gewählte Beispielauswahl.