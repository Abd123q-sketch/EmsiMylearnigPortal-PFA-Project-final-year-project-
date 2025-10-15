package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Groupe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String groupe;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "groupe_enseignant",
        joinColumns = @JoinColumn(name = "groupe_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "enseignant_id", referencedColumnName = "id")
    )
    private List<Enseignant> enseignants = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "groupe", cascade = CascadeType.ALL)
    private List<Etudiant> etudiants;
    @ManyToOne(optional = true)
    private Administration administration;
    public Groupe() {}
    // Getters and Setters
    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getGroupe() {return groupe;}
    public void setGroupe(String groupe) {this.groupe = groupe;}
    public List<Enseignant> getEnseignants() {
        if (enseignants == null) {
            enseignants = new ArrayList<>();
        }
        return enseignants;
    }
    public void setEnseignants(List<Enseignant> enseignants) {
        this.enseignants = enseignants != null ? enseignants : new ArrayList<>();
    }
    public List<Etudiant> getEtudiants() {
        return etudiants;
    }
    public void setEtudiants(List<Etudiant> etudiants) {
        this.etudiants = etudiants;
    }
    public Administration getAdministration() {
        return administration;
    }
    public void setAdministration(Administration administration) {
        this.administration = administration;
    }

}