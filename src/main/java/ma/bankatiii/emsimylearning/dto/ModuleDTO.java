package ma.bankatiii.emsimylearning.dto;

public class ModuleDTO {
    private Long id ;
    private String contenu ;
    private String titre ;

    public String getTitre() {return titre;}
    public void setTitre(String titre) {this.titre = titre;}
    public String getContenu() {return contenu;}
    public void setContenu(String contenue) {this.contenu = contenue;}
}
