package ma.bankatiii.emsimylearning.repository;
import ma.bankatiii.emsimylearning.model.Groupe;
import ma.bankatiii.emsimylearning.model.Inscription_cours;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepo extends JpaRepository<Inscription_cours, Long> {
}
