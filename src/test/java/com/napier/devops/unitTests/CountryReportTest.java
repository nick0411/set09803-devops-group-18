package com.napier.devops.unitTests;

import com.napier.devops.model.Country;
import com.napier.devops.reportformat.CountryReport;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CountryReportTest {

    @Test
    void testPrintCountryReport() {
        List<Country> countries = List.of(
                new Country("MMR", "Myanmar", "Asia", "Southeast Asia", 45611000L, "Yangon"),
                new Country("THA", "Thailand", "Asia", "Southeast Asia", 61399000L, "Bangkok")
        );

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            CountryReport.print(countries);
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        boolean isValidReport = result.contains("Code")
                && result.contains("Name")
                && result.contains("Continent")
                && result.contains("Region")
                && result.contains("Population")
                && result.contains("Capital")
                && result.contains("Myanmar")
                && result.contains("Thailand")
                && result.contains("45,611,000")
                && result.contains("61,399,000");

        assertTrue(isValidReport, "Country report output should contain all required headers, data rows for Myanmar and Thailand, and formatted populations");
    }

    @Test
    void testPrintEmptyCountryReport() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            CountryReport.print(List.of());
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("No countries found to display."), "Empty report output should display fallback warning message");
    }
}