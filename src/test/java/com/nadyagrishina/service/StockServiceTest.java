package com.nadyagrishina.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StockServiceTest {
    @Test
    void onlyOrdersMissingUnits() {
        assertEquals(1, StockService.shortage(5, 4));
        assertEquals(0, StockService.shortage(5, 5));
        assertEquals(0, StockService.shortage(5, 6));
    }
}
