package com.napier.devops.unitTests;

import com.napier.devops.model.Language;
import com.napier.devops.reportformat.LanguageReport;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LanguageReportTest {

    @Test
    void testPrintLanguageReport() {
        List<Language> languages = List.of(
                new Language("English", 1500000000L, 25.50),
                new Language("Chinese", 1200000000L, 20.25)
        );

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true,
                    StandardCharsets.UTF_8));

            LanguageReport.print(languages);

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        boolean isValidReport = result.contains("Language")
                && result.contains("Total Speakers")
                && result.contains("World %")
                && result.contains("English")
                && result.contains("Chinese")
                && result.contains("1,500,000,000")
                && result.contains("1,200,000,000")
                && result.contains("25.50")
                && result.contains("20.25");

        assertTrue(isValidReport, "Language report output should contain all required headers, data rows for English and Chinese, formatted speaker counts, and world percentages");
    }

    @Test
    void testPrintEmptyLanguageReport() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true,
                    StandardCharsets.UTF_8));

            LanguageReport.print(List.of());

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("No language data available"), "Empty report output should display fallback warning message");
    }
}