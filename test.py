from pathlib import Path
import subprocess

root = Path(__file__).parent
import shutil
java = shutil.which("java")
app = [java, "-cp", "build", "uis.ConsoleApp"]

def run(*arguments, input_text=None):
    return subprocess.run(app + list(arguments), cwd=root, input=input_text, text=True,
                          encoding="utf-8", capture_output=True, check=True).stdout

def expect(text, *needles):
    for needle in needles:
        assert needle in text, needle

def reject(text, *needles):
    for needle in needles:
        assert needle not in text, needle

def check(label, output, required=(), forbidden=()):
    expect(output, *required)
    reject(output, *forbidden)
    print("PASS  " + label)

demo = run("demo.txt")
check("UC-01: регистрация трёх типов сотрудников", demo,
      ("AdministrativeEmployee | A01", "ResearchEmployee | R01", "Lecturer | L01"))
check("UC-02 / UC-03: факультет с двумя кафедрами", demo,
      ("ИС (Университетская пл., 1), ПМ (Университетская пл., 1)",))
check("UC-04: действующий декан", demo, ("ФКН | декан Ирина Волкова",))
check("UC-05: прикрепление к двум кафедрам", demo,
      ("Анализ данных | ИС (Университетская пл., 1), ПМ (Университетская пл., 1)",))
check("UC-06 / UC-07: даты проекта и часы двух участников", demo,
      ("Графы | 2026-09-01 — 2027-06-30 | R01 (24 ч), L01 (12 ч)",),
      ("R01 (40 ч)", "L01 (0 ч)", "A01 (12 ч)"))
check("UC-08 / UC-09: курс, часы в неделю и сводка", demo,
      ("101 | UML-моделирование | 4 ч/нед. | L01", "сотрудников: 3"),
      ("101 | Теория графов |", "102 | Анализ данных |"))
check("Ошибочные ветви проекта и курса", demo, (
      "Часы участия должны быть больше нуля.", "Участие уже зарегистрировано.",
      "Нужен научный сотрудник или преподаватель.", "Проект не найден:",
      "Курс с таким номером уже существует.", "Вести курс может преподаватель."))

invalid = run(input_text="""admin|A|Иван|ivan@example.org
admin|A|Дубль|duplicate@example.org
faculty|Ф|A
institute|Ф|К|Адрес
researcher|R|Павел|research@example.org|УМЛ|Ф|Несуществующая
project|Неверный порядок|2027-01-01|2026-01-01
project|Неверная дата|2027-02-29|2027-03-01
dean|Ф|B
participate|A|Графы|много
participate|A|Графы
overview
exit
""")
check("Интерактивный ввод и сохранность данных при ошибке", invalid, (
      "Социальный код уже зарегистрирован.", "Кафедра не найдена:", "Дата окончания предшествует дате начала.",
      "введите существующую дату", "Сотрудник не найден: B", "введите целое число",
      "Ожидается аргументов: 3", "сотрудников: 1", "Ф | декан Иван", "Работа завершена."),
      ("AdministrativeEmployee | A | Дубль", "ResearchEmployee | R", "Неверная дата |", "Неверный порядок |"))
(root / "demo-output.txt").write_text(demo, encoding="utf-8")


check("Карточка и кафедра", demo, ("> card|R01\nR01 | Павел Орлов", "> department|ФКН|ПМ\nФКН / ПМ (Университетская пл., 1)\nR01 | Павел Орлов\nL01 | Ирина Волкова"))
check("Перенос нагрузки",demo,("Ирина Волкова | 4 ч/нед.","Ирина Волкова | 0 ч/нед.","Олег Серов | 4 ч/нед."))
check("Реестр после завершения",demo.split("> registry")[-1],("L01 (12 ч) | Завершён","4 ч/нед. | L02"))
edge=run(input_text=Path(root/"demo.txt").read_text(encoding="utf8").split("exit")[0]+"""status|Графы|start
participate|L02|Графы|5
reassign|101|A01
load|L02
load|A01
registry
exit
""")
check("Запрет повторного запуска и смены на администратора",edge,("Недопустимый переход: Завершён / start","Проект завершён.","Нагрузка доступна только для преподавателя.","> load|L02\nОлег Серов | 4 ч/нед."),("L02 (5 ч)",))

