# Plan de notoriété et d'adoption

Suite du point 5 de la [feuille de route](../ROADMAP.md) et du ticket [#71](https://github.com/Pilmil-Studio/lunaison/issues/71). Écrit le 27 décembre 2026.

Contrainte qui structure tout : une appli de santé intime ne se recommande que si elle inspire confiance. Pas de publicité, pas de traceur, pas de chiffre d'adoption sans source, pas de promesse médicale. La preuve (code ouvert, aucune permission Internet, sources citées) est l'argument ; le plan consiste à la mettre devant les bonnes personnes.

## Ce qui bloque aujourd'hui

1. **Pas encore installable simplement.** Le README indique « Google Play (bientôt) » et « App Store (bientôt) » ; l'installation passe par un test fermé ou un APK. Tant que ce n'est pas réglé, aucune communication ne convertit.
2. **Aucune mesure d'adoption** compatible avec l'absence de traceur. Les sources possibles sont externes à l'appli : consoles des boutiques, téléchargements GitHub, étoiles du dépôt, F-Droid.
3. **Diffusion absente des canaux de confiance** : annuaires de logiciels libres, communautés vie privée, professionnels de santé, associations.

## Phase 0 : être installable (préalable)

Actions qui exigent l'accord de Quentin (publication, compte de boutique) :

- Terminer la liste [Google Play](google-play-checklist.md) et passer en production.
- Déposer la demande F-Droid ou IzzyOnDroid avec le kit de [distribution éthique](distribution-ethique-et-fdroid.md).
- Publier sur l'App Store (voir [ios.md](ios.md)).
- Une fois ces liens actifs : remplacer « bientôt » dans les README et le site (`docs/`, six langues).

Critère de sortie : une personne trouve et installe Lunaison en moins de trois taps depuis le site, sans rejoindre de groupe de test.

## Phase 1 : socle de découvrabilité (dans le dépôt, sans publier)

- Fiches de boutique soignées dans les six langues (déjà en place dans `fastlane/metadata/android/`).
- Site : titres, descriptions, Open Graph et `hreflang` à vérifier sur chaque page (audit du 27 décembre 2026 : seule `references.html` manquait d'Open Graph, corrigé dans `scripts/site-sources.py` ; `galerie_anatomie.html` est en `noindex`) ; sitemap à tenir à jour ; une page par question qu'on tape dans un moteur de recherche (règles douloureuses, choc toxique, contraception d'urgence existent déjà).
- Page de présentation pour la presse et les relais : [kit de diffusion](kit-diffusion.md) (faits vérifiables, texte court et moyen, messages types, questions fréquentes ; visuels dans `docs/marketing/out/`).
- Un bouton « Recommander Lunaison » dans les Réglages, via le menu de partage système, qui envoie le lien du site. Aucun suivi, aucune permission. À spécifier avant de coder (arbitrage produit pour Quentin).

## Phase 2 : canaux de confiance (brouillons prêts, envoi par Quentin)

Par ordre de rapport probable entre effort et effet :

1. **Annuaires et listes de vie privée** : AlternativeTo, Privacy Guides (forum), listes « awesome » sur le suivi de cycle libre, F-Droid. Textes prêts dans le [kit](kit-diffusion.md).
2. **Communautés techniques** : Hacker News (Show HN), r/privacy, r/androidapps, r/degoogle, Mastodon. Point d'accroche honnête : « suivi de cycle sans permission Internet, code ouvert ».
3. **Professionnels de santé** : sages-femmes, médecins généralistes, gynécologues. Le rapport PDF et la page professionnels existent ; l'objectif est de recueillir des retours, pas de faire recommander. Aucune donnée individuelle ne circule.
4. **Associations** : endométriose, SOPK, santé sexuelle, éducation en santé. Proposer les guides sourcés comme ressource, indépendance éditoriale conservée.
5. **Presse spécialisée** : vie privée numérique et santé des femmes, avec le kit de presse.

Règles : une prise de contact = un message écrit pour la personne ; aucun envoi en masse ; aucune demande d'avis déguisée en avis spontané ; mention d'indépendance si un tiers relaie.

## Phase 3 : boucle de retours et rétention

- Les retours viennent des tickets GitHub et du courriel de contact. Les trier chaque semaine, répondre, publier les corrections dans les notes de version.
- Le meilleur argument de recommandation est une appli fiable : priorité aux P1 de la feuille de route (sauvegardes, recette sur appareil réel, parité iOS).
- Langues : le site et l'appli couvrent fr, en, de, es, pl, uk. Mesurer la couverture avec `scripts/couverture-langues.py` avant toute annonce dans un nouveau pays.

## Mesure sans traceur

| Indicateur | Source | Fréquence |
|---|---|---|
| Installations actives, évaluations | Play Console, App Store Connect | mensuelle |
| Téléchargements F-Droid / APK | statistiques F-Droid, API des releases GitHub | mensuelle |
| Intérêt public | étoiles et forks du dépôt | mensuelle |
| Qualité perçue | note des boutiques, tickets ouverts / fermés | mensuelle |

Reporter les valeurs avec leur date dans `ROADMAP.md`. Aucun objectif chiffré tant qu'une première mesure n'existe pas.

## Financement et transparence

Dons volontaires ou subventions, sans publicité ni partage de données (ROADMAP point 5). Expliquer publiquement qui finance la maintenance, la relecture médicale et les traductions.

## Ce qui reste à décider par Quentin

- Accord pour la production Google Play, la demande F-Droid et l'App Store.
- Comptes et voix de diffusion : qui poste, sous quel nom (studio ou personne).
- Bouton « Recommander Lunaison » : oui ou non.
- Budget éventuel (aucun par défaut).
