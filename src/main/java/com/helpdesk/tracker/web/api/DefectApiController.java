package com.helpdesk.tracker.web.api;

import com.helpdesk.tracker.model.Defect;
import com.helpdesk.tracker.service.DefectService;
import com.helpdesk.tracker.web.api.dto.DefectRequest;
import com.helpdesk.tracker.web.api.dto.DefectStatusRequest;
import com.helpdesk.tracker.web.view.DefectView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/defects")
public class DefectApiController {

    private final DefectService defects;

    public DefectApiController(DefectService defects) {
        this.defects = defects;
    }

    @GetMapping
    public List<DefectView> list() {
        return defects.list();
    }

    @GetMapping("/{id}")
    public DefectView get(@PathVariable long id) {
        return defects.getView(id);
    }

    @PostMapping
    public ResponseEntity<DefectView> create(@Valid @RequestBody DefectRequest request) {
        Defect defect = defects.create(request.toCommand());
        DefectView body = defects.getView(defect.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(defect.getId())
                .toUri();
        return ResponseEntity.created(location).body(body);
    }

    @PutMapping("/{id}")
    public DefectView update(@PathVariable long id, @Valid @RequestBody DefectRequest request) {
        defects.update(id, request.toCommand());
        return defects.getView(id);
    }

    @PostMapping("/{id}/status")
    public DefectView changeStatus(@PathVariable long id, @Valid @RequestBody DefectStatusRequest request) {
        defects.changeStatus(id, request.status());
        return defects.getView(id);
    }
}
