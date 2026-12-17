package com.flagship.project;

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

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @PostMapping("/orgs/{orgId}/projects")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ProjectResponse create(@PathVariable UUID orgId, @Valid @RequestBody CreateProjectRequest request) {
        Project project = service.create(orgId, request);
        return ProjectResponse.from(project, service.environmentsOf(project.getId()));
    }

    @GetMapping("/orgs/{orgId}/projects")
    @Transactional(readOnly = true)
    public List<ProjectResponse> list(@PathVariable UUID orgId) {
        return service.listForOrg(orgId).stream()
                .map(p -> ProjectResponse.from(p, service.environmentsOf(p.getId())))
                .toList();
    }

    @GetMapping("/projects/{projectId}")
    @Transactional(readOnly = true)
    public ProjectResponse get(@PathVariable UUID projectId) {
        Project project = service.get(projectId);
        return ProjectResponse.from(project, service.environmentsOf(projectId));
    }
}
