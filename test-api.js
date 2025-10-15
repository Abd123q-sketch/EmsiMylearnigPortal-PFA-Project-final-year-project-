// Test script pour l'API de messagerie
const fetch = require('node-fetch');

const BASE_URL = 'http://localhost:8080';

async function testAPI() {
    console.log('🧪 Test de l\'API de messagerie...\n');
    
    try {
        // Test 1: Tous les enseignants
        console.log('📋 Test 1: Tous les enseignants');
        const allTeachers = await fetch(`${BASE_URL}/api/users/enseignant`);
        const allTeachersData = await allTeachers.json();
        console.log(`✅ ${allTeachersData.length} enseignants trouvés:`);
        allTeachersData.forEach(t => console.log(`   - ${t.nom} ${t.prenom} (ID: ${t.id})`));
        console.log('');
        
        // Test 2: Enseignants pour étudiant ID 1 (John Doe - Groupe IIR10)
        console.log('📋 Test 2: Enseignants pour étudiant ID 1 (John Doe - Groupe IIR10)');
        const filtered1 = await fetch(`${BASE_URL}/api/users/enseignant?etudiantId=1`);
        const filtered1Data = await filtered1.json();
        console.log(`✅ ${filtered1Data.length} enseignant(s) trouvé(s):`);
        filtered1Data.forEach(t => console.log(`   - ${t.nom} ${t.prenom} (ID: ${t.id})`));
        console.log('');
        
        // Test 3: Enseignants pour étudiant ID 3 (Bob Johnson - Groupe IIR11)
        console.log('📋 Test 3: Enseignants pour étudiant ID 3 (Bob Johnson - Groupe IIR11)');
        const filtered3 = await fetch(`${BASE_URL}/api/users/enseignant?etudiantId=3`);
        const filtered3Data = await filtered3.json();
        console.log(`✅ ${filtered3Data.length} enseignant(s) trouvé(s):`);
        filtered3Data.forEach(t => console.log(`   - ${t.nom} ${t.prenom} (ID: ${t.id})`));
        console.log('');
        
        // Test 4: Enseignants pour étudiant ID 5 (Charlie Brown - Groupe IIR12)
        console.log('📋 Test 4: Enseignants pour étudiant ID 5 (Charlie Brown - Groupe IIR12)');
        const filtered5 = await fetch(`${BASE_URL}/api/users/enseignant?etudiantId=5`);
        const filtered5Data = await filtered5.json();
        console.log(`✅ ${filtered5Data.length} enseignant(s) trouvé(s):`);
        filtered5Data.forEach(t => console.log(`   - ${t.nom} ${t.prenom} (ID: ${t.id})`));
        console.log('');
        
        // Vérification des résultats
        console.log('🔍 Vérification des résultats:');
        console.log(`- Étudiant 1 devrait voir 2 enseignants: ${filtered1Data.length === 2 ? '✅' : '❌'}`);
        console.log(`- Étudiant 3 devrait voir 2 enseignants: ${filtered3Data.length === 2 ? '✅' : '❌'}`);
        console.log(`- Étudiant 5 devrait voir 2 enseignants: ${filtered5Data.length === 2 ? '✅' : '❌'}`);
        
        // Vérifier que les enseignants sont différents selon les groupes
        const teachers1 = filtered1Data.map(t => t.id).sort();
        const teachers3 = filtered3Data.map(t => t.id).sort();
        const teachers5 = filtered5Data.map(t => t.id).sort();
        
        console.log(`- Étudiants 1 et 3 ont des enseignants différents: ${JSON.stringify(teachers1) !== JSON.stringify(teachers3) ? '✅' : '❌'}`);
        console.log(`- Étudiants 1 et 5 ont des enseignants différents: ${JSON.stringify(teachers1) !== JSON.stringify(teachers5) ? '✅' : '❌'}`);
        console.log(`- Étudiants 3 et 5 ont des enseignants différents: ${JSON.stringify(teachers3) !== JSON.stringify(teachers5) ? '✅' : '❌'}`);
        
    } catch (error) {
        console.error('❌ Erreur lors du test:', error.message);
    }
}

// Attendre que l'application démarre
setTimeout(testAPI, 5000); 