# Kit de distribution éthique (F-Droid, IzzyOnDroid, annuaires libres et soignants)

Ce document regroupe les fiches techniques prêtes à copier-coller pour référencer **Lunaison**, **Sommelle** et **Respire** (Pilmil Studio) dans les dépôts d'applications libres et auprès des réseaux de santé.

---

## 1. Métadonnées F-Droid (`fdroiddata`)

Les trois dépôts incluent déjà l'arborescence `fastlane/metadata/android/` (descriptions, titres, captures et notes de version), que F-Droid et IzzyOnDroid lisent automatiquement.

### `metadata/fr.lunaison.yml`

Mis à jour le 27 décembre 2026 pour la 1.12.0 (code 11200 d'après `fastlane/.../changelogs/11200.txt`). Non vérifié par un `fdroid build` : le sous-module `pilmil-core` et le module KMP doivent être testés avec `fdroid build` avant le dépôt de la demande, et la branche `fdroid/preparation` (`version.properties`, `dependenciesInfo`) n'est pas fusionnée ; si elle l'est, revoir le `sed` de `prebuild`, qui dépend des lignes `versionCode = System…` de `app/build.gradle.kts`.

```yaml
Categories:
  - Science & Education
  - Sports & Health
License: MPL-2.0
AuthorName: Pilmil Studio
AuthorEmail: contact@pilmil.org
WebSite: https://lunaison.pilmil.org/
SourceCode: https://github.com/Pilmil-Studio/lunaison
IssueTracker: https://github.com/Pilmil-Studio/lunaison/issues
Changelog: https://github.com/Pilmil-Studio/lunaison/releases

AutoName: Lunaison

RepoType: git
Repo: https://github.com/Pilmil-Studio/lunaison.git

Builds:
  - versionName: 1.12.0
    versionCode: 11200
    commit: v1.12.0
    subdir: app
    gradle:
      - yes
    prebuild: sed -i -e 's/versionCode = System.*/versionCode = 11200/' -e 's/versionName = System.*/versionName = "1.12.0"/' build.gradle.kts

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.12.0
CurrentVersionCode: 11200
```

### `metadata/fr.sommelle.yml`
```yaml
Categories:
  - Science & Education
  - Sports & Health
License: MPL-2.0
AuthorName: Pilmil Studio
AuthorEmail: contact@pilmil.org
WebSite: https://sommelle.pilmil.org/
SourceCode: https://github.com/Pilmil-Studio/sommelle
IssueTracker: https://github.com/Pilmil-Studio/sommelle/issues
Changelog: https://github.com/Pilmil-Studio/sommelle/releases

AutoName: Sommelle

RepoType: git
Repo: https://github.com/Pilmil-Studio/sommelle.git

Builds:
  - versionName: 1.2.0
    versionCode: 10200
    commit: v1.2.0
    subdir: app
    gradle:
      - yes
    prebuild: sed -i -e 's/versionCode = .*/versionCode = 10200/' -e 's/versionName = .*/versionName = "1.2.0"/' build.gradle.kts

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.2.0
CurrentVersionCode: 10200
```

### `metadata/fr.respire.app.yml`
```yaml
Categories:
  - Time
  - System
License: MPL-2.0
AuthorName: Pilmil Studio
AuthorEmail: contact@pilmil.org
WebSite: https://respire.pilmil.org/
SourceCode: https://github.com/Pilmil-Studio/respire
IssueTracker: https://github.com/Pilmil-Studio/respire/issues
Changelog: https://github.com/Pilmil-Studio/respire/releases

AutoName: Respire

RepoType: git
Repo: https://github.com/Pilmil-Studio/respire.git

Builds:
  - versionName: 4.3.0
    versionCode: 40300
    commit: v4.3.0
    subdir: app
    gradle:
      - yes
    prebuild: sed -i -e 's/versionCode = .*/versionCode = 40300/' -e 's/versionName = .*/versionName = "4.3.0"/' build.gradle.kts

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 4.3.0
CurrentVersionCode: 40300
```

---

## 2. Référencement rapide sur IzzyOnDroid et Obtainium

- **IzzyOnDroid** (dépôt F-Droid indexant directement les APK signés des GitHub Releases en 24–48 h) :
  - Ouvrir un ticket sur `https://gitlab.com/IzzyOnDroid/repo/-/issues` avec les 3 URL :
    - `https://github.com/Pilmil-Studio/lunaison`
    - `https://github.com/Pilmil-Studio/sommelle`
    - `https://github.com/Pilmil-Studio/respire`
  - Points forts vérifiés automatiquement par le scanner IzzyOnDroid : **0 bibliothèque propriétaire, 0 pisteur, 0 permission `INTERNET`, structure Fastlane complète**.
- **Obtainium** : les utilisateurs peuvent ajouter directement l'URL GitHub de chaque dépôt pour recevoir les mises à jour automatiques depuis les GitHub Releases.

---

## 3. Fiche de présentation pour les professionnels de santé

- **Lunaison** : page dédiée et imprimable sur `https://lunaison.pilmil.org/professionnels.html` (et `/en/professionals.html`).
- **Sommelle** : page dédiée et imprimable sur `https://sommelle.pilmil.org/professionnels.html` (et `/en/professionals.html`).
