# IDATT2506 Øving 1

Introduksjon og installasjon – Android + Kotlin.

## Innhold i dette prosjektet
- Enkel Android-app (Empty Activity) med en OptionsMenu som legger til to menyvalg (fornavn og etternavn) programmert direkte i Kotlin (ikke via XML).
- Logging av menyvalg til Logcat med ulike alvorlighetsgrader:
  - Fornavn -> `Log.w` (Warning)
  - Etternavn -> `Log.e` (Error)

## Hva du må gjøre før innlevering
1. Åpne `app/src/main/java/com/example/oving1/MainActivity.kt`.
2. Finn konstantene:
   ```kotlin
   private const val FIRST_NAME = "Fornavn"
   private const val LAST_NAME = "Etternavn"
   ```
3. Bytt ut verdiene med ditt faktiske fornavn og etternavn (uten spesialtegn om mulig).
4. Kjør appen på emulator eller fysisk enhet.
5. Åpne menyen (tre prikker / overflow-menu) og trykk på begge navnene.
6. Åpne Logcat og filtrer på taggen `IDATT2506` (evt. endre tag i koden og bruk den).
7. Ta skjermbilder som viser:
   - Appen med menyen åpen.
   - Logcat med begge logglinjene (Warning + Error) etter at du har trykket navnene.

## Kotlin Koans
Du skal også fullføre alle oppgavene på: https://play.kotlinlang.org/koans/overview

Ta et skjermbilde som tydelig viser at alle er grønne/ferdige.

Tips:
- Logg inn slik at fremdriften lagres.
- Bruk referanselenkene i oppgavene for å lære syntaks skikkelig.

## Teknisk forklaring av løsningen
I `MainActivity` overstyres to metoder:
- `onCreateOptionsMenu(menu: Menu)`: Legger inn to dynamiske menyvalg via `menu.add(...)`.
- `onOptionsItemSelected(item: MenuItem)`: Sjekker `item.title` og logger med riktig nivå.

Valgt implementasjon er helt i tråd med leksjonsnotatet som viser programmatisk opprettelse av meny.

## Hvordan filtrere i Logcat
1. Velg "Logcat" nederst i Android Studio.
2. Skriv inn taggen `IDATT2506` i søkefeltet / lag et filter.
3. Sett nivå til at minst `Warn` eller `Error` vises – men `Verbose` eller `Debug` viser alt.

Eksempel på forventet utskrift (etter begge klikk):
```
D/IDATT2506: Meny laget (options menu created)
W/IDATT2506: <FORNAVN> ble trykket
E/IDATT2506: <ETTERNAVN> ble trykket
```

## Bygge prosjektet via terminal
Fra prosjektroten (der `gradlew` ligger):
```bash
./gradlew clean :app:assembleDebug
```
APK finnes etterpå under:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Pakking for innlevering
Før du zippet prosjektet: Slett alle `build` kataloger (disse genereres automatisk):
```bash
find . -name build -type d -prune -exec rm -rf {} +
```
Deretter lag zip (macOS terminal):
```bash
cd ..
zip -r oving1-prosjekt.zip oving1 -x "*/build/*"
```
(Du kan også bare høyreklikke mappen etter at `build` er slettet.)

Lever:
- Skjermbilde: Fullførte Kotlin Koans.
- Skjermbilde(r): App + meny + Logcat med Warning og Error.
- Zip av prosjektet uten build-mapper.

## Mulige videre forbedringer (ikke nødvendig nå)
- Flytte menydefinisjon til `res/menu/` og inflatemeny via XML.
- En liten tekst i UI som oppdateres når man klikker et menyvalg.
- Egendefinert farge på toolbar og tema.

Lykke til!

