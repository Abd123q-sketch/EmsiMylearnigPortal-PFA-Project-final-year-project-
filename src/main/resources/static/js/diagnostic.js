// Script de diagnostic pour la messagerie
console.log('🔍 Diagnostic de la messagerie...');

// Fonction pour tester un endpoint
async function testEndpoint(url, description) {
    console.log(`🧪 Test: ${description}`);
    console.log(`🌐 URL: ${url}`);
    
    try {
        const response = await fetch(url);
        console.log(`📡 Statut: ${response.status} ${response.statusText}`);
        
        if (response.ok) {
            const data = await response.json();
            console.log(`✅ Succès:`, data);
            return true;
        } else {
            console.error(`❌ Erreur: ${response.status} ${response.statusText}`);
            return false;
        }
    } catch (error) {
        console.error(`❌ Exception: ${error.message}`);
        return false;
    }
}

// Fonction pour diagnostiquer la messagerie
async function diagnoseMessaging() {
    console.log('🚀 Démarrage du diagnostic de messagerie...');
    
    // Récupérer les données utilisateur
    const userType = document.body.dataset.userType;
    const userId = document.body.dataset.userId;
    
    console.log('👤 Données utilisateur:', { userType, userId });
    
    if (!userType || !userId) {
        console.error('❌ Données utilisateur manquantes!');
        return;
    }
    
    // Tests des endpoints
    const tests = [
        {
            url: `/test/messages/count`,
            description: 'Comptage des messages'
        },
        {
            url: `/test/messages/all`,
            description: 'Tous les messages'
        },
        {
            url: `/messages/inbox?userType=${userType}&userId=${userId}`,
            description: 'Boîte de réception'
        },
        {
            url: `/messages/sent?userType=${userType}&userId=${userId}`,
            description: 'Messages envoyés'
        },
        {
            url: `/api/users/${userType.toLowerCase()}`,
            description: 'Liste des utilisateurs'
        },
        {
            url: `/api/users/${userType.toLowerCase()}/${userId}`,
            description: 'Détails utilisateur'
        }
    ];
    
    let successCount = 0;
    
    for (const test of tests) {
        const success = await testEndpoint(test.url, test.description);
        if (success) successCount++;
        console.log('---');
    }
    
    console.log(`📊 Résultat: ${successCount}/${tests.length} tests réussis`);
    
    if (successCount === tests.length) {
        console.log('🎉 Tous les tests sont passés!');
    } else {
        console.log('⚠️ Certains tests ont échoué. Vérifiez les erreurs ci-dessus.');
    }
}

// Exécuter le diagnostic au chargement
document.addEventListener('DOMContentLoaded', function() {
    setTimeout(diagnoseMessaging, 1000);
});

// Exposer la fonction pour tests manuels
window.diagnoseMessaging = diagnoseMessaging; 