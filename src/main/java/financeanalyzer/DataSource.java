package financeanalyzer;

import java.io.IOException;
import java.util.List;

/**
 * Задача 1.2*: джерело даних. Повертає "сирі" рядки незалежно від того,
 * звідки вони взялись (URL, файл, пам'ять...).
 */
@FunctionalInterface
public interface DataSource {
    List<String> readLines() throws IOException;
}
