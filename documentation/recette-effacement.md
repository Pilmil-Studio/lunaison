# Effacer la bonne journée après une interruption

Sur une installation de test hors ligne, utiliser un profil fictif vide, hors démonstration. Ne conserver ni capture de données personnelles ni journal de saisie.

1. Depuis le calendrier, noter un flux léger le 1er janvier 2026 (A) et un flux moyen le 31 décembre 2025 (B). Enregistrer chaque journée.
2. Rouvrir A, passer à B avec la flèche précédente, corriger le flux de B et enregistrer. Fermer puis rouvrir l’application. Vérifier les deux jours et la correction.
3. Rouvrir A, passer à B et choisir « Effacer cette journée ». Vérifier que la question donne le 31 décembre 2025, année comprise. Annuler et vérifier que les deux entrées subsistent.
4. Répéter la demande sur B depuis A. Pendant la confirmation, provoquer une recréation de l’activité Android par rotation. Vérifier que l’activité a bien été recréée. Si seule une recomposition a eu lieu, le test de restauration reste à faire.
5. Après restauration de la saisie, attendre la fin du chargement. B doit rester sélectionné, sans confirmation ouverte. Revenir au calendrier et vérifier les deux entrées.
6. Refaire le trajet de A vers B, demander l’effacement et confirmer explicitement B. Après redémarrage, seul A doit rester noté, avec son flux initial.

Répéter en clair et en sombre, avec grande police et TalkBack. La date complète doit rester lisible et être annoncée avant validation. Les actions d’annulation et d’effacement doivent rester accessibles. Un changement de thème sans recréation peut conserver la question sur B, jamais la transférer sur A.
