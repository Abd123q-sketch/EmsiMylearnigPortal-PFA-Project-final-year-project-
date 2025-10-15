package ma.bankatiii.emsimylearning.model;
import jakarta.persistence.*;

import java.util.List;
@Entity
public class Ressources {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String type;

    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    private Module module;

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
}
