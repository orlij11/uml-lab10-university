from pathlib import Path
import json
import re
import subprocess

root = Path(__file__).resolve().parent
build = root / "build"
model = json.loads((root / "model.json").read_text(encoding="utf-8"))
names = sorted(file.stem for file in (build / "uis").glob("*.class"))
assert set(names) == set(model["classes"]), "The set of classes differs from the model"
text = subprocess.check_output(
    ["javap", "-p", "-classpath", str(build), *(f"uis.{name}" for name in names)],
    encoding="utf-8",
)
(build / "reverse-javap.txt").write_text(text, encoding="utf-8")

def simplify(value):
    return re.sub(r"\b(?:java\.(?:lang|util|io|time)|uis)\.", "", value)

def compact(value):
    return re.sub(r"\s+", "", simplify(value))

visibility = {"public": "+", "protected": "#", "private": "-"}
member_modifiers = {*visibility, "static", "final", "abstract", "synchronized", "native",
                    "transient", "volatile", "strictfp"}


def member_label(declaration):
    modifiers = []
    while declaration.split(" ", 1)[0] in member_modifiers:
        modifier, declaration = declaration.split(" ", 1)
        modifiers.append(modifier)

    access = next((visibility[m] for m in modifiers if m in visibility), "~")
    decorations = "".join(f"{{{m}}} " for m in ("static", "abstract") if m in modifiers)
    remaining = ["readOnly" if m == "final" and "(" not in declaration else m
                 for m in modifiers if m not in visibility and m not in {"static", "abstract"}]
    constraints = " {" + ", ".join(remaining) + "}" if remaining else ""
    if "(" not in declaration:
        kind, name = declaration.rsplit(None, 1)
        declaration = f"{name} : {kind}"
    return f"{access}{decorations}{declaration}{constraints}"

classes = {}
for raw in text.splitlines():
    line = raw.strip()
    if not line or line.startswith("Compiled from"):
        continue
    if line == "}":
        current = None
    elif line.endswith("{"):
        header = simplify(line[:-1].strip())
        match = re.fullmatch(r"(?:(.+) )?class (\w+)(?: extends (\w+))?", header)
        if not match:
            raise ValueError(f"Unknown class header: {line}")
        flags, name, parent = match.groups()
        current = classes[name] = dict(flags=flags or "", parent=parent or "", fields=[], ops=[])
    elif line.endswith(";") and current is not None:
        symbol = simplify(line[:-1])
        if " lambda$" in symbol:
            continue
        category = "ops" if "(" in symbol else "fields"
        current[category].append(symbol)

def erase_parameter_names(signature):
    head, tail = signature.split("(", 1)
    args, after = tail.split(")", 1)
    parameters = [arg.strip().rsplit(" ", 1)[0] for arg in args.split(",") if arg.strip()]
    return head + "(" + ",".join(parameters) + ")" + after

for name, observed in classes.items():
    expected = model["classes"][name]
    assert observed["parent"] == expected["parent"], name
    assert observed["flags"] == expected["flags"], name
    assert sorted(map(compact, observed["fields"])) == sorted(
        compact(field.split(" = ")[0]) for field in expected["fields"]
    ), (name, observed["fields"])
    assert sorted(map(compact, observed["ops"])) == sorted(
        compact(erase_parameter_names(signature)) for signature, _ in expected["ops"]
    ), (name, observed["ops"])

uml = ["@startuml", 'title Диаграмма классов по байткоду Java',
       "hide circle", "skinparam classAttributeIconSize 0"]
for name, data in classes.items():
    prefix = "abstract " if "abstract" in data["flags"] else ""
    uml.append(f"{prefix}class {name} {{")
    for member in data["fields"] + data["ops"]:
        uml.append("  " + member_label(member))
    uml.append("}")
    if data["parent"]:
        uml.append(f'{data["parent"]} <|-- {name}')
for source, target, role, arrow, left, right in model["links"]:
    assert any(field.endswith(" " + role) and target in re.findall(r"\b\w+\b", field.rsplit(" ", 1)[0])
               for field in classes[source]["fields"]), (source, role)
    uml.append(f'{source} "{left}" {arrow} "{right}" {target} : {role}')
uml.append("@enduml")
(build / "reverse-classes.puml").write_text("\n".join(uml) + "\n", encoding="utf-8")
print(f"Matched {len(classes)} classes, {sum(len(c['fields']) for c in classes.values())} fields, "
      f"{sum(len(c['ops']) for c in classes.values())} methods/constructors "
      f"and {len(model['links'])} association roles.")
