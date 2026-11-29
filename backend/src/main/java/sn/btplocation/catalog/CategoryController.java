package sn.btplocation.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sn.btplocation.shared.web.ConflictException;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    public record CategoryResponse(Long id, String name, String description) {
        static CategoryResponse from(EquipmentCategory c) {
            return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
        }
    }

    public record CreateCategoryRequest(@NotBlank @Size(max = 100) String name, String description) {
    }

    private final EquipmentCategoryRepository categories;

    public CategoryController(EquipmentCategoryRepository categories) {
        this.categories = categories;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categories.findByStatusOrderByNameAsc(CategoryStatus.ACTIVE).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse create(@Valid @RequestBody CreateCategoryRequest req) {
        String name = req.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Cette catégorie existe déjà");
        }
        return CategoryResponse.from(categories.save(new EquipmentCategory(name, req.description())));
    }
}
