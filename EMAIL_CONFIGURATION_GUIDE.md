# 📧 Guide de Configuration Email - EMSI MyLearning

## 🎯 Objectif

Ce guide vous aide à configurer l'envoi d'emails pour les certificats dans EMSI MyLearning. Maintenant, quand un enseignant génère un certificat, l'étudiant le reçoit par **messagerie interne ET par email**.

## ✅ Fonctionnalités Ajoutées

### 1. **Envoi Double**
- ✅ **Messagerie interne** : Le certificat apparaît dans la boîte de réception de l'étudiant
- ✅ **Email** : Le certificat est envoyé par email avec le PDF en pièce jointe

### 2. **Contenu Email Professionnel**
- ✅ Design HTML responsive et moderne
- ✅ Informations complètes du certificat
- ✅ PDF en pièce jointe
- ✅ Bouton de téléchargement direct
- ✅ Signature professionnelle

## 🔧 Configuration Email

### Étape 1 : Créer un Compte Gmail

1. **Créer un compte Gmail dédié** :
   ```
   Email: emsimylearning@gmail.com
   Mot de passe: [mot de passe sécurisé]
   ```

2. **Activer l'authentification à 2 facteurs** :
   - Aller dans les paramètres Gmail
   - Sécurité → Authentification à 2 facteurs
   - Activer

3. **Générer un mot de passe d'application** :
   - Sécurité → Mots de passe d'application
   - Sélectionner "Autre (nom personnalisé)"
   - Nommer "EMSI MyLearning"
   - Copier le mot de passe généré (16 caractères)

### Étape 2 : Configurer application.properties

Modifiez le fichier `src/main/resources/application.properties` :

```properties
# Email Configuration (Gmail)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=emsimylearning@gmail.com
spring.mail.password=your-16-character-app-password-here
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.ssl.trust=smtp.gmail.com
```

**⚠️ Important** : Remplacez `your-16-character-app-password-here` par le mot de passe d'application généré.

### Étape 3 : Tester la Configuration

1. **Redémarrer l'application** après la configuration
2. **Tester l'envoi d'email** :
   ```
   GET http://localhost:8082/test/test-email
   ```

## 📧 Format de l'Email

### Sujet
```
🎓 Félicitations ! Votre certificat EMSI MyLearning est prêt
```

### Contenu
- **En-tête** : Logo EMSI et institution
- **Félicitations** : Message personnalisé avec le nom de l'étudiant
- **Détails du certificat** :
  - Cours
  - Note générale
  - Date de validation
- **Pièce jointe** : PDF du certificat
- **Bouton de téléchargement** : Lien direct vers le certificat
- **Note d'encouragement** : Message motivant
- **Signature** : Nom de l'enseignant

## 🧪 Tests et Diagnostic

### Test 1 : Envoi d'Email Simple
```bash
curl -X GET "http://localhost:8082/test/test-email?email=test@example.com"
```

### Test 2 : Génération de Certificat Complet
1. Connectez-vous en tant qu'enseignant
2. Allez dans la section des notes
3. Générez un certificat pour un étudiant
4. Vérifiez que l'étudiant reçoit :
   - Le message dans sa messagerie interne
   - L'email avec le PDF en pièce jointe

### Test 3 : Vérification des Logs
Regardez les logs de l'application :
```
=== ENVOI DE CERTIFICAT PAR MESSAGE ET EMAIL ===
Certificat ID: 123
✅ Message envoyé avec succès
✅ Email envoyé avec succès à student@example.com
=== FIN ENVOI DE CERTIFICAT ===
```

## 🔍 Dépannage

### Problème : Email non envoyé
**Causes possibles** :
1. **Mot de passe d'application incorrect**
2. **Authentification à 2 facteurs non activée**
3. **Configuration SMTP incorrecte**

**Solutions** :
1. Vérifiez le mot de passe d'application
2. Activez l'authentification à 2 facteurs
3. Vérifiez les paramètres SMTP

### Problème : Email reçu mais sans pièce jointe
**Causes possibles** :
1. **Fichier PDF non trouvé**
2. **Chemin de fichier incorrect**

**Solutions** :
1. Vérifiez que le fichier existe dans `/uploads/certificats/`
2. Vérifiez les permissions de lecture

### Problème : Email dans les spams
**Solutions** :
1. Ajoutez l'expéditeur aux contacts
2. Configurez SPF/DKIM pour Gmail
3. Utilisez un domaine personnalisé

## 📋 Checklist de Configuration

- [ ] Compte Gmail créé
- [ ] Authentification à 2 facteurs activée
- [ ] Mot de passe d'application généré
- [ ] Configuration dans `application.properties`
- [ ] Application redémarrée
- [ ] Test d'envoi d'email réussi
- [ ] Test de génération de certificat réussi

## 🚀 Utilisation

### Pour les Enseignants
1. Connectez-vous en tant qu'enseignant
2. Allez dans la section des notes
3. Générez un certificat pour un étudiant
4. Le certificat est automatiquement envoyé par message ET email

### Pour les Étudiants
1. **Messagerie interne** : Le certificat apparaît dans la boîte de réception
2. **Email** : Recevez un email avec le PDF en pièce jointe
3. **Téléchargement** : Cliquez sur le bouton ou ouvrez la pièce jointe

## 📝 Notes Importantes

1. **Sécurité** : Le mot de passe d'application est plus sécurisé qu'un mot de passe normal
2. **Limites Gmail** : 500 emails/jour pour les comptes gratuits
3. **Taille des pièces jointes** : Maximum 25MB par email
4. **Fallback** : Si l'email échoue, le message interne est toujours envoyé

## 🎉 Résultat Final

Maintenant, quand un enseignant génère un certificat :
- ✅ L'étudiant reçoit un message dans sa messagerie interne avec le rendu HTML correct
- ✅ L'étudiant reçoit un email professionnel avec le PDF en pièce jointe
- ✅ Double notification pour s'assurer que l'étudiant ne manque pas son certificat

---

**Configuration terminée ! Votre système d'envoi de certificats est maintenant robuste et professionnel. 🚀** 