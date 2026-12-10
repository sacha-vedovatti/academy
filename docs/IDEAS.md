# Idées de fonctionnalités

Chaque idée correspond à un futur module dans `modules/`. Les tags indiquent où vit le code :
**[S]** serveur seul (marche pour tous les joueurs), **[C]** demande le mod côté client.

## Reprendre l'existant (v2.x) sur la nouvelle base

Ces modules existaient dans la v2 ; les réécrire sur `AcademyModule` + `PlayerDataStore` les rendra plus fiables
(événements Cobblemon typés au lieu de la réflexion, données sauvegardées par joueur).

- **Économie (PokéDollars)** [S] : gains sur capture, victoire, éclosion, pêche, minage ; `/money`, `/pay`, `/baltop`.
- **Quêtes** [S] : quotidiennes/hebdomadaires + quêtes « légendaires » ; GUI en coffre.
- **Capture Streak** [S] : enchaîner la même espèce augmente les chances de shiny / IV parfaits.
- **Mystery Boxes / Crates** [S] : clés gagnées en jouant, récompenses pondérées.
- **Shop** [S] : boutique en GUI coffre (Poké Balls, objets de soin, CT...).
- **Paliers Pokédex** [S] : récompenses à 10 / 50 / 100... espèces capturées.
- **MOTD dynamique** [S].

## Progression & engagement

- **Récompense de connexion quotidienne** [S] : série de jours consécutifs, récompense croissante (bonbons, balls, argent).
- **Badges d'arène & Ligue** [S] : PNJ champions (dresseurs Cobblemon) par type, badges stockés par joueur,
  accès à la Ligue après 8 badges, Hall of Fame affiché au spawn.
- **Classements** [S] : top captures, top shinies, Pokédex le plus complet, meilleur ELO de combat ; `/leaderboard`.
- **Titres / grades** [S] : « Chasseur de shiny », « Maître Pokédex »... affichés dans le chat et la tab list.
- **Succès (achievements)** [S] : premier shiny, premier légendaire, 100 éclosions...

## Événements serveur

- **Événements planifiés** [S] : heure de spawn boosté d'un type, « Safari » sur une zone, chasse aux shinies du week-end
  (multiplicateur de shiny rate temporaire), annoncés dans le chat.
- **Raids coopératifs** [S] : un Pokémon boss apparaît, plusieurs joueurs le combattent, récompenses partagées.
- **Tournois PvP** [S] : inscription, arbre éliminatoire, règles (niveau 50, pas de légendaires), récompenses.
- **Annonces de captures rares** [S] : déjà présent (module `capture_announcer`).

## Social & échanges

- **Hôtel des ventes (GTS)** [S] : mettre un Pokémon ou un objet en vente contre des PokéDollars.
- **Wonder Trade** [S] : déposer un Pokémon, en recevoir un au hasard parmi ceux des autres joueurs.
- **Classement / ELO PvP** [S] : `/battle ranked`, saisons avec récompenses.
- **Clans / guildes** [S] : base commune, classement de clan.

## Qualité de vie

- **`/pokeheal` avec cooldown**, **`/pc` à distance** (selon permissions) [S].
- **Pokédex de complétion** [S] : `/dex missing` liste les espèces manquantes et leurs biomes de spawn.
- **Notification de spawn rare** [S/C] : son + message quand un shiny/légendaire apparaît près du joueur.

## Fonctionnalités client (mod installé)

- **HUD** [C] : solde, série de connexion, quête active, événement en cours.
- **Écrans natifs** [C] : boutique, quêtes, GTS dans de vraies interfaces au lieu de coffres
  (fallback en coffre pour les joueurs sans le mod).
- **Carte des événements** [C] : waypoint vers un raid / une zone Safari.
- **Toasts** [C] : notification de succès, de quête terminée.

## Recommandation d'ordre

1. Économie (socle de presque tout le reste) → 2. Récompense quotidienne → 3. Quêtes
→ 4. Classements → 5. Badges & Ligue → 6. GTS / Wonder Trade → 7. Événements & raids → 8. HUD client.
