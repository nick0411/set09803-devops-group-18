package com.napier.devops.integrationTests;

import com.napier.devops.config.DatabaseHandler;
import com.napier.devops.model.City;
import com.napier.devops.repository.CityRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CityRepositoryIntegrationTest {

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
                System.out.println("City integration test database connection closed.");
            } catch (Exception e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    // --- All Cities Tests (Req 7 - 11) ---

    @Test
    void testGetAllCitiesWorld() {
        if (con == null) return;
        List<City> cities = new CityRepository(con).getAllCitiesWorld();
        assertFalse(cities == null || cities.isEmpty(), "World cities report should return non-empty records from the database");
    }

    @Test
    void testGetAllCitiesContinent() {
        if (con == null) return;
        List<City> cities = new CityRepository(con).getAllCitiesContinent("Asia");
        assertFalse(cities == null || cities.isEmpty(), "Continent cities report should return non-empty records");
    }

    @Test
    void testGetAllCitiesRegion() {
        if (con == null) return;
        List<City> cities = new CityRepository(con).getAllCitiesRegion("Southeast Asia");
        assertFalse(cities == null || cities.isEmpty(), "Region cities report should return non-empty records");
    }

    @Test
    void testGetAllCitiesCountry() {
        if (con == null) return;
        List<City> cities = new CityRepository(con).getAllCitiesCountry("Myanmar");
        assertTrue(cities != null && !cities.isEmpty() && cities.stream().allMatch(c -> "Myanmar".equals(c.getCountry())),
                "Country cities report should return non-empty records matching the requested country");
    }

    @Test
    void testGetAllCitiesDistrict() {
        if (con == null) return;
        List<City> cities = new CityRepository(con).getAllCitiesDistrict("England");
        assertFalse(cities == null || cities.isEmpty(), "District cities report should return non-empty records");
    }

    // --- Top N Cities Tests (Req 12 - 16) ---

    @Test
    void testGetTopNCitiesWorld() {
        if (con == null) return;
        int n = 5;
        List<City> cities = new CityRepository(con).getTopNCitiesWorld(n);
        assertEquals(n, cities != null ? cities.size() : -1, "Should return exactly top N world cities");
    }

    @Test
    void testGetTopNCitiesContinent() {
        if (con == null) return;
        int n = 5;
        List<City> cities = new CityRepository(con).getTopNCitiesContinent("Asia", n);
        assertTrue(cities != null && !cities.isEmpty() && cities.size() <= n, "Top N continent cities list should be between 1 and N size");
    }

    @Test
    void testGetTopNCitiesRegion() {
        if (con == null) return;
        int n = 5;
        List<City> cities = new CityRepository(con).getTopNCitiesRegion("Southeast Asia", n);
        assertTrue(cities != null && !cities.isEmpty() && cities.size() <= n, "Top N region cities list should be between 1 and N size");
    }

    @Test
    void testGetTopNCitiesCountry() {
        if (con == null) return;
        int n = 3;
        List<City> cities = new CityRepository(con).getTopNCitiesCountry("Myanmar", n);
        assertTrue(cities != null && !cities.isEmpty() && cities.size() <= n && cities.stream().allMatch(c -> "Myanmar".equals(c.getCountry())),
                "Top N country cities list should be valid and match requested country");
    }

    @Test
    void testGetTopNCitiesDistrict() {
        if (con == null) return;
        int n = 2;
        List<City> cities = new CityRepository(con).getTopNCitiesDistrict("England", n);
        assertTrue(cities != null && !cities.isEmpty() && cities.size() <= n, "Top N district cities list should be between 1 and N size");
    }
}