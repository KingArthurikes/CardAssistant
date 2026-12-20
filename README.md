# CardAssistant

Mobilna aplikacja do automatycznego sędziowania i analizy fizycznych rozgrywek karcianych
(Realizacja Projektu Informatycznego 2026/2027, Politechnika Gdańska, WETI).

[![CI](https://github.com/KingArthurikes/CardAssistant/actions/workflows/ci.yml/badge.svg)](https://github.com/KingArthurikes/CardAssistant/actions/workflows/ci.yml)
[![CodeQL](https://github.com/KingArthurikes/CardAssistant/actions/workflows/codeql.yml/badge.svg)](https://github.com/KingArthurikes/CardAssistant/actions/workflows/codeql.yml)

Telefon umieszczony nad stołem obserwuje blat przez kamerę. Serwis wizyjny rozpoznaje
zagrane karty, a deterministyczny silnik reguł ocenia poprawność ruchów, pilnuje kolejki
i prowadzi punktację. Aplikacja działa w trybie offline-first na Androidzie (min. SDK 29),
a opcjonalne konto w chmurze służy wyłącznie do archiwizacji partii.

## Struktura repozytorium

| Ścieżka | Zawartość |
| --- | --- |
| `android/` | Projekt Gradle (Kotlin): moduł `app` (Jetpack Compose) i `rules-engine` (Kotlin/JVM) |
| `android/rules-engine/` | Deterministyczny model partii i walidacja legalności ruchu (Makao) |
| `vision-service/` | Szkielet serwisu wizyjnego: Python 3.12, FastAPI, testy pytest, Docker |
| `.github/workflows/` | Pipeline CI (`ci.yml`), analiza bezpieczeństwa (CodeQL) i wydania (`release.yml`) |
| `.github/` | Szablony zgłoszeń i PR, `CODEOWNERS`, konfiguracja Dependabota |

## Szybki start

Wymagania: JDK 17, Android SDK 35, Python 3.12, Docker (opcjonalnie).

```bash
# Moduł reguł (testy i build)
cd android
./gradlew :rules-engine:test

# Serwis wizyjny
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
| Planowanie i wymagania | GitHub Projects / Issues, GitHub Projects – *CardAssistant – Product Backlog* |
| Kod i przegląd | Git, GitHub, Pull Requests, CODEOWNERS, wymagane checki statusu |
| Środowisko pracy | Android Studio, IntelliJ IDEA / VS Code, JDK 17, Python 3.12, Docker |
| Budowanie | Gradle (Kotlin DSL), Docker buildx |
| Testy i jakość | JUnit 4, Android Lint, pytest, Ruff |
| Bezpieczeństwo (DevSecOps) | GitHub Actions, CodeQL, Gitleaks, Trivy, Dependabot, branch protection |
| Wydanie | GitHub Releases, GHCR, Android APK (debug), tagi semver `v*.*.*` |
| Komunikacja i dokumentacja | Discord, Google Docs / Google Drive |

## Pipeline CI/CD

| Trigger | Workflow | Co się dzieje |
| --- | --- | --- |
| Pull Request do `main` | `ci.yml`, `codeql.yml` | Ruff + pytest, Gradle `test` + `assembleDebug` + `lintDebug`, Gitleaks, build obrazu + Trivy, analiza CodeQL (Kotlin/Java i Python) |
| Push do `main` | `ci.yml`, `codeql.yml` | jak wyżej + push obrazu do GHCR (`sha-<commit>`, `main`) |
| Tag `v*.*.*` | `release.yml` | budowa APK, publikacja obrazu z tagiem semver i `latest`, GitHub Release z artefaktem |
| Harmonogram (pon. 03:30 UTC) | `codeql.yml` | cykliczna analiza bezpieczeństwa kodu |

Sekrety nie są przechowywane w repozytorium — konfiguruje się je w ustawieniach GitHub
(Repository/Environment secrets) i udostępnia wyłącznie wybranym jobom. Szczegóły
polityki bezpieczeństwa opisuje [SECURITY.md](SECURITY.md), a zasady współpracy
[CONTRIBUTING.md](CONTRIBUTING.md).

## Licencja

Projekt studencki (RPI 2026/2027). Font Inter jest rozpowszechniany na licencji SIL Open Font License 1.1.
