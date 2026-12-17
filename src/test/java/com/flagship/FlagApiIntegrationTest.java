package com.flagship;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FlagApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void fullFlagLifecycle() throws Exception {
        // 1. Create an organization
        String orgId = postAndGetId("/api/v1/orgs", """
                {"name": "Acme Corp", "slug": "acme"}""");

        // 2. Create a project -> gets 3 default environments
        String projectBody = mvc.perform(post("/api/v1/orgs/" + orgId + "/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Checkout App", "key": "checkout"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.environments.length()").value(3))
                .andReturn().getResponse().getContentAsString();
        String projectId = json.readTree(projectBody).get("id").asText();
        String flags = "/api/v1/projects/" + projectId + "/flags";

        // 3. Create a flag -> off everywhere
        mvc.perform(post(flags).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"key": "new-checkout-flow", "name": "New checkout flow"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.environments.development").value(false))
                .andExpect(jsonPath("$.environments.production").value(false));

        // 4. Duplicate key -> 409
        mvc.perform(post(flags).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"key": "new-checkout-flow", "name": "Dup"}"""))
                .andExpect(status().isConflict());

        // 5. Turn it on in staging only
        mvc.perform(put(flags + "/new-checkout-flow/environments/staging")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled": true}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environments.staging").value(true))
                .andExpect(jsonPath("$.environments.production").value(false));

        // 6. Rename it
        mvc.perform(patch(flags + "/new-checkout-flow").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Checkout v2"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Checkout v2"));

        // 7. List shows one flag
        mvc.perform(get(flags)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // 8. Archive -> gone from list and 404 on get
        mvc.perform(delete(flags + "/new-checkout-flow")).andExpect(status().isNoContent());
        mvc.perform(get(flags)).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get(flags + "/new-checkout-flow")).andExpect(status().isNotFound());
    }

    @Test
    void invalidInputReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/orgs").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "slug": "Not A Slug"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.slug").exists());
    }

    @Test
    void unknownEnvironmentReturns404() throws Exception {
        String orgId = postAndGetId("/api/v1/orgs", """
                {"name": "Beta", "slug": "beta"}""");
        String projectId = postAndGetId("/api/v1/orgs/" + orgId + "/projects", """
                {"name": "Web", "key": "web"}""");
        String flags = "/api/v1/projects/" + projectId + "/flags";
        postAndGetId(flags, """
                {"key": "dark-mode", "name": "Dark mode"}""");

        mvc.perform(put(flags + "/dark-mode/environments/qa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enabled": true}"""))
                .andExpect(status().isNotFound());
    }

    private String postAndGetId(String url, String body) throws Exception {
        String response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(response);
        return node.get("id").asText();
    }
}
