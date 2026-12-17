-- Tenants
CREATE TABLE organizations (
    id          UUID PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(60)  NOT NULL UNIQUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL
);

-- An org has many projects (e.g. "Checkout App")
CREATE TABLE projects (
    id               UUID PRIMARY KEY,
    organization_id  UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    name             VARCHAR(100) NOT NULL,
    project_key      VARCHAR(60)  NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_project_key UNIQUE (organization_id, project_key)
);

-- Each project has environments (development, staging, production)
CREATE TABLE environments (
    id           UUID PRIMARY KEY,
    project_id   UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    name         VARCHAR(60) NOT NULL,
    env_key      VARCHAR(60) NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_env_key UNIQUE (project_id, env_key)
);

-- A flag is defined once per project...
CREATE TABLE flags (
    id           UUID PRIMARY KEY,
    project_id   UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    flag_key     VARCHAR(100) NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(500),
    archived     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_flag_key UNIQUE (project_id, flag_key)
);

-- ...and configured separately in each environment
CREATE TABLE flag_configs (
    id              UUID PRIMARY KEY,
    flag_id         UUID NOT NULL REFERENCES flags(id) ON DELETE CASCADE,
    environment_id  UUID NOT NULL REFERENCES environments(id) ON DELETE CASCADE,
    enabled         BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_flag_env UNIQUE (flag_id, environment_id)
);

CREATE INDEX idx_projects_org      ON projects(organization_id);
CREATE INDEX idx_environments_proj ON environments(project_id);
CREATE INDEX idx_flags_project     ON flags(project_id);
CREATE INDEX idx_flag_configs_flag ON flag_configs(flag_id);
