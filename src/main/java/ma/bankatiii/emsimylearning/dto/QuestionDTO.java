package ma.bankatiii.emsimylearning.dto;

public class QuestionDTO {

    private Long id;
    private String bonneReponse;
    private String choixA;
    private String choixB;
    private String choixC;
    private String choixD;

    public QuestionDTO() {}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getBonneReponse() {return bonneReponse;}
    public void setBonneReponse(String bonneReponse) {this.bonneReponse = bonneReponse;}
    public String getChoixA() {return choixA;}
    public void setChoixA(String choixA) {this.choixA = choixA;}
    public String getChoixB() {return choixB;}
    public void setChoixB(String choixB) {this.choixB = choixB;}
    public String getChoixC() {return choixC;}
    public void setChoixC(String choixC) {this.choixC = choixC;}
    public String getChoixD() {return choixD;}
    public void setChoixD(String choixD) {this.choixD = choixD;}
}
