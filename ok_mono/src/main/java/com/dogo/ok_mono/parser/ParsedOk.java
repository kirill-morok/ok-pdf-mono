package com.dogo.ok_mono.parser;

import java.math.BigDecimal;
import java.util.List;

public record ParsedOk(String fullName, List<YearTotal> yearTotals, BigDecimal totalSum) {}