package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.Id;
import jakarta.persistence.*;

@Entity
public class ProgressionModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Etudiant etudiant;

    @ManyToOne
    private Module module;

    @Enumerated(EnumType.STRING)
    private EtatModule etat;

    private Double noteModule;

    // Getters et setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
    public EtatModule getEtat() { return etat; }
    public void setEtat(EtatModule etat) { this.etat = etat; }
    public Double getNoteModule() { return noteModule; }
    public void setNoteModule(Double noteModule) { this.noteModule = noteModule; }

    public double getNote() {
        return noteModule;
    }

    public enum EtatModule {
        EN_ATTENTE,
        VALIDE,
        INVALIDE
    }
} 