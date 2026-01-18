# Radar Object Tracking Lab - Wersja Zoptymalizowana

## Funkcjonalności:
- **Optymalizacja zasobów**: Zmniejszona rozdzielczość przetwarzania wewnętrznego (600x400) przy zachowaniu czytelnej wizualizacji (skalowanie 2x).
- **Panel Logów**: Dodano obszar tekstowy w dolnej części okna, który wyświetla:
    - Aktualny próg binaryzacji wyznaczony metodą Otsu.
    - Liczbę wykrytych obiektów (blobów).
    - Informacje o tworzeniu i usuwaniu ścieżek (tracks).
- **Wydajność**: Ograniczenie pętli renderowania do ~30 FPS, co znacząco zmniejsza użycie procesora.
- **Interfejs**: Dodano legendę kolorów oraz panel boczny statusu.

## Jak rozumieć symulację:
1. **Zielone punkty**: To surowy sygnał z radaru (wraz z szumem). Im jaśniejszy zielony, tym silniejsze echo.
2. **Żółte okręgi**: To wynik działania algorytmu CCL. Pokazują one, gdzie system "widzi" potencjalny obiekt po odfiltrowaniu szumu.
3. **Czerwone okręgi**: To aktywne ścieżki (Tracks). System nie tylko widzi obiekt, ale "pamięta" go i przewiduje jego ruch.
4. **Błękitne linie**: Historia ruchu danego obiektu.
5. **ID**: Unikalny identyfikator przypisany do obiektu. Jeśli obiekt zniknie i pojawi się ponownie, może otrzymać nowe ID.

## Jak uruchomić
1. Otwórz folder `tracking_lab` w IntelliJ IDEA.
2. Uruchom klasę `com.trackinglab.Main`.
3. Obserwuj panel logów na dole, aby zobaczyć jak algorytmy podejmują decyzje w czasie rzeczywistym.
