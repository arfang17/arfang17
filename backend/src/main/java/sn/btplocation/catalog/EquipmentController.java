package sn.btplocation.catalog;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sn.btplocation.shared.security.AuthenticatedUser;
import sn.btplocation.shared.web.PageResponse;

@RestController
@RequestMapping("/api")
public class EquipmentController {

    private static final int MAX_PAGE_SIZE = 50;

    private final EquipmentService service;

    public EquipmentController(EquipmentService service) {
        this.service = service;
    }

    @GetMapping("/equipments")
    public PageResponse<EquipmentResponse> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(service.search(categoryId, region, q, pageable(page, size)), EquipmentResponse::from);
    }

    @GetMapping("/equipments/{id}")
    public EquipmentResponse get(@PathVariable Long id) {
        return EquipmentResponse.from(service.get(id));
    }

    @GetMapping("/me/equipments")
    public PageResponse<EquipmentResponse> mine(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(service.mine(user, pageable(page, size)), EquipmentResponse::from);
    }

    @PostMapping("/equipments")
    @ResponseStatus(HttpStatus.CREATED)
    public EquipmentResponse create(@AuthenticationPrincipal AuthenticatedUser user,
                                    @Valid @RequestBody EquipmentRequest request) {
        return EquipmentResponse.from(service.create(user, request));
    }

    @PutMapping("/equipments/{id}")
    public EquipmentResponse update(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id,
                                    @Valid @RequestBody EquipmentRequest request) {
        return EquipmentResponse.from(service.update(user, id, request));
    }

    @PostMapping("/equipments/{id}/disable")
    public EquipmentResponse disable(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return EquipmentResponse.from(service.setEnabled(user, id, false));
    }

    @PostMapping("/equipments/{id}/enable")
    public EquipmentResponse enable(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return EquipmentResponse.from(service.setEnabled(user, id, true));
    }

    private static Pageable pageable(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
