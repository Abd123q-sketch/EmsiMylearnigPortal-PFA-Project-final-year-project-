# 🔧 Guide de Diagnostic - Bouton "Module Suivant"

## 🎯 Problème
Le bouton "Module Suivant" ne fonctionne pas - il semble statique et ne déclenche aucune action.

## 🔍 Étapes de Diagnostic

### 1. Ouvrir la Console du Navigateur
1. Appuyez sur **F12** ou **Ctrl+Shift+I**
2. Allez dans l'onglet **Console**
3. Rechargez la page du cours

### 2. Vérifier les Logs d'Initialisation
Vous devriez voir ces logs au chargement :
```
=== INITIALISATION COURSE PLAYER ===
Trouvé X liens de modules
Liste des modules initialisée: [...]
=== ATTACHEMENT DES ÉVÉNEMENTS DE NAVIGATION ===
✅ Event delegation attachée sur .course-main
Boutons trouvés: {prev: true, next: true, ...}
```

### 3. Tester les Fonctions de Diagnostic

#### Test 1 - Diagnostic Complet
Dans la console, tapez :
```javascript
diagnoseNavigation()
```

#### Test 2 - Test des Boutons
Dans la console, tapez :
```javascript
testButtons()
```

#### Test 3 - Test Manuel
Dans la console, tapez :
```javascript
testManualNavigation()
```

### 4. Vérifier les Éléments DOM
Dans la console, tapez :
```javascript
console.log('Boutons trouvés:', {
    prev: document.querySelector('.prev-btn'),
    next: document.querySelector('.next-btn')
});
```

### 5. Tester le Clic Manuel
Dans la console, tapez :
```javascript
const nextBtn = document.querySelector('.next-btn');
if (nextBtn) {
    console.log('Bouton trouvé, test de clic...');
    nextBtn.click();
} else {
    console.log('❌ Bouton non trouvé');
}
```

## 🛠️ Solutions Possibles

### Solution 1 - Recharger les Événements
Si les boutons existent mais ne répondent pas :
```javascript
reloadNavigationEvents()
```

### Solution 2 - Vérifier les Classes CSS
Assurez-vous que les boutons ont les bonnes classes :
- `.nav-btn`
- `.next-btn` ou `.prev-btn`

### Solution 3 - Vérifier l'État Disabled
Les boutons peuvent être désactivés :
```javascript
const nextBtn = document.querySelector('.next-btn');
console.log('Disabled:', nextBtn.disabled);
console.log('Classes:', nextBtn.className);
```

### Solution 4 - Vérifier la Liste des Modules
```javascript
console.log('Modules:', modulesList);
console.log('Module actuel:', currentModuleId);
```

## 🚨 Problèmes Courants

### Problème 1 : Boutons non trouvés
**Symptôme :** `Boutons trouvés: {prev: false, next: false}`
**Cause :** Le contenu n'est pas encore chargé ou les classes sont incorrectes
**Solution :** Attendre le chargement complet et vérifier les classes

### Problème 2 : Boutons désactivés
**Symptôme :** `Bouton suivant disabled: true`
**Cause :** Vous êtes au dernier module
**Solution :** Naviguer vers un module précédent

### Problème 3 : Événements non attachés
**Symptôme :** Clic sans effet
**Cause :** Les event listeners ne sont pas attachés
**Solution :** Exécuter `reloadNavigationEvents()`

### Problème 4 : Variables non initialisées
**Symptôme :** `currentModuleId: null`
**Cause :** L'initialisation a échoué
**Solution :** Recharger la page

## 📋 Checklist de Vérification

- [ ] Console ouverte (F12)
- [ ] Logs d'initialisation visibles
- [ ] Boutons trouvés dans le DOM
- [ ] Boutons non désactivés
- [ ] Événements attachés
- [ ] Variables globales initialisées
- [ ] Navigation manuelle fonctionne

## 🆘 Si Rien Ne Fonctionne

1. **Rechargez complètement la page** (Ctrl+F5)
2. **Videz le cache du navigateur**
3. **Testez dans un autre navigateur**
4. **Vérifiez les erreurs JavaScript** dans la console
5. **Contactez le support** avec les logs de la console

## 📞 Commandes Utiles

```javascript
// Diagnostic complet
diagnoseNavigation()

// Test simple
testButtons()

// Recharger les événements
reloadNavigationEvents()

// Test manuel
testManualNavigation()

// Vérifier l'état
console.log('État:', {
    currentModuleId,
    modulesList: modulesList.length,
    buttons: {
        prev: !!document.querySelector('.prev-btn'),
        next: !!document.querySelector('.next-btn')
    }
});
``` 