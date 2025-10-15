class VideoCallManager {
    constructor(userId, isTeacher = false) {
        // Identifiants et configuration
        this.userId = userId;
        this.isTeacher = isTeacher;
        this.sessionId = null;
        
        // Gestion des connexions et flux
        this.peerConnections = new Map(); // userId -> RTCPeerConnection
        this.localStream = null;
        this.remoteStreams = new Map(); // userId -> MediaStream
        this.participants = new Map(); // userId -> participant data
        
        // Configuration WebRTC
        this.iceServers = [
            { urls: 'stun:stun.l.google.com:19302' },
            { urls: 'stun:stun1.l.google.com:19302' },
            { urls: 'stun:stun2.l.google.com:19302' }
        ];
        
        // Éléments DOM
        this.videoContainer = document.getElementById('videoContainer');
        this.pendingIceCandidates = new Map(); // userId -> [candidate,...]
        
        // Initialisation
        this.initializeWebSocket();
        this.setupInitialEventListeners();
        this.startLocalStream();
    }

    // Initialisation du flux local
    async startLocalStream() {
        try {
            this.localStream = await navigator.mediaDevices.getUserMedia({
                video: true,
                audio: true
            });
            
            // Ajouter le flux local au conteneur vidéo
            this.addVideoStream(this.userId, this.localStream, true);
            
            // Notifier les autres participants que nous sommes prêts
            this.notifyReady();
        } catch (error) {
            console.error('Erreur lors de l\'accès aux médias:', error);
            alert('Impossible d\'accéder à la caméra et au microphone');
        }
    }

    // Création d'une connexion peer
    createPeerConnection(remoteUserId) {
        console.log(`Création d'une connexion peer avec ${remoteUserId}`);
        
        const pc = new RTCPeerConnection({ iceServers: this.iceServers });
        
        // Ajouter les tracks du flux local
        if (this.localStream) {
            this.localStream.getTracks().forEach(track => {
                pc.addTrack(track, this.localStream);
            });
        }

        // Gestion des candidats ICE
        pc.onicecandidate = event => {
            if (event.candidate) {
                console.log(`Envoi d'un candidat ICE à ${remoteUserId}`);
                this.sendMessage({
                    type: 'ICE_CANDIDATE',
                    sessionId: this.sessionId,
                    from: this.userId,
                    to: remoteUserId,
                    data: {
                        candidate: event.candidate
                    }
                });
            }
        };

        // Gestion des tracks entrants
        pc.ontrack = event => {
            console.log(`Réception d'un track de ${remoteUserId}`);
            let remoteStream = this.remoteStreams.get(remoteUserId);
            
            if (!remoteStream) {
                remoteStream = new MediaStream();
                this.remoteStreams.set(remoteUserId, remoteStream);
                this.addVideoStream(remoteUserId, remoteStream);
            }
            
            remoteStream.addTrack(event.track);
        };

        // Gestion des changements d'état de la connexion
        pc.onconnectionstatechange = () => {
            console.log(`État de la connexion avec ${remoteUserId}: ${pc.connectionState}`);
            if (pc.connectionState === 'failed') {
                this.reconnectPeer(remoteUserId);
            }
        };

        // Gestion des changements d'état ICE
        pc.oniceconnectionstatechange = () => {
            console.log(`État ICE avec ${remoteUserId}: ${pc.iceConnectionState}`);
            if (pc.iceConnectionState === 'failed') {
                pc.restartIce();
            }
        };

        this.peerConnections.set(remoteUserId, pc);
        return pc;
    }

    // Ajout d'un flux vidéo au DOM
    addVideoStream(userId, stream, isLocal = false) {
        console.log(`Ajout du flux vidéo pour ${userId} (local: ${isLocal})`);
        
        // Créer le conteneur du participant
        const participantContainer = document.createElement('div');
        participantContainer.id = `participant-${userId}`;
        participantContainer.className = 'video-item';
        
        // Créer l'élément vidéo
        const videoElem = document.createElement('video');
        videoElem.id = `video-${userId}`;
        videoElem.autoplay = true;
        videoElem.playsInline = true;
        if (isLocal) videoElem.muted = true;
        
        // Créer l'overlay avec le nom du participant
        const overlay = document.createElement('div');
        overlay.className = 'participant-name';
        overlay.textContent = this.participants.get(userId)?.name || userId;
        
        // Assembler les éléments
        participantContainer.appendChild(videoElem);
        participantContainer.appendChild(overlay);
        this.videoContainer.appendChild(participantContainer);
        
        // Attacher le flux
        videoElem.srcObject = stream;
    }

    // Gestion des signaux WebRTC
    async handleSignal(signal) {
        const { type, from, data } = signal;
        console.log(`Traitement du signal ${type} de ${from}`);

        let pc = this.peerConnections.get(from);
        if (!pc) {
            pc = this.createPeerConnection(from);
        }

        switch (type) {
            case 'OFFER':
                try {
                    await pc.setRemoteDescription(new RTCSessionDescription(data));
                    const answer = await pc.createAnswer();
                    await pc.setLocalDescription(answer);
                    
                    this.sendMessage({
                        type: 'ANSWER',
                        sessionId: this.sessionId,
                        from: this.userId,
                        to: from,
                        data: answer
                    });
                } catch (error) {
                    console.error('Erreur lors du traitement de l\'offre:', error);
                }
                break;

            case 'ANSWER':
                try {
                    await pc.setRemoteDescription(new RTCSessionDescription(data));
                } catch (error) {
                    console.error('Erreur lors du traitement de la réponse:', error);
                }
                break;

            case 'ICE_CANDIDATE':
                try {
                    if (pc.remoteDescription) {
                        await pc.addIceCandidate(new RTCIceCandidate(data.candidate));
                    } else {
                        // Stocker le candidat pour plus tard si la description distante n'est pas encore définie
                        if (!this.pendingIceCandidates.has(from)) {
                            this.pendingIceCandidates.set(from, []);
                        }
                        this.pendingIceCandidates.get(from).push(data.candidate);
                    }
                } catch (error) {
                    console.error('Erreur lors de l\'ajout du candidat ICE:', error);
                }
                break;
        }
    }

    // Reconnexion d'un peer
    async reconnectPeer(remoteUserId) {
        console.log(`Tentative de reconnexion avec ${remoteUserId}`);
        
        const oldPc = this.peerConnections.get(remoteUserId);
        if (oldPc) {
            oldPc.close();
            this.peerConnections.delete(remoteUserId);
        }

        const newPc = this.createPeerConnection(remoteUserId);
        
        if (this.isTeacher) {
            try {
                const offer = await newPc.createOffer();
                await newPc.setLocalDescription(offer);
                
                this.sendMessage({
                    type: 'OFFER',
                    sessionId: this.sessionId,
                    from: this.userId,
                    to: remoteUserId,
                    data: offer
                });
            } catch (error) {
                console.error('Erreur lors de la création de l\'offre de reconnexion:', error);
            }
        }
    }

    // Nettoyage lors de la déconnexion
    cleanup() {
        // Fermer toutes les connexions peer
        this.peerConnections.forEach(pc => pc.close());
        this.peerConnections.clear();
        
        // Arrêter tous les tracks locaux
        if (this.localStream) {
            this.localStream.getTracks().forEach(track => track.stop());
        }
        
        // Vider le conteneur vidéo
        this.videoContainer.innerHTML = '';
        
        // Réinitialiser les maps
        this.remoteStreams.clear();
        this.pendingIceCandidates.clear();
    }

    initializeWebSocket() {
        const socket = new SockJS('/ws');
        this.stompClient = Stomp.over(socket);

        this.stompClient.connect({}, (frame) => {
            console.log('Connected to WebSocket');

            // Souscription queue privée utilisateur
            this.stompClient.subscribe(`/user/${this.userId}/queue/video`, (message) => {
                const data = JSON.parse(message.body);
                console.log('Message reçu (queue privée):', data);
                this.handleWebSocketMessage(data);
            });
        }, (error) => {
            console.error('Erreur connexion WebSocket:', error);
        });
    }

    setupInitialEventListeners() {
        if (this.isTeacher) {
            const startBtn = document.getElementById('startCallBtn');
            if (startBtn) startBtn.addEventListener('click', () => this.createSession());
        }
        const endBtn = document.getElementById('endCallBtn');
        if (endBtn) endBtn.addEventListener('click', () => this.endCall());
    }

    setupSessionEventListeners() {
        if (!this.sessionId) return;
        this.stompClient.subscribe(`/topic/video/${this.sessionId}`, (message) => {
            const data = JSON.parse(message.body);
            console.log('Message reçu (topic session):', data);
            this.handleWebSocketMessage(data);
        });
    }

    async handleWebSocketMessage(data) {
        switch (data.type) {
            case 'SESSION_CREATED':
                this.handleSessionCreated(data);
                break;
            case 'PARTICIPANT_JOINED':
                await this.handleParticipantJoined(data);
                break;
            case 'PARTICIPANT_LEFT':
                this.handleParticipantLeft(data);
                break;
            case 'OFFER':
                await this.handleOffer(data);
                break;
            case 'ANSWER':
                await this.handleAnswer(data);
                break;
            case 'ICE_CANDIDATE':
                this.handleIceCandidate(data);
                break;
            default:
                console.warn('Type message inconnu:', data.type);
        }
    }

    handleSessionCreated(data) {
        this.sessionId = data.sessionId;
        console.log('Session créée avec ID:', this.sessionId);
        this.setupSessionEventListeners();
    }

    async handleParticipantJoined(data) {
        const newUserId = data.userId;
        if (newUserId === this.userId) return; // Ignorer soi-même

        console.log('Participant rejoint:', newUserId);
        this.participants.set(newUserId, data);

        // Créer RTCPeerConnection vers ce participant
        const pc = this.createPeerConnection(newUserId);
        this.peerConnections.set(newUserId, pc);

        // Ajouter flux local à la connexion
        this.localStream.getTracks().forEach(track => pc.addTrack(track, this.localStream));

        // Créer et envoyer offre (offer)
        const offer = await pc.createOffer();
        await pc.setLocalDescription(offer);

        this.sendMessage({
            type: 'OFFER',
            sessionId: this.sessionId,
            from: this.userId,
            to: newUserId,
            data: {
                sdp: pc.localDescription
            }
        });
    }

    handleParticipantLeft(data) {
        const leavingUserId = data.userId;
        console.log('Participant parti:', leavingUserId);
        this.participants.delete(leavingUserId);

        // Fermer et supprimer peer connection
        const pc = this.peerConnections.get(leavingUserId);
        if (pc) {
            pc.close();
            this.peerConnections.delete(leavingUserId);
        }
        this.removeVideoStream(leavingUserId);
    }

    async handleOffer(data) {
        if (data.to !== this.userId) return;

        const from = data.from;
        console.log('Offre reçue de', from);

        let pc = this.peerConnections.get(from);
        if (!pc) {
            pc = this.createPeerConnection(from);
            this.peerConnections.set(from, pc);

            // Ajouter flux local à la connexion
            this.localStream.getTracks().forEach(track => pc.addTrack(track, this.localStream));
        }

        await pc.setRemoteDescription(new RTCSessionDescription(data.data.sdp));

        const answer = await pc.createAnswer();
        await pc.setLocalDescription(answer);

        this.sendMessage({
            type: 'ANSWER',
            sessionId: this.sessionId,
            from: this.userId,
            to: from,
            data: {
                sdp: pc.localDescription
            }
        });
    }

    async handleAnswer(data) {
        if (data.to !== this.userId) return;

        const from = data.from;
        console.log('Réponse reçue de', from);

        const pc = this.peerConnections.get(from);
        if (!pc) {
            console.warn('PeerConnection non trouvé pour', from);
            return;
        }

        await pc.setRemoteDescription(new RTCSessionDescription(data.data.sdp));
    }

    handleIceCandidate(data) {
        if (data.to !== this.userId) return;

        const from = data.from;
        const candidate = new RTCIceCandidate(data.data.candidate);

        const pc = this.peerConnections.get(from);
        if (pc && pc.remoteDescription) {
            pc.addIceCandidate(candidate).catch(e => console.error('Erreur ajout candidat ICE:', e));
        } else {
            // Stocker candidat en attente
            if (!this.pendingIceCandidates.has(from)) {
                this.pendingIceCandidates.set(from, []);
            }
            this.pendingIceCandidates.get(from).push(candidate);
        }
    }

    sendMessage(message) {
        if (!this.stompClient || !this.stompClient.connected) {
            console.error('WebSocket non connecté, message non envoyé');
            return;
        }
        this.stompClient.send('/app/video/message', {}, JSON.stringify(message));
    }

    createSession() {
        if (!this.stompClient || !this.stompClient.connected) {
            console.error('WebSocket non connecté');
            return;
        }
        this.stompClient.send('/app/video/create-session', {}, JSON.stringify({
            userId: this.userId,
            isTeacher: this.isTeacher
        }));
    }

    endCall() {
        console.log('Fin appel');
        // Fermer toutes les peerConnections
        this.peerConnections.forEach(pc => pc.close());
        this.peerConnections.clear();

        // Retirer toutes les vidéos
        this.participants.forEach((_, userId) => this.removeVideoStream(userId));
        this.removeVideoStream(this.userId);

        // Optionnel : notifier serveur

        this.sessionId = null;
    }

    removeVideoStream(userId) {
        const videoElem = document.getElementById(`video_${userId}`);
        if (videoElem) {
            videoElem.srcObject = null;
            videoElem.remove();
        }
    }
}
