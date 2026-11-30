package com.napier.devops.unitTests;

import com.napier.devops.model.City;
import com.napier.devops.reportformat.CityReport;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CityReportTest {

    @Test
    void testPrintCityReport() {
        List<City> cities = List.of(
                new City("Yangon", "Myanmar", "Rangoon [Yangon]",
                        3361700),
                new City("Mandalay", "Myanmar", "Mandalay",
                        885300)
        );

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true,
                    StandardCharsets.UTF_8));

            CityReport.print(cities);

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        boolean isValidReport = result.contains("Name")
                && result.contains("Country")
                && result.contains("District")
                && result.contains("Population")
                && result.contains("Yangon")
                && result.contains("Mandalay")
                && result.contains("3,361,700")
                && result.contains("885,300");

        assertTrue(isValidReport, "City report output should contain all required headers, data rows for Yangon and Mandalay, and formatted populations");
    }

    @Test
    void testPrintEmptyCityReport() {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true,
                    StandardCharsets.UTF_8));

            CityReport.print(List.of());

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("No city data available or database connection failed."), "Empty report output should display fallback warning message");
    }
}