package ma.bankatiii.emsimylearning.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ma.bankatiii.emsimylearning.model.Module ;
import org.springframework.stereotype.Repository;

@Repository
public interface ModuleRepo extends JpaRepository<Module, Long> {

}
