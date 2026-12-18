package financeanalyzer;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String url = "https://informer.com.ua/dut/java/pr2.csv";

        // Джерело даних можна легко замінити, наприклад: new FileDataSource("pr2.csv")
        TransactionCSVReader csvReader = new TransactionCSVReader(new UrlDataSource(url));
        List<Transaction> transactions = csvReader.readTransactions();

        TransactionAnalyzer analyzer = new TransactionAnalyzer(transactions);
        TransactionReportGenerator report = new TransactionReportGenerator();

        // Прочитані дані
        transactions.forEach(System.out::println);
        System.out.println();

        // Баланс і кількість транзакцій за місяць
        report.printBalanceReport(analyzer.calculateTotalBalance());
        String monthYear = "01-2024";
        report.printTransactionsCountByMonth(monthYear, analyzer.countTransactionsByMonth(monthYear));

        // 10 найбільших витрат
        report.printTopExpensesReport(analyzer.findTopExpenses());

        // Найбільша і найменша витрата за період
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        System.out.println();
        report.printExpenseExtremesReport("01-12-2023 - 31-12-2023",
                analyzer.findLargestExpense(from, to),
                analyzer.findSmallestExpense(from, to));

        // Текстові діаграми: 1 символ '*' = 1000 грн
        report.printChart("Витрати по категоріях", analyzer.calculateExpensesByCategory(), 1000);
        report.printChart("Витрати по місяцях", analyzer.calculateExpensesByMonth(), 1000);
    }
}
