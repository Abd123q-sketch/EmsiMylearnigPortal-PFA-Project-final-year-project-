# Correction de l'erreur de création de session vidéo

## Problème identifié
L'erreur suivante se produisait lors de la création d'une session vidéo par un enseignant :
```
Field 'is_open' doesn't have a default value
```

## Cause du problème
Il y avait une incohérence entre le schéma de base de données et l'entité Java :
- La base de données avait une colonne `is_open`
- L'entité `VideoSession` avait un champ `isActive`
- Hibernate essayait d'insérer dans la colonne `is_open` mais ne trouvait pas de valeur par défaut

## Solution appliquée

### 1. Migration de base de données
Création du fichier `V10__fix_video_session_is_open.sql` :
```sql
-- Fix video_session table: rename is_open to is_active to match entity
ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE;
```

### 2. Activation de Flyway
Modification de `application.properties` pour activer Flyway :
```properties
# Flyway Configuration - Enabled to run migration
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=0
spring.flyway.baseline-description=Initial baseline for existing database
spring.flyway.repair-on-migrate=true
spring.flyway.validate-on-migrate=false
```

## Test de la correction

### Étapes de test :
1. **Redémarrer l'application** pour que Flyway exécute la migration
2. **Se connecter en tant qu'enseignant**
3. **Accéder à la création de session vidéo** : `/video-session/create`
4. **Remplir le formulaire** :
   - Titre : "Test Session"
   - Description : "Session de test"
   - Cours : Sélectionner un cours
   - Date de début : Laisser vide (utilisera la date actuelle)
5. **Soumettre le formulaire**
6. **Vérifier** que la session est créée sans erreur

### Résultat attendu :
- ✅ Aucune erreur SQL dans les logs
- ✅ Redirection vers la liste des sessions
- ✅ Message de succès affiché
- ✅ Nouvelle session visible dans la liste

## Vérification de la base de données

Après la migration, la table `video_session` devrait avoir la structure suivante :
```sql
DESCRIBE video_session;
```

Colonnes attendues :
- `id` (BIGINT, PRIMARY KEY)
- `session_id` (VARCHAR, UNIQUE)
- `titre` (VARCHAR)
- `description` (TEXT)
- `date_debut` (DATETIME)
- `date_fin` (DATETIME, NULL)
- `enseignant_id` (BIGINT, FOREIGN KEY)
- `cours_id` (BIGINT, FOREIGN KEY)
- `is_active` (BOOLEAN, DEFAULT TRUE) ← **Colonne corrigée**

## Notes importantes

- La migration renomme `is_open` en `is_active` pour correspondre à l'entité Java
- La valeur par défaut `TRUE` est définie pour éviter les erreurs de contrainte NOT NULL
- Flyway doit être activé pour exécuter la migration automatiquement
- Si des sessions existent déjà, elles seront marquées comme actives par défaut

## En cas de problème

Si l'erreur persiste après la migration :
1. Vérifier que Flyway a bien exécuté la migration V10
2. Vérifier la structure de la table avec `DESCRIBE video_session`
3. Si nécessaire, exécuter manuellement la commande SQL de migration
4. Redémarrer l'application 

# Guide de Correction - Affichage des Flux Vidéo

## Problème Identifié

Le problème principal était que chaque utilisateur ne voyait que sa propre caméra au lieu de voir tous les flux vidéo des participants connectés.

## Causes du Problème

1. **Flux local non assigné** : Le flux local n'était jamais assigné à `participants[userId].stream`
2. **Double création d'éléments vidéo** : Le flux local était ajouté directement au DOM puis géré à nouveau par `updateVideoGrid`
3. **Gestion incomplète des flux distants** : Les flux distants n'étaient pas correctement assignés et affichés

## Corrections Apportées

### 1. Correction de l'Initialisation du Flux Local

```javascript
// Initialize local stream
navigator.mediaDevices.getUserMedia({ video: true, audio: true })
    .then(stream => {
        localStream = stream;
        
        // Assign local stream to local participant
        participants[userId].stream = localStream;
        
        // Connect to WebSocket after stream is ready
        connectWebSocket();
    })
```

### 2. Amélioration de la Fonction `updateVideoGrid`

- Ajout de logs de débogage détaillés
- Mise en sourdine automatique de la vidéo locale (`videoElement.muted = participant.id === userId`)
- Gestion améliorée des flux vidéo avec `videoElement.play()`
- Nettoyage des flux non disponibles

### 3. Amélioration de la Gestion des Flux Distants

```javascript
// Handle incoming tracks
peerConnection.ontrack = event => {
    console.log('=== DEBUG: ontrack ===');
    console.log('Received track from peer:', peerId);
    console.log('Track kind:', event.track.kind);
    console.log('Streams count:', event.streams.length);
    
    if (event.streams && event.streams.length > 0) {
        const remoteStream = event.streams[0];
        console.log('Remote stream received for peer:', peerId);
        
        if (participants[peerId]) {
            console.log('Updating participant stream:', peerId);
            participants[peerId].stream = remoteStream;
            
            // Update the video grid to show the new stream
            updateVideoGrid();
            
            console.log('Stream assigned and video grid updated for participant:', peerId);
        } else {
            console.error('Participant not found for peer:', peerId);
        }
    } else {
        console.warn('No streams in track event for peer:', peerId);
    }
};
```

### 4. Création Immédiate des Offres

```javascript
// Create and send offer immediately if we're the teacher
if (isTeacher) {
    console.log('Creating initial offer for new participant:', peerId);
    peerConnection.createOffer()
        .then(offer => {
            console.log('Setting local description for initial offer');
            return peerConnection.setLocalDescription(offer);
        })
        .then(() => {
            console.log('Sending initial offer to participant:', peerId);
            sendSignal({
                type: 'offer',
                to: peerId,
                data: peerConnection.localDescription
            });
        })
        .catch(error => {
            console.error('Error creating initial offer:', error);
        });
}
```

### 5. Gestion des Déconnexions

```javascript
case 'user-disconnected':
    console.log('Processing user disconnect signal from:', from);
    if (peerConnections[from]) {
        console.log('Closing peer connection for disconnected user:', from);
        peerConnections[from].close();
        delete peerConnections[from];
    }
    if (participants[from]) {
        console.log('Removing participant:', from);
        delete participants[from];
        updateVideoGrid();
    }
    break;
```

### 6. Assurance du Flux Local

```javascript
// Ensure local stream is always available
if (localStream && participants[userId]) {
    participants[userId].stream = localStream;
    console.log('Local stream ensured for participant:', userId);
}
```

## Comportement Attendu Après Correction

1. **Flux Local** : Chaque utilisateur voit sa propre caméra
2. **Flux Distants** : Chaque utilisateur voit les caméras de tous les autres participants
3. **Mise à Jour Dynamique** : Les nouveaux participants apparaissent automatiquement
4. **Gestion des Déconnexions** : Les participants déconnectés disparaissent automatiquement

## Tests Recommandés

1. **Test avec 2 participants** : Vérifier que chacun voit 2 flux vidéo
2. **Test avec 3+ participants** : Vérifier que chacun voit tous les flux
3. **Test de déconnexion** : Vérifier que les flux disparaissent correctement
4. **Test de reconnexion** : Vérifier que les flux réapparaissent

## Logs de Débogage

Les logs de débogage ont été ajoutés pour faciliter le diagnostic :
- `=== DEBUG: updateVideoGrid ===`
- `=== DEBUG: ontrack ===`
- `=== DEBUG: handleParticipantsList ===`
- `=== DEBUG: createPeerConnection ===`

## Notes Importantes

- **Microphone non modifié** : La gestion du microphone reste inchangée comme demandé
- **WebRTC intact** : La logique WebRTC de base n'a pas été modifiée
- **Signaling préservé** : Le système de signaling via WebSocket reste le même 