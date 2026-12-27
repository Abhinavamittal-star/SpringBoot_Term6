package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = FilmFestivalSubmissionPortalApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FilmFestivalSubmissionPortalTests {

    @Autowired
    private MockMvc http;

    @Autowired
    private FilmmakerProfileRepository profileRepository;

    @Autowired
    private FilmEntryRepository filmEntryRepository;

    @BeforeEach
    void clearDatabase() {
        filmEntryRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void createsAndPaginatesFilmFestivalResourcesWithDistinctTagSearch() throws Exception {
        String profileJson = """
                {
                  "filmmakerName": "Mira Chen",
                  "email": "Mira@example.test",
                  "bio": "Independent filmmaker and editor.",
                  "genreTags": ["Drama", "drama"]
                }
                """;

        String profileResponse = http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andReturn().getResponse().getContentAsString();
        long profileId = jsonLong(profileResponse, "id");
        http.perform(put("/api/v1/filmmaker-profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId));

        String entryResponse = http.perform(post("/api/v1/film-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filmTitle": "Quiet Harbor",
                                  "synopsis": "A family returns to its coastal hometown.",
                                  "genreTags": ["Drama", "drama"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andReturn().getResponse().getContentAsString();
        long entryId = jsonLong(entryResponse, "id");
        http.perform(put("/api/v1/film-entries/{id}", entryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filmTitle": "Quiet Harbor",
                                  "synopsis": "A family returns to its coastal hometown.",
                                  "genreTags": ["Drama", "Comedy"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(entryId));

        http.perform(get("/api/v1/filmmaker-profiles").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1));
        http.perform(get("/api/v1/filmmaker-profiles/search")
                        .param("tag", "DRAMA").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1));
        http.perform(get("/api/v1/film-entries").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1));
        http.perform(get("/api/v1/film-entries/search").param("tag", "Drama"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1));
        http.perform(patch("/api/v1/film-entries/{id}", entryId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"filmTitle\":\"Harbor\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filmTitle").value("Harbor"))
                .andExpect(jsonPath("$.ownerId").value(profileId));
        http.perform(get("/api/v1/film-entries/owners/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].ownerId").value(profileId));
        http.perform(get("/api/v1/filmmaker-profiles").param("page", "9").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void patchPreservesOmittedValuesAndRejectsEmptyOrNullFields() throws Exception {
        String created = http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filmmakerName": "Mira Chen",
                                  "email": "mira@example.test",
                                  "bio": "Independent filmmaker and editor.",
                                  "genreTags": ["Drama"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long profileId = jsonLong(created, "id");

        http.perform(patch("/api/v1/filmmaker-profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"filmmakerName\":\"Mira C.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filmmakerName").value("Mira C."))
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andExpect(jsonPath("$.genreTags[0]").value("Drama"));
        http.perform(patch("/api/v1/filmmaker-profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("must not be null"));
        http.perform(patch("/api/v1/filmmaker-profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reportsDuplicateEmailsMissingOwnersAndMalformedRequestsAsClientErrors() throws Exception {
        String request = """
                {
                  "filmmakerName": "Mira Chen",
                  "email": "%s",
                  "bio": "Independent filmmaker and editor.",
                  "genreTags": ["Drama"]
                }
                """;
        http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.formatted("mira@example.test")))
                .andExpect(status().isCreated());
        http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.formatted("MIRA@example.test")))
                .andExpect(status().isConflict());
        http.perform(post("/api/v1/film-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filmTitle": "Unowned",
                                  "synopsis": "No existing filmmaker owns this submission.",
                                  "genreTags": [],
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());
        http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        http.perform(get("/api/v1/filmmaker-profiles/999999"))
                .andExpect(status().isNotFound());
        http.perform(delete("/api/v1/film-entries/999999"))
                .andExpect(status().isNotFound());
        http.perform(get("/api/v1/film-entries").param("size", "0"))
                .andExpect(status().isBadRequest());
        String linkedProfile = http.perform(post("/api/v1/filmmaker-profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.formatted("linked@example.test")))
                .andReturn().getResponse().getContentAsString();
        long linkedProfileId = jsonLong(linkedProfile, "id");
        http.perform(post("/api/v1/film-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "filmTitle": "Linked",
                                  "synopsis": "This entry prevents deleting its owner.",
                                  "genreTags": [],
                                  "ownerId": %d
                                }
                                """.formatted(linkedProfileId)))
                .andExpect(status().isCreated());
        http.perform(delete("/api/v1/filmmaker-profiles/{id}", linkedProfileId))
                .andExpect(status().isConflict());
    }

    private static long jsonLong(String json, String field) {
        String marker = "\"" + field + "\":";
        int start = json.indexOf(marker);
        assertTrue(start >= 0, "Missing JSON field " + field);
        start += marker.length();
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) {
            end++;
        }
        return Long.parseLong(json.substring(start, end));
    }
}
