package financeanalyzer;

import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Аналіз списку транзакцій. */
@RequiredArgsConstructor
public class TransactionAnalyzer {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");

    private final List<Transaction> transactions;

    private LocalDate dateOf(Transaction t) {
        return LocalDate.parse(t.getDate(), DATE_FORMAT);
    }

    /** Задача 2: загальний баланс. */
    public double calculateTotalBalance() {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    /** Задача 3: кількість транзакцій за місяць у форматі "MM-yyyy". */
    public int countTransactionsByMonth(String monthYear) {
        YearMonth target = YearMonth.parse(monthYear, MONTH_FORMAT);
        int count = 0;
        for (Transaction transaction : transactions) {
            if (YearMonth.from(dateOf(transaction)).equals(target)) {
                count++;
            }
        }
        return count;
    }

    /** Задача 5: 10 найбільших витрат. */
    public List<Transaction> findTopExpenses() {
        return findTopExpenses(10);
    }

    public List<Transaction> findTopExpenses(int limit) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .sorted(Comparator.comparingDouble(Transaction::getAmount))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Усі витрати за період (межі включно). */
    public List<Transaction> findExpensesBetween(LocalDate from, LocalDate to) {
        return transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .filter(t -> {
                    LocalDate d = dateOf(t);
                    return !d.isBefore(from) && !d.isAfter(to);
                })
                .collect(Collectors.toList());
    }

    /** Найбільша витрата за період. */
    public Optional<Transaction> findLargestExpense(LocalDate from, LocalDate to) {
        return findExpensesBetween(from, to).stream()
                .min(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Найменша витрата за період. */
    public Optional<Transaction> findSmallestExpense(LocalDate from, LocalDate to) {
        return findExpensesBetween(from, to).stream()
                .max(Comparator.comparingDouble(Transaction::getAmount));
    }

    /** Сумарні витрати по категоріях (додатні числа), від більших до менших. */
    public Map<String, Double> calculateExpensesByCategory() {
        Map<String, Double> totals = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.getAmount() < 0) {
                totals.merge(t.getDescription(), -t.getAmount(), Double::sum);
            }
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** Сумарні витрати по місяцях (ключ "MM-yyyy"), у хронологічному порядку. */
    public Map<String, Double> calculateExpensesByMonth() {
        TreeMap<YearMonth, Double> totals = new TreeMap<>();
        for (Transaction t : transactions) {
            if (t.getAmount() < 0) {
                totals.merge(YearMonth.from(dateOf(t)), -t.getAmount(), Double::sum);
            }
        }
        Map<String, Double> result = new LinkedHashMap<>();
        totals.forEach((month, sum) -> result.put(month.format(MONTH_FORMAT), sum));
        return result;
    }
}
