package com.flagship.project;

import com.flagship.common.ConflictException;
import com.flagship.common.NotFoundException;
import com.flagship.organization.Organization;
import com.flagship.organization.OrganizationService;
import com.flagship.project.ProjectDtos.CreateProjectRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    /** Every new project starts with these three environments. */
    private static final List<String[]> DEFAULT_ENVIRONMENTS = List.of(
            new String[]{"Development", "development"},
            new String[]{"Staging", "staging"},
            new String[]{"Production", "production"});

    private final ProjectRepository projects;
    private final EnvironmentRepository environments;
    private final OrganizationService organizationService;

    public ProjectService(ProjectRepository projects,
                          EnvironmentRepository environments,
                          OrganizationService organizationService) {
        this.projects = projects;
        this.environments = environments;
        this.organizationService = organizationService;
    }

    @Transactional
    public Project create(UUID orgId, CreateProjectRequest request) {
        Organization org = organizationService.get(orgId);
        if (projects.existsByOrganizationIdAndKey(orgId, request.key())) {
            throw new ConflictException("Project key '" + request.key() + "' already exists in this organization");
        }
        Project project = projects.save(new Project(org, request.name(), request.key()));
        DEFAULT_ENVIRONMENTS.forEach(e -> environments.save(new Environment(project, e[0], e[1])));
        return project;
    }

    @Transactional(readOnly = true)
    public List<Project> listForOrg(UUID orgId) {
        organizationService.get(orgId); // 404 if org is missing
        return projects.findByOrganizationIdOrderByCreatedAtAsc(orgId);
    }

    @Transactional(readOnly = true)
    public Project get(UUID projectId) {
        return projects.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Environment> environmentsOf(UUID projectId) {
        return environments.findByProjectIdOrderByCreatedAtAsc(projectId);
    }

    @Transactional(readOnly = true)
    public Environment getEnvironment(UUID projectId, String envKey) {
        return environments.findByProjectIdAndKey(projectId, envKey)
                .orElseThrow(() -> new NotFoundException("Environment '" + envKey + "' not found"));
    }
}
