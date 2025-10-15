package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import jdk.jfr.DataAmount;

import java.util.List;
import java.time.LocalDateTime;

@Entity

public class Evaluation_finale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private float note_minum;
    
    @Column(nullable = true)
    private float note_final;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(nullable = false, length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String lien_telechargement;

    @OneToOne(mappedBy = "evaluation_finale")
    private Cours cours;

    @OneToMany(mappedBy = "evaluationFinale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SoumissionEvaluation> soumissions;

    @Column(nullable = false)
    private String etat = "NON_SOUMIS";

    public Evaluation_finale() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getNote_minum() {
        return note_minum;
    }

    public void setNote_minum(float note_minum) {
        this.note_minum = note_minum;
    }

    public float getNote_final() {
        return note_final;
    }

    public void setNote_final(float note_final) {
        this.note_final = note_final;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getLien_telechargement() {
        return lien_telechargement;
    }

    public void setLien_telechargement(String lien_telechargement) {
        this.lien_telechargement = lien_telechargement;
    }

    public Cours getCours() {
        return cours;
    }

    public void setCours(Cours cours) {
        this.cours = cours;
    }

    public List<SoumissionEvaluation> getSoumissions() {
        return soumissions;
    }

    public void setSoumissions(List<SoumissionEvaluation> soumissions) {
        this.soumissions = soumissions;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }
}
