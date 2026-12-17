package com.flagship.flag;

import com.flagship.common.ConflictException;
import com.flagship.common.NotFoundException;
import com.flagship.flag.FlagDtos.CreateFlagRequest;
import com.flagship.flag.FlagDtos.FlagResponse;
import com.flagship.flag.FlagDtos.UpdateFlagRequest;
import com.flagship.project.Environment;
import com.flagship.project.Project;
import com.flagship.project.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FlagService {

    private final FlagRepository flags;
    private final FlagConfigRepository configs;
    private final ProjectService projectService;

    public FlagService(FlagRepository flags, FlagConfigRepository configs, ProjectService projectService) {
        this.flags = flags;
        this.configs = configs;
        this.projectService = projectService;
    }

    /** Creates the flag and an "off" config for every environment in the project. */
    @Transactional
    public FlagResponse create(UUID projectId, CreateFlagRequest request) {
        Project project = projectService.get(projectId);
        if (flags.existsByProjectIdAndKey(projectId, request.key())) {
            throw new ConflictException("Flag key '" + request.key() + "' already exists in this project");
        }
        Flag flag = flags.save(new Flag(project, request.key(), request.name(), request.description()));
        for (Environment env : projectService.environmentsOf(projectId)) {
            configs.save(new FlagConfig(flag, env));
        }
        return toResponse(flag);
    }

    @Transactional(readOnly = true)
    public List<FlagResponse> list(UUID projectId) {
        projectService.get(projectId);
        return flags.findByProjectIdAndArchivedFalseOrderByCreatedAtAsc(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FlagResponse get(UUID projectId, String flagKey) {
        return toResponse(find(projectId, flagKey));
    }

    @Transactional
    public FlagResponse update(UUID projectId, String flagKey, UpdateFlagRequest request) {
        Flag flag = find(projectId, flagKey);
        flag.update(request.name(), request.description());
        return toResponse(flag);
    }

    /** Soft delete: archived flags disappear from lists but keep their history. */
    @Transactional
    public void archive(UUID projectId, String flagKey) {
        find(projectId, flagKey).archive();
    }

    @Transactional
    public FlagResponse toggle(UUID projectId, String flagKey, String envKey, boolean enabled) {
        Flag flag = find(projectId, flagKey);
        Environment env = projectService.getEnvironment(projectId, envKey);
        FlagConfig config = configs.findByFlagIdAndEnvironmentId(flag.getId(), env.getId())
                .orElseGet(() -> configs.save(new FlagConfig(flag, env)));
        config.setEnabled(enabled);
        return toResponse(flag);
    }

    /** Every active flag's on/off state in one environment, for the SDK. */
    @Transactional(readOnly = true)
    public Map<String, Boolean> snapshot(UUID environmentId) {
        Map<String, Boolean> result = new LinkedHashMap<>();
        configs.findStatesForEnvironment(environmentId)
                .forEach(state -> result.put(state.key(), state.enabled()));
        return result;
    }

    private Flag find(UUID projectId, String flagKey) {
        return flags.findByProjectIdAndKey(projectId, flagKey)
                .filter(f -> !f.isArchived())
                .orElseThrow(() -> new NotFoundException("Flag '" + flagKey + "' not found"));
    }

    private FlagResponse toResponse(Flag flag) {
        return FlagResponse.from(flag, configs.findByFlagId(flag.getId()));
    }
}