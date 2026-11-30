package com.napier.devops.unitTests;

import com.napier.devops.model.CapitalCity;
import com.napier.devops.reportformat.CapitalCityReport;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CapitalCityReportTest {

    @Test
    void testPrintCapitalCityReport() {
        List<CapitalCity> capitals = List.of(
                new CapitalCity("Managua", "Nicaragua", 1064326L),
                new CapitalCity("Belmopan", "Belize", 22956L)
        );

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            CapitalCityReport.print(capitals);
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        boolean isValidReport = result.contains("Name")
                && result.contains("Country")
                && result.contains("Population")
                && result.contains("Managua")
                && result.contains("Nicaragua")
                && result.contains("1,064,326")
                && result.contains("Belmopan")
                && result.contains("Belize")
                && result.contains("22,956")
                && result.contains("Total Number of Capital Cities: 2");

        assertTrue(isValidReport, "Capital city report output should contain all required headers, data rows for Managua and Belmopan, formatted populations, and correct total count");
    }

    @Test
    void testPrintEmptyCapitalCityReport() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            CapitalCityReport.print(List.of());
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("No capital city data available or database connection failed."), "Empty report output should display fallback warning message");
    }
}