package com.helpdesk.tracker.web.api;

import com.helpdesk.tracker.service.MetricsService;
import com.helpdesk.tracker.service.MetricsSnapshot;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
public class MetricsApiController {

    private final MetricsService metrics;

    public MetricsApiController(MetricsService metrics) {
        this.metrics = metrics;
    }

    @GetMapping
    public MetricsSnapshot metrics() {
        return metrics.snapshot();
    }
}
