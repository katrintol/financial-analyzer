package financeanalyzer;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Перетворює рядки CSV (дата,сума,опис) на об'єкти Transaction.
 * Звідки беруться рядки - визначає DataSource.
 */
@RequiredArgsConstructor
public class TransactionCSVReader {
    private final DataSource source;

    public List<Transaction> readTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        try {
            for (String line : source.readLines()) {
                String clean = line.replace("\uFEFF", "").trim(); // прибираємо BOM та пробіли
                if (clean.isEmpty()) {
                    continue;
                }
                String[] values = clean.split(",", 3); // опис може містити коми
                if (values.length < 3) {
                    System.err.println("Пропущено некоректний рядок: " + line);
                    continue;
                }
                try {
                    transactions.add(new Transaction(
                            values[0].trim(),
                            Double.parseDouble(values[1].trim()),
                            values[2].trim()));
                } catch (NumberFormatException e) {
                    System.err.println("Пропущено рядок (некоректна сума): " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Помилка читання даних: " + e.getMessage());
        }
        return transactions;
    }
}
