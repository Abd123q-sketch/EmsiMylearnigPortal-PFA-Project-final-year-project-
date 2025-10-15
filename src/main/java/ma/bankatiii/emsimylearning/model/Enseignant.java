package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Enseignant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private int tel;
    private String Profession;
    private String email;
    private String password;
    @Enumerated(EnumType.STRING)
    private Role role;
    @JsonIgnore
    @ManyToMany(mappedBy = "enseignants", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Groupe> groupeList = new ArrayList<>();
    @ManyToOne
    private Administration administration;
    @OneToMany
    List<Cours> Cours;

    public Enseignant() {}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}
    public String getPrenom() {return prenom;}
    public void setPrenom(String prenom) {this.prenom = prenom;}
    public int getTel() {return tel;}
    public void setTel(int tel) {this.tel = tel;}
    public String getProfession() {return Profession;}
    public void setProfession(String profession) {Profession = profession;}
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
    public Role getRole() {return role;}
    public void setRole(Role role) {this.role = role;}
    public List<Groupe> getGroupeList() {return groupeList;}
    public void setGroupeList(List<Groupe> groupeList) {this.groupeList = groupeList;}
    public Administration getAdministration() {return administration;}
    public void setAdministration(Administration administration) {this.administration = administration;}
    public List<Cours> getCours() {return Cours;}
    public void setCours(List<Cours> cours) {Cours = cours;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Enseignant that = (Enseignant) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : getClass().hashCode();
    }
}


