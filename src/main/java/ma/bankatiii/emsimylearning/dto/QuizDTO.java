package ma.bankatiii.emsimylearning.dto;

public class QuizDTO {

    private Long id;
    private double noteMinimum;
    private String titre;
    private String description;

    public QuizDTO() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public double getNoteMinimum() {
        return noteMinimum;
    }
    public void setNoteMinimum(double noteMinimum) {
        this.noteMinimum = noteMinimum;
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
}
