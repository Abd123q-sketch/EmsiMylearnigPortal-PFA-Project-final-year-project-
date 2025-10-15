// Test de validation du système de messagerie
class MessagingValidationTest {
    constructor() {
        this.testResults = [];
    }

    async runAllTests() {
        console.log('🧪 Démarrage des tests de validation du système de messagerie...');
        
        await this.testSelfMessagePrevention();
        await this.testFormValidation();
        await this.testUserFiltering();
        await this.testErrorHandling();
        
        this.displayResults();
    }

    async testSelfMessagePrevention() {
        console.log('📝 Test: Prévention des messages à soi-même');
        
        // Simuler un utilisateur étudiant
        const messagingSystem = new MessagingSystem('Etudiant', 1);
        
        // Test 1: Tentative d'envoi à soi-même
        const selfMessage = {
            senderType: 'Etudiant',
            senderId: 1,
            receiverType: 'Etudiant',
            receiverId: 1,
            subject: 'Test',
            content: 'Test content'
        };

        try {
            const response = await fetch('/messages/send', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(selfMessage)
            });

            if (response.status === 400) {
                const error = await response.json();
                if (error.error && error.error.includes('vous-même')) {
                    this.testResults.push({ test: 'Self Message Prevention', status: 'PASS', message: 'Empêche correctement l\'envoi à soi-même' });
                } else {
                    this.testResults.push({ test: 'Self Message Prevention', status: 'FAIL', message: 'Erreur incorrecte retournée' });
                }
            } else {
                this.testResults.push({ test: 'Self Message Prevention', status: 'FAIL', message: 'Devrait retourner une erreur 400' });
            }
        } catch (error) {
            this.testResults.push({ test: 'Self Message Prevention', status: 'ERROR', message: error.message });
        }
    }

    async testFormValidation() {
        console.log('📝 Test: Validation du formulaire');
        
        // Test des validations côté client
        const messagingSystem = new MessagingSystem('Enseignant', 1);
        
        // Simuler la validation du formulaire
        const testCases = [
            { receiverType: 'Etudiant', receiverId: 1, subject: '', content: 'Test', expected: false },
            { receiverType: 'Etudiant', receiverId: 1, subject: 'Test', content: '', expected: false },
            { receiverType: 'Enseignant', receiverId: 1, subject: 'Test', content: 'Test', expected: false }, // Même type et ID
            { receiverType: 'Etudiant', receiverId: 2, subject: 'Test', content: 'Test', expected: true }
        ];

        testCases.forEach((testCase, index) => {
            const isValid = messagingSystem.validateFormData(testCase);
            if (isValid === testCase.expected) {
                this.testResults.push({ 
                    test: `Form Validation ${index + 1}`, 
                    status: 'PASS', 
                    message: `Validation correcte pour: ${JSON.stringify(testCase)}` 
                });
            } else {
                this.testResults.push({ 
                    test: `Form Validation ${index + 1}`, 
                    status: 'FAIL', 
                    message: `Validation incorrecte pour: ${JSON.stringify(testCase)}` 
                });
            }
        });
    }

    async testUserFiltering() {
        console.log('📝 Test: Filtrage des utilisateurs');
        
        try {
            // Test de récupération des étudiants
            const response = await fetch('/api/users/etudiant');
            if (response.ok) {
                const students = await response.json();
                this.testResults.push({ 
                    test: 'User Filtering', 
                    status: 'PASS', 
                    message: `${students.length} étudiants récupérés avec succès` 
                });
            } else {
                this.testResults.push({ 
                    test: 'User Filtering', 
                    status: 'FAIL', 
                    message: 'Impossible de récupérer les utilisateurs' 
                });
            }
        } catch (error) {
            this.testResults.push({ 
                test: 'User Filtering', 
                status: 'ERROR', 
                message: error.message 
            });
        }
    }

    async testErrorHandling() {
        console.log('📝 Test: Gestion des erreurs');
        
        // Test avec des données invalides
        const invalidMessage = {
            senderType: 'InvalidType',
            senderId: 1,
            receiverType: 'Etudiant',
            receiverId: 1,
            subject: '',
            content: ''
        };

        try {
            const response = await fetch('/messages/send', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(invalidMessage)
            });

            if (response.status === 400) {
                const error = await response.json();
                if (error.error) {
                    this.testResults.push({ 
                        test: 'Error Handling', 
                        status: 'PASS', 
                        message: 'Gestion correcte des erreurs de validation' 
                    });
                } else {
                    this.testResults.push({ 
                        test: 'Error Handling', 
                        status: 'FAIL', 
                        message: 'Erreur retournée sans message' 
                    });
                }
            } else {
                this.testResults.push({ 
                    test: 'Error Handling', 
                    status: 'FAIL', 
                    message: 'Devrait retourner une erreur 400 pour des données invalides' 
                });
            }
        } catch (error) {
            this.testResults.push({ 
                test: 'Error Handling', 
                status: 'ERROR', 
                message: error.message 
            });
        }
    }

    displayResults() {
        console.log('\n📊 Résultats des tests:');
        console.log('========================');
        
        const passed = this.testResults.filter(r => r.status === 'PASS').length;
        const failed = this.testResults.filter(r => r.status === 'FAIL').length;
        const errors = this.testResults.filter(r => r.status === 'ERROR').length;
        
        this.testResults.forEach(result => {
            const icon = result.status === 'PASS' ? '✅' : result.status === 'FAIL' ? '❌' : '⚠️';
            console.log(`${icon} ${result.test}: ${result.message}`);
        });
        
        console.log('\n📈 Résumé:');
        console.log(`✅ Passés: ${passed}`);
        console.log(`❌ Échoués: ${failed}`);
        console.log(`⚠️ Erreurs: ${errors}`);
        console.log(`📊 Total: ${this.testResults.length}`);
        
        if (failed === 0 && errors === 0) {
            console.log('\n🎉 Tous les tests sont passés avec succès !');
        } else {
            console.log('\n🔧 Certains tests ont échoué. Veuillez vérifier les corrections.');
        }
    }
}

// Méthode helper pour la validation des données de formulaire
MessagingSystem.prototype.validateFormData = function(data) {
    // Vérifier si tous les champs sont remplis
    if (!data.receiverType || !data.receiverId || !data.subject || !data.content) {
        return false;
    }
    
    // Vérifier si l'utilisateur essaie de s'envoyer un message à lui-même
    if (data.receiverType === this.userType && data.receiverId === this.userId) {
        return false;
    }
    
    // Vérifier la longueur du sujet
    if (data.subject.length > 200) {
        return false;
    }
    
    // Vérifier la longueur du contenu
    if (data.content.length > 2000) {
        return false;
    }
    
    return true;
};

// Exécuter les tests si le script est chargé
if (typeof window !== 'undefined') {
    window.MessagingValidationTest = MessagingValidationTest;
    
    // Ajouter un bouton de test dans la console
    console.log('🧪 Pour exécuter les tests de validation, tapez: new MessagingValidationTest().runAllTests()');
} 