package com.napier.devops.integrationTests;

import com.napier.devops.config.DatabaseHandler;
import com.napier.devops.model.Country;
import com.napier.devops.repository.CountryRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CountryRepositoryIntegrationTest {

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
                System.out.println("Country integration test database connection closed.");
            } catch (Exception e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    // --- Requirement 1: All Countries in the World ---
    @Test
    void testGetAllCountriesWorld() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        List<Country> countries = repo.getAllCountriesWorld();

        assertFalse(countries == null || countries.isEmpty(), "World countries report should return non-empty rows from the database");
    }

    // --- Requirement 2: All Countries in a Continent ---
    @Test
    void testGetAllCountriesContinent() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        List<Country> countries = repo.getAllCountriesContinent("Asia");

        assertTrue(countries != null && !countries.isEmpty() && countries.stream().allMatch(c -> "Asia".equals(c.getContinent())),
                "Continent countries report should return non-empty records matching requested continent");
    }

    // --- Requirement 3: All Countries in a Region ---
    @Test
    void testGetAllCountriesRegion() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        List<Country> countries = repo.getAllCountriesRegion("Southeast Asia");

        assertTrue(countries != null && !countries.isEmpty() && countries.stream().allMatch(c -> "Southeast Asia".equals(c.getRegion())),
                "Region countries report should return non-empty records matching requested region");
    }

    // --- Requirement 4: Top N Countries in the World ---
    @Test
    void testGetTopNCountriesWorld() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        int n = 5;
        List<Country> countries = repo.getTopNCountriesWorld(n);

        assertEquals(n, countries != null ? countries.size() : -1, "Should return exactly top N countries");
    }

    // --- Requirement 5: Top N Countries in a Continent ---
    @Test
    void testGetTopNCountriesContinent() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        int n = 3;
        List<Country> countries = repo.getTopNCountriesContinent("Asia", n);

        assertTrue(countries != null && !countries.isEmpty() && countries.size() <= n && countries.stream().allMatch(c -> "Asia".equals(c.getContinent())),
                "Top N continent countries list should be valid, bounded by N, and match requested continent");
    }

    // --- Requirement 6: Top N Countries in a Region ---
    @Test
    void testGetTopNCountriesRegion() {
        if (con == null) return;

        CountryRepository repo = new CountryRepository(con);
        int n = 3;
        List<Country> countries = repo.getTopNCountriesRegion("Southeast Asia", n);

        assertTrue(countries != null && !countries.isEmpty() && countries.size() <= n && countries.stream().allMatch(c -> "Southeast Asia".equals(c.getRegion())),
                "Top N region countries list should be valid, bounded by N, and match requested region");
    }
}