package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String contenu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id")
    private Cours cours;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Ressources> ressources = new ArrayList<>();

    @OneToOne(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
    private Quiz quiz;

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }

    public List<Ressources> getRessources() { return ressources; }
    public void setRessources(List<Ressources> ressources) {
        this.ressources.clear();
        if (ressources != null) {
            ressources.forEach(this::addRessource);
        }
    }

    public void addRessource(Ressources res) {
        if (res != null) {
            ressources.add(res);
            res.setModule(this);
        }
    }

    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) {
        if (quiz != null) {
            this.quiz = quiz;
            if (quiz.getModule() != this) {
                quiz.setModule(this);
            }
        }
    }
}