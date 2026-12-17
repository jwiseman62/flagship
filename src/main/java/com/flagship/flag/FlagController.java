package com.flagship.flag;

import com.flagship.flag.FlagDtos.CreateFlagRequest;
import com.flagship.flag.FlagDtos.FlagResponse;
import com.flagship.flag.FlagDtos.ToggleRequest;
import com.flagship.flag.FlagDtos.UpdateFlagRequest;
import com.flagship.membership.AccessService;
import com.flagship.membership.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Reading flags needs VIEWER; changing them needs DEVELOPER. */
@RestController
@RequestMapping("/api/v1/projects/{projectId}/flags")
public class FlagController {

    private final FlagService service;
    private final AccessService access;

    public FlagController(FlagService service, AccessService access) {
        this.service = service;
        this.access = access;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse create(@PathVariable UUID projectId, @Valid @RequestBody CreateFlagRequest request) {
        access.requireProjectRole(projectId, Role.DEVELOPER);
        return service.create(projectId, request);
    }

    @GetMapping
    public List<FlagResponse> list(@PathVariable UUID projectId) {
        access.requireProjectRole(projectId, Role.VIEWER);
        return service.list(projectId);
    }

    @GetMapping("/{flagKey}")
    public FlagResponse get(@PathVariable UUID projectId, @PathVariable String flagKey) {
        access.requireProjectRole(projectId, Role.VIEWER);
        return service.get(projectId, flagKey);
    }

    @PatchMapping("/{flagKey}")
    public FlagResponse update(@PathVariable UUID projectId, @PathVariable String flagKey,
                               @Valid @RequestBody UpdateFlagRequest request) {
        access.requireProjectRole(projectId, Role.DEVELOPER);
        return service.update(projectId, flagKey, request);
    }

    @DeleteMapping("/{flagKey}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable UUID projectId, @PathVariable String flagKey) {
        access.requireProjectRole(projectId, Role.DEVELOPER);
        service.archive(projectId, flagKey);
    }

    @PutMapping("/{flagKey}/environments/{envKey}")
    public FlagResponse toggle(@PathVariable UUID projectId, @PathVariable String flagKey,
                               @PathVariable String envKey, @Valid @RequestBody ToggleRequest request) {
        access.requireProjectRole(projectId, Role.DEVELOPER);
        return service.toggle(projectId, flagKey, envKey, request.enabled());
    }
}