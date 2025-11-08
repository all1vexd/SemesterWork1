package ru.itis.repository;

import ru.itis.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Long save (Category category);

    Optional<Category> findById (Long id);

    List<Category> findByUserId(Long userId);

    void update (Category category);

    void delete (Long id);

}
