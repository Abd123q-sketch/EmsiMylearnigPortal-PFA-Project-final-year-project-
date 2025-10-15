# 🔧 Guide de Dépannage - Messagerie EMSI MyLearning

## 🚨 Erreur de Chargement de Messages

### 📋 Étapes de Diagnostic

#### 1. **Vérifier les Logs de l'Application**
```bash
# Démarrer l'application avec des logs détaillés
mvn spring-boot:run -Dspring.jpa.show-sql=true
```

#### 2. **Tester les Endpoints API**
Ouvrez la console du navigateur et exécutez :
```javascript
// Test automatique
window.diagnoseMessaging();

// Tests manuels
fetch('/test/messages/count').then(r => r.json()).then(console.log);
fetch('/test/messages/all').then(r => r.json()).then(console.log);
```

#### 3. **Vérifier les Données Utilisateur**
Dans la console du navigateur :
```javascript
console.log('User Type:', document.body.dataset.userType);
console.log('User ID:', document.body.dataset.userId);
```

### 🔍 Problèmes Courants et Solutions

#### **Problème 1: Données utilisateur manquantes**
**Symptômes :**
- Console affiche "Données utilisateur manquantes"
- Messages ne se chargent pas

**Solution :**
1. Vérifier que l'utilisateur est connecté
2. Vérifier les attributs dans le template HTML :
   ```html
   <body data-user-type="${userType}" data-user-id="${userId}">
   ```
3. Vérifier que le contrôleur passe les bonnes données :
   ```java
   model.addAttribute("userType", "Etudiant");
   model.addAttribute("userId", etudiant.getId());
   ```

#### **Problème 2: Table Message inexistante**
**Symptômes :**
- Erreur 500 sur les endpoints
- Logs SQL montrent des erreurs de table

**Solution :**
1. Vérifier que les migrations s'exécutent :
   ```sql
   SHOW TABLES LIKE 'message';
   ```
2. Exécuter manuellement les migrations si nécessaire :
   ```sql
   -- V7__create_messages_table.sql
   -- V8__insert_sample_messages.sql
   ```

#### **Problème 3: Erreurs 404 sur les endpoints**
**Symptômes :**
- Erreurs 404 dans la console
- Messages "Failed to fetch"

**Solution :**
1. Vérifier que l'application démarre sur le bon port (8082)
2. Vérifier les mappings des contrôleurs :
   ```java
   @RestController
   @RequestMapping("/messages")
   public class MessageController { ... }
   ```
3. Tester les endpoints directement :
   ```
   http://localhost:8082/test/messages/count
   http://localhost:8082/messages/inbox?userType=Etudiant&userId=1
   ```

#### **Problème 4: Erreurs de base de données**
**Symptômes :**
- Erreurs SQL dans les logs
- Messages "Database connection failed"

**Solution :**
1. Vérifier la configuration dans `application.properties` :
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/emsimylearning
   spring.datasource.username=root
   spring.datasource.password=Abdou20032025
   ```
2. Vérifier que MySQL est démarré
3. Vérifier que la base de données existe

### 🧪 Tests de Diagnostic

#### **Test 1: Vérification de la Base de Données**
```sql
-- Vérifier que la table existe
DESCRIBE message;

-- Vérifier les données
SELECT COUNT(*) FROM message;
SELECT * FROM message LIMIT 5;
```

#### **Test 2: Vérification des Endpoints**
```bash
# Test du comptage
curl http://localhost:8082/test/messages/count

# Test de tous les messages
curl http://localhost:8082/test/messages/all

# Test de la boîte de réception
curl "http://localhost:8082/messages/inbox?userType=Etudiant&userId=1"
```

#### **Test 3: Vérification du JavaScript**
Ouvrez la console du navigateur et vérifiez :
```javascript
// Vérifier l'initialisation
console.log(window.messagingSystem);

// Vérifier les données utilisateur
console.log(document.body.dataset);

// Tester le chargement des messages
if (window.messagingSystem) {
    window.messagingSystem.loadMessages();
}
```

### 🔧 Corrections Automatiques

#### **Script de Réparation**
```javascript
// Script à exécuter dans la console pour réparer les problèmes courants
function repairMessaging() {
    console.log('🔧 Démarrage de la réparation...');
    
    // 1. Vérifier et corriger les données utilisateur
    const userType = document.body.dataset.userType;
    const userId = document.body.dataset.userId;
    
    if (!userType || !userId) {
        console.error('❌ Données utilisateur manquantes');
        return;
    }
    
    // 2. Réinitialiser le système de messagerie
    if (window.messagingSystem) {
        delete window.messagingSystem;
    }
    
    // 3. Recréer le système
    window.messagingSystem = new MessagingSystem(userType, parseInt(userId));
    
    // 4. Charger les messages
    window.messagingSystem.loadMessages();
    
    console.log('✅ Réparation terminée');
}

// Exécuter la réparation
repairMessaging();
```

### 📞 Support

#### **Logs Utiles**
```bash
# Logs Spring Boot
tail -f logs/application.log

# Logs Hibernate (SQL)
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

#### **Informations de Débogage**
- **URL de l'application :** http://localhost:8082
- **Port de la base de données :** 3306
- **Base de données :** emsimylearning
- **Scripts de test :** `/js/diagnostic.js`

#### **Commandes Utiles**
```bash
# Redémarrer l'application
mvn spring-boot:run

# Vérifier les migrations
mvn flyway:info

# Nettoyer et recompiler
mvn clean compile

# Tester les endpoints
curl -X GET http://localhost:8082/test/messages/count
```

### 🎯 Checklist de Diagnostic

- [ ] Application démarrée sur le port 8082
- [ ] Base de données MySQL accessible
- [ ] Table `message` créée
- [ ] Données de test insérées
- [ ] Utilisateur connecté
- [ ] Attributs `data-user-type` et `data-user-id` présents
- [ ] Scripts JavaScript chargés
- [ ] Endpoints API répondent
- [ ] Console sans erreurs

### 🚀 Résolution Rapide

Si rien ne fonctionne, essayez cette séquence :

1. **Redémarrer l'application :**
   ```bash
   mvn spring-boot:run
   ```

2. **Vider le cache du navigateur :**
   - Ctrl+F5 (Windows/Linux)
   - Cmd+Shift+R (Mac)

3. **Vérifier la console :**
   - Ouvrir les outils de développement
   - Aller dans l'onglet Console
   - Vérifier les erreurs

4. **Tester les endpoints :**
   ```javascript
   window.diagnoseMessaging();
   ```

5. **Si le problème persiste :**
   - Vérifier les logs de l'application
   - Contrôler la base de données
   - Vérifier la configuration

---

**💡 Conseil :** Utilisez toujours la console du navigateur pour diagnostiquer les problèmes JavaScript et les erreurs réseau. 

[
  {
    "id": 1,
    "nom": "Smith",
    "prenom": "John"
  },
  {
    "id": 2,
    "nom": "Johnson", 
    "prenom": "Mary"
  }
] 