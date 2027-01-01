"""Prépare les sauvegardes fictives des tests communs pour la recette sur appareil."""
import argparse
from pathlib import Path
import re

SOURCE = Path(__file__).resolve().parents[1] / (
    "ui/src/commonTest/kotlin/fr/lunaison/ui/backup/PilmilInteropVectorsTest.kt"
)


def vecteur(source, nom):
    motif = rf'private const val {nom}_HEX\s*=\s*((?:"[0-9a-fA-F]+"\s*\+\s*)*"[0-9a-fA-F]+")'
    bloc = re.search(motif, source)
    if not bloc:
        raise ValueError(f"Vecteur absent ou illisible : {nom}")
    contenu = bytes.fromhex("".join(re.findall(r'"([0-9a-fA-F]+)"', bloc[1])))
    if not contenu.startswith(b"PILMIL\x01") or len(contenu) <= 20:
        raise ValueError(f"Conteneur inattendu : {nom}")
    return contenu


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("destination", type=Path, help="Nouveau dossier à créer")
    dossier = parser.parse_args().destination
    source = SOURCE.read_text(encoding="utf-8")
    complet = vecteur(source, "MULTI_PROFILE")
    fichiers = {
        "complet": complet,
        "ancien": vecteur(source, "LEGACY"),
        "individuel": vecteur(source, "INDIVIDUAL_PROFILE"),
        "tronque": complet[:20],
        "version-inconnue": complet[:6] + b"\x02" + complet[7:],
        "altere": complet[:-1] + bytes([complet[-1] ^ 1]),
    }
    if dossier.exists():
        parser.error("Choisir un nouveau dossier pour éviter tout écrasement.")
    dossier.mkdir(mode=0o700)
    for nom, contenu in fichiers.items():
        (dossier / f"{nom}.pilmil").write_bytes(contenu)


if __name__ == "__main__":
    main()
