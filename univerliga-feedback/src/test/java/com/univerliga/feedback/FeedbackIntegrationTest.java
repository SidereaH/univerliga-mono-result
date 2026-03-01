package com.univerliga.feedback;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.univerliga.feedback.model.Category;
import com.univerliga.feedback.model.Polarity;
import com.univerliga.feedback.model.Subcategory;
import com.univerliga.feedback.repository.CategoryRepository;
import com.univerliga.feedback.repository.ReviewRepository;
import com.univerliga.feedback.repository.SubcategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FeedbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubcategoryRepository subcategoryRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @BeforeEach
    void setup() {
        reviewRepository.deleteAll();
        subcategoryRepository.deleteAll();
        categoryRepository.deleteAll();

        Category category = new Category();
        category.setId("cat_communication");
        category.setName("Коммуникация");
        category.setActive(true);
        category.setCreatedAt(OffsetDateTime.now());
        category.setUpdatedAt(OffsetDateTime.now());
        categoryRepository.save(category);

        Subcategory positive = new Subcategory();
        positive.setId("sub_communication_good");
        positive.setName("Доброжелательная коммуникация");
        positive.setPolarity(Polarity.POSITIVE);
        positive.setActive(true);
        positive.setCategory(category);
        positive.setCreatedAt(OffsetDateTime.now());
        positive.setUpdatedAt(OffsetDateTime.now());
        subcategoryRepository.save(positive);
    }

    @Test
    void duplicateReviewReturns409() throws Exception {
        String payload = """
                {
                  "targetPersonId":"p_2",
                  "contextType":"TASK",
                  "contextRef":"task_1",
                  "rating":5,
                  "tagIds":["sub_communication_good"],
                  "comment":"Great support"
                }
                """;

        mockMvc.perform(post("/api/v1/feedback")
                        .with(employeeJwt("p_1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/feedback")
                        .with(employeeJwt("p_1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DUPLICATE_REVIEW"))
                .andExpect(jsonPath("$.error.details[0].existingReviewId").isNotEmpty());
    }

    @Test
    void employeeCannotCallRaw() throws Exception {
        mockMvc.perform(get("/api/v1/feedback/raw")
                        .with(employeeJwt("p_1")))
                .andExpect(status().isForbidden());
    }

    @Test
    void createReviewStoresAuthorButResponseHidesIt() throws Exception {
        String payload = """
                {
                  "targetPersonId":"p_4",
                  "contextType":"TASK",
                  "contextRef":"task_7",
                  "rating":5,
                  "tagIds":["sub_communication_good"],
                  "comment":"Solid teamwork"
                }
                """;

        String body = mockMvc.perform(post("/api/v1/feedback")
                        .with(employeeJwt("p_9"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.visibility.authorHidden").value(true))
                .andExpect(jsonPath("$.data.authorPersonId").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(body);
        String reviewId = root.path("data").path("id").asText();
        assertThat(reviewRepository.findById(reviewId)).isPresent();
        assertThat(reviewRepository.findById(reviewId).orElseThrow().getAuthorPersonId()).isEqualTo("p_9");
    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor employeeJwt(String personId) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(jwt -> jwt
                        .claim("preferred_username", "employee")
                        .claim("personId", personId))
                .authorities(new SimpleGrantedAuthority("ROLE_EMPLOYEE"));
    }
}
