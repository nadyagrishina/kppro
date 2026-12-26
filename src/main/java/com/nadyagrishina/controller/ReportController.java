package com.nadyagrishina.controller;

import com.nadyagrishina.dto.RevenueDto;
import com.nadyagrishina.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

@Controller
public class ReportController {
    private final SalesService sales;

    public ReportController(SalesService sales) {
        this.sales = sales;
    }

    private static final ZoneId PRAGUE = ZoneId.of("Europe/Prague");
    private static final Locale CZECH = Locale.forLanguageTag("cs-CZ");

    @GetMapping("/report")
    public String report(@RequestParam(required = false) Integer year,
                         @RequestParam(required = false) Integer month, Model model) {
        var now = YearMonth.now(PRAGUE);
        var selected = YearMonth.of(year == null ? now.getYear() : year,
                month == null ? now.getMonthValue() : month);
        var rows = sales.report(selected);
        model.addAttribute("year", selected.getYear());
        model.addAttribute("month", selected.getMonthValue());
        model.addAttribute("months", Arrays.stream(Month.values())
                .map(m -> m.getDisplayName(TextStyle.FULL_STANDALONE, CZECH)).toList());
        model.addAttribute("revenues", rows);
        model.addAttribute("turnover", rows.stream().map(RevenueDto::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        return "report";
    }
}
