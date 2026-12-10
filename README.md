# KTS Academy

Mod Fabric (serveur + client optionnel) qui ajoute des fonctionnalités au serveur **Cobblemon Academy**.

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| Fabric Loader | 0.17.2 |
| Cobblemon | 1.7.3 (doit correspondre à celle du modpack) |
| Java | 21 |

Toutes les versions sont dans [`gradle.properties`](gradle.properties).

## Côté serveur / côté client

- **Serveur** : obligatoire. Toute la logique de jeu (modules, commandes, données) tourne ici.
- **Client** : optionnel. Un joueur sans le mod peut se connecter normalement. Avec le mod, il reçoit
  en plus les fonctionnalités visuelles (HUD, écrans...). Le serveur sait quels joueurs l'ont via
  `AcademyNetworking.hasMod(player)`.

## Commandes

```bash
./gradlew build        # jar dans build/libs/
./gradlew runServer    # serveur de dev dans run/server (accepter l'EULA dans run/server/eula.txt)
./gradlew runClient    # client de dev dans run/client
./scripts/deploy.sh /chemin/vers/serveur   # copie le jar dans <serveur>/mods/
```

En jeu : `/academy` (version), `/academy modules` et `/academy reload` (admin, niveau op 3).

## Architecture

```
src/
├── main/                         # Code commun : chargé sur le serveur ET le client
│   ├── java/com/siickzz/ktsacademy/
│   │   ├── KTSAcademy.java       # Point d'entrée : enregistre les modules
│   │   ├── core/                 # Le socle, sans gameplay
│   │   │   ├── command/          # /academy
│   │   │   ├── config/           # ConfigManager (JSON) + AcademyConfig (academy.json)
│   │   │   ├── data/             # PlayerDataStore : données par joueur dans le monde
│   │   │   ├── module/           # AcademyModule + ModuleManager
│   │   │   └── network/          # Enregistrement des paquets + handshake serveur
│   │   ├── network/payload/      # Définition des paquets (partagés client/serveur)
│   │   ├── modules/              # Une fonctionnalité = un package
│   │   │   └── announcer/        # Exemple : annonce des captures rares
│   │   ├── mixin/                # Mixins communs (dernier recours)
│   │   └── util/                 # Messages, Permissions
│   └── resources/
│       ├── fabric.mod.json
│       ├── ktsacademy.mixins.json
│       └── assets/ktsacademy/    # icône, lang
└── client/                       # Code client uniquement (jamais chargé par le serveur)
    ├── java/com/siickzz/ktsacademy/client/
    │   ├── KTSAcademyClient.java # Point d'entrée client
    │   ├── ClientSession.java    # Est-on connecté à un serveur Academy ?
    │   ├── network/              # Réception des paquets serveur
    │   └── mixin/
    └── resources/ktsacademy.client.mixins.json
```

Le code de `src/client` peut utiliser `src/main`, mais pas l'inverse : Gradle refuse de compiler
si le serveur référence une classe client, ce qui évite les crashs du serveur dédié.

### Fichiers générés sur le serveur

```
config/ktsacademy/
├── academy.json                  # préfixe, debug, activation des modules
└── capture_announcer.json        # une config par module
world/ktsacademy/<store>/<uuid>.json   # données joueurs (PlayerDataStore)
```

## Ajouter un module

1. Créer un package `modules/<nom>/`.
2. Créer la config (classe avec des champs publics et leurs valeurs par défaut) :
   ```java
   public final class DailyRewardConfig {
       public int coins = 100;
   }
   ```
3. Créer le module :
   ```java
   public final class DailyRewardModule implements AcademyModule {
       private DailyRewardConfig config;
       private PlayerDataStore<DailyRewardData> data;

       @Override public String id() { return "daily_reward"; }

       @Override public void initialize() {
           config = ConfigManager.load("daily_reward.json", DailyRewardConfig.class, DailyRewardConfig::new);
           data = new PlayerDataStore<>("daily_reward", DailyRewardData.class, DailyRewardData::new);
       }

       @Override public void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess access, CommandManager.RegistrationEnvironment env) {
           dispatcher.register(CommandManager.literal("daily").executes(ctx -> { /* ... */ return 1; }));
       }

       @Override public void reload(MinecraftServer server) {
           config = ConfigManager.load("daily_reward.json", DailyRewardConfig.class, DailyRewardConfig::new);
       }
   }
   ```
4. L'enregistrer dans `KTSAcademy#onInitialize` : `modules.register(new DailyRewardModule());`

Le module apparaît alors dans `academy.json` et peut être désactivé (`false`) sans recompiler.

### Écouter un événement Cobblemon

Les événements Cobblemon sont en Kotlin : depuis Java, le handler doit renvoyer `Unit.INSTANCE`.

```java
CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, event -> {
    // event.getPlayer(), event.getPokemon()
    return Unit.INSTANCE;
});
```

### Ajouter un paquet réseau

1. Créer un `record` dans `network/payload/` (voir `ServerHelloPayload`).
2. L'enregistrer dans `AcademyNetworking#registerCommon` (`playS2C()` ou `playC2S()`).
3. Le recevoir côté client dans `client/network/ClientNetworking` (ou côté serveur dans `AcademyNetworking`).
4. Avant d'envoyer à un joueur, vérifier `ServerPlayNetworking.canSend(player, Payload.ID)`.

## Idées de fonctionnalités

Voir [docs/IDEAS.md](docs/IDEAS.md).

## Licence

CC0-1.0, voir [LICENSE](LICENSE).
