// Script de test pour la fonctionnalité de messagerie
console.log('🧪 Test de la fonctionnalité de messagerie...');

// Test des composants DOM
function testMessagingComponents() {
    console.log('🔍 Vérification des composants DOM...');
    
    const requiredElements = [
        'messaging-content',
        'inbox-tab',
        'sent-tab',
        'new-message-btn',
        'search-input',
        'inbox-list',
        'sent-list',
        'message-detail-modal',
        'new-message-modal'
    ];
    
    let allElementsPresent = true;
    
    requiredElements.forEach(elementId => {
        const element = document.getElementById(elementId);
        if (element) {
            console.log(`✅ ${elementId}: présent`);
        } else {
            console.error(`❌ ${elementId}: manquant`);
            allElementsPresent = false;
        }
    });
    
    if (allElementsPresent) {
        console.log('🎉 Tous les composants DOM sont présents');
    } else {
        console.error('⚠️ Certains composants DOM sont manquants');
    }
    
    return allElementsPresent;
}

// Test des données utilisateur
function testUserData() {
    console.log('👤 Vérification des données utilisateur...');
    
    const userType = document.body.dataset.userType;
    const userId = document.body.dataset.userId;
    
    if (userType) {
        console.log(`✅ User Type: ${userType}`);
    } else {
        console.error('❌ User Type not set');
    }
    
    if (userId) {
        console.log(`✅ User ID: ${userId}`);
    } else {
        console.error('❌ User ID not set');
    }
    
    return userType && userId;
}

// Test des endpoints API
async function testAPIEndpoints() {
    console.log('🌐 Test des endpoints API...');
    
    const userType = document.body.dataset.userType;
    const userId = document.body.dataset.userId;
    
    if (!userType || !userId) {
        console.error('❌ Impossible de tester les API sans données utilisateur');
        return false;
    }
    
    const endpoints = [
        `/messages/inbox?userType=${userType}&userId=${userId}`,
        `/messages/sent?userType=${userType}&userId=${userId}`,
        `/api/users/${userType.toLowerCase()}`,
        `/api/users/${userType.toLowerCase()}/${userId}`
    ];
    
    let allEndpointsWorking = true;
    
    for (const endpoint of endpoints) {
        try {
            const response = await fetch(endpoint);
            if (response.ok) {
                console.log(`✅ ${endpoint}: OK`);
            } else {
                console.error(`❌ ${endpoint}: ${response.status} ${response.statusText}`);
                allEndpointsWorking = false;
            }
        } catch (error) {
            console.error(`❌ ${endpoint}: Erreur réseau - ${error.message}`);
            allEndpointsWorking = false;
        }
    }
    
    return allEndpointsWorking;
}

// Test de l'initialisation du système de messagerie
function testMessagingSystem() {
    console.log('🔧 Test du système de messagerie...');
    
    if (window.messagingSystem) {
        console.log('✅ Système de messagerie initialisé');
        console.log('📊 État du système:', {
            userType: window.messagingSystem.userType,
            userId: window.messagingSystem.userId,
            currentBox: window.messagingSystem.currentBox
        });
        return true;
    } else {
        console.error('❌ Système de messagerie non initialisé');
        return false;
    }
}

// Test de chargement des messages
async function testMessageLoading() {
    console.log('📨 Test de chargement des messages...');
    
    if (!window.messagingSystem) {
        console.error('❌ Système de messagerie non disponible');
        return false;
    }
    
    try {
        await window.messagingSystem.loadMessages();
        console.log('✅ Messages chargés avec succès');
        return true;
    } catch (error) {
        console.error('❌ Erreur lors du chargement des messages:', error);
        return false;
    }
}

// Test de chargement des utilisateurs
async function testLoadUsers() {
    console.log('👥 Test de chargement des utilisateurs...');
    
    const userTypes = ['etudiant', 'enseignant', 'admin'];
    
    for (const userType of userTypes) {
        try {
            const response = await fetch(`/api/users/${userType}`);
            if (response.ok) {
                const users = await response.json();
                console.log(`✅ ${userType}: ${users.length} utilisateurs chargés`);
            } else {
                console.error(`❌ ${userType}: ${response.status} ${response.statusText}`);
            }
        } catch (error) {
            console.error(`❌ ${userType}: Erreur réseau - ${error.message}`);
        }
    }
}

// Test complet
async function runAllTests() {
    console.log('🚀 Démarrage des tests complets de messagerie...');
    
    const results = {
        dom: testMessagingComponents(),
        userData: testUserData(),
        api: await testAPIEndpoints(),
        system: testMessagingSystem(),
        messages: await testMessageLoading(),
        users: await testLoadUsers()
    };
    
    console.log('📊 Résultats des tests:', results);
    
    const allPassed = Object.values(results).every(result => result === true);
    
    if (allPassed) {
        console.log('🎉 Tous les tests sont passés avec succès !');
    } else {
        console.error('⚠️ Certains tests ont échoué');
    }
    
    return allPassed;
}

// Exécuter les tests quand la page est chargée
document.addEventListener('DOMContentLoaded', function() {
    setTimeout(runAllTests, 1000); // Attendre 1 seconde pour que tout soit initialisé
});

// Fonctions exportées pour tests manuels
window.testMessaging = {
    testComponents: testMessagingComponents,
    testUserData: testUserData,
    testAPI: testAPIEndpoints,
    testSystem: testMessagingSystem,
    testMessages: testMessageLoading,
    testUsers: testLoadUsers,
    runAll: runAllTests
}; 