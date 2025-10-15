package ma.bankatiii.emsimylearning.model;
import jakarta.persistence.*;
import java.util.List;

@Entity
public class Administration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String email ;
    private String password ;

    @Enumerated(EnumType.STRING)
    private Role role ;

    @OneToMany(mappedBy="administration")
    private List<Cours> cours ;

    @OneToMany(mappedBy="administration")
    private List<Groupe> groupe ;

    @OneToMany(mappedBy="administration")
    private List<Enseignant> enseignant ;

    public Administration() {}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getNom() {return nom;}
    public void setNom(String nom) {this.nom = nom;}
    public String getPrenom() {return prenom;}
    public void setPrenom(String prenom) {this.prenom = prenom;}
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
    public Role getRole() {return role;}
    public void setRole(Role role) {this.role = role;}



}
