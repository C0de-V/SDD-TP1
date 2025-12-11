# Application de gestion de ventes de chaussettes
## 1. Spécification techniques

- Lorsqu'une vente est annulé, la clé étrangère de la vente dans les 
chaussettes impliquées doiy redevenir null pour que la base de données 
sachent qu'ils sont disponibles (de retour en stock). Pour éviter de devoir gérer cette mise à jour
manuellement dans le code Java et ainsi simplifier la logique métier, j'ai configuré à la création des tables une
règle de suppression qui gère ceci. Quand un enregistrement de la table vente est supprimé (Vente annulée), la clé étrangère
devient automatique null (ON DELETE SET NULL).

## 2. Diagramme de séquences

### Ajout de pairs de chaussettes à l'inventaire:
![img.png](img.png)


### Création d'une vente:
![img_1.png](img_1.png)


## 2. Utilisation de Maven
### Maven:
Maven est un outil qui permet de gérer et de automatiser différentes étapes lors 
de la construction d'un logiciel. Il permet la compilation, l'exécution des test,l'assemblage des ficiers
et le déploiement du produit final


### Commandes Maven utiles

* Il faut se situer dans le répertoire du projet

**1. Compiler le projet :**

```bash
mvn clean compile
```

**2. Construire un projet :**
```bash
mvn package
```

**3. Exécuter les test  dans un projet (Pour le coup, on n'en a pas dans Hautlesbas) :**
```bash
mvn test
```

**4. Effacer les fichiers compilés (pour recompiler par la suite) :**
```bash
mvn clean
```




## 2. Exécution des services
L'application expose les services suivants sur `http://localhost:8000` :

### Ventes:

GET /ventes : liste toutes les ventes.

GET /ventes?id={id} : récupère la vente correspondant à l'identifiant.

GET /ventes?date={yyyy-MM-dd} : récupère les ventes correspondant à la date.

GET /ventes?dateDebut={dateDebut}&dateFin={dateFin} : récupère les ventes correspondant à la date.

POST /ventes : crée une nouvelle vente

DELETE /ventes?id={id} : annule une vente existante.


### Inventaire:

GET /inventaire : liste toutes les chaussettes dans l'inventaire.

GET /inventaire?couleur={couleur} : récupère les chaussettes grâce à la couleur.

GET /inventaire?taille={taille} : récupère les chaussettes grâce à la taille.

GET /inventaire?couleur={couleur}&taille={taille} : récupère les chaussettes grâce à la couleur et la taille.

POST /inventaire : ajoute une nouvelle chaussette à l'inventaire.

PUT /inventaire?id={id} : modifie une chaussette existante dans l'inventaire.

DELETE /inventaire?id={id} : supprime une chaussette de l'inventaire.




---
## Jeu de test:


### Créer une nouvelle vente:

**POST** `
http://localhost:8000/ventes`


**Body:**
```json
{
"identifiant": 1,
"dateVente": "2025-10-13",
"chaussettes": [
{
"identifiant": 1,
"couleur": "rouge",
"taille": "M",
"typeTissu": "coton",
"prix": 5.0
},
{
"identifiant": 2,
"couleur": "bleu",
"taille": "L",
"typeTissu": "laine",
"prix": 7.0
}
]
}
```



---

### Inventaire de chaussette:

### Ajouter une chaussette a l'inventaire:

**POST** `
http://localhost:8000/inventaire`


**Body:**
```json
{
  "couleur": "rouge",
  "taille": "M",
  "typeTissu": "coton",
  "prix": 12.5
}
```

- Code de retour attendu: 201
- Réponse attendu:

```json
{
  "message": "La chaussette a bien été ajoutée",
  "chaussette": {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 12.5
  }
}
```

### Modifier une chaussette existante dans l'inventaire:

**PUT** `
http://localhost:8000/inventaire?id=1`


**Body:**
```json
{
  "couleur": "rouge",
  "taille": "M",
  "typeTissu": "coton",
  "prix": 9.0
}
```

- Code de retour attendu: 200
- Réponse attendu:

```json
{
  "message": "La chaussette a bien été modifiée",
  "chaussette": {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 9.0
  }
}
```

### Récupérer toutes les chaussettes dans l'inventaire:

**GET** `
http://localhost:8000/inventaire`


- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 9.0
  }
]
```


### Récupérer une chaussette par couleur:

**GET** `
http://localhost:8000/inventaire?couleur=rouge`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 9.0
  }
]
```


### Récupérer une chaussette par taille:

**GET** `
http://localhost:8000/inventaire?taille=L`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 9.0
  }
]
```

### Récupérer une chaussette par couleur et par taille:

**GET** `
http://localhost:8000/inventaire?couleur=rouge&taille=L`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "couleur": "rouge",
    "taille": "M",
    "typeTissu": "coton",
    "prix": 9.0
  }
]
```

### Supprimer une chaussette par identifiant:

**DELETE** `
http://localhost:8000/inventaire?id=1`


- Code de retour attendu: 200
- Réponse attendu:
"La chaussette a bien été supprimée"

---
### Ajouter une vente:

Si chaussette id 1 et 2 sont dans l'inventaire:

**POST** `
http://localhost:8000/ventes`

**Body:**
```json
{
  "dateVente": "2024-12-15",
  "chaussettesId": [1,2]
}
```

- Code de retour attendu: 201
- Réponse attendu:

```json
{
  "message": "La vente a bien été créée",
  "vente": {
    "identifiant": 1,
    "dateVente": "2024-12-15",
    "total": 27.5,
    "chaussettesId": [
      1,
      2
    ]
  }
}
```


### Récupérer toutes les vente:

**GET** `
http://localhost:8000/ventes`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "dateVente": "2024-12-15",
    "total": 27.5,
    "chaussettesId": [
      1,
      2
    ]
  }
]
```

### Récupérer une vente grâce à une id:

**GET** `
http://localhost:8000/ventes?id=1`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "dateVente": "2024-12-15",
    "total": 27.5,
    "chaussettesId": [
      1,
      2
    ]
  }
]
```

### Récupérer une vente grâce à une date:

**GET** `
http://localhost:8000/ventes?date=2024-12-15`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "dateVente": "2024-12-15",
    "total": 27.5,
    "chaussettesId": [
      1,
      2
    ]
  }
]
```

### Récupérer une vente grâce à un intervalle de temps:

**GET** `
http://localhost:8000/ventes?dateDebut=2024-1-01&dateFin=2024-12-31`

- Code de retour attendu: 200
- Réponse attendu:

```json
[
  {
    "identifiant": 1,
    "dateVente": "2024-12-15",
    "total": 27.5,
    "chaussettesId": [
      1,
      2
    ]
  }
]
```

### Supprimer une vente:

**DELETE** `
http://localhost:8000/ventes?id=1`


- Code de retour attendu: 200
- Réponse attendu:
"La vente a bien été annulée"

Ensuite on peut lister les chaussettes en inventaire (Ils sont de nouveau en stock après l'annulation) :

- Code de retour attendu: 200
- Réponse attendu:

```json
[
    {
        "identifiant": 1,
        "couleur": "rouge",
        "taille": "M",
        "typeTissu": "coton",
        "prix": 12.5
    },
    {
        "identifiant": 2,
        "couleur": "bleu",
        "taille": "L",
        "typeTissu": "laine",
        "prix": 15.0
    }
]
```