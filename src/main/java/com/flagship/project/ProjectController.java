package com.flagship.project;

import com.flagship.membership.AccessService;
import com.flagship.membership.Role;
import com.flagship.project.ProjectDtos.CreateProjectRequest;
import com.flagship.project.ProjectDtos.ProjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ProjectController {

    private final ProjectService service;
    private final AccessService access;

    public ProjectController(ProjectService service, AccessService access) {
        this.service = service;
        this.access = access;
    }

    @PostMapping("/orgs/{orgId}/projects")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ProjectResponse create(@PathVariable UUID orgId, @Valid @RequestBody CreateProjectRequest request) {
        access.requireOrgRole(orgId, Role.ADMIN);
        Project project = service.create(orgId, request);
        return ProjectResponse.from(project, service.environmentsOf(project.getId()));
    }

    @GetMapping("/orgs/{orgId}/projects")
    @Transactional(readOnly = true)
    public List<ProjectResponse> list(@PathVariable UUID orgId) {
        access.requireOrgRole(orgId, Role.VIEWER);
        return service.listForOrg(orgId).stream()
                .map(p -> ProjectResponse.from(p, service.environmentsOf(p.getId())))
                .toList();
    }

    @GetMapping("/projects/{projectId}")
    @Transactional(readOnly = true)
    public ProjectResponse get(@PathVariable UUID projectId) {
        access.requireProjectRole(projectId, Role.VIEWER);
        Project project = service.get(projectId);
        return ProjectResponse.from(project, service.environmentsOf(projectId));
    }
}