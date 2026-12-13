# Zbiórki

Aplikacja na Androida (Kotlin, Jetpack Compose, Material 3 Expressive) do prowadzenia list zbiórek:
imię i nazwisko, numerek, ile zapłacił(a), suma na dole i porównanie z celem.

## Jak uruchomić
1. Zainstaluj Android Studio (najnowsze, np. Narwhal lub nowsze).
2. File → Open → wybierz ten folder (`Zbiorki`) i poczekaj na synchronizację Gradle.
3. Podłącz telefon (Android 8.0+) albo uruchom emulator i kliknij Run.
4. Apkę do instalacji zbudujesz przez Build → Build Bundle(s) / APK(s) → Build APK(s).

## Co jest w środku
- Strona główna: karty list w karuzeli (przesuwane palcem), na każdej cel, do czego i postęp.
- Lista: wpisy z numerkami nadawanymi automatycznie, dodawanie/edycja/usuwanie dotknięciem.
- Dolny pasek: suma, cel i „Brakuje …” / „Cel osiągnięty” / „Nadwyżka …”.
- Drukowanie: ikona drukarki na liście (systemowe okno, można też zapisać jako PDF).
- Dynamic Color (kolory z tapety, Android 12+), czerwone kolory awaryjne na starszych telefonach.
- Ikona adaptacyjna z warstwą monochromatyczną: w ustawieniach launchera włącz „Ikony tematyczne”,
  a ikona przyjmie kolor z tapety.
- Dane zapisują się na telefonie w pliku `zbiorki.json`.

Oryginalna ikona 512×512 do sklepu Play jest w `docs/ikona-512.png`.
