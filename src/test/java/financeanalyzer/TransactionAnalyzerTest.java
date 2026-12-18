package financeanalyzer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class TransactionAnalyzerTest {

    @Test
    void testCalculateTotalBalance() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-01-2023", 100.0, "Дохід"),
                new Transaction("02-01-2023", -50.0, "Витрата"),
                new Transaction("03-01-2023", 150.0, "Дохід"));

        double result = new TransactionAnalyzer(transactions).calculateTotalBalance();

        Assertions.assertEquals(200.0, result, 0.001, "Розрахунок загального балансу неправильний");
    }

    @Test
    void testCountTransactionsByMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("01-02-2023", 50.0, "Дохід"),
                new Transaction("15-02-2023", -20.0, "Витрата"),
                new Transaction("05-03-2023", 100.0, "Дохід"));
        TransactionAnalyzer analyzer = new TransactionAnalyzer(transactions);

        Assertions.assertEquals(2, analyzer.countTransactionsByMonth("02-2023"), "Кількість за лютий неправильна");
        Assertions.assertEquals(1, analyzer.countTransactionsByMonth("03-2023"), "Кількість за березень неправильна");
    }

    @Test
    void testFindTopExpenses() {
        List<Transaction> transactions = new ArrayList<>();
        // 12 витрат: -100, -200, ..., -1200 та один дохід
        for (int i = 1; i <= 12; i++) {
            transactions.add(new Transaction("01-01-2024", -100.0 * i, "Витрата " + i));
        }
        transactions.add(new Transaction("02-01-2024", 5000.0, "Зарплата"));

        List<Transaction> top = new TransactionAnalyzer(transactions).findTopExpenses();

        Assertions.assertEquals(10, top.size(), "Має бути рівно 10 витрат");
        Assertions.assertEquals(-1200.0, top.get(0).getAmount(), 0.001, "Перша - найбільша витрата");
        Assertions.assertEquals(-300.0, top.get(9).getAmount(), 0.001, "Остання - десята за розміром");
        Assertions.assertTrue(top.stream().allMatch(t -> t.getAmount() < 0), "Доходів у списку бути не повинно");
    }

    @Test
    void testLargestAndSmallestExpenseInPeriod() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -500.0, "Сільпо"),
                new Transaction("10-12-2023", -50.0, "Кава"),
                new Transaction("15-12-2023", -2000.0, "Оренда"),
                new Transaction("05-01-2024", -9000.0, "Поза періодом"));
        TransactionAnalyzer analyzer = new TransactionAnalyzer(transactions);
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        Optional<Transaction> largest = analyzer.findLargestExpense(from, to);
        Optional<Transaction> smallest = analyzer.findSmallestExpense(from, to);

        Assertions.assertEquals("Оренда", largest.orElseThrow().getDescription());
        Assertions.assertEquals("Кава", smallest.orElseThrow().getDescription());
        Assertions.assertTrue(analyzer.findLargestExpense(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31)).isEmpty());
    }

    @Test
    void testExpensesByCategoryAndMonth() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction("05-12-2023", -500.0, "Сільпо"),
                new Transaction("10-12-2023", -300.0, "Сільпо"),
                new Transaction("12-12-2023", 8000.0, "Зарплата"),
                new Transaction("05-01-2024", -100.0, "Кава"));
        TransactionAnalyzer analyzer = new TransactionAnalyzer(transactions);

        Map<String, Double> byCategory = analyzer.calculateExpensesByCategory();
        Map<String, Double> byMonth = analyzer.calculateExpensesByMonth();

        Assertions.assertEquals(800.0, byCategory.get("Сільпо"), 0.001);
        Assertions.assertFalse(byCategory.containsKey("Зарплата"), "Доходи не рахуються як витрати");
        Assertions.assertEquals("Сільпо", byCategory.keySet().iterator().next(), "Спершу найбільша категорія");
        Assertions.assertEquals(800.0, byMonth.get("12-2023"), 0.001);
        Assertions.assertEquals(100.0, byMonth.get("01-2024"), 0.001);
    }
}
