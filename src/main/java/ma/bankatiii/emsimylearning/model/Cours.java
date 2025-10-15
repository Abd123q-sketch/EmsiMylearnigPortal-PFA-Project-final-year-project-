package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "cours")
public class Cours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "titre", nullable = false)
    private String titre;
    
    @Column(name = "description", nullable = false, length = 1000)
    private String description;
    
    @Column(name = "dateInsription", nullable = true)
    private LocalDate dateInscription;

    @Column(name = "dateFin", nullable = true)
    private LocalDate dateFin;

    @Column(name = "nbrModules", nullable = true)
    private int nbrModules;

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL)
    private List<Inscription_cours> inscriptionCours = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administration_id")
    private Administration administration;

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<Module> modules = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "evaluation_finale_id")
    private Evaluation_finale evaluation_finale;

    @ManyToMany
    @JoinTable(
        name = "cours_etudiants",
        joinColumns = @JoinColumn(name = "cours_id"),
        inverseJoinColumns = @JoinColumn(name = "etudiant_id")
    )
    private List<Etudiant> etudiants = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "cours_groupes",
        joinColumns = @JoinColumn(name = "cours_id"),
        inverseJoinColumns = @JoinColumn(name = "groupe_id")
    )
    @OrderBy("id ASC")
    private List<Groupe> groupes = new ArrayList<>();

    public Cours() {}

    // Méthodes utilitaires
    public void addEtudiant(Etudiant etudiant) {
        if (etudiant != null && !etudiants.contains(etudiant)) {
            etudiants.add(etudiant);
        }
    }

    public void removeEtudiant(Etudiant etudiant) {
        if (etudiant != null) {
            etudiants.remove(etudiant);
        }
    }

    public boolean hasEtudiant(Etudiant etudiant) {
        return etudiant != null && etudiants.contains(etudiant);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public int getNbrModules() {
        return nbrModules;
    }

    public void setNbrModules(int nbrModules) {
        this.nbrModules = nbrModules;
    }

    public List<Inscription_cours> getInscriptionCours() {
        return inscriptionCours;
    }

    public void setInscriptionCours(List<Inscription_cours> inscriptionCours) {
        this.inscriptionCours = inscriptionCours != null ? inscriptionCours : new ArrayList<>();
    }

    public Administration getAdministration() {
        return administration;
    }

    public void setAdministration(Administration administration) {
        this.administration = administration;
    }

    public List<Module> getModules() {
        if (modules == null) {
            modules = new ArrayList<>();
        }
        return modules;
    }

    public void setModules(List<Module> modules) {
        this.modules = modules != null ? modules : new ArrayList<>();
        if (this.modules != null) {
            for (Module module : this.modules) {
                module.setCours(this);
            }
        }
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Evaluation_finale getEvaluation_finale() {
        return evaluation_finale;
    }

    public void setEvaluation_finale(Evaluation_finale evaluation_finale) {
        this.evaluation_finale = evaluation_finale;
        if (evaluation_finale != null) {
            evaluation_finale.setCours(this);
        }
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(List<Etudiant> etudiants) {
        this.etudiants = etudiants != null ? etudiants : new ArrayList<>();
    }

    public List<Groupe> getGroupes() {
        return groupes;
    }

    public void setGroupes(List<Groupe> groupes) {
        this.groupes = groupes != null ? groupes : new ArrayList<>();
    }

    public void addModule(Module module) {
        if (module != null) {
            if (modules == null) {
                modules = new ArrayList<>();
            }
            modules.add(module);
            module.setCours(this);
        }
    }

    public void removeModule(Module module) {
        if (module != null && modules != null) {
            modules.remove(module);
            module.setCours(null);
        }
    }
}
