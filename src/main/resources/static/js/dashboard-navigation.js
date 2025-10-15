// Dashboard Navigation Script
document.addEventListener('DOMContentLoaded', function() {
    // Toggle between dashboard and messaging
    const messagingTab = document.getElementById('messagerie-tab');
    const dashboardTab = document.querySelector('.sidebar a[href="#"]');
    const dashboardContent = document.getElementById('dashboard-content');
    const messagingContent = document.getElementById('messaging-content');
    const navbarTitle = document.querySelector('.navbar h4');

    if (messagingTab) {
        messagingTab.addEventListener('click', function(e) {
            e.preventDefault();
            
            // Update sidebar active state
            document.querySelectorAll('.sidebar a').forEach(a => a.classList.remove('active'));
            this.classList.add('active');
            
            // Toggle content
            if (dashboardContent) dashboardContent.style.display = 'none';
            if (messagingContent) messagingContent.style.display = 'block';
            
            // Update navbar title
            if (navbarTitle) {
                navbarTitle.innerHTML = '<i class="fas fa-envelope me-2"></i>Messagerie';
            }
        });
    }

    if (dashboardTab) {
        dashboardTab.addEventListener('click', function(e) {
            e.preventDefault();
            
            // Update sidebar active state
            document.querySelectorAll('.sidebar a').forEach(a => a.classList.remove('active'));
            this.classList.add('active');
            
            // Toggle content
            if (dashboardContent) dashboardContent.style.display = 'block';
            if (messagingContent) messagingContent.style.display = 'none';
            
            // Update navbar title based on user type
            if (navbarTitle) {
                const userType = document.body.dataset.userType || 'Utilisateur';
                const icon = userType === 'Enseignant' ? 'fas fa-chalkboard-teacher' : 
                           userType === 'Admin' ? 'fas fa-user-shield' : 'fas fa-user-graduate';
                navbarTitle.innerHTML = `<i class="${icon} me-2"></i>Tableau de bord`;
            }
        });
    }

    // Initialize messaging system if messaging content exists
    if (messagingContent) {
        const userType = document.body.dataset.userType || 'Etudiant';
        const userId = parseInt(document.body.dataset.userId || '1');
        
        // Initialize messaging system
        if (typeof MessagingSystem !== 'undefined') {
            window.messagingSystem = new MessagingSystem(userType, userId);
        }
    }
}); 