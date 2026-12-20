# AGENTS.md

Mod Fabric pour Minecraft 26.4 (mappings Mojang, Java 25) qui ajoute des sirènes : elles charment les joueurs qui passent trop près et les emportent au fond de l'eau. Le comportement attendu est décrit dans le `README.md`.

## Commandes

```sh
./gradlew build               # compile ; le jar est dans build/libs/
./gradlew runClientGameTest   # test en jeu (environ une minute, ouvre une fenêtre) ; captures dans build/run/clientGameTest/screenshots/
MACHIASIRENE_GALERIE=1 ./gradlew runClientGameTest   # images de la page Modrinth et relevé des apparitions naturelles, sans le test
./gradlew runClient           # jeu avec le mod
java tools/Textures.java src/main/resources/assets/machiasirene docs   # régénère les textures et l'icône
```

## Architecture (`src/main/java/fr/machiasirene/`)

- `Machiasirene` / `MachiasireneClient` : enregistrement de l'entité, de l'œuf, du son, de l'apparition naturelle et du rendu.
- `Siren` : la créature. Nage, territoire, écart de 64 blocs entre sirènes, sauvegarde.
- `SirenSong` : les règles du chant (portée, délai, téléportation, répit).
- `RockArrow`, `RockArrowItem`, `RockArrowRenderer` : la flèche de roche, seule arme contre les sirènes.
- `MedallionItem` : le médaillon de respiration et ses charges.
- `SirenVariant` : les cinq apparences.
- `SirenModel`, `SirenRenderer`, `SirenRenderState` : le modèle, ses animations et le rendu.
- `src/gametest/` : les règles vérifiées avec un vrai joueur en solo.

## Conventions

- Commits au format Conventional Commits, en français.
- Code commenté en français : chaque classe et chaque méthode a sa description.
- Ne jamais versionner de fichier de Minecraft. Les textures et le chant sont générés par `tools/` : modifier le script, pas le résultat.
- Tout texte affiché en jeu passe par `en_us.json` et `fr_fr.json`.
- Un changement de comportement met à jour le README, `docs/modrinth.md` et le test.
- Les règles du chant sont celles choisies par l'autrice de l'idée : ne pas ajouter de protection contre les sirènes.
- Publier une version ou passer à une nouvelle version de Minecraft : suivre la section « Publier une version » de `CONTRIBUTING.md`.
- `main` est protégée : toute modification passe par une branche et une pull request, mergée en squash une fois la CI verte.
