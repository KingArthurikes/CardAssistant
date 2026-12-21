# Polityka bezpieczeństwa

## Zgłaszanie podatności

Nie zgłaszaj podatności przez publiczne Issues. Napisz prywatnie do opiekuna repozytorium
(zespół CardAssistant) lub użyj funkcji **Report a vulnerability** w zakładce *Security*
repozytorium GitHub. Podaj opis, kroki odtworzenia i potencjalny wpływ. Odpowiedź
otrzymasz w ciągu 5 dni roboczych.

## Zasady DevSecOps w projekcie

- **Sekrety**: żadnych kluczy, tokenów ani haseł w kodzie, historii Gita ani logach.
  Sekrety runtime są przechowywane w GitHub Actions Secrets (repozytorium oraz środowiska
  `staging` / `production`) i wstrzykiwane wyłącznie do wybranych jobów.
- **Least privilege**: workflowy mają minimalne uprawnienia `permissions`; job publikujący
  obraz dostaje wyłącznie `contents: read` i `packages: write`, a wydanie `contents: write`.
- **Ochrona gałęzi**: `main` wymaga Pull Requesta, przeglądu, przejścia checków CI i CodeQL,
  historii liniowej oraz zakazu force-push i usuwania gałęzi.
- **Skanowanie**: każdy PR uruchamia Gitleaks (sekrety), Trivy (podatności zależności
  i konfiguracji), CodeQL (SAST dla Kotlin/Java i Python) oraz Dependabota (aktualizacje zależności).
- **Środowiska**: wdrożenie na `production` wymaga zatwierdzenia przez wskazanego opiekuna
  (required reviewers); `staging` służy do testów integracyjnych.
- **Prywatność produktu**: aplikacja nie będzie przechowywać ani przesyłać obrazu z kamery bez
  zgody użytkownika; logi nie mogą zawierać danych osobowych ani klatek z kamery.
- **Zależności**: wersje akcji GitHub Actions są aktualizowane przez Dependabota; zmiany
  w zależnościach przechodzą ten sam PR i te same checki co kod aplikacji.

## Zakres

Polityka obejmuje repozytorium `KingArthurikes/CardAssistant`, workflowy GitHub Actions
oraz szkielet usługi wizyjnej. Wykryte problemy zależności (Dependabot/CodeQL) są
priorytetyzowane: krytyczne i wysokie przed wydaniem, pozostałe w cyklu miesięcznym.
