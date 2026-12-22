# Университетская информационная система

Лабораторная работа № 10 по ПИАПС. Приложение ведёт реестры сотрудников, факультетов, кафедр, проектов и курсов. Данные хранятся в памяти до выхода из программы.

## Запуск

Установите JDK 17 или новее и Python 3.10 или новее. Команды java, javac и javap должны быть доступны в PATH. В Windows откройте PowerShell в корне проекта.

~~~powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
python test.py
~~~

В Linux и macOS выполните следующие команды.

~~~sh
python3 generate.py
mkdir -p build
javac --release 17 -encoding UTF-8 -parameters -d build src/uis/*.java
java -cp build uis.ConsoleApp demo.txt
python3 reverse.py
python3 test.py
~~~

Для ручной работы запустите `java -cp build uis.ConsoleApp`. Введите `help` для просмотра форматов команд. Завершите сеанс командой `exit`.

## Пример работы

~~~text
admin|A01|Анна Белова|anna@example.org
faculty|ФКН|A01
institute|ФКН|ИС|Университетская пл., 1
lecturer|L01|Ирина Волкова|irina@example.org|Моделирование|ФКН|ИС
course|101|UML-моделирование|4|L01
load|L01
~~~

Последняя команда выводит `Ирина Волкова | 4 ч/нед.`. В [полном сценарии](demo.txt) курс переходит к другому преподавателю. У первого нагрузка падает до нуля. Ошибочные команды в этом файле проверяют отказы, включая повторную запись участия.

## Диаграммы

[Отчёт](Lab10-Report.pdf) · [Скачать полный проект](Lab10-University.zip) · [Все диаграммы для просмотра в браузере](University-UML.html)

[Шесть редактируемых схем](Lab10-UML.drawio) открываются в diagrams.net. У каждой схемы своя вкладка.

Ниже приведены изображения всех схем. Нажмите на изображение, чтобы открыть полноразмерную PNG-версию.

### Диаграмма прецедентов

[![Диаграмма прецедентов](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/use-cases.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/use-cases.png)

[Векторная версия SVG](docs/diagrams/use-cases.svg)

### Диаграмма классов

[![Диаграмма классов](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/classes.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/classes.png)

[Векторная версия SVG](docs/diagrams/classes.svg)

### Диаграмма последовательности (UC-07)

[![Диаграмма последовательности (UC-07)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/sequence.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/sequence.png)

[Векторная версия SVG](docs/diagrams/sequence.svg)

### Диаграмма активностей (UC-07)

[![Диаграмма активностей (UC-07)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/activity.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/activity.png)

[Векторная версия SVG](docs/diagrams/activity.svg)

### Диаграмма состояний проекта (UC-10)

[![Диаграмма состояний проекта (UC-10)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/state.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/state.png)

[Векторная версия SVG](docs/diagrams/state.svg)

### Диаграмма классов по байткоду Java

[![Диаграмма классов по байткоду Java](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/reverse-classes.png)](https://github.com/orlij11/uml-lab10-university/raw/daa8fd4644d7598d8f0d14348f0ff53516cbcfb8/docs/diagrams/reverse-classes.png)

[Векторная версия SVG](docs/diagrams/reverse-classes.svg)


## Прецеденты

Административный сотрудник вводит команды. Преподаватель и научный сотрудник выступают объектами учёта. Декан назначается из реестра сотрудников. При создании факультета указывается первый декан, затем его можно заменить.

| Код | Действие | Команда | Метод University |
|---|---|---|---|
| UC-01 | Зарегистрировать сотрудника | `admin, researcher, lecturer` | `addAdmin, addResearcher, addLecturer` |
| UC-02 | Создать факультет | `faculty` | `addFaculty` |
| UC-03 | Добавить кафедру | `institute` | `addInstitute` |
| UC-04 | Назначить нового декана | `dean` | `assignDean` |
| UC-05 | Прикрепить сотрудника к кафедре | `attach` | `attachResearcher` |
| UC-06 | Зарегистрировать научный проект | `project` | `addProject` |
| UC-07 | Оформить участие в проекте | `participate` | `assignToProject` |
| UC-08 | Зарегистрировать учебный курс | `course` | `addCourse` |
| UC-09 | Получить сводку по университету | `overview` | `overview` |
| UC-10 | Изменить состояние проекта | `status` | `changeStatus` |
| UC-11 | Открыть карточку сотрудника | `card` | `staffCard` |
| UC-12 | Посмотреть состав кафедры | `department` | `department` |
| UC-13 | Рассчитать недельную нагрузку | `load` | `weeklyLoad` |
| UC-14 | Сменить преподавателя курса | `reassign` | `reassign` |
| UC-15 | Посмотреть проекты и курсы | `registry` | `registry` |

Для UC-07 команда `participate|R01|Графы|24` связывает научного сотрудника с проектом через ProjectParticipation. Часы должны быть положительными. Повторное участие и запись в завершённый проект запрещены.

Для UC-10 команда `status|Графы|start` запускает проект. Работающий проект можно приостановить (`pause`) или завершить (`finish`). После паузы доступно возобновление (`resume`). Даты задают плановый период, состояние меняется вручную.

## Как проверить модель

Изменения классов вносите в [model.json](model.json). Скрипт generate.py перезаписывает Java-файлы при сборке. После компиляции reverse.py вызывает javap, сравнивает поля, сигнатуры и наследование с моделью, затем создаёт [диаграмму PlantUML](docs/diagrams/reverse-classes.puml) в build. Типы связей и кратности берутся из модели после сверки полей.

[Журнал сборки](verification-log.txt) · [Вывод программы](demo-output.txt) · [Результаты тестов](checked-scenarios.txt)
