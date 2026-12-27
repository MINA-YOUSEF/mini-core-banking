package com.minibank.service;

import com.minibank.model.Transaction;
import com.minibank.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExportServiceTest {

    @TempDir Path folder;

    @Test
    void writesHeaderAndEscapedRow() throws IOException {
        Path file = folder.resolve("out.csv");
        Transaction deposit = new Transaction(1, null, 2L, new BigDecimal("10.50"),
                TransactionType.DEPOSIT, OffsetDateTime.parse("2026-01-01T10:00:00Z"), "=cmd, \"x\"");

        new CsvExportService().write(List.of(deposit), file);

        List<String> lines = Files.readAllLines(file);
        assertEquals(2, lines.size());
        assertTrue(lines.get(1).startsWith("1,DEPOSIT,,2,10.50,"));
        assertTrue(lines.get(1).endsWith("\"'=cmd, \"\"x\"\"\""));
    }
}
