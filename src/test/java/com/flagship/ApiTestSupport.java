package com.flagship;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Shared helpers for API tests. Every test creates its own users and
 * organizations with random names, so tests never interfere with each other.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;

    protected static String unique() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    /** Registers a new user and returns their access token. */
    protected String register(String email) throws Exception {
        String body = """
                {"email": "%s", "password": "correct-horse-1", "displayName": "Test User"}""".formatted(email);
        String response = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("accessToken").asText();
    }

    protected String newUser() throws Exception {
        return register("user-" + unique() + "@example.com");
    }

    protected String userId(String token) throws Exception {
        return field(as(token, get("/api/v1/auth/me")), "id");
    }

    protected String createOrg(String token) throws Exception {
        return field(as(token, post("/api/v1/orgs"), """
                {"name": "Org", "slug": "org-%s"}""".formatted(unique())), "id");
    }

    protected String createProject(String token, String orgId) throws Exception {
        return field(as(token, post("/api/v1/orgs/" + orgId + "/projects"), """
                {"name": "Web", "key": "web"}"""), "id");
    }

    protected void addMember(String ownerToken, String orgId, String email, String role) throws Exception {
        as(ownerToken, post("/api/v1/orgs/" + orgId + "/members"), """
                {"email": "%s", "role": "%s"}""".formatted(email, role))
                .andExpect(status().isCreated());
    }

    /** Sends a request as the given user. */
    protected ResultActions as(String token, MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.header("Authorization", "Bearer " + token));
    }

    /** Sends a request with a JSON body as the given user. */
    protected ResultActions as(String token, MockHttpServletRequestBuilder request, String body) throws Exception {
        return as(token, request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected String field(ResultActions result, String name) throws Exception {
        JsonNode node = json.readTree(result.andReturn().getResponse().getContentAsString());
        return node.get(name).asText();
    }
}