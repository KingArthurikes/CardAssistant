# CardAssistant

Mobilna aplikacja do automatycznego sędziowania i analizy fizycznych rozgrywek karcianych
(Realizacja Projektu Informatycznego 2026/2027, Politechnika Gdańska, WETI).

[![CI](https://github.com/KingArthurikes/CardAssistant/actions/workflows/ci.yml/badge.svg)](https://github.com/KingArthurikes/CardAssistant/actions/workflows/ci.yml)
[![CodeQL](https://github.com/KingArthurikes/CardAssistant/actions/workflows/codeql.yml/badge.svg)](https://github.com/KingArthurikes/CardAssistant/actions/workflows/codeql.yml)

> **Stan repozytorium:** gotowe środowisko narzędziowe i pipeline CI/CD. Kod produktu
> (silnik reguł, wizja komputerowa, interfejs użytkownika) nie jest jeszcze implementowany —
> repozytorium zawiera wyłącznie rusztowanie techniczne: minimalną aplikację startową
> i endpoint `/health` szkieletu serwisu wizyjnego.

Docelowo telefon umieszczony nad stołem będzie obserwował blat przez kamerę, serwis
wizyjny rozpoznawał zagrane karty, a deterministyczny silnik reguł oceniał poprawność
ruchów, pilnował kolejki i prowadził punktację. Aplikacja jest projektowana jako
offline-first na Androidzie (min. SDK 29), a opcjonalne konto w chmurze posłuży wyłącznie
do archiwizacji partii.

## Struktura repozytorium

| Ścieżka | Zawartość |
| --- | --- |
| `android/` | Projekt Gradle (Kotlin): konfiguracja środowiska i moduł `app` z minimalnym ekranem startowym (Jetpack Compose) + test smoke |
| `vision-service/` | Szkielet serwisu wizyjnego: Python 3.12, FastAPI, endpoint `/health`, test smoke pytest, Dockerfile |
| `.github/workflows/` | Pipeline CI (`ci.yml`), analiza bezpieczeństwa (CodeQL) i wydania techniczne (`release.yml`) |
| `.github/` | Szablony zgłoszeń i PR, `CODEOWNERS`, konfiguracja Dependabota |

## Szybki start

Wymagania: JDK 17, Android SDK 35, Python 3.12, Docker (opcjonalnie).

```bash
# Aplikacja Android (test smoke, build APK, lint)
cd android
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug

# Szkielet serwisu wizyjnego
cd vision-service
python3 -m venv .venv
.venv/bin/pip install -r requirements-dev.txt
.venv/bin/ruff check .
.venv/bin/pytest -q

# Obraz kontenera
docker build -t ghcr.io/kingarthurikes/cardassistant-vision:local vision-service
```

## Środowisko narzędziowe i automatyzacje

| Etap | Narzędzia |
| --- | --- |
| Planowanie i wymagania | GitHub Projects / Issues – *CardAssistant – Product Backlog* |
| Kod i przegląd | Git, GitHub, Pull Requests, CODEOWNERS, wymagane checki statusu |
| Środowisko pracy | Android Studio, IntelliJ IDEA / VS Code, JDK 17, Python 3.12, Docker |
| Budowanie | Gradle (Kotlin DSL), Docker buildx |
| Testy i jakość | JUnit (test smoke), Android Lint, pytest (test smoke), Ruff |
| Bezpieczeństwo (DevSecOps) | GitHub Actions, CodeQL, Gitleaks, Trivy, Dependabot, branch protection |
| Wydanie | GitHub Releases, GHCR, Android APK (debug, szkielet), tagi semver `v*.*.*` |
| Komunikacja i dokumentacja | Discord, Google Docs / Google Drive |

## Pipeline CI/CD

| Trigger | Workflow | Co się dzieje |
| --- | --- | --- |
| Pull Request do `main` | `ci.yml`, `codeql.yml` | Ruff + pytest, Gradle test smoke + `assembleDebug` + `lintDebug`, Gitleaks, build obrazu + Trivy, analiza CodeQL (Kotlin/Java i Python) |
| Push do `main` | `ci.yml`, `codeql.yml` | jak wyżej + push obrazu do GHCR (`sha-<commit>`, `main`) |
| Tag `v*.*.*` | `release.yml` | budowa APK, publikacja obrazu z tagiem semver i `latest`, GitHub Release z artefaktem |
| Harmonogram (pon. 03:30 UTC) | `codeql.yml` | cykliczna analiza bezpieczeństwa kodu |

Sekrety nie są przechowywane w repozytorium — konfiguruje się je w ustawieniach GitHub
(Repository/Environment secrets) i udostępnia wyłącznie wybranym jobom. Szczegóły
polityki bezpieczeństwa opisuje [SECURITY.md](SECURITY.md), a zasady współpracy
[CONTRIBUTING.md](CONTRIBUTING.md).

## Licencja

Projekt studencki (RPI 2026/2027). Font Inter jest rozpowszechniany na licencji SIL Open Font License 1.1.
