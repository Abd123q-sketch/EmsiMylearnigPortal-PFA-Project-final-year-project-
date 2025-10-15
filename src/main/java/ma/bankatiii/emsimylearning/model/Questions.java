package ma.bankatiii.emsimylearning.model;

import jakarta.persistence.*;

@Entity
public class Questions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String question;
    
    @Column(nullable = false)
    private String bonneréponse;
    
    @Column(nullable = false)
    private String choixA;
    
    @Column(nullable = false)
    private String choixB;
    
    @Column(nullable = false)
    private String choixC;
    
    @Column(nullable = false)
    private String choixD;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    // Constructeur par défaut
    public Questions() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getBonneréponse() { return bonneréponse; }
    public void setBonneréponse(String bonneréponse) { this.bonneréponse = bonneréponse; }

    public String getChoixA() { return choixA; }
    public void setChoixA(String choixA) { this.choixA = choixA; }

    public String getChoixB() { return choixB; }
    public void setChoixB(String choixB) { this.choixB = choixB; }

    public String getChoixC() { return choixC; }
    public void setChoixC(String choixC) { this.choixC = choixC; }

    public String getChoixD() { return choixD; }
    public void setChoixD(String choixD) { this.choixD = choixD; }

    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
}