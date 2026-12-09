#!/usr/bin/env python3
"""把 Anduin2017/HowToCook 的中餐菜谱解析成 app 用的 dishes.json。

用法：python tools/fetch_dishes.py
输出：app/src/main/assets/dishes.json
"""
from __future__ import annotations

import hashlib
import io
import json
import os
import re
import sys
import tarfile
import urllib.request

REPO_TARBALL = "https://codeload.github.com/Anduin2017/HowToCook/tar.gz/refs/heads/master"
OUT_PATH = os.path.join("app", "src", "main", "assets", "dishes.json")

CATEGORY_LABELS = {
    "meat_dish": "荤菜",
    "vegetable_dish": "素菜",
    "staple": "主食",
    "aquatic": "水产",
    "breakfast": "早餐",
    "drink": "饮品",
    "soup": "汤羹",
    "dessert": "甜点",
    "semi-finished": "半成品",
    "condiment": "调料",
    "template": "模板",
}

BULLET = re.compile(r"^\s*(?:[-*+]|\d+[.)])\s+")


def download() -> bytes:
    req = urllib.request.Request(REPO_TARBALL, headers={"User-Agent": "CookMan-build"})
    with urllib.request.urlopen(req, timeout=120) as resp:
        return resp.read()


def iter_dishes(blob: bytes):
    with tarfile.open(fileobj=io.BytesIO(blob), mode="r:gz") as tar:
        for member in tar.getmembers():
            name = member.name
            if not member.isfile() or not name.endswith(".md"):
                continue
            parts = name.split("/")
            # <repo-root>/dishes/<category>/.../<file>.md
            if len(parts) < 4 or parts[1] != "dishes":
                continue
            category = parts[2]
            if category not in CATEGORY_LABELS or category == "template":
                continue
            raw = tar.extractfile(member)
            if raw is None:
                continue
            yield name, category, raw.read().decode("utf-8", errors="replace")


def strip_bullet(line: str) -> str:
    line = BULLET.sub("", line)
    line = re.sub(r"^\s*>\s*", "", line)
    return line.strip()


def split_sections(text: str):
    """返回 (前言, [(标题, 正文行列表)])"""
    lines = text.replace("\r\n", "\n").split("\n")
    preamble: list[str] = []
    sections: list[tuple[str, list[str]]] = []
    current: list[str] | None = None
    current_title = ""

    for line in lines:
        if line.startswith("## "):
            if current is not None:
                sections.append((current_title, current))
            current_title = line[3:].strip()
            current = []
        elif line.startswith("# "):
            continue  # 主标题单独处理
        elif current is None:
            preamble.append(line)
        else:
            current.append(line)

    if current is not None:
        sections.append((current_title, current))
    return preamble, sections


def bullets(lines: list[str]) -> list[str]:
    out = []
    for line in lines:
        if not line.strip():
            continue
        if BULLET.match(line):
            item = strip_bullet(line)
            if item:
                out.append(item)
        elif out and line.startswith((" ", "\t")):
            # 缩进续行，拼到上一条
            out[-1] = f"{out[-1]} {line.strip()}"
    return out


def parse(path: str, category: str, text: str) -> dict | None:
    text = text.replace("\r\n", "\n")
    title_match = re.search(r"^#\s+(.+)$", text, re.MULTILINE)
    if not title_match:
        return None
    name = re.sub(r"的做法$", "", title_match.group(1).strip()).strip()

    preamble, sections = split_sections(text)
    difficulty = len(re.findall(r"★", text))
    calories = ""
    for line in preamble:
        if "卡路里" in line:
            calories = line.split("：", 1)[-1].split(":", 1)[-1].strip()
            break

    description = " ".join(
        line.strip()
        for line in preamble
        if line.strip() and "★" not in line and "卡路里" not in line
    ).strip()
    if len(description) > 160:
        description = description[:160].rstrip() + "…"

    ingredients: list[str] = []
    amounts: list[str] = []
    steps: list[str] = []
    tips: list[str] = []

    for section_title, body in sections:
        if "原料" in section_title or "食材" in section_title:
            ingredients.extend(bullets(body))
        elif "计算" in section_title or "用量" in section_title or "份量" in section_title:
            # “计算”里可能有 ### 子标题（辅料/香料），保留分组的写法
            group = ""
            for line in body:
                if line.startswith("### "):
                    group = line[4:].strip()
                    continue
                if not line.strip():
                    continue
                if BULLET.match(line):
                    item = strip_bullet(line)
                    if item:
                        amounts.append(f"{group}：{item}" if group else item)
        elif "操作" in section_title or "步骤" in section_title or "做法" in section_title:
            for line in body:
                if not line.strip():
                    continue
                if BULLET.match(line):
                    item = strip_bullet(line)
                    if item:
                        steps.append(item)
                elif steps and line.startswith((" ", "\t")):
                    steps[-1] = f"{steps[-1]} {line.strip()}"
        elif "附加" in section_title or "额外" in section_title or "技巧" in section_title:
            for line in body:
                if not line.strip():
                    continue
                text_line = strip_bullet(line) if BULLET.match(line) else line.strip()
                if text_line and not text_line.startswith("#"):
                    tips.append(text_line)

    if not steps:
        return None

    digest = hashlib.sha1(f"{category}/{name}".encode()).hexdigest()[:12]
    return {
        "id": digest,
        "name": name,
        "category": category,
        "categoryLabel": CATEGORY_LABELS[category],
        "difficulty": difficulty,
        "calories": calories,
        "description": description,
        "ingredients": ingredients,
        "amounts": amounts,
        "steps": steps,
        "tips": tips,
    }


def main() -> int:
    print("downloading tarball …")
    blob = download()
    print(f"tarball: {len(blob) / 1024 / 1024:.1f} MB")

    dishes = []
    for path, category, text in iter_dishes(blob):
        item = parse(path, category, text)
        if item:
            dishes.append(item)

    dishes.sort(key=lambda d: (d["categoryLabel"], d["name"]))
    os.makedirs(os.path.dirname(OUT_PATH), exist_ok=True)
    with open(OUT_PATH, "w", encoding="utf-8") as fp:
        json.dump(dishes, fp, ensure_ascii=False, separators=(",", ":"))

    size = os.path.getsize(OUT_PATH) / 1024
    from collections import Counter

    stats = Counter(d["categoryLabel"] for d in dishes)
    print(f"dishes: {len(dishes)} → {OUT_PATH} ({size:.0f} KB)")
    for label, count in stats.most_common():
        print(f"  {label}: {count}")
    return 0


if __name__ == "__main__":
    sys.exit(main())