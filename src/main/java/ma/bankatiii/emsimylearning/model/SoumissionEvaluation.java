package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class SoumissionEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
    private Evaluation_finale evaluationFinale;

    @Column(nullable = false)
    private String lienFichier;

    @Column(nullable = false)
    private LocalDateTime dateSoumission;

    private Double note;
    private String commentaire;
    @Enumerated(EnumType.STRING)
    private EtatCorrection etatCorrection = EtatCorrection.EN_ATTENTE_CORRECTION;
    private LocalDateTime dateCorrection;

    public enum EtatCorrection {
        EN_ATTENTE_CORRECTION,
        CORRIGE,
        A_REVOIR
    }

    public SoumissionEvaluation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }

    public Evaluation_finale getEvaluationFinale() { return evaluationFinale; }
    public void setEvaluationFinale(Evaluation_finale evaluationFinale) { this.evaluationFinale = evaluationFinale; }

    public String getLienFichier() { return lienFichier; }
    public void setLienFichier(String lienFichier) { this.lienFichier = lienFichier; }

    public LocalDateTime getDateSoumission() { return dateSoumission; }
    public void setDateSoumission(LocalDateTime dateSoumission) { this.dateSoumission = dateSoumission; }

    public Double getNote() { return note; }
    public void setNote(Double note) { this.note = note; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public EtatCorrection getEtatCorrection() { return etatCorrection; }
    public void setEtatCorrection(EtatCorrection etatCorrection) { this.etatCorrection = etatCorrection; }

    public LocalDateTime getDateCorrection() { return dateCorrection; }
    public void setDateCorrection(LocalDateTime dateCorrection) { this.dateCorrection = dateCorrection; }
} 