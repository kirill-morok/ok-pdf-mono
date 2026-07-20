package com.dogo.ok_mono.parser;

import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OkPdfParserTest {

    private final OkPdfParser parser = new OkPdfParser();

    @Test
    void parsesOk5Sample() throws Exception {
        ParsedOk result;
        try (InputStream is = getClass().getResourceAsStream("/fixtures/ok5-sample.pdf")) {
            assertNotNull(is, "fixture not found");
            result = parser.parse(is);
        }

        assertEquals("ОК-5", result.formType());
        assertEquals("ТІТОВ КИРИЛО ГЕОРГІЙОВИЧ", result.fullName());

        Map<Integer, BigDecimal> expected = Map.of(
                2018, new BigDecimal("1560.00"),
                2019, new BigDecimal("14200.00"),
                2020, new BigDecimal("27480.00"),
                2021, new BigDecimal("16500.00"),
                2022, new BigDecimal("78600.00"),
                2023, new BigDecimal("80400.00"),
                2024, new BigDecimal("94771.86"),
                2025, new BigDecimal("96000.00"),
                2026, new BigDecimal("51882.00")
        );

        List<YearTotal> actual = result.yearTotals();
        assertEquals(9, actual.size(), "expected 9 year rows");
        for (YearTotal yt : actual) {
            assertEquals(0, expected.get(yt.year()).compareTo(yt.amount()),
                    "mismatch for year " + yt.year());
        }

        assertEquals(0, new BigDecimal("461393.86").compareTo(result.totalSum()));
    }
}