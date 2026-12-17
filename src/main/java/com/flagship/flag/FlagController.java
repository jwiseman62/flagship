package com.flagship.flag;

import com.flagship.flag.FlagDtos.CreateFlagRequest;
import com.flagship.flag.FlagDtos.FlagResponse;
import com.flagship.flag.FlagDtos.ToggleRequest;
import com.flagship.flag.FlagDtos.UpdateFlagRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/flags")
public class FlagController {

    private final FlagService service;

    public FlagController(FlagService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse create(@PathVariable UUID projectId, @Valid @RequestBody CreateFlagRequest request) {
        return service.create(projectId, request);
    }

    @GetMapping
    public List<FlagResponse> list(@PathVariable UUID projectId) {
        return service.list(projectId);
    }

    @GetMapping("/{flagKey}")
    public FlagResponse get(@PathVariable UUID projectId, @PathVariable String flagKey) {
        return service.get(projectId, flagKey);
    }

    @PatchMapping("/{flagKey}")
    public FlagResponse update(@PathVariable UUID projectId, @PathVariable String flagKey,
                               @Valid @RequestBody UpdateFlagRequest request) {
        return service.update(projectId, flagKey, request);
    }

    @DeleteMapping("/{flagKey}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable UUID projectId, @PathVariable String flagKey) {
        service.archive(projectId, flagKey);
    }

    @PutMapping("/{flagKey}/environments/{envKey}")
    public FlagResponse toggle(@PathVariable UUID projectId, @PathVariable String flagKey,
                               @PathVariable String envKey, @Valid @RequestBody ToggleRequest request) {
        return service.toggle(projectId, flagKey, envKey, request.enabled());
    }
}
