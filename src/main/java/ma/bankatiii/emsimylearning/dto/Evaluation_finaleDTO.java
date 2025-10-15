package ma.bankatiii.emsimylearning.dto;

public class Evaluation_finaleDTO {
    private Long id;
    private float note_minum;
    private float note_final;
    private String titre;
    private String description;
    private String Lien_telechargement;

    public Evaluation_finaleDTO() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public float getNote_minum() {
        return note_minum;
    }

    public void setNote_minum(float note_minum) {
        this.note_minum = note_minum;
    }

    public float getNote_final() {
        return note_final;
    }

    public void setNote_final(float note_final) {
        this.note_final = note_final;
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

    public String getLien_telechargement() {
        return Lien_telechargement;
    }

    public void setLien_telechargement(String Lien_telechargement) {
        this.Lien_telechargement = Lien_telechargement;
    }
} 