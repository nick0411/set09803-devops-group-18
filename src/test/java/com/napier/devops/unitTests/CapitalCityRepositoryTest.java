package com.napier.devops.unitTests;

import com.napier.devops.model.CapitalCity;
import com.napier.devops.repository.CapitalCityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CapitalCityRepositoryTest {

    private Connection mockConnection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;
    private CapitalCityRepository capitalRepo;

    @BeforeEach
    void setUp() throws SQLException {
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

        capitalRepo = new CapitalCityRepository(mockConnection);
    }

    private void mockTwoCapitals() throws SQLException {
        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getString("CapitalName")).thenReturn("Managua", "Belmopan");
        when(mockResultSet.getString("CountryName")).thenReturn("Nicaragua", "Belize");
        when(mockResultSet.getLong("Population")).thenReturn(1064326L, 22956L);
    }

    private boolean isValidTwoCapitals(List<CapitalCity> capitals) {
        return capitals != null
                && capitals.size() == 2
                && "Managua".equals(capitals.get(0).getName())
                && "Nicaragua".equals(capitals.get(0).getCountry())
                && capitals.get(0).getPopulation() == 1064326L
                && "Belmopan".equals(capitals.get(1).getName())
                && "Belize".equals(capitals.get(1).getCountry())
                && capitals.get(1).getPopulation() == 22956L;
    }

    @Test
    void testGetAllCapitalsWorld() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getAllCapitalsWorld();
        assertTrue(isValidTwoCapitals(capitals), "Capital cities list for world should be valid and contain Managua and Belmopan");
    }

    @Test
    void testGetAllCapitalsContinent() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getAllCapitalsContinent("North America");
        assertTrue(isValidTwoCapitals(capitals), "Capital cities list for continent should be valid and contain Managua and Belmopan");
    }

    @Test
    void testGetAllCapitalsRegion() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getAllCapitalsRegion("Central America");
        assertTrue(isValidTwoCapitals(capitals), "Capital cities list for region should be valid and contain Managua and Belmopan");
    }

    @Test
    void testGetTopNCapitalsWorld() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getTopNCapitalsWorld(2);
        assertTrue(isValidTwoCapitals(capitals), "Top N world capital cities list should be valid and contain Managua and Belmopan");
    }

    @Test
    void testGetTopNCapitalsContinent() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getTopNCapitalsContinent("North America", 2);
        assertTrue(isValidTwoCapitals(capitals), "Top N continent capital cities list should be valid and contain Managua and Belmopan");
    }

    @Test
    void testGetTopNCapitalsRegion() throws SQLException {
        mockTwoCapitals();
        List<CapitalCity> capitals = capitalRepo.getTopNCapitalsRegion("Central America", 2);
        assertTrue(isValidTwoCapitals(capitals), "Top N region capital cities list should be valid and contain Managua and Belmopan");
    }

    @Test
    void testNoRowsReturnsEmptyList() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);
        List<CapitalCity> capitals = capitalRepo.getAllCapitalsWorld();
        assertTrue(capitals != null && capitals.isEmpty(), "Capital cities list should be empty when database returns no rows");
    }

    @Test
    void testDatabaseErrorReturnsEmptyList() throws SQLException {
        when(mockConnection.createStatement()).thenThrow(new SQLException("Database offline"));
        List<CapitalCity> capitals = capitalRepo.getAllCapitalsWorld();
        assertTrue(capitals != null && capitals.isEmpty(), "Capital cities list should be empty when database throws an exception");
    }
}