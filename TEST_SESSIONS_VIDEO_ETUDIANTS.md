# Test de visibilité des sessions vidéo pour les étudiants

## 🔧 Problème résolu
Les étudiants ne voyaient pas les sessions vidéo créées par les enseignants pour leurs cours.

## ✅ Solution appliquée

### 1. Nouvelle requête dans VideoSessionRepo
Ajout d'une requête pour récupérer les sessions via les groupes :
```java
@Query("SELECT DISTINCT vs FROM VideoSession vs " +
       "JOIN vs.cours c " +
       "JOIN c.groupes g " +
       "JOIN g.etudiants e " +
       "WHERE e.id = :etudiantId AND vs.isActive = true")
List<VideoSession> findByCoursGroupesEtudiantsId(@Param("etudiantId") Long etudiantId);
```

### 2. Modification du contrôleur
La méthode `listSessions` combine maintenant :
- Sessions des cours avec inscription directe
- Sessions des cours via les groupes
- Suppression des doublons
- Tri par date (plus récent en premier)

### 3. Vérification d'accès améliorée
La méthode `joinSession` vérifie maintenant :
- Inscription directe au cours
- Inscription via les groupes

## 🧪 Étapes de test

### Test 1 : Création de session par enseignant
1. **Se connecter en tant qu'enseignant**
2. **Aller sur** `/video-session/create`
3. **Créer une session vidéo** :
   - Titre : "Test Session Étudiants"
   - Description : "Session de test pour vérifier la visibilité"
   - Cours : Sélectionner un cours qui a des étudiants inscrits
   - Date : Laisser vide (date actuelle)
4. **Vérifier** que la session est créée avec succès

### Test 2 : Vérification par étudiant
1. **Se connecter en tant qu'étudiant** inscrit au cours
2. **Aller sur** `/video-session/list`
3. **Vérifier** que la session créée par l'enseignant est visible
4. **Cliquer sur "Rejoindre"** pour vérifier l'accès

### Test 3 : Test avec différents types d'inscription
1. **Étudiant inscrit directement au cours** → Doit voir la session
2. **Étudiant inscrit via un groupe** → Doit voir la session
3. **Étudiant non inscrit** → Ne doit pas voir la session

## 📋 Vérifications à effectuer

### Dans la base de données
```sql
-- Vérifier les inscriptions directes
SELECT c.titre, e.nom, e.prenom 
FROM cours c 
JOIN cours_etudiants ce ON c.id = ce.cours_id 
JOIN etudiant e ON ce.etudiant_id = e.id;

-- Vérifier les inscriptions via groupes
SELECT c.titre, g.groupe, e.nom, e.prenom 
FROM cours c 
JOIN cours_groupes cg ON c.id = cg.cours_id 
JOIN groupe g ON cg.groupe_id = g.id 
JOIN etudiant e ON e.groupe_id = g.id;

-- Vérifier les sessions vidéo
SELECT vs.titre, c.titre as cours, e.nom as enseignant, vs.is_active 
FROM video_session vs 
JOIN cours c ON vs.cours_id = c.id 
JOIN enseignant e ON vs.enseignant_id = e.id;
```

### Dans l'application
- ✅ Sessions visibles pour les étudiants inscrits
- ✅ Sessions visibles pour les étudiants via groupes
- ✅ Sessions non visibles pour les étudiants non inscrits
- ✅ Accès aux sessions fonctionne correctement
- ✅ Tri par date de début (plus récent en premier)

## 🐛 Debug en cas de problème

### Logs à vérifier
```java
// Ajouter dans le contrôleur pour debug
System.out.println("Sessions directes: " + sessionsDirectes.size());
System.out.println("Sessions via groupes: " + sessionsViaGroupes.size());
System.out.println("Total sessions: " + sessions.size());
```

### Vérifications manuelles
1. **Vérifier** que l'étudiant est bien inscrit au cours
2. **Vérifier** que l'étudiant appartient à un groupe associé au cours
3. **Vérifier** que la session vidéo est active (`is_active = true`)
4. **Vérifier** que le cours de la session correspond au cours de l'étudiant

## 🎯 Résultat attendu

Après la correction :
- ✅ Tous les étudiants inscrits voient les sessions de leurs cours
- ✅ Les sessions sont triées par date (plus récent en premier)
- ✅ L'accès aux sessions fonctionne correctement
- ✅ Aucune session dupliquée dans la liste 