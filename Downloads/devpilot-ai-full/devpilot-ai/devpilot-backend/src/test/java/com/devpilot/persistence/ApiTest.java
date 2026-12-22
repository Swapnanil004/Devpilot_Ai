package com.devpilot.persistence;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class ApiTest extends AbstractPostgresTest {
    private static final String REPO = """
            {"name":"app","fullName":"me/app","provider":"GITHUB","defaultBranch":"main",
             "repositoryUrl":"https://github.com/me/app","visibility":"PUBLIC"}""";

    @Autowired MockMvc mvc;

    private String create(String url, String body) throws Exception {
        String json = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.data.id");
    }

    @Test
    void workspaceCrud() throws Exception {
        String id = create("/api/v1/workspaces", "{\"name\":\"team\"}");
        mvc.perform(get("/api/v1/workspaces")).andExpect(jsonPath("$.data.totalElements").value(1));
        mvc.perform(get("/api/v1/workspaces/" + id)).andExpect(jsonPath("$.data.name").value("team"));
        mvc.perform(put("/api/v1/workspaces/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"new\"}")).andExpect(jsonPath("$.data.name").value("new"));
        mvc.perform(delete("/api/v1/workspaces/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/workspaces/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void repositoryCrudAndDuplicate() throws Exception {
        String ws = create("/api/v1/workspaces", "{\"name\":\"team\"}");
        String url = "/api/v1/workspaces/" + ws + "/repositories";
        String id = create(url, REPO);
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(REPO))
                .andExpect(status().isConflict());
        mvc.perform(get(url)).andExpect(jsonPath("$.data.items[0].id").value(id));
        mvc.perform(get("/api/v1/repositories/" + id)).andExpect(jsonPath("$.data.workspaceId").value(ws));
        mvc.perform(get("/api/v1/repositories/" + id + "/indexing-jobs"))
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(delete("/api/v1/repositories/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/repositories/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidAndUnknown() throws Exception {
        mvc.perform(post("/api/v1/workspaces").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.fields.name").exists());
        mvc.perform(get("/api/v1/workspaces/not-a-uuid")).andExpect(status().isBadRequest());
        String ws = create("/api/v1/workspaces", "{\"name\":\"team\"}");
        mvc.perform(post("/api/v1/workspaces/" + ws + "/repositories").contentType(MediaType.APPLICATION_JSON)
                .content(REPO.replace("https://", "http://"))).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/repositories/" + UUID.randomUUID())).andExpect(status().isNotFound());
    }
}
