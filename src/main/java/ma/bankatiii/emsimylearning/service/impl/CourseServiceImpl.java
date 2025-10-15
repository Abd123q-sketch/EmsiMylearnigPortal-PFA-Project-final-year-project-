package ma.bankatiii.emsimylearning.service.impl;

import ma.bankatiii.emsimylearning.model.Cours;
import ma.bankatiii.emsimylearning.model.Module;
import ma.bankatiii.emsimylearning.repository.CourseRepository;
import ma.bankatiii.emsimylearning.repository.ModuleRepository;
import ma.bankatiii.emsimylearning.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Override
    public Cours saveCourse(Cours course) {
        return courseRepository.save(course);
    }

    @Override
    public List<Cours> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Optional<Cours> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    @Override
    public Cours updateCourse(Cours course) {
        if (course.getId() != null && courseRepository.existsById(course.getId())) {
            return courseRepository.save(course);
        }
        throw new RuntimeException("Course not found with id: " + course.getId());
    }

    // Implémentation des méthodes pour les modules
    @Override
    public Module saveModule(Module module) {
        return moduleRepository.save(module);
    }

    @Override
    public List<Module> getModulesByCourseId(Long courseId) {
        return moduleRepository.findByCoursId(courseId);
    }

    @Override
    public Optional<Module> getModuleById(Long id) {
        return moduleRepository.findById(id);
    }

    @Override
    public void deleteModule(Long id) {
        moduleRepository.deleteById(id);
    }

    @Override
    public Module updateModule(Module module) {
        if (module.getId() != null && moduleRepository.existsById(module.getId())) {
            return moduleRepository.save(module);
        }
        throw new RuntimeException("Module not found with id: " + module.getId());
    }

    public Cours findById(Long id) {
        return courseRepository.findById(id).orElse(null);
    }

    @Override
    public Optional<Cours> getCourseWithAllDetailsById(Long id) {
        return courseRepository.findByIdWithAllDetails(id);
    }

    @Override
    public Optional<Cours> getCourseWithGroupsById(Long id) {
        return courseRepository.findByIdWithGroups(id);
    }

    @Override
    public List<Object[]> getSuccessStatsForAllCourses() {
        return courseRepository.findAll().stream()
            .map(cours -> {
                double moyenne = 0.0;
                int nb = 0;
                if (cours.getEvaluation_finale() != null && cours.getEvaluation_finale().getSoumissions() != null && !cours.getEvaluation_finale().getSoumissions().isEmpty()) {
                    moyenne = cours.getEvaluation_finale().getSoumissions().stream()
                        .filter(s -> s.getNote() != null)
                        .mapToDouble(s -> s.getNote())
                        .average().orElse(0.0);
                    nb = (int) cours.getEvaluation_finale().getSoumissions().stream().filter(s -> s.getNote() != null).count();
                }
                return new Object[]{cours.getTitre(), moyenne, nb};
            })
            .toList();
    }

} 