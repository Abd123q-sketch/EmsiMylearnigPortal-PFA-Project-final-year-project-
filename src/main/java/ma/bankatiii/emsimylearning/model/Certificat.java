package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Certificat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    private Cours cours;

    @ManyToOne(optional = false)
    private Enseignant enseignant;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false)
    private String nomEtudiant;

    @Column(nullable = false)
    private String nomCours;

    @Column(nullable = false)
    private LocalDateTime dateValidation;

    @Column(nullable = false)
    private String nomEnseignant;

    @Column(name = "lien_fichier", nullable = false)
    private String lienFichier;

    @Column(nullable = false)
    private LocalDateTime dateGeneration;

    @Column(nullable = false)
    private String modeleUtilise;

    @Column(nullable = false)
    private Double noteGenerale;

    @Enumerated(EnumType.STRING)
    private EtatCertificat etat = EtatCertificat.GENERE;

    @Column(nullable = false)
    private Boolean estvalide = true;

    public enum EtatCertificat {
        GENERE,
        ENVOYE,
        TELECHARGE
    }

    // Constructeur par défaut
    public Certificat() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }

    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }

    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getNomEtudiant() { return nomEtudiant; }
    public void setNomEtudiant(String nomEtudiant) { this.nomEtudiant = nomEtudiant; }

    public String getNomCours() { return nomCours; }
    public void setNomCours(String nomCours) { this.nomCours = nomCours; }

    public LocalDateTime getDateValidation() { return dateValidation; }
    public void setDateValidation(LocalDateTime dateValidation) { this.dateValidation = dateValidation; }

    public String getNomEnseignant() { return nomEnseignant; }
    public void setNomEnseignant(String nomEnseignant) { this.nomEnseignant = nomEnseignant; }

    public String getLienFichier() { return lienFichier; }
    public void setLienFichier(String lienFichier) { this.lienFichier = lienFichier; }

    public LocalDateTime getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(LocalDateTime dateGeneration) { this.dateGeneration = dateGeneration; }

    public String getModeleUtilise() { return modeleUtilise; }
    public void setModeleUtilise(String modeleUtilise) { this.modeleUtilise = modeleUtilise; }

    public Double getNoteGenerale() { return noteGenerale; }
    public void setNoteGenerale(Double noteGenerale) { this.noteGenerale = noteGenerale; }

    public EtatCertificat getEtat() { return etat; }
    public void setEtat(EtatCertificat etat) { this.etat = etat; }

    public Boolean getEstvalide() { return estvalide; }
    public void setEstvalide(Boolean estvalide) { this.estvalide = estvalide; }
} 