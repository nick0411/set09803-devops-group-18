package com.napier.devops.unitTests;

import com.napier.devops.model.City;
import com.napier.devops.repository.CityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CityRepositoryTest {

    private Connection con;
    private PreparedStatement pstmt;
    private Statement stmt;
    private ResultSet rset;
    private CityRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        con = mock(Connection.class);
        pstmt = mock(PreparedStatement.class);
        stmt = mock(Statement.class);
        rset = mock(ResultSet.class);

        // Mock for standard Statement (getAllCitiesWorld)
        when(con.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rset);

        // Mock for PreparedStatement (filtered & top-N queries)
        when(con.prepareStatement(anyString())).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rset);

        repo = new CityRepository(con);
    }

    private void mockTwoCities() throws Exception {
        when(rset.next()).thenReturn(true, true, false);

        when(rset.getString("CityName"))
                .thenReturn("Yangon", "Mandalay");
        when(rset.getString("CountryName"))
                .thenReturn("Myanmar", "Myanmar");
        when(rset.getString("District"))
                .thenReturn("Yangon", "Mandalay");
        when(rset.getLong("Population"))
                .thenReturn(3361700L, 885300L);
    }

    private boolean isValidCityResults(List<City> cities) {
        return cities != null
                && cities.size() == 2
                && "Yangon".equals(cities.get(0).getName())
                && "Mandalay".equals(cities.get(1).getName())
                && "Myanmar".equals(cities.get(0).getCountry())
                && cities.get(0).getPopulation() >= cities.get(1).getPopulation();
    }

    @Test
    void testGetAllCitiesWorld() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getAllCitiesWorld();
        assertTrue(isValidCityResults(cities), "Cities list should contain Yangon and Mandalay with correct countries and valid population ordering");
    }

    @Test
    void testGetAllCitiesContinent() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getAllCitiesContinent("Asia");
        assertTrue(isValidCityResults(cities), "Cities list for continent should contain Yangon and Mandalay");
    }

    @Test
    void testGetAllCitiesRegion() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getAllCitiesRegion("Southeast Asia");
        assertTrue(isValidCityResults(cities), "Cities list for region should contain Yangon and Mandalay");
    }

    @Test
    void testGetAllCitiesCountry() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getAllCitiesCountry("Myanmar");
        assertTrue(isValidCityResults(cities), "Cities list for country should contain Yangon and Mandalay");
    }

    @Test
    void testGetAllCitiesDistrict() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getAllCitiesDistrict("Yangon");
        assertTrue(isValidCityResults(cities), "Cities list for district should contain Yangon and Mandalay");
    }

    @Test
    void testTopNCitiesWorld() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getTopNCitiesWorld(5);
        assertTrue(isValidCityResults(cities), "Top N cities list for world should contain Yangon and Mandalay");
    }

    @Test
    void testTopNCitiesContinent() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getTopNCitiesContinent("Asia", 5);
        assertTrue(isValidCityResults(cities), "Top N cities list for continent should contain Yangon and Mandalay");
    }

    @Test
    void testTopNCitiesRegion() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getTopNCitiesRegion("Southeast Asia", 5);
        assertTrue(isValidCityResults(cities), "Top N cities list for region should contain Yangon and Mandalay");
    }

    @Test
    void testTopNCitiesCountry() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getTopNCitiesCountry("Myanmar", 5);
        assertTrue(isValidCityResults(cities), "Top N cities list for country should contain Yangon and Mandalay");
    }

    @Test
    void testTopNCitiesDistrict() throws Exception {
        mockTwoCities();
        List<City> cities = repo.getTopNCitiesDistrict("Yangon", 5);
        assertTrue(isValidCityResults(cities), "Top N cities list for district should contain Yangon and Mandalay");
    }

    @Test
    void testEmptyResults() throws Exception {
        when(rset.next()).thenReturn(false);
        List<City> cities = repo.getAllCitiesWorld();
        assertTrue(cities != null && cities.isEmpty(), "Cities list should not be null and should be empty when database returns no rows");
    }
}