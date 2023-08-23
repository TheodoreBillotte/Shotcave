# Documentation pour `mobs.yml`

> _Documentation générée à l'aide de [ChatGPT](https://chat.openai.com/), basée sur la version en anglais. A été vérifiée par un être humain, mais peut contenir des informations incorrectes._

Le fichier `mobs.yml` est utilisé dans le contexte d'un plugin Minecraft Roguelike pour définir différents types de mobs (entités) qui peuvent apparaître dans le jeu. Chaque mob a des attributs spécifiques tels que la santé, les dégâts, la vitesse et les objets lâchés en récompense. Cette documentation expliquera le format et les options disponibles dans le fichier `mobs.yml`.

## Table des matières
- [Documentation pour `mobs.yml`](#documentation-pour--mobsyml-)
  * [Table des matières](#table-des-mati-res)
  * [Structure Générale](#structure-g-n-rale)
    + [Exemple](#exemple)
  * [Attributs](#attributs)
  * [Équipement](#-quipement)
  * [Exemple :](#exemple--)

<small><i><a href='http://ecotrust-canada.github.io/markdown-toc/'>Table des matières générée avec markdown-toc</a></i></small>

## Structure Générale

Le fichier `mobs.yml` suit le format YAML. Chaque mob est défini sous un nom unique, et ses attributs sont spécifiés à l'aide de paires clé-valeur.

### Exemple

```yaml
NomDuMob:
  attribut1: valeur
  attribut2: valeur
  ...
```

## Attributs

Les attributs suivants peuvent être définis pour chaque mob :

1. `hp` : (Entier) Représente les points de vie du mob. Cela détermine la quantité de dégâts que le mob peut encaisser avant d'être vaincu.

2. `name` : (Chaîne de caractères) Définit le nom affiché du mob. Il apparaîtra au-dessus de la tête du mob en jeu.

3. `damage` : (Entier) Spécifie les dégâts infligés par le mob lorsqu'il attaque un joueur ou une autre entité.

4. `speed` : (Décimal) Détermine la vitesse de déplacement du mob. Des valeurs plus élevées rendent le mob plus rapide.

5. `xp` : (Entier) Représente la quantité de points d'expérience accordée au joueur lorsqu'il vainc ce mob.

6. `knockback` : (Décimal) Définit la résistance au recul du mob. Des valeurs plus basses rendent le mob plus difficile à repousser.

7. `entity-type` : (Chaîne de caractères) Spécifie le type d'entité Minecraft pour le mob. Cela détermine l'apparence et le comportement du mob.

8. `is-mean` : (Booléen) Indique si le mob est un ennemi (hostile) ou non. True signifie que c'est un ennemi, et False signifie qu'il n'est pas hostile.

9. `loot-id` : (Chaîne de caractères) Spécifie l'ID de la table de butin pour le mob, définie dans `loots.yml`. Cela définit les objets que le mob laisse tomber en mourant.

10. `mob-life-duration` : (Entier) Définit la durée de vie du mob en ticks (20 ticks = 1 seconde). Le mob disparaîtra après cette durée.

11. `enemy-class` : (Chaîne de caractères) Spécifie une classe d'ennemi personnalisée pour le mob. Cela peut être utilisé pour différencier des types d'ennemis spécifiques.

12. `death-spawn` : (Dictionnaire) Définit un autre mob qui apparaît à la mort du mob actuel. Utile pour créer des générateurs de monstres.

## Équipement

La section `equipment` permet aux mobs d'apparaître avec des objets spécifiques équipés. Elle contient différents emplacements pour les équipements tels que `main`, `offhand`, `helmet`, `chestplate`, `leggings` et `boots`. Chaque emplacement peut contenir un objet de types différents :

- `type: ITEM` : Représente un objet que le mob tiendra, comme une arme ou une torche.
  - `material` : (Chaîne de caractères) Spécifie le matériau de l'objet, par exemple "STONE_PICKAXE" ou "TORCH".

- `type: ARMOR` : Représente une pièce d'armure que le mob portera.
  - `armor-type` : (Chaîne de caractères) Spécifie le type d'armure, par exemple "MinerHead" ou "RookieBoots".

- `type: WEAPON` : Représente une arme que le mob utilisera en combat.
  - `weapon-type` : (Chaîne de caractères) Spécifie le type d'arme, par exemple "Knife".

Pour une liste complète de tous les types d'équipement, consultez la section "Entrées" dans [lootYml_fr.md](lootYml_fr.md).

## Exemple :

```yaml
NomDuMob:
  hp: 20
  name: "Mon Mob Personnalisé"
  damage: 5
  speed: 1.5
  xp: 15
  entity-type: ZOMBIE
  is-mean: true
  loot-id: ma-table-de-butin-personnalisee
  equipment:
    main:
      type: ITEM
      material: STONE_SWORD
    helmet:
      type: ARMOR
      armor-type: CustomHelmet
```

Dans cet exemple, un mob personnalisé nommé "Mon Mob Personnalisé" est défini. C'est un zombie hostile avec 20 points de vie, infligeant 5 dégâts, se déplaçant à une vitesse de 1.5, et laissant tomber 15 points d'expérience lorsqu'il est vaincu. Le mob est équipé d'une épée en pierre comme objet principal et d'un casque personnalisé comme armure.

Assurez-vous de suivre ce format lors de la création et de la personnalisation des mobs dans le fichier `mobs.yml` pour ajouter plus de diversité et de défi à votre expérience Minecraft Roguelike.