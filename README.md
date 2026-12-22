# Университетская информационная система

Нужны JDK 17+ и Python 3.10+. В Windows из корня архива:

~~~powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
~~~

Команды для JDK и Python в Linux или macOS:

~~~sh
python3 generate.py
mkdir -p build
javac --release 17 -encoding UTF-8 -parameters -d build src/uis/*.java
java -cp build uis.ConsoleApp demo.txt
python3 reverse.py
~~~

Для ручного ввода используйте `java -cp build uis.ConsoleApp`. Введите `help`. Поля в строке разделяются знаком `|`. Выход — `exit`.

## Модель и генерация

- `Lab10-UML.drawio` — четыре диаграммы в diagrams.net.
- `model.json` — классы, их поля, операции, связи и тела методов.
- `generate.py` — генерация Java по модели.
- `reverse.py` — извлечение из байткода через javap, сравнение полей и сигнатур с моделью и генерация `build/reverse-classes.puml`. Типы связей и кратности дополняются семантикой из модели, с проверкой полей-ролей по байткоду.
- `demo.txt` — сценарий всех девяти прецедентов, включая проверки дубликата, нулевых часов, роли сотрудника, отсутствующего проекта и занятого номера курса.
