"""
Лабораторная работа №5 (Python), вариант 2.

Задание: создать программу, которая запрашивает у пользователя несколько чисел,
записывает их в текстовый файл, а затем считывает и выводит обратно.
"""

FILENAME = "numbers.txt"


def read_numbers():
    """Запрашивает у пользователя несколько чисел (через пробел или запятую)."""
    print("Введите несколько чисел через пробел (например: 5 12.5 7 3):")
    while True:
        try:
            raw = input("> ").strip()
        except EOFError:  # конец ввода (например, при подаче данных через pipe)
            print()
            return []
        if not raw:
            print("Вы ничего не ввели. Попробуйте ещё раз:")
            continue
        parts = raw.replace(",", " ").split()
        numbers = []
        all_ok = True
        for part in parts:
            try:
                numbers.append(float(part))
            except ValueError:
                print(f"Ошибка: '{part}' — не число!")
                all_ok = False
        if all_ok:
            return numbers


def write_numbers(filename, numbers):
    """Записывает числа в текстовый файл, по одному числу на строку."""
    try:
        with open(filename, "w", encoding="utf-8") as f:
            for n in numbers:
                f.write(f"{n}\n")
        print(f"Числа успешно записаны в файл '{filename}'.")
    except OSError as e:
        print(f"Ошибка записи в файл: {e}")


def read_numbers_from_file(filename):
    """Читает числа из текстового файла и возвращает их списком."""
    try:
        with open(filename, "r", encoding="utf-8") as f:
            return [float(line.strip()) for line in f if line.strip()]
    except FileNotFoundError:
        print(f"Ошибка: файл '{filename}' не найден!")
    except ValueError:
        print("Ошибка: в файле обнаружена некорректная строка (не число).")
    except OSError as e:
        print(f"Ошибка чтения файла: {e}")
    return []


def main():
    numbers = read_numbers()
    if not numbers:
        print("Числа не были введены — завершение работы.")
        return
    print(f"Введено чисел: {len(numbers)}")

    write_numbers(FILENAME, numbers)

    loaded = read_numbers_from_file(FILENAME)
    print("Числа, прочитанные из файла обратно:")
    for n in loaded:
        print(n)


if __name__ == "__main__":
    main()
