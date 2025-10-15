# 🧪 Guide de Test - Groupe IIR16

## 🚀 Démarrage Rapide

1. **Démarrer l'application :**
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Accéder à la page de test :**
   ```
   http://localhost:8080/test/test-iir16-group
   ```

## ✅ Tests à Effectuer

### Test 1: Debug Groupe IIR16
- Cliquer sur "Debug /test/debug/iir16"
- **Résultat attendu :** 3 enseignants et 3 étudiants listés

### Test 2: Test Étudiant Thomas Dubois (ID: 6)
- Cliquer sur "Tester /api/users/enseignant?etudiantId=6"
- **Résultat attendu :** 3 enseignants (Pierre Dupont, Sophie Martin, Marie Bernard)

### Test 3: Test Étudiant Emma Leroy (ID: 7)
- Cliquer sur "Tester /api/users/enseignant?etudiantId=7"
- **Résultat attendu :** 3 enseignants

### Test 4: Test Étudiant Lucas Moreau (ID: 8)
- Cliquer sur "Tester /api/users/enseignant?etudiantId=8"
- **Résultat attendu :** 3 enseignants

## 🎯 Critères de Succès

✅ **Chaque étudiant voit 3 enseignants**  
✅ **Les 3 enseignants sont :** Pierre Dupont, Sophie Martin, Marie Bernard  
✅ **Aucune erreur dans les logs**  
✅ **Interface de messagerie fonctionne correctement**

## 🔍 Vérification dans l'Interface

1. **Se connecter avec un étudiant du groupe IIR16 :**
   - Email : `thomas.dubois@email.com`
   - Mot de passe : `password`

2. **Aller dans "Nouveau message" → "Enseignant"**

3. **Vérifier que 3 enseignants apparaissent dans la liste**

## 📊 Logs de Debug

Dans la console, vous devriez voir :
```
🚀 === DÉBUT getAllEnseignants ===
📝 Paramètre etudiantId: 6
✅ Étudiant trouvé: Dubois Thomas (ID: 6)
📚 Groupe de l'étudiant: IIR16 (ID: 6)
🔍 Méthode repository - Enseignants trouvés: 3
   👨‍🏫 Dupont Pierre (ID: 4)
   👨‍🏫 Martin Sophie (ID: 5)
   👨‍🏫 Bernard Marie (ID: 6)
✅ Résultat final: 3 enseignants
```

## 🚨 En Cas de Problème

1. **Vérifier les migrations :** Les données V9 sont-elles appliquées ?
2. **Vérifier les logs :** Y a-t-il des erreurs dans la console ?
3. **Tester l'API directement :** `GET /api/users/enseignant?etudiantId=6`
4. **Vérifier la base de données :** Le groupe IIR16 existe-t-il ?

## 📞 Support

Si le problème persiste, vérifiez :
- Les logs de la console
- Les données dans la base de données
- La configuration Hibernate 