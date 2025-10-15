package ma.bankatiii.emsimylearning.dto;

import java.time.LocalDate;

// Pour Eviter Manipulation des directement
public class CoursDTO {

    private String titre;
    private String description;
    private String thematique;
    private LocalDate dateInscription;
    private LocalDate dateFin;
    private int nbrModules;
    private String module;
    private String niveau;

    public CoursDTO() {

    }

    public String getTitre() {return titre;}
    public void setTitre(String titre) {this.titre = titre;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    public String getThematique() {return thematique;}
    public void setThematique(String thematique) {this.thematique = thematique;}
    public LocalDate getDateInscription() {return dateInscription;}
    public void setDateInscription(LocalDate dateInscription) {this.dateInscription = dateInscription;}
    public LocalDate getDateFin() {return dateFin;}
    public void setDateFin(LocalDate dateFin) {this.dateFin = dateFin;}
    public int getNbrModules() {return nbrModules;}
    public void setNbrModules(int nbrModules) {this.nbrModules = nbrModules;}
    public String getModule() {return module;}
    public void setModule(String module) {this.module = module;}
    public String getNiveau() {return niveau;}
    public void setNiveau(String niveau) {this.niveau = niveau;}



}
