package ru.itis.repository.category;

import ru.itis.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Long save (Category category, Long userId);
    Optional<Category> findById (Long id, Long userId);
    Optional<Category> findByName (String name,Long userId);
    List<Category> findAllAvailable (Long userId);
    void update (Category category, Long userId);
    void delete (Long id, Long userId);

}
