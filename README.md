# ForgiumClaims v26.1.2

Plugin de claim "Ultra Opti" pour Minecraft Spigot 26.1.2 (Juin 2026).

## Fonctionnalités
- **Claim par Chunk :** Commande `/claim` pour protéger le terrain où vous vous trouvez.
- **Système de Dialog Natif :** Utilise les nouvelles fenêtres modales de Minecraft pour une interface moderne et fluide.
- **Performance Extrême :** 
  - Stockage SQLite asynchrone.
  - Indexation des chunks par bit-packing (lookup O(1)).
  - Cache mémoire thread-safe via `ConcurrentHashMap`.

## Commandes
- `/claim` : Ouvre le menu de claim ou affiche les infos du claim actuel via un Dialog.
- `/claim confirm` : Confirme le claim d'un chunk (utilisé par le bouton du Dialog).

## Permissions
- `forgiumclaims.admin` : Permission pour administrer les claims.

## Installation
1. Compilez le projet avec `mvn package`.
2. Placez le JAR dans votre dossier `plugins`.
3. Redémarrez le serveur.
