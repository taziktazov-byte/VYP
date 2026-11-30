import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * Лабораторная работа №12 (Java), вариант 2.
 *
 * Задание: создать программу, которая записывает в файл 10 случайных чисел
 * и затем считывает их обратно.
 */
public class RandomNumbersFile {
    private static final String FILENAME = "numbers.txt";
    private static final int COUNT = 10;

    public static void main(String[] args) {
        Random random = new Random();

        // Запись 10 случайных чисел в файл (по одному числу на строку)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILENAME))) {
            for (int i = 0; i < COUNT; i++) {
                int number = random.nextInt(100); // случайное число от 0 до 99
                bw.write(String.valueOf(number));
                bw.newLine();
            }
            System.out.println(COUNT + " случайных чисел записаны в файл " + FILENAME);
        } catch (IOException e) {
            System.out.println("Ошибка записи файла: " + e.getMessage());
            return;
        }

        // Чтение чисел обратно из файла
        try (BufferedReader br = new BufferedReader(new FileReader(FILENAME))) {
            System.out.println("Числа, прочитанные из файла:");
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
                count++;
            }
            System.out.println("Всего прочитано чисел: " + count);
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}
