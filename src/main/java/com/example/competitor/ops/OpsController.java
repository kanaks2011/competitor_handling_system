package com.example.competitor.ops;

import com.example.competitor.ops.dto.OpsProbeResponse;
import com.example.competitor.ops.dto.OpsStatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ops")
public class OpsController {

    private final OpsStatusService opsStatusService;
    private final DependencyProbeService dependencyProbeService;

    public OpsController(OpsStatusService opsStatusService, DependencyProbeService dependencyProbeService) {
        this.opsStatusService = opsStatusService;
        this.dependencyProbeService = dependencyProbeService;
    }

    @GetMapping("/status")
    public OpsStatusResponse status() {
        return opsStatusService.getStatus();
    }

    @PostMapping("/probe")
    public OpsProbeResponse probe() {
        return dependencyProbeService.probe();
    }
}
