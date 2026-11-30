package com.napier.devops.unitTests;

import com.napier.devops.model.Population;
import com.napier.devops.repository.PopulationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PopulationRepositoryTest {

    private Connection mockConnection;
    private Statement mockStatement;
    private ResultSet mockResultSet;
    private PopulationRepository populationRepository;

    @BeforeEach
    void setUp() throws SQLException {
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        populationRepository = new PopulationRepository(mockConnection);
    }

    private boolean runSuccessTest(Supplier<List<Population>> method, String name,
                                   long total, long city, double cityPercent,
                                   long nonCity, double nonCityPercent)
            throws SQLException {
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getString("Name")).thenReturn(name);
        when(mockResultSet.getLong("TotalPopulation")).thenReturn(total);
        when(mockResultSet.getLong("CityPopulation")).thenReturn(city);
        when(mockResultSet.getDouble("CityPercentage")).thenReturn(cityPercent);
        when(mockResultSet.getLong("NonCityPopulation")).thenReturn(nonCity);
        when(mockResultSet.getDouble("NonCityPercentage")).thenReturn(nonCityPercent);

        List<Population> populations = method.get();

        return populations != null
                && populations.size() == 1
                && name.equals(populations.get(0).getName())
                && populations.get(0).getTotalPopulation() == total
                && populations.get(0).getCityPopulation() == city
                && Math.abs(populations.get(0).getCityPercentage() - cityPercent) < 0.01
                && populations.get(0).getNonCityPopulation() == nonCity
                && Math.abs(populations.get(0).getNonCityPercentage() - nonCityPercent) < 0.01;
    }

    // Req 23: Continent population breakdown
    @Test
    void testReq23_ContinentPopulation() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getContinentPopulationReport,
                "Asia", 3705025700L, 697604103L, 18.83,
                3007421597L, 81.17);
        assertTrue(isValid, "Population report for Asia should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 24: Region population breakdown
    @Test
    void testReq24_RegionPopulation() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getRegionPopulationReport,
                "Eastern Asia", 1507328000L, 317476534L, 21.06,
                1189851466L, 78.94);
        assertTrue(isValid, "Population report for Eastern Asia should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 25: Country population breakdown
    @Test
    void testReq25_CountryPopulation() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getCountryPopulationReport,
                "Myanmar", 45611000L, 6203000L, 13.60,
                39408000L, 86.40);
        assertTrue(isValid, "Population report for Myanmar should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 26: World total population
    @Test
    void testReq26_WorldPopulation() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getWorldTotalPopulation,
                "World", 6078749450L, 1429559884L, 23.52,
                4649189566L, 76.48);
        assertTrue(isValid, "Population report for World should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 27: Continent total population
    @Test
    void testReq27_ContinentTotal() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getContinentTotalPopulation,
                "Europe", 730074600L, 241942813L, 33.14,
                488131787L, 66.86);
        assertTrue(isValid, "Population report for Europe should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 28: Region total population
    @Test
    void testReq28_RegionTotal() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getRegionTotalPopulation,
                "Western Europe", 183247600L, 45683298L, 24.93,
                137564302L, 75.07);
        assertTrue(isValid, "Population report for Western Europe should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 29: Country total population
    @Test
    void testReq29_CountryTotal() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getCountryTotalPopulation,
                "Thailand", 61399000L, 7953161L, 12.95,
                53445839L, 87.05);
        assertTrue(isValid, "Population report for Thailand should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 30: District total population
    @Test
    void testReq30_DistrictTotal() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getDistrictTotalPopulation,
                "Mandalay", 1118600L, 1118600L, 100.0,
                0L, 0.0);
        assertTrue(isValid, "Population report for Mandalay should contain exact matching population, city, and non-city breakdown values");
    }

    // Req 31: City total population
    @Test
    void testReq31_CityTotal() throws SQLException {
        boolean isValid = runSuccessTest(populationRepository::getCityTotalPopulation,
                "Mandalay", 885300L, 885300L, 100.0,
                0L, 0.0);
        assertTrue(isValid, "Population report for Mandalay should contain exact matching population, city, and non-city breakdown values");
    }

    // Empty result test
    @Test
    void testPopulationRepository_EmptyResult() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);

        List<Population> populations =
                populationRepository.getContinentPopulationReport();

        assertTrue(populations != null && populations.isEmpty(), "Populations list should not be null and should be empty when result set is empty");
    }

    // SQL exception handling test
    @Test
    void testPopulationRepository_SQLExceptionHandling() throws SQLException {
        when(mockConnection.createStatement())
                .thenThrow(new SQLException("Database offline"));

        List<Population> populations =
                populationRepository.getContinentPopulationReport();

        assertTrue(populations != null && populations.isEmpty(), "Populations list should not be null and should be empty when database exception occurs");
    }
}