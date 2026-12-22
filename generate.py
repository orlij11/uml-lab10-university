from pathlib import Path
import json
from textwrap import indent

root = Path(__file__).resolve().parent
classes = json.loads((root / "model.json").read_text(encoding="utf-8"))["classes"]
folder = root / "src" / "uis"
folder.mkdir(parents=True, exist_ok=True)
header = """package uis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

"""
for name, data in classes.items():
    header_parts = [data["flags"], "class", name]
    if data["parent"]:
        header_parts.extend(["extends", data["parent"]])
    declaration = " ".join(filter(None, header_parts))
    fields = "\n".join(f"    {field};" for field in data["fields"])
    operations = "".join(
        "\n    " + signature + " {\n" + indent(body, "        ") + "\n    }\n"
        for signature, body in data["ops"]
    )
    source = header + declaration + " {\n" + fields + "\n" + operations + "}\n"
    (folder / f"{name}.java").write_text(source, encoding="utf-8")
print(f"Generated {len(classes)} Java classes.")
