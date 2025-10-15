// Liste de modèles de certificats personnalisables (démo, extensible à 100+)
window.CERTIFICAT_MODELS = [
  {
    id: 'classic',
    name: 'Classique',
    thumbnail: 'https://img.freepik.com/vecteurs-libre/modele-certificat-appreciation-vecteur_53876-168605.jpg',
    template: `
      <div style="border:4px solid #bfa046;padding:40px 30px 30px 30px;border-radius:18px;max-width:700px;margin:auto;background:#fff;">
        <div style="font-size:2.2em;font-weight:bold;text-align:center;color:#222;">CERTIFICAT</div>
        <div style="font-size:1.3em;text-align:center;margin-bottom:20px;color:#444;">de Réussite</div>
        <div style="margin:30px 0 10px 0;text-align:center;font-size:1.1em;">Ce certificat est décerné à</div>
        <div style="font-size:2em;font-family:cursive;text-align:center;color:#bfa046;font-weight:bold;">{{nomEtudiant}}</div>
        <div style="margin:20px 0 10px 0;text-align:center;">Pour avoir complété avec succès le cours</div>
        <div style="font-size:1.3em;text-align:center;color:#222;font-weight:bold;">{{nomCours}}</div>
        <div style="margin:20px 0 10px 0;text-align:center;">Date de validation : <b>{{dateValidation}}</b></div>
        <div style="margin:10px 0 20px 0;text-align:center;">Enseignant : <b>{{nomEnseignant}}</b></div>
        <div style="margin:30px 0 0 0;text-align:center;font-size:1.1em;color:#888;">EMSI - {{modeleUtilise}}</div>
      </div>
    `
  },
  {
    id: 'modern',
    name: 'Moderne',
    thumbnail: 'https://img.freepik.com/vecteurs-libre/modele-certificat-moderne_23-2148810572.jpg',
    template: `
      <div style="background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);padding:40px 0;border-radius:20px;max-width:700px;margin:auto;">
        <div style="background:#fff;border-radius:16px;padding:40px 30px 30px 30px;box-shadow:0 8px 40px rgba(40,167,69,0.10);">
          <div style="font-size:2.2em;font-weight:bold;text-align:center;color:#764ba2;">CERTIFICAT</div>
          <div style="font-size:1.3em;text-align:center;margin-bottom:20px;color:#667eea;">d'Excellence</div>
          <div style="margin:30px 0 10px 0;text-align:center;font-size:1.1em;">Décerné à</div>
          <div style="font-size:2em;font-family:cursive;text-align:center;color:#764ba2;font-weight:bold;">{{nomEtudiant}}</div>
          <div style="margin:20px 0 10px 0;text-align:center;">Pour la réussite du cours</div>
          <div style="font-size:1.3em;text-align:center;color:#667eea;font-weight:bold;">{{nomCours}}</div>
          <div style="margin:20px 0 10px 0;text-align:center;">Date : <b>{{dateValidation}}</b></div>
          <div style="margin:10px 0 20px 0;text-align:center;">Enseignant : <b>{{nomEnseignant}}</b></div>
          <div style="margin:30px 0 0 0;text-align:center;font-size:1.1em;color:#aaa;">EMSI - {{modeleUtilise}}</div>
        </div>
      </div>
    `
  },
  {
    id: 'coursera',
    name: 'Coursera',
    thumbnail: 'https://www.coursera.org/about/images/certificate-example.png',
    template: `
      <div style="border:8px double #0a2239;padding:36px 24px 24px 24px;border-radius:12px;max-width:700px;margin:auto;background:#f9f9f9;">
        <div style="font-size:2.1em;font-weight:bold;text-align:center;color:#0a2239;">CERTIFICATE</div>
        <div style="font-size:1.2em;text-align:center;margin-bottom:18px;color:#0a2239;">Of Appreciation</div>
        <div style="margin:24px 0 8px 0;text-align:center;font-size:1.1em;">This certificate is presented to</div>
        <div style="font-size:2em;font-family:cursive;text-align:center;color:#bfa046;font-weight:bold;">{{nomEtudiant}}</div>
        <div style="margin:16px 0 8px 0;text-align:center;">For successfully completing the course</div>
        <div style="font-size:1.2em;text-align:center;color:#0a2239;font-weight:bold;">{{nomCours}}</div>
        <div style="margin:16px 0 8px 0;text-align:center;">Date: <b>{{dateValidation}}</b></div>
        <div style="margin:8px 0 16px 0;text-align:center;">Instructor: <b>{{nomEnseignant}}</b></div>
        <div style="margin:24px 0 0 0;text-align:center;font-size:1.1em;color:#888;">EMSI - {{modeleUtilise}}</div>
      </div>
    `
  },
  {
    id: 'emsi-award',
    name: 'EMSI Award',
    thumbnail: '/image/certificats/emsi-award.png',
    template: `
      <div style="position:relative;width:900px;height:636px;">
        <img src="/image/certificats/emsi-award.png" alt="EMSI Award" style="width:900px;height:636px;display:block;border-radius:18px;"/>
        <div style="position:absolute;left:0;right:0;top:230px;text-align:center;font-family:'Dancing Script',cursive;font-size:3.2em;color:#15513a;font-weight:bold;">{{nomEtudiant}}</div>
        <div style="position:absolute;left:0;right:0;top:320px;text-align:center;font-size:1.5em;color:#15513a;font-weight:600;">Note : {{noteGenerale}} / 20</div>
      </div>
    `
  }
  // Ajoute ici jusqu'à 100 modèles en copiant ce format !
]; 