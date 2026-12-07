#!/usr/bin/env python3
"""Deterministic Tanzil XML -> JSON converter for Tilawah.

Strictly preserves every character of Quranic Arabic text and translations:
- Zero Unicode normalization (no NFC/NFD)
- Zero whitespace trimming or character replacement
- Separates `bismillah` attribute on ayah 1 (surahs 2..114 except 9) into field `b`
- Emits deterministic UTF-8 (without BOM) JSON files and SHA-256 manifest
"""

from __future__ import annotations

import hashlib
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

# Official Tanzil per-surah ayah counts (Surah 1..114, total 6236).
OFFICIAL_SURAH_AYAH_COUNTS = [
    7, 286, 200, 176, 120, 165, 206, 75, 129, 109,
    123, 111, 43, 52, 99, 128, 111, 110, 98, 135,
    112, 78, 118, 64, 77, 227, 93, 88, 69, 60,
    34, 30, 73, 54, 45, 83, 182, 88, 75, 85,
    54, 53, 89, 59, 37, 35, 38, 29, 18, 45,
    60, 49, 62, 55, 78, 96, 29, 22, 24, 13,
    14, 11, 11, 18, 12, 12, 30, 52, 52, 44,
    28, 28, 20, 56, 40, 31, 50, 40, 46, 42,
    29, 19, 36, 25, 22, 17, 19, 26, 30, 20,
    15, 21, 11, 8, 8, 19, 5, 8, 8, 11,
    11, 8, 3, 9, 5, 4, 7, 3, 6, 3,
    5, 4, 5, 6,
]


def is_allowed_arabic_char(ch: str) -> bool:
    cp = ord(ch)
    return cp == 0x0020 or (0x0600 <= cp <= 0x06FF)


def parse_tanzil_xml(xml_path: Path) -> list[tuple[int, str, list[tuple[int, str, str | None]]]]:
    raw = xml_path.read_bytes().decode("utf-8")
    quran_start = raw.find("<quran>")
    if quran_start == -1:
        raise ValueError(f"Missing <quran> root tag in {xml_path}")
    # Parse from <quran> so comment header dashes (e.g. '----' in Tanzil translations) do not fail XML 1.0 parsers.
    root = ET.fromstring(raw[quran_start:])
    suras = root.findall("sura")
    if len(suras) != 114:
        raise ValueError(f"{xml_path.name}: expected 114 suras, found {len(suras)}")

    parsed: list[tuple[int, str, list[tuple[int, str, str | None]]]] = []
    for expected_surah, sura_el in enumerate(suras, start=1):
        s_idx = int(sura_el.attrib["index"])
        if s_idx != expected_surah:
            raise ValueError(f"{xml_path.name}: expected sura {expected_surah}, found {s_idx}")
        s_name = sura_el.attrib.get("name", "")
        aya_els = sura_el.findall("aya")
        expected_ayas = OFFICIAL_SURAH_AYAH_COUNTS[expected_surah - 1]
        if len(aya_els) != expected_ayas:
            raise ValueError(
                f"{xml_path.name} surah {s_idx}: expected {expected_ayas} ayahs, found {len(aya_els)}"
            )
        ayas: list[tuple[int, str, str | None]] = []
        for expected_ayah, aya_el in enumerate(aya_els, start=1):
            a_idx = int(aya_el.attrib["index"])
            if a_idx != expected_ayah:
                raise ValueError(
                    f"{xml_path.name} surah {s_idx}: expected ayah {expected_ayah}, found {a_idx}"
                )
            text = aya_el.attrib["text"]
            if not text or not text.strip():
                raise ValueError(f"{xml_path.name} {s_idx}:{a_idx}: empty ayah text")
            bismillah = aya_el.attrib.get("bismillah")
            ayas.append((a_idx, text, bismillah))
        parsed.append((s_idx, s_name, ayas))
    return parsed


def validate_arabic_dataset(
    name: str, data: list[tuple[int, str, list[tuple[int, str, str | None]]]]
) -> None:
    for s_idx, _, ayas in data:
        for a_idx, text, bismillah in ayas:
            for ch in text:
                if not is_allowed_arabic_char(ch):
                    raise ValueError(
                        f"{name} {s_idx}:{a_idx}: disallowed char U+{ord(ch):04X}"
                    )
            if bismillah is not None:
                if a_idx != 1 or s_idx in (1, 9):
                    raise ValueError(
                        f"{name} {s_idx}:{a_idx}: unexpected bismillah attribute"
                    )
                for ch in bismillah:
                    if not is_allowed_arabic_char(ch):
                        raise ValueError(
                            f"{name} {s_idx}:{a_idx} bismillah: disallowed char U+{ord(ch):04X}"
                        )
            elif a_idx == 1 and s_idx not in (1, 9):
                raise ValueError(f"{name} {s_idx}:1 missing bismillah attribute")


def write_deterministic_json(path: Path, payload: object) -> str:
    serialized = json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + "\n"
    data = serialized.encode("utf-8")
    path.write_bytes(data)
    return hashlib.sha256(data).hexdigest()


def build_ayah_records(
    data: list[tuple[int, str, list[tuple[int, str, str | None]]]],
    include_bismillah: bool,
) -> list[dict[str, object]]:
    records: list[dict[str, object]] = []
    for s_idx, _, ayas in data:
        for a_idx, text, bismillah in ayas:
            item: dict[str, object] = {"s": s_idx, "a": a_idx, "t": text}
            if include_bismillah and bismillah is not None:
                item["b"] = bismillah
            records.append(item)
    return records


def compute_content_hash(
    uthmani_data: list[tuple[int, str, list[tuple[int, str, str | None]]]]
) -> str:
    # Must match ARCHITECTURE.md 9.4 QuranIntegrityVerifier canonical format:
    # "${row.surah}:${row.ayah}|${row.textUthmani}\n" ordered by (surah ASC, ayah ASC).
    digest = hashlib.sha256()
    for s_idx, _, ayas in uthmani_data:
        for a_idx, text, _ in ayas:
            digest.update(f"{s_idx}:{a_idx}|{text}\n".encode("utf-8"))
    return digest.hexdigest()


def main() -> int:
    converter_dir = Path(__file__).resolve().parent
    repo_root = converter_dir.parent.parent
    source_dir = converter_dir / "source"
    out_dir = repo_root / "app" / "src" / "main" / "assets" / "quran"
    out_dir.mkdir(parents=True, exist_ok=True)

    uthmani_xml = source_dir / "quran-uthmani.xml"
    simple_xml = source_dir / "quran-simple-clean.xml"
    indo_xml = source_dir / "id.indonesian.xml"

    uthmani_data = parse_tanzil_xml(uthmani_xml)
    simple_data = parse_tanzil_xml(simple_xml)
    indo_data = parse_tanzil_xml(indo_xml)

    validate_arabic_dataset("quran-uthmani", uthmani_data)
    validate_arabic_dataset("quran-simple-clean", simple_data)

    total_ayas = sum(len(ayas) for _, _, ayas in uthmani_data)
    if total_ayas != 6236:
        raise ValueError(f"Expected 6236 ayahs, got {total_ayas}")

    surahs_payload = [
        {"id": s_idx, "nameArabic": s_name, "ayahCount": len(ayas)}
        for s_idx, s_name, ayas in uthmani_data
    ]

    files_sha: list[dict[str, str]] = []
    for filename, payload in [
        ("quran-uthmani.json", build_ayah_records(uthmani_data, include_bismillah=True)),
        ("quran-simple-clean.json", build_ayah_records(simple_data, include_bismillah=True)),
        ("id.indonesian.json", build_ayah_records(indo_data, include_bismillah=False)),
        ("surahs.json", surahs_payload),
    ]:
        sha = write_deterministic_json(out_dir / filename, payload)
        files_sha.append({"name": filename, "sha256": sha})

    content_hash = compute_content_hash(uthmani_data)

    manifest = {
        "schemaVersion": 1,
        "quranText": {
            "source": "Tanzil.net",
            "variant": "quran-uthmani",
            "sourceVersion": "1.1",
            "downloadedOn": "2026-12-07",
            "url": "https://tanzil.net/download/",
        },
        "translation": {
            "id": "id.indonesian",
            "source": "Indonesian Ministry of Religious Affairs (via Tanzil.net, Last Update: June 4, 2010)",
            "attribution": "Terjemahan Bahasa Indonesia: Kementerian Agama RI (sumber: Tanzil.net)",
        },
        "counts": {
            "surah": len(uthmani_data),
            "ayah": total_ayas,
        },
        "files": files_sha,
        "contentHash": content_hash,
    }
    manifest_bytes = (
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    ).encode("utf-8")
    (out_dir / "manifest.json").write_bytes(manifest_bytes)

    print(f"Converted {len(uthmani_data)} surahs, {total_ayas} ayahs.")
    for entry in files_sha:
        print(f"  {entry['name']}: {entry['sha256']}")
    print(f"  contentHash: {content_hash}")
    print(f"  manifest.json: {hashlib.sha256(manifest_bytes).hexdigest()}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
