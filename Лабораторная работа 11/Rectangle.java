/**
 * Лабораторная работа №11 (Java), вариант 2.
 *
 * Задание: создать класс Rectangle с методами для вычисления площади
 * и периметра. Добавить конструктор для инициализации полей.
 */
public class Rectangle {
    // Поля класса (инкапсуляция: доступ только внутри класса)
    private double width;
    private double height;

    // Конструктор для инициализации полей
    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    // Геттеры для доступа к полям
    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    // Метод для вычисления площади прямоугольника
    public double area() {
        return width * height;
    }

    // Метод для вычисления периметра прямоугольника
    public double perimeter() {
        return 2 * (width + height);
    }

    @Override
    public String toString() {
        return "Rectangle{width=" + width + ", height=" + height + "}";
    }

    // Демонстрация работы класса
    public static void main(String[] args) {
        Rectangle rect = new Rectangle(5.0, 3.0);

        System.out.println("Прямоугольник: " + rect);
        System.out.println("Площадь: " + rect.area());
        System.out.println("Периметр: " + rect.perimeter());

        Rectangle rect2 = new Rectangle(10.0, 2.5);
        System.out.println("\nПрямоугольник: " + rect2);
        System.out.println("Площадь: " + rect2.area());
        System.out.println("Периметр: " + rect2.perimeter());
    }
}
