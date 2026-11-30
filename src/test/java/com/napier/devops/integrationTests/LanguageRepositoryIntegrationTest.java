package com.napier.devops.integrationTests;

import com.napier.devops.config.DatabaseHandler;
import com.napier.devops.model.Language;
import com.napier.devops.repository.LanguageRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LanguageRepositoryIntegrationTest {

    private static Connection con;

    @BeforeAll
    static void setUp() {
        DatabaseHandler dbHandler = new DatabaseHandler();

        String dbHost = System.getenv("DB_HOST");
        if (dbHost == null || dbHost.isEmpty()) {
            dbHost = "localhost:3306";
        }

        dbHandler.connect(dbHost);
        con = dbHandler.getConnection();
    }

    @AfterAll
    static void tearDown() {
        if (con != null) {
            try {
                con.close();
                System.out.println("Language integration test database connection closed.");
            } catch (Exception e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    @Test
    void testGetGlobalLanguageReportIntegration() {
        if (con == null) return;

        LanguageRepository repo = new LanguageRepository(con);
        List<Language> languages = repo.getGlobalLanguageReport();

        boolean isValidReport = languages != null
                && !languages.isEmpty()
                && languages.stream().anyMatch(l -> "English".equals(l.getName()))
                && languages.stream().anyMatch(l -> "Chinese".equals(l.getName()))
                && languages.stream().allMatch(l -> l.getTotalSpeakers() > 0 && l.getWorldPercentage() > 0.0);

        assertTrue(isValidReport, "Global language report should be valid, non-empty, include English and Chinese, and have positive speaker counts and percentages");
    }
}