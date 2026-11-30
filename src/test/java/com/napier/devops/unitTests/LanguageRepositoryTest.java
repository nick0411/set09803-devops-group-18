package com.napier.devops.unitTests;

import com.napier.devops.model.Language;
import com.napier.devops.repository.LanguageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class LanguageRepositoryTest {

    private Connection mockConnection;
    private Statement mockStatement;
    private ResultSet mockResultSet;
    private LanguageRepository languageRepository;

    @BeforeEach
    void setUp() throws SQLException {
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        // Hook up the mock chain: Connection -> Statement -> ResultSet
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        languageRepository = new LanguageRepository(mockConnection);
    }

    @Test
    void testGetGlobalLanguageReport_Success() throws SQLException {
        // Arrange: Simulate rows returned from the database for the requested languages
        when(mockResultSet.next()).thenReturn(true, true, false); // 2 rows then stop

        // First row: English
        when(mockResultSet.getString("Language")).thenReturn("English");
        when(mockResultSet.getLong("TotalSpeakers")).thenReturn(1500000000L);
        when(mockResultSet.getDouble("WorldPercentage")).thenReturn(25.50);

        // Act
        List<Language> languages = languageRepository.getGlobalLanguageReport();

        // Assert
        boolean isValid = languages != null
                && languages.size() == 2
                && "English".equals(languages.get(0).getName())
                && languages.get(0).getTotalSpeakers() == 1500000000L
                && languages.get(0).getWorldPercentage() == 25.50;

        assertTrue(isValid, "Languages list should contain English with correct speakers count and world percentage in size 2 list");
    }

    @Test
    void testGetGlobalLanguageReport_EmptyResult() throws SQLException {
        // Arrange: Simulate empty result set
        when(mockResultSet.next()).thenReturn(false);

        // Act
        List<Language> languages = languageRepository.getGlobalLanguageReport();

        // Assert
        assertTrue(languages != null && languages.isEmpty(), "Languages list should not be null and should be empty when result set is empty");
    }

    @Test
    void testGetGlobalLanguageReport_SQLExceptionHandling() throws SQLException {
        // Arrange: Simulate a database error when creating the statement
        when(mockConnection.createStatement()).thenThrow(new SQLException("Database offline"));

        // Act
        List<Language> languages = languageRepository.getGlobalLanguageReport();

        // Assert: Should safely catch exception and return an empty list rather than crashing
        assertTrue(languages != null && languages.isEmpty(), "Languages list should not be null and should be empty when database exception occurs");
    }
}