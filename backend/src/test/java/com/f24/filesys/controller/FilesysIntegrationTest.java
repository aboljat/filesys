package com.f24.filesys.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class FilesysIntegrationTest {

  @Container
  static PostgreSQLContainer postgres =
      new PostgreSQLContainer("postgres:16")
          .withDatabaseName("filesys_test")
          .withUsername("test")
          .withPassword("test");

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  private MockMvc mockMvc;

  @Test
  void shouldCreateFolderCreateFileAndSearchFile() throws Exception {
    mockMvc.perform(post("/api/folders")
            .contextPath("/api")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "name": "Documents",
                  "parentId": 1
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.name").value("Documents"))
        .andExpect(jsonPath("$.parentId").value(1));

    mockMvc.perform(post("/api/files")
            .contextPath("/api")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "name": "test.txt",
                  "folderId": 2
                }
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("test.txt"))
        .andExpect(jsonPath("$.folderId").value(2));

    mockMvc.perform(get("/api/files/search")
            .contextPath("/api")
            .param("name", "test.txt"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("test.txt"))
        .andExpect(jsonPath("$[0].folderId").value(2))
        .andExpect(jsonPath("$[0].folderName").value("Documents"));
  }
}