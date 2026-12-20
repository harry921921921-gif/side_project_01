package fitness_tracker.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fitness_tracker.dto.BodyWeightRequest;
import fitness_tracker.dto.BodyWeightResponse;
import fitness_tracker.entity.BodyWeight;
import fitness_tracker.entity.User;
import fitness_tracker.service.BodyWeightService;
import fitness_tracker.service.CurrentUserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/body-weights")
public class BodyWeightApiController {

    private static final int MAX_PAGE_SIZE = 100;

    private final BodyWeightService service;
    private final CurrentUserService currentUserService;

    public BodyWeightApiController(BodyWeightService service, CurrentUserService currentUserService) {
        this.service = service;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Page<BodyWeightResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // 夾住分頁參數：size 不設上限的話，有人打 ?size=1000000 就會一次把整張表撈進記憶體；
        // page/size 是負數或 0 時 PageRequest.of 會直接丟例外變成 500 錯誤
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE));
        return service.findPage(pageable, currentUserService.getCurrentUser()).map(this::toResponse);
    }

    @GetMapping("/latest")
    public ResponseEntity<BodyWeightResponse> latest() {
        return service.findLatest(currentUserService.getCurrentUser())
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BodyWeightResponse> create(@Valid @RequestBody BodyWeightRequest req) {
        BodyWeight bodyWeight = new BodyWeight();
        bodyWeight.setRecordedDate(req.recordedDate());
        bodyWeight.setWeightKg(req.weightKg());
        bodyWeight.setTimeOfDay(req.timeOfDay());
        bodyWeight.setNote(req.note());
        service.save(bodyWeight, currentUserService.getCurrentUser());
        return ResponseEntity.ok(toResponse(bodyWeight));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BodyWeightResponse> update(@PathVariable long id, @Valid @RequestBody BodyWeightRequest req) {
        User user = currentUserService.getCurrentUser();
        return service.findById(id, user).map(bodyWeight -> {
            bodyWeight.setRecordedDate(req.recordedDate());
            bodyWeight.setWeightKg(req.weightKg());
            bodyWeight.setTimeOfDay(req.timeOfDay());
            bodyWeight.setNote(req.note());
            service.save(bodyWeight);
            return ResponseEntity.ok(toResponse(bodyWeight));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        User user = currentUserService.getCurrentUser();
        if (service.findById(id, user).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        service.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    private BodyWeightResponse toResponse(BodyWeight bodyWeight) {
        return new BodyWeightResponse(
                bodyWeight.getId(),
                bodyWeight.getRecordedDate(),
                bodyWeight.getWeightKg(),
                bodyWeight.getTimeOfDay(),
                bodyWeight.getNote(),
                bodyWeight.getCreatedAt()
        );
    }
}
