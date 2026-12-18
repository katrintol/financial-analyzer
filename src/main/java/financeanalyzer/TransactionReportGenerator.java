package financeanalyzer;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Виведення звітів. */
public class TransactionReportGenerator {

    public void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + totalBalance);
    }

    public void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println("10 найбільших витрат:");
        for (Transaction expense : topExpenses) {
            System.out.println(expense.getDescription() + ": " + expense.getAmount());
        }
    }

    public void printExpenseExtremesReport(String period, Optional<Transaction> largest,
                                           Optional<Transaction> smallest) {
        System.out.println("Витрати за період " + period + ":");
        System.out.println("  Найбільша: " + largest.map(this::describe).orElse("немає витрат"));
        System.out.println("  Найменша:  " + smallest.map(this::describe).orElse("немає витрат"));
    }

    private String describe(Transaction t) {
        return t.getDescription() + " (" + t.getDate() + "): " + t.getAmount();
    }

    /** Текстова діаграма: один символ '*' відповідає unit гривень. */
    public void printChart(String title, Map<String, Double> data, double unit) {
        System.out.println();
        System.out.println(title + " (1 * = " + (int) unit + " грн)");
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int stars = (int) Math.round(entry.getValue() / unit);
            System.out.println(String.format(Locale.US, "%-22s %10.2f %s",
                    entry.getKey(), entry.getValue(), "*".repeat(stars)));
        }
    }
}
