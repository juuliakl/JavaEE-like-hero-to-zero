# Like Hero To Zero

Webanwendung zur Anzeige weltweiter CO₂-Emissionsdaten, entwickelt im Rahmen einer Fallstudie. Die öffentliche Übersicht ist ohne Anmeldung erreichbar. Angemeldete Wissenschaftler können Emissionswerte erfassen und bearbeiten.

## Technologie-Stack

- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- HTML & CSS
- Apache Commons CSV

## Voraussetzungen

- Java 21
- Laufender MySQL-Server auf `localhost:3306`
- Datenbank `co2_emissions` mit dem Benutzer `likehero_app`

Die Datenbank muss vor dem ersten Start eingerichtet sein. Die Tabellen werden beim Start automatisch angelegt und die mitgelieferten World-Bank-Daten importiert.

## Anwendung starten

Das Maven-Projekt liegt im Unterordner `like-hero-to-zero`.

Im PowerShell-Terminal vom obersten Repository-Ordner aus folgende Befehle ausführen:

```powershell
cd .\like-hero-to-zero

$env:DB_PASSWORD = 'DEIN_MYSQL_PASSWORT'
$env:ADMIN_PASSWORD = 'DEIN_ADMIN_PASSWORT'
$env:RESEARCHER_PASSWORD = 'DEIN_RESEARCHER_PASSWORT'

.\mvnw.cmd spring-boot:run
```

Die Passwort-Platzhalter durch eigene Werte ersetzen. `DB_PASSWORD` muss dem Passwort des MySQL-Benutzers `likehero_app` entsprechen.

Anschließend im Browser öffnen:

http://localhost:8080

Mit `Strg + C` wird der Server beendet.

## Anmeldung

- Benutzername `researcher`: Emissionswerte erfassen und bearbeiten
- Benutzername `admin`: zusätzlich Emissionswerte löschen

Die Passwörter entsprechen den beim Start gesetzten Umgebungsvariablen.