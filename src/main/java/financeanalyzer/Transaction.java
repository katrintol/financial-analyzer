package financeanalyzer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/** Одна банківська транзакція. Конструктор, гетери та сетери генерує Lombok. */
@Getter
@Setter
@AllArgsConstructor
public class Transaction {
    private String date;         // формат dd-MM-yyyy
    private double amount;       // додатна - дохід, від'ємна - витрата
    private String description;  // категорія / опис

    @Override
    public String toString() {
        return "Transaction{" +
                "date='" + date + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                '}';
    }
}
