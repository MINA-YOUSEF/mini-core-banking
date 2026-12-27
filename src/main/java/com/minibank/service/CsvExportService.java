package com.minibank.service;

import com.minibank.model.Transaction;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class CsvExportService {

    private static final String[] HEADER =
            {"TransactionId", "Type", "FromAccountId", "ToAccountId", "Amount", "CreatedAt", "Description"};

    public void write(List<Transaction> transactions, Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(String.join(",", HEADER));
            writer.newLine();
            for (Transaction t : transactions) {
                writer.write(String.join(",",
                        String.valueOf(t.transactionId()),
                        t.transactionType().name(),
                        t.fromAccountId() == null ? "" : t.fromAccountId().toString(),
                        t.toAccountId() == null ? "" : t.toAccountId().toString(),
                        t.amount().toPlainString(),
                        t.createdAt().toString(),
                        escape(t.description())));
                writer.newLine();
            }
        }
    }

    private String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        // A leading apostrophe stops spreadsheet programs from running the text as a formula.
        if ("=+-@\t\r".indexOf(value.charAt(0)) >= 0) {
            value = "'" + value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
