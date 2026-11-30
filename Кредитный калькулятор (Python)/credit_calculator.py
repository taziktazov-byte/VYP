#!/usr/bin/env python3
"""
Консольный кредитный калькулятор.

Можно задать:
  - сумму кредита,
  - годовую процентную ставку,
  - срок кредита в месяцах,
  - вид кредита (аннуитетный / дифференцированный / с единовременным погашением).

Программа считает ежемесячные платежи, общую сумму выплат и переплату
и может показать график платежей.
"""

LOAN_TYPES = {
    "1": ("Аннуитетный кредит", "аннуитетный"),
    "2": ("Дифференцированный кредит", "дифференцированный"),
    "3": ("Кредит с единовременным погашением", "единовременный"),
}


def input_float(prompt, min_value=0.0):
    """Запрашивает число с обработкой ошибок."""
    while True:
        try:
            raw = input(prompt).strip().replace(",", ".")
        except EOFError:
            print("\nВвод завершён (EOF) — выход из программы.")
            raise SystemExit(0)
        try:
            value = float(raw)
        except ValueError:
            print("Ошибка: введите число (например, 100000 или 12.5).")
            continue
        if value <= min_value:
            print(f"Ошибка: значение должно быть больше {min_value}.")
            continue
        return value


def input_int(prompt, min_value=1):
    """Запрашивает целое число с обработкой ошибок."""
    while True:
        raw = input(prompt).strip()
        try:
            value = int(raw)
        except ValueError:
            print("Ошибка: введите целое число.")
            continue
        if value < min_value:
            print(f"Ошибка: значение должно быть не меньше {min_value}.")
            continue
        return value


def choose_loan_type():
    """Выбор вида кредита из меню."""
    print("\nВиды кредита:")
    for key, (title, _) in LOAN_TYPES.items():
        print(f"  {key}. {title}")
    while True:
        choice = input("Выберите вид кредита (1-3): ").strip()
        if choice in LOAN_TYPES:
            return LOAN_TYPES[choice]
        print("Ошибка: выберите пункт от 1 до 3.")


def annuity_payment(principal, monthly_rate, months):
    """Ежемесячный платёж по аннуитетной схеме."""
    if monthly_rate == 0:
        return principal / months
    return principal * monthly_rate / (1 - (1 + monthly_rate) ** (-months))


def calculate(principal, annual_rate, months, kind):
    """
    Считает график платежей.
    Возвращает список кортежей (месяц, платёж, проценты, основной долг, остаток).
    """
    monthly_rate = annual_rate / 100 / 12
    schedule = []
    remaining = principal

    if kind == "аннуитетный":
        payment = annuity_payment(principal, monthly_rate, months)
        for m in range(1, months + 1):
            interest = remaining * monthly_rate
            principal_part = payment - interest
            remaining -= principal_part
            if remaining < 0:
                remaining = 0
            schedule.append((m, payment, interest, principal_part, remaining))

    elif kind == "дифференцированный":
        principal_part = principal / months
        for m in range(1, months + 1):
            interest = remaining * monthly_rate
            payment = principal_part + interest
            remaining -= principal_part
            if remaining < 0:
                remaining = 0
            schedule.append((m, payment, interest, principal_part, remaining))

    else:  # единовременное погашение: проценты каждый месяц, долг — в конце
        for m in range(1, months + 1):
            interest = remaining * monthly_rate
            principal_part = principal if m == months else 0.0
            payment = interest + principal_part
            remaining -= principal_part
            schedule.append((m, payment, interest, principal_part, remaining))

    return schedule


def print_report(principal, annual_rate, months, kind_title, schedule):
    total_payment = sum(row[1] for row in schedule)
    total_interest = sum(row[2] for row in schedule)

    print("\n" + "=" * 55)
    print("ИТОГИ КРЕДИТНОГО РАСЧЁТА".center(55))
    print("=" * 55)
    print(f"Вид кредита:        {kind_title}")
    print(f"Сумма кредита:      {principal:,.2f} руб.".replace(",", " "))
    print(f"Ставка:             {annual_rate}% годовых")
    print(f"Срок:               {months} мес.")
    print("-" * 55)
    if kind_title.startswith("Аннуитетный"):
        print(f"Ежемесячный платёж: {schedule[0][1]:,.2f} руб. (равными долями)".replace(",", " "))
    elif kind_title.startswith("Дифференцированный"):
        print(f"Первый платёж:      {schedule[0][1]:,.2f} руб.".replace(",", " "))
        print(f"Последний платёж:   {schedule[-1][1]:,.2f} руб. (платёж уменьшается)".replace(",", " "))
    else:
        print(f"Ежемесячно платятся только проценты: {schedule[0][1]:,.2f} руб.".replace(",", " "))
        print(f"В конце срока — вся сумма долга: {principal:,.2f} руб.".replace(",", " "))
    print("-" * 55)
    print(f"Общая сумма выплат: {total_payment:,.2f} руб.".replace(",", " "))
    print(f"В том числе проценты:{total_interest:,.2f} руб.".replace(",", " "))
    print(f"Переплата:          {total_interest:,.2f} руб.".replace(",", " "))
    print("=" * 55)


def print_schedule(schedule, limit=12):
    """Печатает график платежей (первые N + последний)."""
    print(f"\n{'Месяц':>6} {'Платёж':>14} {'Проценты':>14} {'Долг':>14} {'Остаток':>14}")
    print("-" * 66)
    rows = schedule if len(schedule) <= limit else schedule[:limit - 1] + [schedule[-1]]
    for m, payment, interest, principal_part, remaining in rows:
        print(f"{m:>6} {payment:>14,.2f} {interest:>14,.2f} {principal_part:>14,.2f} {remaining:>14,.2f}".replace(",", " "))
    if len(schedule) > limit:
        print(f"... всего платежей: {len(schedule)} (показаны первые {limit - 1} и последний)")


def main():
    print("🏦 КОНСОЛЬНЫЙ КРЕДИТНЫЙ КАЛЬКУЛЯТОР 🏦")
    while True:
        print("\n--- Новый расчёт ---")
        principal = input_float("Введите сумму кредита (руб.): ", min_value=0)
        annual_rate = input_float("Введите годовую процентную ставку (%): ", min_value=0)
        months = input_int("Введите срок кредита (месяцев): ", min_value=1)
        type_title, kind = choose_loan_type()

        schedule = calculate(principal, annual_rate, months, kind)
        print_report(principal, annual_rate, months, type_title, schedule)

        try:
            answer = input("\nПоказать график платежей? (да/нет): ").strip().lower()
        except EOFError:
            break
        if answer in ("да", "д", "yes", "y"):
            print_schedule(schedule)

        try:
            again = input("\nРассчитать ещё один кредит? (да/нет): ").strip().lower()
        except EOFError:
            break
        if again not in ("да", "д", "yes", "y"):
            print("Спасибо за использование калькулятора! 👋")
            break


if __name__ == "__main__":
    main()
