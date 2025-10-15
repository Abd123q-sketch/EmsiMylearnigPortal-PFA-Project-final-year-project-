package ma.bankatiii.emsimylearning.service;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Module;

import java.util.List;
import java.util.Optional;

public interface CourseService {
    
    Cours saveCourse(Cours course);
    
    List<Cours> getAllCourses();
    
    Optional<Cours> getCourseById(Long id);
    
    void deleteCourse(Long id);
    
    Cours updateCourse(Cours course);

    // Nouvelles méthodes pour les modules
    Module saveModule(Module module);
    
    List<Module> getModulesByCourseId(Long courseId);
    
    Optional<Module> getModuleById(Long id);
    
    void deleteModule(Long id);
    
    Module updateModule(Module module);

    Cours findById(Long coursId);

    Optional<Cours> getCourseWithAllDetailsById(Long id);

    Optional<Cours> getCourseWithGroupsById(Long id);

    /**
     * Retourne les stats de réussite (note moyenne ou taux de réussite) pour tous les cours (tous groupes confondus)
     * Format : List<Object[]> ou DTO (label, valeur)
     */
    List<Object[]> getSuccessStatsForAllCourses();
} 