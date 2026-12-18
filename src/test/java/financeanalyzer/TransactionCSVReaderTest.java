package financeanalyzer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

class TransactionCSVReaderTest {

    @Test
    void shouldParseCorrectLines() {
        // DataSource у пам'яті - тест не залежить від мережі (наслідок задачі 1.2)
        DataSource source = () -> List.of(
                "05-12-2023,-7850,Сільпо",
                "10-12-2023,80000,Зарплата",
                "18-12-2023,-600,Кав'ярня");

        List<Transaction> result = new TransactionCSVReader(source).readTransactions();

        Assertions.assertEquals(3, result.size());
        Assertions.assertEquals("05-12-2023", result.get(0).getDate());
        Assertions.assertEquals(-7850.0, result.get(0).getAmount(), 0.001);
        Assertions.assertEquals("Сільпо", result.get(0).getDescription());
        Assertions.assertEquals("Кав'ярня", result.get(2).getDescription());
    }

    @Test
    void shouldSkipBrokenAndEmptyLines() {
        DataSource source = () -> List.of(
                "Дата,Сума,Категорія",       // заголовок: сума не число
                "",
                "10-12-2023,80000,Зарплата",
                "тільки-одне-поле");

        List<Transaction> result = new TransactionCSVReader(source).readTransactions();

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("Зарплата", result.get(0).getDescription());
    }

    @Test
    void shouldReturnEmptyListWhenSourceFails() {
        DataSource source = () -> {
            throw new IOException("Немає доступу");
        };

        Assertions.assertTrue(new TransactionCSVReader(source).readTransactions().isEmpty());
    }
}
