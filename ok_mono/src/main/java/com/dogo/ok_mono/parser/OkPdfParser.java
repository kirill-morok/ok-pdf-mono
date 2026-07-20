package com.dogo.ok_mono.parser;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OkPdfParser {

    private static final Pattern FORM_TYPE = Pattern.compile("Форма\\s+(ОК-[57])");

    private static final Pattern FULL_NAME = Pattern.compile(
            "Прізвище,\\s*ім['’]я,\\s*по\\s*батькові:\\s*(.+)");

    private static final Pattern YEAR = Pattern.compile("Звітний рік:\\s*(\\d{4})");

    // Trailing "грн." is required so we don't misread numbers inside monthly cells.
    // The "для пенсії" variant has "рік для пенсії:" (word between "рік" and ":"),
    // so this pattern anchored on "рік:" ignores it.
    private static final Pattern YEAR_TOTAL = Pattern.compile(
            "Усього за рік:\\s*([\\d]+(?:\\.[\\d]+)?)\\s*грн");

    public ParsedOk parse(InputStream pdf) throws IOException {
        try (PDDocument doc = Loader.loadPDF(pdf.readAllBytes())) {
            String text = new PDFTextStripper().getText(doc);
            return parseText(text);
        }
    }

    ParsedOk parseText(String text) {
        String formType = extractFormType(text);
        String fullName = extractFullName(text);
        List<YearTotal> totals = extractYearTotals(text);
        BigDecimal sum = totals.stream()
                .map(YearTotal::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ParsedOk(formType, fullName, totals, sum);
    }

    private String extractFormType(String text) {
        Matcher m = FORM_TYPE.matcher(text);
        if (!m.find()) {
            throw new IllegalArgumentException("Не вдалося визначити тип форми (ОК-5/ОК-7)");
        }
        return m.group(1);
    }

    private String extractFullName(String text) {
        Matcher m = FULL_NAME.matcher(text);
        if (!m.find()) {
            throw new IllegalArgumentException("Не вдалося знайти ПІБ у документі");
        }
        return m.group(1).trim();
    }

    private List<YearTotal> extractYearTotals(String text) {
        List<Integer> years = new ArrayList<>();
        Matcher ym = YEAR.matcher(text);
        while (ym.find()) {
            years.add(Integer.parseInt(ym.group(1)));
        }

        List<BigDecimal> amounts = new ArrayList<>();
        Matcher tm = YEAR_TOTAL.matcher(text);
        while (tm.find()) {
            amounts.add(new BigDecimal(tm.group(1)));
        }

        if (years.size() != amounts.size()) {
            throw new IllegalStateException(
                    "Кількість років (" + years.size() + ") не збігається з кількістю сум ("
                            + amounts.size() + "). Можливо, змінилась структура PDF.");
        }

        List<YearTotal> result = new ArrayList<>(years.size());
        for (int i = 0; i < years.size(); i++) {
            result.add(new YearTotal(years.get(i), amounts.get(i)));
        }
        return result;
    }
}