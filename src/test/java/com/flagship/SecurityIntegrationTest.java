package com.flagship;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SecurityIntegrationTest extends ApiTestSupport {

    // ---------- Authentication ----------

    @Test
    void requestsWithoutTokenAreRejected() throws Exception {
        mvc.perform(get("/api/v1/orgs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/orgs").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWorksWithRightPasswordOnly() throws Exception {
        String email = "login-" + unique() + "@example.com";
        register(email);

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "correct-horse-1"}""".formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "wrong-password"}""".formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateRegistrationIsRejected() throws Exception {
        String email = "dup-" + unique() + "@example.com";
        register(email);
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "another-pass-1", "displayName": "X"}"""
                                .formatted(email.toUpperCase())))
                .andExpect(status().isConflict());
    }

    // ---------- Roles ----------

    @Test
    void creatorBecomesOwner() throws Exception {
        String token = newUser();
        createOrg(token);
        as(token, get("/api/v1/orgs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("OWNER"));
    }

    @Test
    void viewerCanReadButNotChangeFlags() throws Exception {
        String owner = newUser();
        String orgId = createOrg(owner);
        String projectId = createProject(owner, orgId);
        String flags = "/api/v1/projects/" + projectId + "/flags";
        as(owner, post(flags), """
                {"key": "beta", "name": "Beta"}""").andExpect(status().isCreated());

        String viewerEmail = "viewer-" + unique() + "@example.com";
        String viewer = register(viewerEmail);
        addMember(owner, orgId, viewerEmail, "VIEWER");

        as(viewer, get(flags)).andExpect(status().isOk());
        as(viewer, post(flags), """
                {"key": "nope", "name": "Nope"}""").andExpect(status().isForbidden());
        as(viewer, put(flags + "/beta/environments/production"), """
                {"enabled": true}""").andExpect(status().isForbidden());
    }

    @Test
    void developerCanChangeFlagsButNotManageMembersOrKeys() throws Exception {
        String owner = newUser();
        String orgId = createOrg(owner);
        String projectId = createProject(owner, orgId);

        String devEmail = "dev-" + unique() + "@example.com";
        String dev = register(devEmail);
        addMember(owner, orgId, devEmail, "DEVELOPER");

        as(dev, post("/api/v1/projects/" + projectId + "/flags"), """
                {"key": "ok", "name": "Ok"}""").andExpect(status().isCreated());
        as(dev, post("/api/v1/orgs/" + orgId + "/members"), """
                {"email": "someone@example.com", "role": "VIEWER"}""").andExpect(status().isForbidden());
        as(dev, post("/api/v1/projects/" + projectId + "/api-keys"), """
                {"environment": "production", "name": "k"}""").andExpect(status().isForbidden());
    }

    @Test
    void nonMembersGet404NotForbidden() throws Exception {
        String owner = newUser();
        String orgId = createOrg(owner);
        String projectId = createProject(owner, orgId);

        String outsider = newUser();
        as(outsider, get("/api/v1/orgs/" + orgId)).andExpect(status().isNotFound());
        as(outsider, get("/api/v1/projects/" + projectId)).andExpect(status().isNotFound());
    }

    @Test
    void adminCannotAddOwners() throws Exception {
        String owner = newUser();
        String orgId = createOrg(owner);
        String adminEmail = "admin-" + unique() + "@example.com";
        String admin = register(adminEmail);
        addMember(owner, orgId, adminEmail, "ADMIN");

        String otherEmail = "other-" + unique() + "@example.com";
        register(otherEmail);
        as(admin, post("/api/v1/orgs/" + orgId + "/members"), """
                {"email": "%s", "role": "OWNER"}""".formatted(otherEmail))
                .andExpect(status().isForbidden());
    }

    @Test
    void lastOwnerCannotBeDemoted() throws Exception {
        String owner = newUser();
        String orgId = createOrg(owner);
        as(owner, patch("/api/v1/orgs/" + orgId + "/members/" + userId(owner)), """
                {"role": "ADMIN"}""")
                .andExpect(status().isConflict());
    }

    // ---------- SDK API keys ----------

    @Test
    void sdkKeyReadsFlagsOfItsOwnEnvironmentOnly() throws Exception {
        String owner = newUser();
        String projectId = createProject(owner, createOrg(owner));
        String base = "/api/v1/projects/" + projectId;

        as(owner, post(base + "/flags"), """
                {"key": "new-checkout", "name": "New checkout"}""").andExpect(status().isCreated());
        as(owner, put(base + "/flags/new-checkout/environments/production"), """
                {"enabled": true}""").andExpect(status().isOk());

        String prodKey = field(as(owner, post(base + "/api-keys"), """
                {"environment": "production", "name": "Prod backend"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.key").value(org.hamcrest.Matchers.startsWith("fs_"))), "key");
        String stagingKey = field(as(owner, post(base + "/api-keys"), """
                {"environment": "staging", "name": "Staging backend"}"""), "key");

        mvc.perform(get("/api/v1/sdk/flags").header("X-API-Key", prodKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['new-checkout']").value(true));
        mvc.perform(get("/api/v1/sdk/flags").header("X-API-Key", stagingKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['new-checkout']").value(false));

        // The key list never shows the full key
        as(owner, get(base + "/api-keys"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].key").doesNotExist())
                .andExpect(jsonPath("$[0].keyPrefix").isNotEmpty());
    }

    @Test
    void sdkRejectsMissingWrongAndRevokedKeys() throws Exception {
        String owner = newUser();
        String projectId = createProject(owner, createOrg(owner));
        String base = "/api/v1/projects/" + projectId;

        mvc.perform(get("/api/v1/sdk/flags")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/sdk/flags").header("X-API-Key", "fs_made-up"))
                .andExpect(status().isUnauthorized());

        var created = as(owner, post(base + "/api-keys"), """
                {"environment": "development", "name": "Dev"}""");
        String key = field(created, "key");
        String keyId = field(created, "id");

        mvc.perform(get("/api/v1/sdk/flags").header("X-API-Key", key)).andExpect(status().isOk());
        as(owner, delete(base + "/api-keys/" + keyId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/sdk/flags").header("X-API-Key", key)).andExpect(status().isUnauthorized());
    }

    @Test
    void userTokenDoesNotWorkOnSdkEndpoint() throws Exception {
        as(newUser(), get("/api/v1/sdk/flags")).andExpect(status().isUnauthorized());
    }
}