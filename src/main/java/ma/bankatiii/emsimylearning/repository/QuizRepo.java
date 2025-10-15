package ma.bankatiii.emsimylearning.repository;

import ma.bankatiii.emsimylearning.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepo  extends JpaRepository<Quiz, Long> {
}
