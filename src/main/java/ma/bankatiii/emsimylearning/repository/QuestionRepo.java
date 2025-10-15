package ma.bankatiii.emsimylearning.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ma.bankatiii.emsimylearning.model.Questions;

public interface QuestionRepo  extends JpaRepository<Questions, Long> {


}
