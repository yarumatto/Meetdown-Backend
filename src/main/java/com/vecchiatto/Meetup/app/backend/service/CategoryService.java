package com.vecchiatto.Meetup.app.backend.service;

import com.vecchiatto.Meetup.app.backend.entity.Category;
import com.vecchiatto.Meetup.app.backend.exception.BusinessException;
import com.vecchiatto.Meetup.app.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository catRepo;

    public List<Category> getAll() {
        return catRepo.findAll();
    }

    @Transactional
    public Category create(String name, String description) {
        if (catRepo.existsByName(name))
            throw new BusinessException("Catégorie déjà existante : " + name);
        return catRepo.save(Category.builder()
                .name(name).description(description).build());
    }
}