# Documentation Minecraft Roguelike: Fichier `loot.yml`

> _(Traduction de la version anglaise à l'aide de [ChatGPT](https://chat.openai.com/), peut contenir des erreurs.)_

Le fichier `loot.yml` stocke les tables de butin pour générer des objets et des récompenses aléatoires dans un jeu. La structure se compose de différentes tables de butin, chacune contenant des entrées avec des types et des probabilités spécifiques.

## Table des matières
- [Documentation Minecraft Roguelike: Fichier `loot.yml`](#documentation-minecraft-roguelike--fichier-lootyml)
    * [Structure des tables de butin](#structure-des-tables-de-butin)
    * [Type de randomisation](#type-de-randomisation)
        + [Type "Drop"](#type-drop)
        + [Type "Weighted"](#type-weighted)
    * [Entrées](#entrées)
        + [Entrée vide](#entrée-vide)
        + [Entrée d'objet](#entrée-dobjet)
        + [Entrée d'arme](#entrée-darme)
        + [Entrée de collectible (munitions / santé)](#entrée-de-collectible-munitions--santé)
        + [Entrée de table de butin](#entrée-de-table-de-butin)
    * [Exemple](#exemple)

<small><i><a href='http://ecotrust-canada.github.io/markdown-toc/'>Table des matières générée avec markdown-toc</a></i></small>

## Structure des tables de butin

Chaque table de butin a la structure suivante :

```yaml
nom-table-de-butin:
  random-type: TYPE_RANDOM
  entries:
    identifiant_entree:
      type: TYPE_OBJET
      probability/weight: VALEUR
      propriétés...
    ...
```

- `nom-table-de-butin` : Un nom unique pour la table de butin.
- `random-type` : Le type de méthode de randomisation utilisée pour sélectionner les entrées. Soit `DROP` (chute), soit `WEIGHTED` (pondéré). Par défaut, c'est `DROP`.
- `entries` : Une collection d'entrées dans la table de butin.

## Type de randomisation

### Type "Drop"
```yaml
nom-table-de-butin:
  random-type: "DROP"
  entries:
    identifiant_entree:
      type: TYPE_BUTIN
      probability: VALEUR
      propriétés...
    ...
```
Le type de randomisation "DROP" est basé sur des probabilités de chute. Chaque entrée a une chance d'être sélectionnée individuellement. Cela signifie que plusieurs entrées, ou aucune, peuvent être sélectionnées.
Chaque entrée doit avoir une propriété `probability` qui par défaut est à 0,0. Ce sont des nombres décimaux de 0,0 à 100,0.

### Type "Weighted"

```yaml
nom-table-de-butin:
  random-type: "WEIGHTED"
  quantity: QUANTITÉ
  entries:
    identifiant_entree:
      type: TYPE_BUTIN
      weight: VALEUR
      propriétés...
```

Le type de randomisation "WEIGHTED" sélectionne des objets dans la table de butin en fonction de poids spécifiés. Des poids plus élevés signifient des chances plus élevées d'être sélectionné pour l'entrée.
Chaque entrée doit avoir une propriété `weight` qui par défaut est à 0. Ce sont des nombres entiers positifs. La probabilité qu'une entrée soit choisie est de `poids / sommeDeTousLesPoids`.

- `quantity` : détermine le nombre total d'objets à choisir dans la table de butin. Par défaut, c'est 1.

## Entrées

Chaque entrée dans une table de butin a la structure suivante :

```yaml
identifiant_entree:
  type: TYPE_BUTIN
  probability/weight: VALEUR
  propriétés...
```

- `identifiant_entree` : Un identifiant unique pour l'entrée dans la table de butin.
- `type` : Le type de l'entrée, qui peut être : `EMPTY` (vide), `ITEM` (objet), `WEAPON` (arme), `AMMO` (munitions), `HEALTH` (santé) ou `LOOT_TABLE` (table de butin).
- `probability/weight` :
    - `probability` : Utilisé si `random-type` est `DROP`. La probabilité que cette table de butin soit sélectionnée comme chute (plage : 0,0 à 100,0). Par défaut, c'est 0,0.
    - `weight` : Utilisé si `random-type` est `WEIGHTED`. La probabilité relative qu'une entrée soit sélectionnée de manière aléatoire, avec des poids plus élevés augmentant ses chances d'être choisie dans la table de butin. Par défaut, c'est 0.
- `propriétés` : Propriétés spécifiques liées au type d'entrée.

### Entrée vide
Décrit une entrée qui ne fait rien tomber.
```yaml
type: "EMPTY"
probability/weight: VALEUR
``` 

### Entrée d'objet
Décrit une entrée pour un objet lâché sans propriétés particulières.

```yaml
type: "ITEM"
item-type: NOM_OBJET
probability/weight: VALEUR
amount: [QUANTITÉ_MIN, QUANTITÉ_MAX]
```

- `probability/weight` : La valeur utilisée pour déterminer la probabilité que l'entrée soit sélectionnée. Voir ci-dessus pour plus de détails.
- `amount` : La plage de la quantité de l'objet pouvant être obtenue, sélectionnée à l'aide d'une probabilité uniforme. Par défaut, c'est `[1, 1]`.

### Entrée d'arme

Décrit une entrée pour une arme, telle qu'un pistolet.

```yaml
type: "WEAPON"
weapon-type: NOM_ARMED
probability/weight: VALEUR
amount: [QUANTITÉ_MIN, QUANTITÉ_MAX]
```
- `weapon-type` : Le type d'arme à inclure dans le butin, tel que `Pistol`, `Shotgun`, `Sniper` ou `Knife`.
- `probability/weight` : La valeur utilisée pour déterminer la probabilité que l'entrée soit sélectionnée. Voir ci-dessus pour plus de détails.
- `amount` : La plage de la quantité de l'objet pouvant être obtenue, sélectionnée à l'aide d'une probabilité uniforme. Par défaut, c'est `[1, 1]`.


### Entrée de collectible (munitions / santé)
Décrit une entrée pour un

 objet de collection, telles que des munitions ou de la santé.

```yaml
type: "AMMO"/"HEALTH"
probability/weight: VALEUR
amount: [QUANTITÉ_MIN, QUANTITÉ_MAX]
```
- `probability/weight` : La valeur utilisée pour déterminer la probabilité que l'entrée soit sélectionnée. Voir ci-dessus pour plus de détails.
- `amount` : La plage de la quantité de l'objet pouvant être obtenue, sélectionnée à l'aide d'une probabilité uniforme. Par défaut, c'est `[1, 1]`.

### Entrée de table de butin

Décrit une entrée qui fait référence à une autre table de butin. Contrairement aux autres entrées, ce type d'entrée peut entraîner plus d'un objet lâché.

```yaml
type: "LOOT_TABLE"
probability/weight: VALEUR
loot-id: NOM_TABLE_DE_BUTIN
```

- `probability/weight` : La valeur utilisée pour déterminer la probabilité que l'entrée soit sélectionnée. Voir ci-dessus pour plus de détails.
- `loot-id` : Le nom de la table de butin référencée.

Notez qu'aucune propriété `amount` n'est définie.

## Exemple

Voici un exemple de fichier `loot.yml` avec différentes tables de butin et entrées :

```yaml
random-collectible:
  random-type: WEIGHTED
  quantity: 1 # Facultatif si 1
  entries:
    1:
      type: AMMO
      weight: 20
      amount: [10, 20]
    2:
      type: HEALTH
      weight: 20
      amount: [1, 2]
    3:
      type: WEAPON
      weapon-type: Pistol
      weight: 20
      amount: [1, 1]

pot:
  random-type: DROP
  entries:
    1:
      type: ITEM
      item-type: EMERALD
      probability: 20
      amount: [1, 3]
    2:
      type: LOOT_TABLE
      loot-id: random-collectible
      probability: 2

```
