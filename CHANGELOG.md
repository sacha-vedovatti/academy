# Changelog

## 3.0.0 - unreleased

Réécriture complète du mod sur une nouvelle architecture.

### Ajouté
- Système de modules activables dans `config/ktsacademy/academy.json`.
- Configs JSON par module (`ConfigManager`) et données joueurs sauvegardées dans le monde (`PlayerDataStore`).
- Mod client optionnel avec handshake réseau (le serveur sait quels joueurs ont le mod).
- Commande `/academy` (`version`, `modules`, `reload`).
- Module `capture_announcer` : annonce les captures shiny, légendaires, fabuleuses et Ultra-Chimères.

### Retiré
- Les fonctionnalités de la v2 (économie, quêtes, shop, crates, capture streak...) seront réintégrées
  une par une sous forme de modules.
