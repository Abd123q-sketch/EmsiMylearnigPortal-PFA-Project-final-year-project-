package ma.bankatiii.emsimylearning.model;


import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

import ma.bankatiii.emsimylearning.model.Module ;

@Entity
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private double noteMinimum;
    private boolean isFinalEvaluation;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Module module;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id")
    private Cours cours;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Questions> questions = new ArrayList<>();

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getNoteMinimum() { return noteMinimum; }
    public void setNoteMinimum(double noteMinimum) { this.noteMinimum = noteMinimum; }

    public boolean isFinalEvaluation() { return isFinalEvaluation; }
    public void setFinalEvaluation(boolean isFinalEvaluation) { this.isFinalEvaluation = isFinalEvaluation; }

    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; if (module.getQuiz() != this) module.setQuiz(this); }

    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }

    public List<Questions> getQuestions() { return questions; }
    public void setQuestions(List<Questions> questions) {
        this.questions.clear();
        for (Questions q : questions) {
            addQuestion(q);
        }
    }

    public void addQuestion(Questions question) {
        questions.add(question);
        question.setQuiz(this);
    }
}