// Variables globales
let currentModuleId = null;
let videoPlayers = [];
let modulesList = []; // Liste des modules pour la navigation

// Initialisation au chargement de la page
document.addEventListener('DOMContentLoaded', function() {
    console.log('=== INITIALISATION COURSE PLAYER ===');
    
    // Attendre un peu que le DOM soit complètement chargé
    setTimeout(() => {
        initializeCurrentModule();
        initializeModulesList();
        initializeModuleNavigation();
        attachNavigationButtonEvents();
        initializeVideoPlayers();
        handleMobileSidebar();
        initializeComments();
        initializeKeyboardNavigation();
        
        // Attendre un peu puis faire un diagnostic
        setTimeout(() => {
            debugVideoUrls();
            console.log('État final après initialisation:');
            console.log('- currentModuleId:', currentModuleId);
            console.log('- modulesList.length:', modulesList.length);
            console.log('- Boutons de navigation:', {
                prev: document.querySelector('.prev-btn'),
                next: document.querySelector('.next-btn')
            });
            afficherBoutonEvaluationFinale();
        }, 1000);
    }, 500);
});

// Initialiser la liste des modules
function initializeModulesList() {
    // Chercher les liens de modules avec différentes classes possibles
    let moduleLinks = document.querySelectorAll('.module-navigation');
    
    // Si aucun lien trouvé, essayer avec module-link
    if (moduleLinks.length === 0) {
        moduleLinks = document.querySelectorAll('.module-link');
        console.log('Aucun lien .module-navigation trouvé, essai avec .module-link');
    }
    
    // Si toujours aucun, essayer avec data-module-id
    if (moduleLinks.length === 0) {
        moduleLinks = document.querySelectorAll('[data-module-id]');
        console.log('Aucun lien .module-link trouvé, essai avec [data-module-id]');
    }
    
    console.log('Trouvé', moduleLinks.length, 'liens de modules');
    
    modulesList = Array.from(moduleLinks).map((link, index) => {
        const moduleId = link.getAttribute('data-module-id');
        console.log(`Module ${index + 1}:`, { 
            id: moduleId, 
            element: link,
            classes: link.className,
            tagName: link.tagName
        });
        return {
            id: moduleId,
            element: link,
            index: index
        };
    });
    
    console.log('Liste des modules initialisée:', modulesList);
    
    // Si aucun module trouvé, essayer de récupérer depuis l'URL
    if (modulesList.length === 0) {
        console.log('Aucun module trouvé dans le DOM, tentative de récupération depuis l\'URL...');
        const urlParams = new URLSearchParams(window.location.search);
        const moduleIdFromUrl = urlParams.get('moduleId');
        if (moduleIdFromUrl) {
            currentModuleId = moduleIdFromUrl;
            console.log('Module actuel récupéré depuis l\'URL:', currentModuleId);
        }
    }
}

// Navigation vers le module précédent
function navigateToPreviousModule() {
    console.log('Tentative de navigation vers le module précédent');
    console.log('Module actuel:', currentModuleId);
    console.log('Liste des modules:', modulesList);
    
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    console.log('Index actuel:', currentIndex);
    
    if (currentIndex > 0) {
        const previousModule = modulesList[currentIndex - 1];
        console.log('Module précédent trouvé:', previousModule);
        loadModuleContent(previousModule.id);
    } else {
        console.log('Impossible de naviguer vers le module précédent: déjà au premier module');
    }
}

// Navigation vers le module suivant
function navigateToNextModule() {
    console.log('Tentative de navigation vers le module suivant');
    console.log('Module actuel:', currentModuleId);
    console.log('Liste des modules:', modulesList);
    
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    console.log('Index actuel:', currentIndex);
    
    if (currentIndex < modulesList.length - 1) {
        const nextModule = modulesList[currentIndex + 1];
        console.log('Module suivant trouvé:', nextModule);
        loadModuleContent(nextModule.id);
    } else {
        console.log('Impossible de naviguer vers le module suivant: déjà au dernier module');
    }
}

// Mettre à jour l'état des boutons de navigation
function updateNavigationButtons() {
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    const prevBtn = document.querySelector('.prev-btn');
    const nextBtn = document.querySelector('.next-btn');
    
    console.log('Mise à jour des boutons de navigation:');
    console.log('- Index actuel:', currentIndex);
    console.log('- Total modules:', modulesList.length);
    console.log('- Bouton précédent trouvé:', !!prevBtn);
    console.log('- Bouton suivant trouvé:', !!nextBtn);
    
    if (prevBtn) {
        const canGoPrev = currentIndex > 0;
        prevBtn.disabled = !canGoPrev;
        if (!canGoPrev) {
            prevBtn.classList.add('disabled');
        } else {
            prevBtn.classList.remove('disabled');
        }
        console.log('- Bouton précédent disabled:', !canGoPrev);
    }
    
    if (nextBtn) {
        const canGoNext = currentIndex < modulesList.length - 1;
        nextBtn.disabled = !canGoNext;
        if (!canGoNext) {
            nextBtn.classList.add('disabled');
        } else {
            nextBtn.classList.remove('disabled');
        }
        console.log('- Bouton suivant disabled:', !canGoNext);
    }
    
    console.log('Boutons de navigation mis à jour. Index actuel:', currentIndex, 'Total modules:', modulesList.length);
    afficherBoutonEvaluationFinale();
}

// Identifier le module actuel au chargement de la page
function initializeCurrentModule() {
    console.log('=== INITIALISATION DU MODULE ACTUEL ===');
    
    // 1. Vérifier s'il y a un module actif dans la navigation
    let activeModuleLink = document.querySelector('.module-navigation.active');
    if (!activeModuleLink) {
        activeModuleLink = document.querySelector('.module-link.active');
        console.log('Aucun lien .module-navigation.active trouvé, essai avec .module-link.active');
    }
    
    if (activeModuleLink) {
        currentModuleId = activeModuleLink.getAttribute('data-module-id');
        console.log('Module actuel identifié depuis la navigation active:', currentModuleId);
    }
    
    // 2. Vérifier l'URL pour un moduleId en paramètre
    const urlParams = new URLSearchParams(window.location.search);
    const moduleIdFromUrl = urlParams.get('moduleId');
    if (moduleIdFromUrl) {
        if (moduleIdFromUrl !== currentModuleId) {
            currentModuleId = moduleIdFromUrl;
            console.log('Module actuel mis à jour depuis l\'URL:', currentModuleId);
        } else {
            console.log('Module actuel déjà défini depuis l\'URL:', currentModuleId);
        }
        // Mettre à jour la navigation active
        updateActiveModule(currentModuleId);
    }
    
    // 3. Si toujours aucun module actuel, prendre le premier de la liste
    if (!currentModuleId && modulesList.length > 0) {
        currentModuleId = modulesList[0].id;
        console.log('Module actuel défini comme premier de la liste:', currentModuleId);
        updateActiveModule(currentModuleId);
    }
    
    console.log('Module actuel final:', currentModuleId);
}

// Navigation dynamique des modules
function initializeModuleNavigation() {
    // Chercher les liens de modules avec différentes classes possibles
    let moduleLinks = document.querySelectorAll('.module-navigation');
    
    // Si aucun lien trouvé, essayer avec module-link
    if (moduleLinks.length === 0) {
        moduleLinks = document.querySelectorAll('.module-link');
        console.log('Navigation: Aucun lien .module-navigation trouvé, essai avec .module-link');
    }
    
    console.log('Initialisation de la navigation pour', moduleLinks.length, 'liens');
    
    moduleLinks.forEach((link, index) => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const moduleId = this.getAttribute('data-module-id');
            console.log('Clic sur module:', moduleId);
            if (moduleId && moduleId !== currentModuleId) {
                loadModuleContent(moduleId);
            } else {
                console.log('Module déjà actif ou ID invalide:', moduleId);
            }
        });
    });
    
    console.log('Navigation des modules initialisée');
}

// Charger le contenu d'un module
function loadModuleContent(moduleId) {
    const courseId = window.location.pathname.split('/').pop();
    const url = `/course-learning/module/${moduleId}/content?coursId=${courseId}`;
    
    console.log('🔄 Chargement du module:', moduleId, 'pour le cours:', courseId);
    showLoading();
    
    window.history.pushState({moduleId: moduleId}, '', `/course-learning/${courseId}?moduleId=${moduleId}`);
    
    fetch(url)
        .then(response => {
            if (!response.ok) {
                throw new Error(`Erreur HTTP: ${response.status} - ${response.statusText}`);
            }
            return response.text();
        })
        .then(html => {
            if (html.trim()) {
                const moduleContentContainer = document.querySelector('.course-main');
                if (moduleContentContainer) {
                    moduleContentContainer.innerHTML = html;
                }
                
                // Mettre à jour l'ID du module actuel immédiatement
                currentModuleId = moduleId;
                
                // Attendre un peu que le DOM soit mis à jour
                setTimeout(() => {
                    try {
                        updateActiveModule(moduleId);
                        initializeModulesList();
                        updateNavigationButtons();
                        attachNavigationButtonEvents();
                        initializeVideoPlayers();
                        initializeComments();
                        hideLoading();
                        
                        console.log('✅ Module chargé avec succès:', moduleId);
                        console.log('Boutons de navigation disponibles:', {
                            prev: document.querySelector('.prev-btn'),
                            next: document.querySelector('.next-btn')
                        });
                    } catch (error) {
                        console.error('❌ Erreur lors de l\'initialisation après chargement:', error);
                        hideLoading();
                        // Afficher un message d'erreur mais permettre de continuer
                        const errorDiv = document.createElement('div');
                        errorDiv.className = 'alert alert-warning mt-3';
                        errorDiv.innerHTML = `
                            <i class="fas fa-exclamation-triangle me-2"></i>
                            <strong>Attention:</strong> Certains éléments n'ont pas pu être initialisés correctement. 
                            <button class="btn btn-sm btn-outline-warning ms-2" onclick="retryInitialization()">
                                <i class="fas fa-redo me-1"></i>Réessayer
                            </button>
                        `;
                        const courseMain = document.querySelector('.course-main');
                        if (courseMain) {
                            courseMain.insertBefore(errorDiv, courseMain.firstChild);
                        }
                    }
                }, 200); // Augmenté le délai pour s'assurer que le DOM est prêt
            } else {
                throw new Error('Contenu vide reçu du serveur');
            }
        })
        .catch(error => {
            console.error('❌ Erreur lors du chargement du module:', error);
            hideLoading();
            
            // Afficher un message d'erreur avec option de retry
            const mainContent = document.querySelector('.course-main');
            if (mainContent) {
                mainContent.innerHTML = `
                    <div class="empty-state">
                        <i class="fas fa-exclamation-triangle text-danger fa-3x mb-3"></i>
                        <h3>Erreur de chargement</h3>
                        <p class="text-muted">Impossible de charger le contenu du module.</p>
                        <div class="alert alert-danger">
                            <strong>Détails:</strong> ${error.message}
                        </div>
                        <div class="mt-3">
                            <button class="btn btn-primary me-2" onclick="retryModuleLoad('${moduleId}')">
                                <i class="fas fa-redo me-2"></i>Réessayer
                            </button>
                            <button class="btn btn-outline-secondary" onclick="location.reload()">
                                <i class="fas fa-refresh me-2"></i>Recharger la page
                            </button>
                        </div>
                    </div>
                `;
            }
        });
}

// Fonction de retry pour le chargement de module
function retryModuleLoad(moduleId) {
    console.log('🔄 Tentative de rechargement du module:', moduleId);
    loadModuleContent(moduleId);
}

// Fonction de retry pour l'initialisation
function retryInitialization() {
    console.log('🔄 Tentative de réinitialisation...');
    try {
        updateActiveModule(currentModuleId);
        initializeModulesList();
        updateNavigationButtons();
        attachNavigationButtonEvents();
        initializeVideoPlayers();
        initializeComments();
        
        // Supprimer le message d'erreur
        const errorAlert = document.querySelector('.alert-warning');
        if (errorAlert) {
            errorAlert.remove();
        }
        
        console.log('✅ Réinitialisation réussie');
    } catch (error) {
        console.error('❌ Erreur lors de la réinitialisation:', error);
    }
}

// Debug des boutons de navigation
function debugNavigationButtons() {
    const prevBtn = document.querySelector('.prev-btn');
    const nextBtn = document.querySelector('.next-btn');
    
    console.log('=== Debug Boutons de Navigation ===');
    console.log('Bouton précédent trouvé:', !!prevBtn);
    if (prevBtn) {
        console.log('Bouton précédent - disabled:', prevBtn.disabled);
        console.log('Bouton précédent - classes:', prevBtn.className);
    }
    
    console.log('Bouton suivant trouvé:', !!nextBtn);
    if (nextBtn) {
        console.log('Bouton suivant - disabled:', nextBtn.disabled);
        console.log('Bouton suivant - classes:', nextBtn.className);
    }
    
    console.log('Module actuel:', currentModuleId);
    console.log('Liste des modules:', modulesList.map(m => m.id));
    console.log('===================================');
}

// Attacher les événements aux boutons de navigation
function attachNavigationButtonEvents() {
    console.log('=== ATTACHEMENT DES ÉVÉNEMENTS DE NAVIGATION ===');
    
    // Utiliser event delegation sur le conteneur principal
    const courseMain = document.querySelector('.course-main');
    if (!courseMain) {
        console.error('❌ Conteneur .course-main non trouvé');
        return;
    }
    
    // Supprimer les anciens event listeners
    courseMain.removeEventListener('click', handleNavigationClick);
    
    // Ajouter le nouveau event listener avec delegation
    courseMain.addEventListener('click', handleNavigationClick);
    
    console.log('✅ Event delegation attachée sur .course-main');
    
    // Vérifier que les boutons existent
    const prevBtn = document.querySelector('.prev-btn');
    const nextBtn = document.querySelector('.next-btn');
    
    console.log('Boutons trouvés:', {
        prev: !!prevBtn,
        next: !!nextBtn,
        prevDisabled: prevBtn ? prevBtn.disabled : 'N/A',
        nextDisabled: nextBtn ? nextBtn.disabled : 'N/A'
    });
}

// Fonction de gestion des clics avec event delegation
function handleNavigationClick(event) {
    const target = event.target;
    
    // Trouver le bouton cliqué (peut être le bouton lui-même ou un élément enfant)
    let button = target;
    while (button && !button.classList.contains('nav-btn')) {
        button = button.parentElement;
    }
    
    if (!button) {
        return; // Pas un bouton de navigation
    }
    
    console.log('Clic détecté sur:', button.className);
    
    // Empêcher le comportement par défaut
    event.preventDefault();
    event.stopPropagation();
    
    // Déterminer quelle action effectuer
    if (button.classList.contains('prev-btn')) {
        console.log('🔄 Navigation vers le module précédent');
        navigateToPreviousModule();
    } else if (button.classList.contains('next-btn')) {
        console.log('🔄 Navigation vers le module suivant');
        navigateToNextModule();
    }
}

// Mettre à jour le module actif dans la navigation
function updateActiveModule(moduleId) {
    console.log('Mise à jour du module actif:', moduleId);
    
    // Retirer la classe active de tous les liens
    document.querySelectorAll('.module-navigation').forEach(link => {
        link.classList.remove('active');
    });
    document.querySelectorAll('.module-link').forEach(link => {
        link.classList.remove('active');
    });
    
    // Ajouter la classe active au lien correspondant
    let activeLink = document.querySelector(`[data-module-id="${moduleId}"]`);
    if (activeLink) {
        activeLink.classList.add('active');
        console.log('Module actif mis à jour:', moduleId);
    } else {
        console.log('❌ Lien pour le module', moduleId, 'non trouvé');
    }
}

// Afficher l'indicateur de chargement
function showLoading() {
    const mainContent = document.querySelector('.course-main');
    if (mainContent) {
        mainContent.innerHTML = `
            <div class="loading">
                <i class="fas fa-spinner fa-spin"></i>
                <span class="ms-3">Chargement du module...</span>
            </div>
        `;
    }
}

// Masquer l'indicateur de chargement
function hideLoading() {
    // Le loading est masqué automatiquement quand le contenu est chargé
}

// Initialiser les lecteurs vidéo
function initializeVideoPlayers() {
    // Détruire les lecteurs existants
    videoPlayers.forEach(player => {
        if (player && typeof player.dispose === 'function') {
            player.dispose();
        }
    });
    videoPlayers = [];
    
    // Initialiser les nouveaux lecteurs
    const videos = document.querySelectorAll('.video-js');
    videos.forEach(function(video) {
        const videoId = video.id;
        const loadingOverlay = document.getElementById('loading-' + videoId.replace('video-', ''));
        
        // Configuration du lecteur vidéo
        const player = videojs(video, {
            responsive: true,
            fluid: true,
            playbackRates: [0.5, 1, 1.25, 1.5, 2],
            controlBar: {
                children: [
                    'playToggle',
                    'volumePanel',
                    'currentTimeDisplay',
                    'timeDivider',
                    'durationDisplay',
                    'progressControl',
                    'playbackRateMenuButton',
                    'fullscreenToggle'
                ]
            }
        });
        
        // Gestion des événements du lecteur
        player.ready(function() {
            console.log('Lecteur vidéo prêt:', videoId);
            
            // Masquer l'overlay de chargement quand la vidéo est prête
            if (loadingOverlay) {
                loadingOverlay.style.display = 'none';
            }
        });
        
        // Gestion des erreurs de chargement
        player.on('error', function() {
            console.error('Erreur de chargement vidéo:', videoId);
            
            // Afficher un message d'erreur
            const videoContainer = video.parentElement;
            videoContainer.innerHTML = `
                <div class="video-error">
                    <i class="fas fa-exclamation-triangle"></i>
                    <h4>Erreur de chargement</h4>
                    <p>Impossible de charger cette vidéo. Veuillez réessayer plus tard.</p>
                    <button class="btn btn-primary mt-3" onclick="retryVideoLoad('${videoId}')">
                        <i class="fas fa-redo me-2"></i>Réessayer
                    </button>
                </div>
            `;
        });
        
        // Gestion du chargement
        player.on('loadstart', function() {
            console.log('Début du chargement vidéo:', videoId);
            if (loadingOverlay) {
                loadingOverlay.style.display = 'flex';
            }
        });
        
        // Gestion de la fin du chargement
        player.on('loadeddata', function() {
            console.log('Vidéo chargée:', videoId);
            if (loadingOverlay) {
                loadingOverlay.style.display = 'none';
            }
        });
        
        // Gestion de la lecture
        player.on('play', function() {
            console.log('Lecture vidéo:', videoId);
            // Pause tous les autres lecteurs
            videoPlayers.forEach(otherPlayer => {
                if (otherPlayer !== player && !otherPlayer.paused()) {
                    otherPlayer.pause();
                }
            });
        });
        
        // Gestion de la pause
        player.on('pause', function() {
            console.log('Pause vidéo:', videoId);
        });
        
        // Gestion de la fin
        player.on('ended', function() {
            console.log('Fin vidéo:', videoId);
        });
        
        // Gestion du temps de lecture
        player.on('timeupdate', function() {
            const currentTime = player.currentTime();
            const duration = player.duration();
            if (duration > 0) {
                const progress = (currentTime / duration) * 100;
                // Ici vous pouvez ajouter la logique pour sauvegarder la progression
                console.log(`Progression vidéo ${videoId}: ${progress.toFixed(1)}%`);
            }
        });
        
        videoPlayers.push(player);
    });
    
    console.log(`${videoPlayers.length} lecteurs vidéo initialisés`);
}

// Fonction pour réessayer le chargement d'une vidéo
function retryVideoLoad(videoId) {
    console.log('Tentative de rechargement vidéo:', videoId);
    const videoElement = document.getElementById(videoId);
    if (videoElement) {
        // Recharger la vidéo
        videoElement.load();
        // Réinitialiser les lecteurs
        initializeVideoPlayers();
    }
}

// Fonction de débogage pour vérifier les URLs des vidéos
function debugVideoUrls() {
    const videos = document.querySelectorAll('.video-js');
    console.log('=== DEBUG VIDÉOS ===');
    videos.forEach((video, index) => {
        const sources = video.querySelectorAll('source');
        sources.forEach(source => {
            console.log(`Vidéo ${index + 1}:`, {
                id: video.id,
                src: source.src,
                type: source.type,
                url: source.getAttribute('src')
            });
            
            // Tester si l'URL est accessible
            fetch(source.src, { method: 'HEAD' })
                .then(response => {
                    console.log(`✅ Vidéo ${index + 1} accessible:`, response.status);
                })
                .catch(error => {
                    console.error(`❌ Vidéo ${index + 1} inaccessible:`, error);
                });
        });
    });
}

// Initialiser les commentaires
function initializeComments() {
    const commentForm = document.querySelector('.comment-form');
    const commentTextarea = document.querySelector('.comment-textarea');
    const commentSubmit = document.querySelector('.comment-submit');
    
    if (commentSubmit) {
        commentSubmit.addEventListener('click', function() {
            const comment = commentTextarea.value.trim();
            if (comment) {
                // Ici vous pouvez ajouter la logique pour sauvegarder le commentaire
                console.log('Commentaire à sauvegarder:', comment);
                
                // Exemple d'ajout d'un commentaire à la liste
                addCommentToList(comment);
                
                // Vider le champ de texte
                commentTextarea.value = '';
            }
        });
    }
}

// Ajouter un commentaire à la liste
function addCommentToList(commentText) {
    const commentsList = document.querySelector('.comments-list');
    if (commentsList) {
        const commentElement = document.createElement('div');
        commentElement.className = 'comment-item border-bottom py-3';
        commentElement.innerHTML = `
            <div class="d-flex align-items-start gap-3">
                <div class="comment-avatar">
                    <i class="fas fa-user-circle fa-2x text-muted"></i>
                </div>
                <div class="comment-content flex-grow-1">
                    <div class="comment-header d-flex justify-content-between align-items-center mb-2">
                        <strong class="comment-author">Vous</strong>
                        <small class="text-muted">À l'instant</small>
                    </div>
                    <p class="comment-text mb-0">${commentText}</p>
                </div>
            </div>
        `;
        commentsList.appendChild(commentElement);
    }
}

// Gestion du responsive pour mobile
function handleMobileSidebar() {
    const sidebar = document.querySelector('.course-sidebar');
    const header = document.querySelector('.course-header');
    
    if (window.innerWidth <= 768) {
        // Ajouter un bouton pour ouvrir/fermer la sidebar sur mobile
        if (!document.querySelector('.mobile-menu-toggle')) {
            const toggleBtn = document.createElement('button');
            toggleBtn.className = 'mobile-menu-toggle btn btn-primary';
            toggleBtn.innerHTML = '<i class="fas fa-bars"></i>';
            toggleBtn.style.cssText = `
                position: fixed;
                top: 15px;
                left: 15px;
                z-index: 300;
                background: var(--primary-color);
                border: none;
                border-radius: 8px;
                padding: 10px;
                color: white;
            `;
            
            toggleBtn.addEventListener('click', function() {
                sidebar.classList.toggle('open');
            });
            
            document.body.appendChild(toggleBtn);
        }
    }
}

// Appeler la fonction au chargement et au redimensionnement
window.addEventListener('resize', handleMobileSidebar);

// Fermer la sidebar mobile en cliquant à l'extérieur
document.addEventListener('click', function(e) {
    const sidebar = document.querySelector('.course-sidebar');
    const toggleBtn = document.querySelector('.mobile-menu-toggle');
    
    if (window.innerWidth <= 768 && 
        !sidebar.contains(e.target) && 
        !toggleBtn.contains(e.target) &&
        sidebar.classList.contains('open')) {
        sidebar.classList.remove('open');
    }
});

// Gestion de l'historique du navigateur
window.addEventListener('popstate', function(event) {
    if (event.state && event.state.moduleId) {
        loadModuleContent(event.state.moduleId);
    }
});

// Initialiser la navigation par clavier
function initializeKeyboardNavigation() {
    document.addEventListener('keydown', function(event) {
        // Ne pas intercepter les touches si l'utilisateur tape dans un champ de saisie
        if (event.target.tagName === 'INPUT' || event.target.tagName === 'TEXTAREA') {
            return;
        }
        
        switch(event.key) {
            case 'ArrowLeft':
                event.preventDefault();
                navigateToPreviousModule();
                break;
            case 'ArrowRight':
                event.preventDefault();
                navigateToNextModule();
                break;
        }
    });
    
    console.log('Navigation par clavier initialisée (flèches gauche/droite)');
}

// Fonction de test globale pour diagnostiquer les problèmes
window.testNavigation = function() {
    console.log('=== TEST DE NAVIGATION ===');
    console.log('Variables globales:');
    console.log('- currentModuleId:', currentModuleId);
    console.log('- modulesList.length:', modulesList.length);
    console.log('- modulesList:', modulesList);
    
    console.log('\nÉléments DOM:');
    console.log('- .prev-btn:', document.querySelector('.prev-btn'));
    console.log('- .next-btn:', document.querySelector('.next-btn'));
    console.log('- .module-navigation:', document.querySelectorAll('.module-navigation').length);
    
    console.log('\nTest des fonctions:');
    console.log('- navigateToPreviousModule:', typeof navigateToPreviousModule);
    console.log('- navigateToNextModule:', typeof navigateToNextModule);
    console.log('- loadModuleContent:', typeof loadModuleContent);
    
    console.log('\nÉtat actuel:');
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    console.log('- Index actuel:', currentIndex);
    console.log('- Peut aller précédent:', currentIndex > 0);
    console.log('- Peut aller suivant:', currentIndex < modulesList.length - 1);
    
    console.log('=== FIN DU TEST ===');
};

// Fonction de diagnostic pour tester le bouton "module suivant"
window.testNextButton = function() {
    console.log('=== TEST BOUTON SUIVANT ===');
    
    const nextBtn = document.querySelector('.next-btn');
    console.log('Bouton suivant trouvé:', !!nextBtn);
    
    if (nextBtn) {
        console.log('Propriétés du bouton:');
        console.log('- disabled:', nextBtn.disabled);
        console.log('- classes:', nextBtn.className);
        console.log('- textContent:', nextBtn.textContent.trim());
        console.log('- onclick:', nextBtn.onclick);
        
        // Vérifier les event listeners
        const eventListeners = getEventListeners ? getEventListeners(nextBtn) : 'Non disponible';
        console.log('- event listeners:', eventListeners);
        
        // Simuler un clic
        console.log('Simulation d\'un clic...');
        nextBtn.click();
    } else {
        console.log('❌ Bouton suivant non trouvé dans le DOM');
    }
    
    console.log('=== FIN TEST BOUTON SUIVANT ===');
};

// Test de la navigation manuelle
window.testManualNavigation = function() {
    console.log('=== TEST NAVIGATION MANUELLE ===');
    
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    console.log('Index actuel:', currentIndex);
    
    if (currentIndex < modulesList.length - 1) {
        const nextModule = modulesList[currentIndex + 1];
        console.log('Module suivant à charger:', nextModule);
        console.log('Chargement manuel...');
        loadModuleContent(nextModule.id);
    } else {
        console.log('❌ Impossible de naviguer: déjà au dernier module');
    }
    
    console.log('=== FIN TEST NAVIGATION MANUELLE ===');
};

// Fonction pour forcer le rechargement des événements
window.reloadNavigationEvents = function() {
    console.log('Rechargement des événements de navigation...');
    attachNavigationButtonEvents();
    updateNavigationButtons();
    console.log('Événements rechargés');
};

// Diagnostic automatique au chargement
function runAutoDiagnostic() {
    console.log('🔍 DIAGNOSTIC AUTOMATIQUE EN COURS...');
    
    setTimeout(() => {
        console.log('=== DIAGNOSTIC AUTOMATIQUE ===');
        
        // Vérifier les boutons
        const prevBtn = document.querySelector('.prev-btn');
        const nextBtn = document.querySelector('.next-btn');
        
        console.log('Boutons trouvés:');
        console.log('- Précédent:', !!prevBtn);
        console.log('- Suivant:', !!nextBtn);
        
        if (!nextBtn) {
            console.log('❌ PROBLÈME: Bouton suivant non trouvé');
            console.log('💡 SOLUTION: Exécutez reloadNavigationEvents()');
        } else {
            console.log('✅ Bouton suivant trouvé');
            console.log('- Disabled:', nextBtn.disabled);
            console.log('- Classes:', nextBtn.className);
        }
        
        // Vérifier la liste des modules
        console.log('Liste des modules:', modulesList.length);
        if (modulesList.length === 0) {
            console.log('❌ PROBLÈME: Aucun module dans la liste');
        } else {
            console.log('✅ Modules trouvés:', modulesList.length);
        }
        
        // Vérifier le module actuel
        console.log('Module actuel:', currentModuleId);
        if (!currentModuleId) {
            console.log('❌ PROBLÈME: Aucun module actuel défini');
        }
        
        console.log('=== FIN DIAGNOSTIC ===');
    }, 1000);
}

// Fonction de test simple pour vérifier les boutons
window.testButtons = function() {
    console.log('=== TEST DES BOUTONS ===');
    
    const prevBtn = document.querySelector('.prev-btn');
    const nextBtn = document.querySelector('.next-btn');
    
    console.log('Bouton précédent:', {
        exists: !!prevBtn,
        disabled: prevBtn ? prevBtn.disabled : 'N/A',
        classes: prevBtn ? prevBtn.className : 'N/A',
        text: prevBtn ? prevBtn.textContent.trim() : 'N/A'
    });
    
    console.log('Bouton suivant:', {
        exists: !!nextBtn,
        disabled: nextBtn ? nextBtn.disabled : 'N/A',
        classes: nextBtn ? nextBtn.className : 'N/A',
        text: nextBtn ? nextBtn.textContent.trim() : 'N/A'
    });
    
    // Tester le clic manuellement
    if (nextBtn && !nextBtn.disabled) {
        console.log('Test de clic sur le bouton suivant...');
        nextBtn.click();
    } else {
        console.log('Bouton suivant non disponible pour le test');
    }
    
    console.log('=== FIN TEST ===');
};

// Fonction de diagnostic complète
window.diagnoseNavigation = function() {
    console.log('=== DIAGNOSTIC COMPLET DE LA NAVIGATION ===');
    
    // 1. Vérifier les variables globales
    console.log('1. Variables globales:');
    console.log('- currentModuleId:', currentModuleId);
    console.log('- modulesList.length:', modulesList.length);
    console.log('- modulesList:', modulesList);
    
    // 2. Vérifier les éléments DOM
    console.log('2. Éléments DOM:');
    const courseMain = document.querySelector('.course-main');
    const prevBtn = document.querySelector('.prev-btn');
    const nextBtn = document.querySelector('.next-btn');
    const moduleLinks = document.querySelectorAll('.module-navigation');
    
    console.log('- .course-main:', !!courseMain);
    console.log('- .prev-btn:', !!prevBtn);
    console.log('- .next-btn:', !!nextBtn);
    console.log('- .module-navigation count:', moduleLinks.length);
    
    // 3. Vérifier les propriétés des boutons
    if (prevBtn) {
        console.log('3. Bouton précédent:');
        console.log('- disabled:', prevBtn.disabled);
        console.log('- classes:', prevBtn.className);
        console.log('- textContent:', prevBtn.textContent.trim());
        console.log('- onclick:', prevBtn.onclick);
        console.log('- event listeners:', prevBtn.onclick ? 'onclick présent' : 'aucun onclick');
    }
    
    if (nextBtn) {
        console.log('4. Bouton suivant:');
        console.log('- disabled:', nextBtn.disabled);
        console.log('- classes:', nextBtn.className);
        console.log('- textContent:', nextBtn.textContent.trim());
        console.log('- onclick:', nextBtn.onclick);
        console.log('- event listeners:', nextBtn.onclick ? 'onclick présent' : 'aucun onclick');
    }
    
    // 4. Tester les fonctions
    console.log('5. Test des fonctions:');
    console.log('- navigateToPreviousModule:', typeof navigateToPreviousModule);
    console.log('- navigateToNextModule:', typeof navigateToNextModule);
    console.log('- loadModuleContent:', typeof loadModuleContent);
    console.log('- attachNavigationButtonEvents:', typeof attachNavigationButtonEvents);
    
    // 5. Calculer l'état de navigation
    const currentIndex = modulesList.findIndex(module => module.id === currentModuleId);
    console.log('6. État de navigation:');
    console.log('- Index actuel:', currentIndex);
    console.log('- Peut aller précédent:', currentIndex > 0);
    console.log('- Peut aller suivant:', currentIndex < modulesList.length - 1);
    
    // 6. Tester le clic manuellement
    console.log('7. Test de clic manuel:');
    if (nextBtn && !nextBtn.disabled) {
        console.log('Tentative de clic sur le bouton suivant...');
        try {
            nextBtn.click();
            console.log('✅ Clic réussi');
        } catch (error) {
            console.error('❌ Erreur lors du clic:', error);
        }
    } else {
        console.log('❌ Bouton suivant non disponible pour le test');
    }
    
    console.log('=== FIN DIAGNOSTIC ===');
};

function afficherBoutonEvaluationFinale() {
    const btn = document.getElementById('final-eval-btn');
    if (btn) {
        btn.style.display = 'inline-flex';
        btn.onclick = function() {
            const pathParts = window.location.pathname.split('/');
            let coursId = null;
            for (let i = 0; i < pathParts.length; i++) {
                if (pathParts[i] === 'course-learning' && i + 1 < pathParts.length) {
                    coursId = pathParts[i + 1];
                    break;
                }
            }
            if (coursId) {
                window.location.href = `/evaluation-finale/${coursId}`;
            }
        };
    }
} 