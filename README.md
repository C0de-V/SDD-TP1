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
![img_3.png](img_3.png)


### Création d'une vente:
![img_2.png](img_2.png)


## 3. Utilisation de Maven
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




## 4. Exécution des services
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


### Chaussettes:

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
### Ventes:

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











































## 5. Erreurs retournées par les services

### Chaussettes:

### Ajouter une chaussette a l'inventaire:

**POST** `
http://localhost:8000/inventaire`

Avec format de json invalide (il manque couleur, taille, tyoeTissu ou prix):

**Body:**
```json
{
  "taille": "M",
  "typeTissu": "coton",
  "prix": 12.5
}
```

- Code de retour attendu: 400
- Réponses possibles attendus (dépendamment de l'attribut manquant):


**Body:**
```json
La couleur est obligatoire
La taille est obligatoire
Le type de tissu est obligatoire
Le prix doit être supérieur à 0
```

**1 des 4**

### Modifier une chaussette existante dans l'inventaire:


**Essayer de faire modifier une chaussette avec un id inexistante:**

**PUT** `
http://localhost:8000/inventaire?id=999`

**Body:**
```json
{
  "couleur": "rouge",
  "taille": "M",
  "typeTissu": "coton",
  "prix": 9.0
}
```

- Code de retour attendu: 400
- Réponse attendus:

```json
La chaussette avec l'ID 999 n'existe pas
```


Essayer de faire modifier une chaussette existante avec un format invalide:

**PUT** `
http://localhost:8000/inventaire?id=1`

Avec format de json invalide (il manque couleur, taille, tyoeTissu ou prix):

**Body:**
```json
{
  "taille": "M",
  "typeTissu": "coton",
  "prix": 12.5
}
```

- Code de retour attendu: 400
- Réponses possibles attendus (dépendamment de l'attribut manquant):


**Body:**
```json
La couleur est obligatoire
La taille est obligatoire
Le type de tissu est obligatoire
Le prix doit être supérieur à 0
```

**1 des 4**

### Supprimer une chaussette par identifiant:


Supprimer une chaussette avec un id invalide:

**DELETE** `
http://localhost:8000/inventaire?id=999`

- Code de retour attendu: 400
- Réponse attendu:

**Body:**
```json
La chaussette avec l'ID 999 n'existe pas
```

---
### Ventes:
### Ajouter une vente:



Test: création d'une vente avec des chaussettes non existantes:

**POST** `
http://localhost:8000/ventes`

**Body:**
```json
{
  "dateVente": "2024-12-15",
  "chaussettesId": [1,2,999]
}
```

- Code de retour attendu: 400
- Réponse attendu:
  
```json
Une ou plusieurs chaussettes ne sont pas disponibles
```

### Récupérer une vente avec un id

Obtenir une vente avec un id inexistant:

**GET** `
http://localhost:8000/ventes?id=999`

- Code de retour attendu: 400
- Réponse attendu:

```json
La vente avec l'ID 999 n'existe pas
```


### Supprimer une vente:


Supprimer une vente avec un id inexistant:
**DELETE** `
http://localhost:8000/ventes?id=999`


- Code de retour attendu: 400
- Réponse attendu:

```json
La vente avec l'ID 999 n'existe pas
```





**Note importante** : Pour le reste des méthodes concernant les Ventes et l'Inventaire (Chaussettes), une erreur interne du serveur est retournée en cas de problème.


Cependant, les formats des données sont toujours validés. Si une erreur survient dans l'URL, c'est l'erreur interne du serveur qui est retournée en premier, et non l'erreur de format.


Par exemple : si on recherche une vente avec une date null (passée dans l'URL), c'est l'erreur interne du serveur (Autre exception) qui sera retournée plutôt qu'une erreur de validation de format.


**GET** `
http://localhost:8000/ventes?date=`

- Code de retour attendu: 500
- Réponse attendu:

```json
Erreur interne du serveur
```




