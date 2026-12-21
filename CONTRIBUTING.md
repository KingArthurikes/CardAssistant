# Współpraca w projekcie CardAssistant

## Przepływ pracy

1. Pracę zaczynamy od elementu backlogu w GitHub Projects (np. `CA-42`) i zgłoszenia w Issues.
2. Tworzymy gałąź od `main` o nazwie `feat/CA-XX-krotki-opis`, `fix/CA-XX-...` lub `chore/...`.
3. Commity piszemy w konwencji [Conventional Commits](https://www.conventionalcommits.org/):
   `feat(rules): walidacja koloru karty`, `fix(vision): obsługa odwróconej karty`,
   `ci: dodanie skanowania Trivy`.
4. Otwieramy Pull Request na `main` i wypełniamy szablon (opis, powiązany element backlogu, lista kontrolna).
5. PR musi przejść wymagane checki (`CI`, `CodeQL`) oraz przegląd co najmniej jednej osoby
   z zespołu (CODEOWNERS). Gałąź `main` jest chroniona: brak bezpośredniego pusha,
   wymagana liniowa historia, wymagane rozwiązanie komentarzy.
6. Scalanie: **Squash and merge**. Po scaleniu usuwamy gałąź roboczą.

## Standardy kodu

- **Kotlin / Android**: oficjalny styl Kotlin (`kotlin.code.style=official`), 4 spacje.
  Kod logiki produktu będzie rozwijany w kolejnym etapie projektu.
- **Python**: PEP 8 + Ruff (linia do 100 znaków), testy `pytest`, kod bez sekretów.
- **YAML / Docker**: 2 spacje, przypięte wersje akcji GitHub Actions.
- Nie commitujemy plików `local.properties`, `*.keystore`, `.env` ani artefaktów buildów.

## Testy lokalne

```bash
# Kotlin / Android
cd android && ./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug

# Python
cd vision-service && python3 -m venv .venv
.venv/bin/pip install -r requirements-dev.txt
.venv/bin/ruff check . && .venv/bin/pytest -q
```

## Zgłaszanie błędów i pomysłów

Używamy szablonów w `.github/ISSUE_TEMPLATE/` oraz etykiet `type:*`, `priority:*`, `sp:*`
i pól projektu (`Status`, `Sprint`, `Epik`, `Priorytet`, `Story Points`).
Podatności bezpieczeństwa zgłaszamy zgodnie z [SECURITY.md](SECURITY.md), nie przez publiczne Issues.
