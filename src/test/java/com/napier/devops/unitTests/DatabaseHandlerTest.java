package com.napier.devops.unitTests;

import com.napier.devops.config.DatabaseHandler;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatabaseHandlerTest {

    @Test
    void testGetConnectionInitiallyNull() {
        DatabaseHandler dbHandler = new DatabaseHandler();
        assertNull(dbHandler.getConnection(), "Connection should be null before connecting.");
    }

    @Test
    void testDisconnectWhenConnectionIsNull() {
        DatabaseHandler dbHandler = new DatabaseHandler();
        assertDoesNotThrow(dbHandler::disconnect, "Disconnecting when connection is null should not throw an exception.");
    }

    @Test
    void testConnectFailureAndRetryHandling() {
        DatabaseHandler dbHandler = new DatabaseHandler();
        boolean completedSafely = true;
        try {
            dbHandler.connect("invalid-host-port:9999");
        } catch (Exception e) {
            completedSafely = false;
        }
        assertTrue(completedSafely && dbHandler.getConnection() == null, "Connection attempt to invalid host should complete safely and leave connection as null.");
    }

    @Test
    void testConnectSuccessWithMockedDriverManager() throws SQLException {
        DatabaseHandler dbHandler = new DatabaseHandler();
        Connection mockConnection = mock(Connection.class);

        boolean success;
        try (MockedStatic<DriverManager> mockedDriverManager = Mockito.mockStatic(DriverManager.class)) {
            mockedDriverManager.when(() -> DriverManager.getConnection(anyString(), eq("root"), eq("rootpassword")))
                    .thenReturn(mockConnection);

            dbHandler.connect("localhost:3306");

            boolean isConnected = dbHandler.getConnection() != null && dbHandler.getConnection().equals(mockConnection);

            dbHandler.disconnect();

            success = isConnected;
        } catch (Exception e) {
            success = false;
        }

        assertTrue(success, "Connection should be successfully established, match mock, and disconnect properly.");
    }
}