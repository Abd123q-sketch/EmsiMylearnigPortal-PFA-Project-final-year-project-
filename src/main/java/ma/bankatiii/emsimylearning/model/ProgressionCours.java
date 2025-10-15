package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;

@Entity
public class ProgressionCours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Etudiant etudiant;

    @ManyToOne
    private Cours cours;

    @Enumerated(EnumType.STRING)
    private EtatCours etat;

    private Double noteCours;
    private Double noteEvaluation;

    // Getters et setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }
    public EtatCours getEtat() { return etat; }
    public void setEtat(EtatCours etat) { this.etat = etat; }
    public Double getNoteCours() { return noteCours; }
    public void setNoteCours(Double noteCours) { this.noteCours = noteCours; }
    public Double getNoteEvaluation() { return noteEvaluation; }
    public void setNoteEvaluation(Double noteEvaluation) { this.noteEvaluation = noteEvaluation; }

    public enum EtatCours {
        EN_ATTENTE,
        VALIDE,
        INVALIDE
    }
} 