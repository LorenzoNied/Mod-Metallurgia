"""Nether profiles for the existing Metallurgia weapon and tool builders."""
import copy
import importlib

from fusion_weapons_v57 import MODULES


# Each mineral uses a different existing family as its construction reference.
# Length and width refine the silhouette while the armor data supplies colors.
PROFILES = {
    'cindrite': ('damascus_steel', .97, 1.08, 'Cinzas temperadas'),
    'basaltium': ('tungsten_carbide', .97, 1.06, 'Bastião de basalto'),
    'magmarite': ('ignite', 1.04, 1.04, 'Forja vulcânica'),
    'crimsonite': ('furorite', 1.01, .96, 'Presa carmesim'),
    'warpite': ('orichalcum', 1.10, 1.01, 'Fenda distorcida'),
    'lamentite': ('umbrite', .98, 1.03, 'Relicário das almas'),
    'pyrolite': ('solarite', 1.0, 1.05, 'Brasa solar'),
    'necrosite': ('abyssite', 1.04, .99, 'Marfim do ossuário'),
    'spectrite': ('glacite', 1.04, .97, 'Prisma espectral'),
    'tartarite': ('couragite', 1.08, 1.12, 'Regalia do Tártaro'),
}


def register(generator):
    modules = (*MODULES, 'tool_fantasy_v45')
    seen = set()
    for name in modules:
        for table in vars(importlib.import_module(name)).values():
            if not isinstance(table, dict) or id(table) in seen:
                continue
            seen.add(id(table))
            for metal, (source, *_) in PROFILES.items():
                if source in table and metal not in table:
                    table[metal] = copy.deepcopy(table[source])
    for metal, (source, length_scale, width_scale, title) in PROFILES.items():
        shape, guard, length, width, _ = generator.PROFILES[source]
        generator.PROFILES[metal] = (shape, guard, length*length_scale, width*width_scale, title)
