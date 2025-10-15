package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

@Entity
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private Long id;
    private String nom;
    private String prenom;
    private String matricule ;
    private String email ;
    private String password ;
    @Enumerated(EnumType.STRING)
    private Role role ;
    private int telephone ;

    public Etudiant() {}

    @ManyToOne
    @JoinColumn(name = "groupe_id")
    @JsonIgnore
    private Groupe groupe;

    @OneToMany(mappedBy="etudiant")
    private List<Inscription_cours> inscription_cours ;

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}
    public String getPrenom() {return prenom;}
    public void setPrenom(String prenom) {this.prenom = prenom;}
    public String getMatricule() {return matricule;}
    public void setMatricule(String matricule) {this.matricule = matricule;}
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
    public Role getRole() {return role;}
    public void setRole(Role role) {this.role = role;}
    public int getTelephone() {return telephone;}
    public void setTelephone(int telephone) {this.telephone = telephone;}
    public Groupe getGroupe() {return groupe;}
    public void setGroupe(Groupe groupe) {this.groupe = groupe;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Etudiant etudiant = (Etudiant) o;
        return id != null && id.equals(etudiant.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

