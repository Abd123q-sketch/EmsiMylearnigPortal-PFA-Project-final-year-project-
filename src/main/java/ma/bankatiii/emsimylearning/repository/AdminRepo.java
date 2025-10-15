package ma.bankatiii.emsimylearning.repository;
import ma.bankatiii.emsimylearning.model.Administration;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AdminRepo extends JpaRepository<Administration, Long> {

  Administration findByEmailAndPassword(String email , String password);

}