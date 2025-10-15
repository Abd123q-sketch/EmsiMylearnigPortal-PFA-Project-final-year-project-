// Messaging System JavaScript
class MessagingSystem {
    constructor(userType, userId) {
        this.userType = userType;
        this.userId = userId;
        this.currentBox = 'inbox'; // 'inbox' or 'sent'
        this.init();
    }

    init() {
        this.loadMessages();
        this.setupEventListeners();
        this.setupSearch();
    }

    setupEventListeners() {
        // Onglets Inbox/Sent
        document.getElementById('inbox-tab')?.addEventListener('click', () => this.switchToInbox());
        document.getElementById('sent-tab')?.addEventListener('click', () => this.switchToSent());
        
        // Nouveau message
        document.getElementById('new-message-btn')?.addEventListener('click', () => {
            this.showNewMessageModal();
        });
        
        // Fermer modals
        document.querySelectorAll('.close-modal').forEach(btn => {
            btn.addEventListener('click', () => this.closeModals());
        });

        // Envoyer message
        document.getElementById('send-message-btn')?.addEventListener('click', () => {
            this.sendMessage();
        });
        
        // Recherche
        document.getElementById('search-input')?.addEventListener('input', (e) => {
            this.searchMessages(e.target.value);
        });

        // Validation en temps réel pour le formulaire
        this.setupFormValidation();
    }

    setupFormValidation() {
        const form = document.getElementById('new-message-form');
        if (!form) return;
        
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        const sendButton = document.getElementById('send-message-btn');
        
        // Validation lors du changement de type de destinataire
        receiverTypeSelect?.addEventListener('change', () => {
            this.validateForm();
        });
        
        // Validation lors du changement de destinataire
        receiverIdSelect?.addEventListener('change', () => {
            this.validateForm();
        });
        
        // Validation lors de la saisie du sujet et contenu
        document.getElementById('message-subject')?.addEventListener('input', () => {
            this.validateForm();
        });
        
        document.getElementById('message-content')?.addEventListener('input', () => {
            this.validateForm();
        });
    }

    validateForm() {
        const form = document.getElementById('new-message-form');
        const sendButton = document.getElementById('send-message-btn');
        if (!form || !sendButton) return;
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        const receiverTypeHidden = document.getElementById('receiver-type-hidden');
        const receiverIdHidden = document.getElementById('receiver-id-hidden');
        let receiverType = receiverTypeSelect ? receiverTypeSelect.value : '';
        let receiverId = receiverIdSelect ? receiverIdSelect.value : '';
        // Si les selects sont désactivés, lire les champs cachés
        if (receiverTypeSelect && receiverTypeSelect.disabled && receiverTypeHidden) {
            receiverType = receiverTypeHidden.value;
        }
        if (receiverIdSelect && receiverIdSelect.disabled && receiverIdHidden) {
            receiverId = receiverIdHidden.value;
        }
        const subject = document.getElementById('message-subject')?.value.trim();
        const content = document.getElementById('message-content')?.value.trim();
        let isValid = true;
        let errorMessage = '';
        if (!receiverType || !receiverId || !subject || !content) {
            isValid = false;
            errorMessage = 'Veuillez remplir tous les champs obligatoires';
        } else if (receiverType === this.userType && parseInt(receiverId) === this.userId) {
            isValid = false;
            errorMessage = 'Vous ne pouvez pas vous envoyer un message à vous-même';
        } else if (subject.length > 200) {
            isValid = false;
            errorMessage = 'Le sujet ne peut pas dépasser 200 caractères';
        } else if (content.length > 2000) {
            isValid = false;
            errorMessage = 'Le message ne peut pas dépasser 2000 caractères';
        }
        sendButton.disabled = !isValid;
        sendButton.title = errorMessage || 'Envoyer le message';
        let errorElement = document.getElementById('form-error-message');
        if (!errorElement && errorMessage) {
            errorElement = document.createElement('div');
            errorElement.id = 'form-error-message';
            errorElement.className = 'alert alert-danger mt-2';
            form.appendChild(errorElement);
        }
        if (errorElement) {
            if (errorMessage) {
                errorElement.textContent = errorMessage;
                errorElement.style.display = 'block';
            } else {
                errorElement.style.display = 'none';
            }
        }
    }

    setupSearch() {
        const searchInput = document.getElementById('search-input');
        if (searchInput) {
            let timeout;
            searchInput.addEventListener('input', (e) => {
                clearTimeout(timeout);
                timeout = setTimeout(() => {
                    this.searchMessages(e.target.value);
                }, 300);
            });
        }
    }

    async loadMessages() {
        console.log(`📨 Chargement des messages pour ${this.userType} (ID: ${this.userId}) - Boîte: ${this.currentBox}`);
        
        try {
            // Utiliser les endpoints corrects du contrôleur
            const endpoint = this.currentBox === 'inbox' ? '/messages/inbox' : '/messages/sent';
            const url = `${endpoint}?userType=${this.userType}&userId=${this.userId}`;
            console.log('🌐 URL de requête:', url);
            
            const response = await fetch(url);
            console.log('📡 Réponse reçue:', { status: response.status, ok: response.ok });
            
            if (!response.ok) {
                throw new Error(`Erreur HTTP: ${response.status} ${response.statusText}`);
            }
            
            const messages = await response.json();
            console.log(`✅ ${messages.length} messages chargés:`, messages);
            
            this.displayMessages(messages);
        } catch (error) {
            console.error('❌ Erreur lors du chargement des messages:', error);
            console.error('🔍 Détails de l\'erreur:', {
                userType: this.userType,
                userId: this.userId,
                currentBox: this.currentBox,
                error: error.message
            });
            this.showNotification('Erreur lors du chargement des messages', 'error');
            
            // Afficher un message d'erreur dans la liste
            const container = document.getElementById(`${this.currentBox}-list`);
            if (container) {
                container.innerHTML = `
                    <div class="text-center text-danger py-4">
                        <i class="fas fa-exclamation-triangle fa-3x mb-3"></i>
                        <p>Erreur lors du chargement des messages</p>
                        <small>${error.message}</small>
                    </div>
                `;
            }
        }
    }
    async searchMessages(query) {
        if (!query.trim()) {
            this.loadMessages();
            return;
        }

        try {
            const response = await fetch(`/messages/search?userType=${this.userType}&userId=${this.userId}&query=${encodeURIComponent(query)}&boxType=${this.currentBox}`);
            const messages = await response.json();
            this.displayMessages(messages);
        } catch (error) {
            console.error('Erreur lors de la recherche:', error);
        }
    }

    displayMessages(messages) {
        const container = document.getElementById(`${this.currentBox}-list`);
        if (!container) return;

        if (messages.length === 0) {
            container.innerHTML = `
                <div class="text-center text-muted py-4">
                    <i class="fas fa-inbox fa-3x mb-3"></i>
                    <p>Aucun message dans la boîte ${this.currentBox === 'inbox' ? 'de réception' : 'd\'envoi'}</p>
                </div>
            `;
            return;
        }

        container.innerHTML = messages.map(message => this.createMessageCard(message)).join('');
        
        // Ajouter les event listeners pour les actions
        this.addMessageEventListeners();
    }

    createMessageCard(message) {
        const isInbox = this.currentBox === 'inbox';
        const otherParty = isInbox ? message.senderType : message.receiverType;
        const otherPartyId = isInbox ? message.senderId : message.receiverId;
        const statusClass = message.isRead ? 'read' : 'unread';
        const statusIcon = message.isRead ? 'fas fa-envelope-open' : 'fas fa-envelope';
        // Ajout d'une info explicite pour les messages envoyés
        let sentInfo = '';
        if (!isInbox) {
            sentInfo = `<div class='sent-info text-primary small'>Vous avez envoyé ce message à : <span class="sender-name" data-type="${otherParty}" data-id="${otherPartyId}">Chargement...</span></div>`;
        }
        return `
            <div class="message-card ${statusClass}" data-message-id="${message.id}">
                <div class="message-header">
                    <div class="message-info">
                        <div class="message-sender">
                            <i class="fas fa-user-circle me-2"></i>
                            <span class="sender-name" data-type="${otherParty}" data-id="${otherPartyId}">
                                Chargement...
                            </span>
                        </div>
                        <div class="message-subject">${this.escapeHtml(message.subject)}</div>
                        ${sentInfo}
                    </div>
                    <div class="message-meta">
                        <span class="message-date">${this.formatDate(message.timestamp)}</span>
                        <div class="message-actions">
                            <button class="btn btn-sm btn-outline-primary read-message" title="Lire">
                                <i class="fas fa-eye"></i>
                            </button>
                            <button class="btn btn-sm btn-outline-success reply-message" title="Répondre">
                                <i class="fas fa-reply"></i>
                            </button>
                            <button class="btn btn-sm btn-outline-danger delete-message" title="Supprimer">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </div>
                </div>
                <div class="message-status">
                    <i class="${statusIcon}"></i>
                    <span>${message.isRead ? 'Lu' : 'Non lu'}</span>
                </div>
            </div>
        `;
    }

    addMessageEventListeners() {
        // Lire message
        document.querySelectorAll('.read-message').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const messageId = e.target.closest('.message-card').dataset.messageId;
                this.readMessage(messageId);
            });
        });

        // Répondre
        document.querySelectorAll('.reply-message').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const messageCard = e.target.closest('.message-card');
                const messageId = messageCard.dataset.messageId;
                const senderName = messageCard.querySelector('.sender-name');
                const senderType = senderName.dataset.type;
                const senderId = senderName.dataset.id;
                this.replyToMessage(messageId, senderType, senderId);
            });
        });

        // Supprimer
        document.querySelectorAll('.delete-message').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const messageId = e.target.closest('.message-card').dataset.messageId;
                this.deleteMessage(messageId);
            });
        });

        // Charger les noms des utilisateurs
        this.loadUserNames();
    }

    async loadUserNames() {
        const nameElements = document.querySelectorAll('.sender-name[data-type][data-id]');
        
        for (const element of nameElements) {
            const userType = element.dataset.type;
            const userId = element.dataset.id;
            
            try {
                const name = await this.getUserName(userType, userId);
                element.textContent = name;
            } catch (error) {
                element.textContent = `${userType} #${userId}`;
            }
        }
    }

    async getUserName(userType, userId) {
        // Endpoints pour récupérer les noms des utilisateurs
        const endpoints = {
            'Etudiant': `/api/users/etudiant/${userId}`,
            'Enseignant': `/api/users/enseignant/${userId}`,
            'Admin': `/api/users/admin/${userId}`
        };

        const endpoint = endpoints[userType];
        if (!endpoint) return `${userType} #${userId}`;

        try {
            const response = await fetch(endpoint);
            if (!response.ok) {
                throw new Error('User not found');
            }
            const user = await response.json();
            return `${user.nom} ${user.prenom}`;
        } catch (error) {
            console.error(`Erreur lors de la récupération du nom pour ${userType} ${userId}:`, error);
            return `${userType} #${userId}`;
        }
    }

    async readMessage(messageId) {
        try {
            const response = await fetch(`/messages/${messageId}?userType=${this.userType}&userId=${this.userId}`);
            const message = await response.json();
            this.showMessageDetail(message);
        } catch (error) {
            console.error('Erreur lors de la lecture du message:', error);
            this.showNotification('Erreur lors de la lecture du message', 'error');
        }
    }

    showMessageDetail(message) {
        const modal = document.getElementById('message-detail-modal');
        const content = document.getElementById('message-detail-content');
        
        const isInbox = this.currentBox === 'inbox';
        const otherParty = isInbox ? message.senderType : message.receiverType;
        const otherPartyId = isInbox ? message.senderId : message.receiverId;

        // Download link for admin only (show if attachmentPath exists, regardless of extension)
        let attachmentHtml = '';
        if (
            isInbox &&
            this.userType === 'Admin' &&
            message.attachmentPath
        ) {
            attachmentHtml = `<div class='mt-3'><a href='/messages/attachment/${message.id}?userType=Admin&userId=${this.userId}' class='btn btn-outline-primary' target='_blank'><i class='fas fa-file-download me-2'></i>Télécharger la feuille d'appel</a></div>`;
        }

        content.innerHTML = `
            <div class="message-detail">
                <div class="message-detail-header">
                    <h5>${this.escapeHtml(message.subject)}</h5>
                    <button type="button" class="btn-close close-modal"></button>
                </div>
                <div class="message-detail-meta">
                    <p><strong>De:</strong> <span class="sender-name" data-type="${otherParty}" data-id="${otherPartyId}">Chargement...</span></p>
                    <p><strong>Date:</strong> ${this.formatDate(message.timestamp)}</p>
                    <p><strong>Statut:</strong> ${message.isRead ? 'Lu' : 'Non lu'}</p>
                </div>
                <div class="message-detail-content"></div>
                ${attachmentHtml}
                <div class="message-detail-actions">
                    <button class="btn btn-primary reply-to-message" data-type="${otherParty}" data-id="${otherPartyId}">
                        <i class="fas fa-reply"></i> Répondre
                    </button>
                    <button class="btn btn-danger delete-current-message" data-id="${message.id}">
                        <i class="fas fa-trash"></i> Supprimer
                    </button>
                </div>
            </div>
        `;
        // Afficher le contenu HTML du message (bouton, etc.)
        content.querySelector('.message-detail-content').innerHTML = message.content;

        // Charger le nom de l'expéditeur
        this.loadUserNames();
        
        // Event listeners pour les actions
        content.querySelector('.reply-to-message').addEventListener('click', (e) => {
            const type = e.target.dataset.type;
            const id = e.target.dataset.id;
            this.replyToMessage(null, type, id);
        });

        content.querySelector('.delete-current-message').addEventListener('click', (e) => {
            const messageId = e.target.dataset.id;
            this.deleteMessage(messageId);
        });

        modal.style.display = 'block';
    }

    async replyToMessage(originalMessageId, replyToType, replyToId) {
        console.log('[replyToMessage] originalMessageId:', originalMessageId, 'replyToType:', replyToType, 'replyToId:', replyToId);
        console.log('[replyToMessage] this.userId:', this.userId);
        this.showNewMessageModal();
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        // NE PAS désactiver les selects, on les laisse actifs
        // On remplit la liste avec un seul choix (l'expéditeur du message d'origine)
        if (receiverTypeSelect && receiverIdSelect) {
            // Vider les options
            receiverTypeSelect.innerHTML = '';
            receiverIdSelect.innerHTML = '';
            // Ajouter l'option unique (type)
            const typeOption = document.createElement('option');
            typeOption.value = replyToType;
            typeOption.textContent = replyToType;
            receiverTypeSelect.appendChild(typeOption);
            receiverTypeSelect.value = replyToType;
            // Ajouter l'option unique (id)
            const idOption = document.createElement('option');
            idOption.value = replyToId;
            idOption.textContent = `ID: ${replyToId}`;
            receiverIdSelect.appendChild(idOption);
            receiverIdSelect.value = replyToId;
        }
        // Afficher une info sous le champ destinataire
        let info = document.getElementById('reply-info');
        if (!info) {
            info = document.createElement('div');
            info.id = 'reply-info';
            info.className = 'alert alert-info mt-2';
            receiverIdSelect.parentNode.appendChild(info);
        }
        info.textContent = `Vous répondez à : ${replyToType} #${replyToId}`;
        // Pré-remplir le sujet si besoin
        if (originalMessageId) {
            const subjectInput = document.getElementById('message-subject');
            if (subjectInput) {
                subjectInput.value = `Re: ${subjectInput.value}`;
            }
        }
        const sendButton = document.getElementById('send-message-btn');
        if (sendButton) {
            sendButton.disabled = false;
            sendButton.title = 'Envoyer la réponse';
        }
    }

    async sendMessage() {
        const form = document.getElementById('new-message-form');
        const formData = new FormData(form);
        // Utiliser les champs cachés si les selects sont désactivés OU si la valeur lue est vide
        let receiverType = formData.get('receiverType');
        let receiverId = formData.get('receiverId');
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        const receiverTypeHidden = document.getElementById('receiver-type-hidden');
        const receiverIdHidden = document.getElementById('receiver-id-hidden');
        if ((receiverTypeSelect && receiverTypeSelect.disabled) || !receiverType) {
            if (receiverTypeHidden && receiverTypeHidden.value) {
                receiverType = receiverTypeHidden.value;
            }
        }
        if ((receiverIdSelect && receiverIdSelect.disabled) || !receiverId) {
            if (receiverIdHidden && receiverIdHidden.value) {
                receiverId = receiverIdHidden.value;
            }
        }
        receiverId = parseInt(receiverId);
        const subject = formData.get('subject');
        const content = formData.get('content');
        // Log pour debug
        console.log('[sendMessage] senderType:', this.userType, 'senderId:', this.userId, 'receiverType:', receiverType, 'receiverId:', receiverId, 'subject:', subject, 'content:', content);
        // Validation côté client
        if (!receiverType || !receiverId || !subject || !content) {
            this.showNotification('Veuillez remplir tous les champs obligatoires', 'error');
            return;
        }
        // Empêcher l'envoi de messages à soi-même
        if (receiverType === this.userType && receiverId === this.userId) {
            this.showNotification('Vous ne pouvez pas vous envoyer un message à vous-même', 'error');
            return;
        }
        const message = {
            senderType: this.userType,
            senderId: this.userId,
            receiverType: receiverType,
            receiverId: receiverId,
            subject: subject.trim(),
            content: content.trim()
        };
        try {
            const response = await fetch('/messages/send', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(message)
            });
            if (response.ok) {
                const result = await response.json();
                this.showNotification('Message envoyé avec succès', 'success');
                this.closeModals();
                this.loadMessages();
                form.reset();
            } else {
                const errorData = await response.json();
                const errorMessage = errorData.error || 'Erreur lors de l\'envoi du message';
                this.showNotification(errorMessage, 'error');
            }
        } catch (error) {
            console.error('Erreur lors de l\'envoi du message:', error);
            this.showNotification('Erreur lors de l\'envoi du message', 'error');
        }
    }

    async deleteMessage(messageId) {
        if (!confirm('Êtes-vous sûr de vouloir supprimer ce message ?')) {
            return;
        }

        const deletedBy = this.currentBox === 'inbox' ? 'receiver' : 'sender';

        try {
            const response = await fetch(`/messages/${messageId}?deletedBy=${deletedBy}&userType=${this.userType}&userId=${this.userId}`, {
                method: 'DELETE'
            });

            if (response.ok) {
                this.showNotification('Message supprimé avec succès', 'success');
                this.loadMessages();
                this.closeModals();
            } else {
                throw new Error('Erreur lors de la suppression');
            }
        } catch (error) {
            console.error('Erreur lors de la suppression du message:', error);
            this.showNotification('Erreur lors de la suppression du message', 'error');
        }
    }

    switchToInbox() {
        this.currentBox = 'inbox';
        this.updateActiveTab();
        this.loadMessages();
    }

    switchToSent() {
        this.currentBox = 'sent';
        this.updateActiveTab();
        this.loadMessages();
    }

    updateActiveTab() {
        document.querySelectorAll('.messaging-tab').forEach(tab => tab.classList.remove('active'));
        document.getElementById(`${this.currentBox}-tab`)?.classList.add('active');
    }

    showNewMessageModal() {
        document.getElementById('new-message-modal').style.display = 'block';
        // Réinitialiser le formulaire
        const form = document.getElementById('new-message-form');
        if (form) {
            form.reset();
            // Supprimer les messages d'erreur précédents
            const errorElement = document.getElementById('form-error-message');
            if (errorElement) {
                errorElement.remove();
            }
            // Réinitialiser l'état du bouton d'envoi
            const sendButton = document.getElementById('send-message-btn');
            if (sendButton) {
                sendButton.disabled = true;
                sendButton.title = 'Veuillez remplir tous les champs';
            }
        }
        // Réactiver les champs destinataire si désactivés
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        if (receiverTypeSelect) receiverTypeSelect.disabled = false;
        if (receiverIdSelect) receiverIdSelect.disabled = false;
        this.loadReceivers();
    }

    async loadReceivers(userType = null, receiverIdToSelect = null, etudiantIdOverride = null) {
        const receiverTypeSelect = document.getElementById('receiver-type');
        const receiverIdSelect = document.getElementById('receiver-id');
        
        if (!receiverTypeSelect || !receiverIdSelect) return;

        // Déterminer les types d'utilisateurs disponibles selon le type actuel
        let availableTypes = [];
        switch (this.userType) {
            case 'Etudiant':
                availableTypes = ['Enseignant', 'Admin'];
                break;
            case 'Enseignant':
                availableTypes = ['Etudiant', 'Admin'];
                break;
            case 'Admin':
                availableTypes = ['Etudiant', 'Enseignant', 'Admin'];
                break;
            default:
                availableTypes = ['Etudiant', 'Enseignant', 'Admin'];
        }

        // Remplir le select des types
        receiverTypeSelect.innerHTML = '<option value="">Sélectionner un type</option>';
        availableTypes.forEach(type => {
            const option = document.createElement('option');
            option.value = type;
            option.textContent = type;
            receiverTypeSelect.appendChild(option);
        });

        // Si un type est spécifié, le sélectionner
        if (userType && availableTypes.includes(userType)) {
            receiverTypeSelect.value = userType;
        }

        // Supprimer les anciens event listeners en clonant l'élément
        const newReceiverTypeSelect = receiverTypeSelect.cloneNode(true);
        receiverTypeSelect.parentNode.replaceChild(newReceiverTypeSelect, receiverTypeSelect);
        
        // Ajouter le nouvel event listener
        newReceiverTypeSelect.addEventListener('change', async (e) => {
            const selectedType = e.target.value;
            if (selectedType) {
                await this.loadUsersByType(selectedType, receiverIdToSelect, etudiantIdOverride);
            } else {
                receiverIdSelect.innerHTML = '<option value="">Sélectionner un utilisateur</option>';
            }
            this.validateForm();
        });

        // Charger les utilisateurs si un type est déjà sélectionné
        if (newReceiverTypeSelect.value) {
            await this.loadUsersByType(newReceiverTypeSelect.value, receiverIdToSelect, etudiantIdOverride);
        }
        
        // Validation initiale
        this.validateForm();
    }

    async loadUsersByType(userType, receiverIdToSelect = null, etudiantIdOverride = null) {
        const receiverIdSelect = document.getElementById('receiver-id');
        if (!receiverIdSelect) {
            console.error('❌ Élément receiver-id non trouvé');
            return;
        }
        console.log(`🔄 Chargement des utilisateurs de type: ${userType}`);
        console.log(`👤 Utilisateur actuel: ${this.userType} (ID: ${this.userId})`);
        console.log('[loadUsersByType] etudiantIdOverride:', etudiantIdOverride, 'this.userId:', this.userId);
        let url = `/api/users/${userType.toLowerCase()}`;
        // Fallback ultime : récupère l'ID depuis le body si tout est null
        let etudiantId = etudiantIdOverride || this.userId;
        if (!etudiantId) {
            etudiantId = document.body.dataset.userId;
            console.log('[loadUsersByType] Fallback: etudiantId récupéré depuis le body:', etudiantId);
        }
        if (this.userType === 'Etudiant' && userType === 'Enseignant') {
            url += `?etudiantId=${etudiantId}`;
            console.log(`📚 URL pour étudiant: ${url}`);
        } else {
            console.log(`🌐 URL standard: ${url}`);
        }
        
        console.log('📡 Envoi de la requête...');
        const response = await fetch(url);
        console.log(`📡 Réponse reçue: ${response.status} ${response.statusText}`);
        
        if (!response.ok) {
            throw new Error(`Erreur HTTP: ${response.status} ${response.statusText}`);
        }
        
        const users = await response.json();
        console.log(' Utilisateurs reçus pour le select:', users);
        receiverIdSelect.innerHTML = '<option value="">Sélectionner un utilisateur</option>';
        let validOptions = 0;
        users.forEach(user => {
            if (!(userType === this.userType && user.id === this.userId)) {
                const option = document.createElement('option');
                option.value = user.id;
                option.textContent = `${user.nom || ''} ${user.prenom || ''}`.trim() || `Utilisateur ${user.id}`;
                receiverIdSelect.appendChild(option);
                validOptions++;
                if (receiverIdToSelect && String(user.id) === String(receiverIdToSelect)) {
                    option.selected = true;
                    console.log('[loadUsersByType] Option sélectionnée automatiquement:', option.value, option.textContent);
                }
                console.log(`   ✅ Ajouté: ${option.textContent} (ID: ${user.id})`);
            } else {
                console.log(`   ⏭️ Exclu (utilisateur actuel): ${user.nom} ${user.prenom} (ID: ${user.id})`);
            }
        });
        if (users.length > 1 && validOptions < users.length) {
            console.error('⚠️ Tous les utilisateurs reçus ne sont pas affichés dans le select !');
            this.showNotification('Erreur d\'affichage des destinataires. Veuillez recharger la page.', 'error');
        }
        this.validateForm();
        console.log('[loadUsersByType] receiverIdSelect.value:', receiverIdSelect.value);
    }

    closeModals() {
        document.querySelectorAll('.modal').forEach(modal => {
            modal.style.display = 'none';
        });
    }

    showNotification(message, type = 'info') {
        // Créer une notification toast
        const toast = document.createElement('div');
        toast.className = `toast-notification toast-${type}`;
        toast.innerHTML = `
            <div class="toast-content">
                <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'}"></i>
                <span>${message}</span>
            </div>
        `;

        document.body.appendChild(toast);

        // Afficher la notification
        setTimeout(() => toast.classList.add('show'), 100);

        // Masquer et supprimer après 3 secondes
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }

    formatDate(dateString) {
        const date = new Date(dateString);
        const now = new Date();
        const diffInHours = (now - date) / (1000 * 60 * 60);

        if (diffInHours < 24) {
            return date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
        } else if (diffInHours < 48) {
            return 'Hier';
        } else {
            return date.toLocaleDateString('fr-FR');
        }
    }

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// Initialiser la messagerie quand le DOM est chargé
document.addEventListener('DOMContentLoaded', function() {
    console.log('🚀 Initialisation du système de messagerie...');
    
    // Récupérer les informations utilisateur depuis les attributs data
    const userType = document.body.dataset.userType;
    const userId = document.body.dataset.userId;
    
    console.log('📊 Données utilisateur récupérées:', { userType, userId });
    
    // Vérifier que les données utilisateur sont présentes
    if (!userType || !userId) {
        console.error('❌ Données utilisateur manquantes:', { userType, userId });
        console.error('❌ Vérifiez que les attributs data-user-type et data-user-id sont présents dans la balise body');
        return;
    }
    
    // Convertir userId en nombre
    const numericUserId = parseInt(userId);
    if (isNaN(numericUserId)) {
        console.error('❌ ID utilisateur invalide:', userId);
        return;
    }
    
    console.log('✅ Données utilisateur valides:', { userType, userId: numericUserId });
    
    // Initialiser le système de messagerie
    try {
        window.messagingSystem = new MessagingSystem(userType, numericUserId);
        console.log('✅ Système de messagerie initialisé avec succès');
    } catch (error) {
        console.error('❌ Erreur lors de l\'initialisation du système de messagerie:', error);
    }
});

/* Ajoute un style visuel pour les champs readonly */
const style = document.createElement('style');
style.innerHTML = `.readonly-select { background-color: #f5f5f5 !important; color: #888 !important; cursor: not-allowed !important; }`;
document.head.appendChild(style); 