package com.napier.devops.unitTests;

import com.napier.devops.model.Country;
import com.napier.devops.repository.CountryRepository;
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

class CountryRepositoryTest {

    private Connection con;
    private Statement stmt;
    private PreparedStatement pstmt;
    private ResultSet rset;
    private CountryRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        con = mock(Connection.class);
        stmt = mock(Statement.class);
        pstmt = mock(PreparedStatement.class);
        rset = mock(ResultSet.class);

        when(con.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(rset);
        when(con.prepareStatement(anyString())).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenReturn(rset);

        repo = new CountryRepository(con);
    }

    private void mockCountries() throws Exception {
        when(rset.next()).thenReturn(true, true, false);

        when(rset.getString("Code")).thenReturn("MMR", "THA");
        when(rset.getString("Name")).thenReturn("Myanmar", "Thailand");
        when(rset.getString("Continent")).thenReturn("Asia", "Asia");
        when(rset.getString("Region")).thenReturn("Southeast Asia", "Southeast Asia");
        when(rset.getLong("Population")).thenReturn(45611000L, 61399000L);
        when(rset.getString("Capital")).thenReturn("Yangon", "Bangkok");
    }

    private boolean isValidCountryResults(List<Country> countries) {
        return countries != null
                && countries.size() == 2
                && "Myanmar".equals(countries.get(0).getName())
                && "Thailand".equals(countries.get(1).getName());
    }

    @Test
    void testGetAllCountriesWorld() throws Exception {
        mockCountries();
        List<Country> countries = repo.getAllCountriesWorld();
        assertTrue(isValidCountryResults(countries), "Countries list should contain Myanmar and Thailand in correct order");
    }

    @Test
    void testGetAllCountriesContinent() throws Exception {
        mockCountries();
        List<Country> countries = repo.getAllCountriesContinent("Asia");
        assertTrue(isValidCountryResults(countries), "Countries list for continent should contain Myanmar and Thailand");
    }

    @Test
    void testGetAllCountriesRegion() throws Exception {
        mockCountries();
        List<Country> countries = repo.getAllCountriesRegion("Southeast Asia");
        assertTrue(isValidCountryResults(countries), "Countries list for region should contain Myanmar and Thailand");
    }

    @Test
    void testGetTopNCountriesWorld() throws Exception {
        mockCountries();
        List<Country> countries = repo.getTopNCountriesWorld(5);
        assertTrue(isValidCountryResults(countries), "Top N countries list for world should contain Myanmar and Thailand");
    }

    @Test
    void testGetTopNCountriesContinent() throws Exception {
        mockCountries();
        List<Country> countries = repo.getTopNCountriesContinent("Asia", 5);
        assertTrue(isValidCountryResults(countries), "Top N countries list for continent should contain Myanmar and Thailand");
    }

    @Test
    void testGetTopNCountriesRegion() throws Exception {
        mockCountries();
        List<Country> countries = repo.getTopNCountriesRegion("Southeast Asia", 5);
        assertTrue(isValidCountryResults(countries), "Top N countries list for region should contain Myanmar and Thailand");
    }

    @Test
    void testEmptyResults() throws Exception {
        when(rset.next()).thenReturn(false);
        List<Country> countries = repo.getAllCountriesWorld();
        assertTrue(countries != null && countries.isEmpty(), "Countries list should not be null and should be empty when database returns no rows");
    }
}