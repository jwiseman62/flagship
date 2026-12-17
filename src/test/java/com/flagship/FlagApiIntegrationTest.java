package com.flagship;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class FlagApiIntegrationTest extends ApiTestSupport {

    @Test
    void fullFlagLifecycle() throws Exception {
        String token = newUser();
        String orgId = createOrg(token);

        // A new project gets 3 default environments
        String projectId = field(as(token, post("/api/v1/orgs/" + orgId + "/projects"), """
                        {"name": "Checkout App", "key": "checkout"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.environments.length()").value(3)), "id");
        String flags = "/api/v1/projects/" + projectId + "/flags";

        // A new flag is off everywhere
        as(token, post(flags), """
                {"key": "new-checkout-flow", "name": "New checkout flow"}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.environments.development").value(false))
                .andExpect(jsonPath("$.environments.production").value(false));

        // Duplicate key -> 409
        as(token, post(flags), """
                {"key": "new-checkout-flow", "name": "Dup"}""")
                .andExpect(status().isConflict());

        // Turn it on in staging only
        as(token, put(flags + "/new-checkout-flow/environments/staging"), """
                {"enabled": true}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environments.staging").value(true))
                .andExpect(jsonPath("$.environments.production").value(false));

        // Rename it
        as(token, patch(flags + "/new-checkout-flow"), """
                {"name": "Checkout v2"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Checkout v2"));

        as(token, get(flags)).andExpect(jsonPath("$.length()").value(1));

        // Archive -> gone from the list, 404 on get
        as(token, delete(flags + "/new-checkout-flow")).andExpect(status().isNoContent());
        as(token, get(flags)).andExpect(jsonPath("$.length()").value(0));
        as(token, get(flags + "/new-checkout-flow")).andExpect(status().isNotFound());
    }

    @Test
    void invalidInputReturns400WithFieldErrors() throws Exception {
        as(newUser(), post("/api/v1/orgs"), """
                {"name": "", "slug": "Not A Slug"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.slug").exists());
    }

    @Test
    void unknownEnvironmentReturns404() throws Exception {
        String token = newUser();
        String projectId = createProject(token, createOrg(token));
        String flags = "/api/v1/projects/" + projectId + "/flags";
        as(token, post(flags), """
                {"key": "dark-mode", "name": "Dark mode"}""").andExpect(status().isCreated());

        mvc.perform(put(flags + "/dark-mode/environments/qa")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled": true}"""))
                .andExpect(status().isNotFound());
    }
}