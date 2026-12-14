package com.metallurgia.forging.legend;

import java.util.Locale;
import java.util.regex.Pattern;

import com.metallurgia.forging.ForgedKind;

/**
 * The word bank of the masterwork names, in Portuguese and English. Each entry is {portuguese, english}.
 * A title is a noun and an adjective of the place where the piece was made; the first line of its story speaks of that
 * title, the second of what the piece is for. In Portuguese the words must agree, so they carry slots filled in when the
 * name is made: %1$s = o/a/os/as, %2$s = the plural "s" (in the lines both are the item's; in the adjectives, the noun's),
 * %3$s = the title ("do Vale Cinzento" / "of the Grey Vale"), %4$s = it/them (English only).
 */
public final class LegendWords {
    public enum Gender {
        M("o", "", "e"), F("a", "", "a"), MP("os", "s", "es"), FP("as", "s", "as");

        /** ending: "feit-o"; plural: "antiga-s"; pronoun: "n-el-e", "d-el-a". */
        public final String ending, plural, pronoun;

        Gender(String ending, String plural, String pronoun) {
            this.ending = ending;
            this.plural = plural;
            this.pronoun = pronoun;
        }

        public boolean isPlural() {
            return this == MP || this == FP;
        }

        /** A noun's gender, from how it begins: "do Vale", "da Fenda", "dos Veios", "das Cinzas". */
        public static Gender ofNoun(String portuguese) {
            return portuguese.startsWith("dos ") ? MP : portuguese.startsWith("das ") ? FP : portuguese.startsWith("da ") ? F : M;
        }
    }

    /** Where a piece was made. */
    public enum Region {
        NETHER_WASTES(
                new String[][]{{"das Cinzas", "Ashes"}, {"do Enxofre", "Brimstone"}, {"do Braseiro", "Brazier"}, {"das Brasas", "Embers"}, {"da Fornalha", "Furnace"},
                        {"do Rio de Lava", "Lava River"}, {"dos Condenados", "Damned"}, {"da Fenda", "Rift"}, {"dos Piglins", "Piglins"}, {"do Fogo", "Fire"}},
                new String[][]{{"Ardente%2$s", "Burning"}, {"Rubr%1$s", "Ruddy"}, {"Maldit%1$s", "Cursed"}, {"Etern%1$s", "Eternal"}, {"Famint%1$s", "Hungry"},
                        {"Sufocante%2$s", "Smothering"}, {"Incandescente%2$s", "Incandescent"}, {"Perdid%1$s", "Lost"}},
                new String[][]{{"O calor %3$s nunca saiu del%1$s.", "The heat %3$s never left %4$s."}, {"Arrancad%1$s das entranhas %3$s.", "Torn from the bowels %3$s."},
                        {"Os ghasts %3$s choram ao vê-l%1$s.", "The ghasts %3$s weep to see %4$s."}, {"Nem a lava %3$s %1$s derreteu.", "Not even the lava %3$s melted %4$s."},
                        {"Temperad%1$s no sopro %3$s.", "Tempered in the breath %3$s."}}),
        SOUL_SAND(
                new String[][]{{"das Almas", "Souls"}, {"do Lamento", "Lament"}, {"dos Ossos", "Bones"}, {"das Areias", "Sands"}, {"do Fogo-Fátuo", "Wisp"},
                        {"dos Esquecidos", "Forgotten"}, {"do Sussurro", "Whisper"}, {"da Ossada", "Boneyard"}, {"do Luto", "Mourning"}, {"dos Espectros", "Specters"}},
                new String[][]{{"Azulad%1$s", "Bluish"}, {"Errante%2$s", "Wandering"}, {"Sem Nome", "Nameless"}, {"Pálid%1$s", "Pale"}, {"Silencios%1$s", "Silent"},
                        {"Aprisionad%1$s", "Imprisoned"}, {"Gelad%1$s", "Chill"}, {"Inquiet%1$s", "Restless"}},
                new String[][]{{"Cada golpe ecoa as vozes %3$s.", "Every blow echoes the voices %3$s."}, {"As almas %3$s seguem atrás del%1$s.", "The souls %3$s follow behind %4$s."},
                        {"Forjad%1$s em fogo azul, à sombra %3$s.", "Forged in blue fire, in the shade %3$s."}, {"O vento %3$s ainda chora nel%1$s.", "The wind %3$s still weeps within %4$s."},
                        {"Quem %1$s segura ouve os mortos %3$s.", "Who holds %4$s hears the dead %3$s."}}),
        CRIMSON(
                new String[][]{{"das Hifas", "Hyphae"}, {"dos Hoglins", "Hoglins"}, {"da Verruga", "Wart"}, {"do Micélio", "Mycelium"}, {"da Seiva Rubra", "Red Sap"},
                        {"do Cogumelo", "Toadstool"}, {"das Vinhas", "Vines"}, {"do Caçador", "Hunter"}, {"da Matilha", "Pack"}, {"do Sangue", "Blood"}},
                new String[][]{{"Sangrent%1$s", "Bloody"}, {"Venenos%1$s", "Venomous"}, {"Rubr%1$s", "Scarlet"}, {"Retorcid%1$s", "Twisted"}, {"Sedent%1$s", "Thirsting"},
                        {"Pulsante%2$s", "Pulsing"}, {"Brav%1$s", "Fierce"}, {"Apodrecid%1$s", "Rotting"}},
                new String[][]{{"As vinhas %3$s cresceram em volta del%1$s.", "The vines %3$s grew around %4$s."}, {"Os hoglins %3$s fogem do cheiro del%1$s.", "The hoglins %3$s flee the scent of %4$s."},
                        {"Regad%1$s com a seiva %3$s.", "Watered with the sap %3$s."}, {"O ar rubro %3$s ficou nel%1$s.", "The red air %3$s stayed within %4$s."},
                        {"Nascid%1$s da fome %3$s.", "Born of the hunger %3$s."}}),
        WARPED(
                new String[][]{{"dos Endermen", "Endermen"}, {"do Fungo", "Fungus"}, {"das Luzes", "Lights"}, {"da Névoa", "Mist"}, {"do Portal", "Gateway"},
                        {"dos Caules", "Stems"}, {"do Brilho", "Glow"}, {"da Distorção", "Warp"}, {"do Olhar", "Gaze"}, {"do Vazio", "Void"}},
                new String[][]{{"Distorcid%1$s", "Warped"}, {"Turquesa", "Turquoise"}, {"Estranh%1$s", "Strange"}, {"Ondulante%2$s", "Rippling"}, {"Lúcid%1$s", "Lucid"},
                        {"Silencios%1$s", "Silent"}, {"Errante%2$s", "Drifting"}, {"Encantad%1$s", "Enchanted"}},
                new String[][]{{"Não olhe direto para o brilho %3$s.", "Do not stare at the glow %3$s."}, {"Moldad%1$s pela névoa %3$s.", "Shaped by the mist %3$s."},
                        {"Os endermen %3$s desviam o olhar del%1$s.", "The endermen %3$s look away from %4$s."}, {"Às vezes o ar %3$s treme em volta del%1$s.", "At times the air %3$s trembles around %4$s."},
                        {"Trazid%1$s dos cantos %3$s.", "Brought from the corners %3$s."}}),
        BASALT(
                new String[][]{{"do Basalto", "Basalt"}, {"das Colunas", "Pillars"}, {"do Delta", "Delta"}, {"da Escória", "Slag"}, {"do Vulcão", "Volcano"},
                        {"da Fuligem", "Soot"}, {"do Pilar", "Spire"}, {"do Estrondo", "Thunder"}, {"da Fumaça", "Smoke"}, {"da Rachadura", "Fissure"}},
                new String[][]{{"Negr%1$s", "Black"}, {"Partid%1$s", "Broken"}, {"Fumegante%2$s", "Smoking"}, {"Cinzent%1$s", "Grey"}, {"Eruptiv%1$s", "Erupting"},
                        {"Rachad%1$s", "Cracked"}, {"Pesad%1$s", "Heavy"}, {"Soturn%1$s", "Sullen"}},
                new String[][]{{"Endurecid%1$s na fumaça %3$s.", "Hardened in the smoke %3$s."}, {"O peso %3$s mora nel%1$s.", "The weight %3$s lives within %4$s."},
                        {"Arrancad%1$s das rochas %3$s.", "Torn from the rocks %3$s."}, {"A fuligem %3$s nunca sai del%1$s.", "The soot %3$s never comes off %4$s."},
                        {"Os estrondos %3$s moldaram cada canto.", "The rumblings %3$s shaped every edge."}}),
        END_CENTER(
                new String[][]{{"do Dragão", "Dragon"}, {"da Ilha", "Island"}, {"do Obelisco", "Obelisk"}, {"dos Cristais", "Crystals"}, {"do Fim", "End"},
                        {"da Torre", "Tower"}, {"do Voo", "Flight"}, {"do Ovo", "Egg"}, {"das Asas", "Wings"}, {"do Trono", "Throne"}},
                new String[][]{{"Derradeir%1$s", "Final"}, {"Negr%1$s", "Black"}, {"Vencid%1$s", "Vanquished"}, {"Adormecid%1$s", "Sleeping"}, {"Caíd%1$s", "Fallen"},
                        {"Silencios%1$s", "Silent"}, {"Antig%1$s", "Ancient"}, {"Pálid%1$s", "Pale"}},
                new String[][]{{"Feit%1$s onde o mundo termina, à sombra %3$s.", "Made where the world ends, in the shade %3$s."}, {"O rugido %3$s ainda vibra nel%1$s.", "The roar %3$s still hums within %4$s."},
                        {"Nada resta %3$s além del%1$s.", "Nothing remains %3$s but %4$s."}, {"Os endermen guardam o segredo %3$s.", "The endermen keep the secret %3$s."},
                        {"Forjad%1$s sob o céu sem sol %3$s.", "Forged under the sunless sky %3$s."}}),
        END_OUTER(
                new String[][]{{"das Ilhas", "Islands"}, {"do Coro", "Chorus"}, {"das Cidades", "Cities"}, {"dos Shulkers", "Shulkers"}, {"do Navio", "Ship"},
                        {"do Vácuo", "Vacuum"}, {"da Travessia", "Crossing"}, {"do Horizonte", "Horizon"}, {"das Flores", "Blossoms"}, {"do Arquipélago", "Archipelago"}},
                new String[][]{{"Distante%2$s", "Distant"}, {"Flutuante%2$s", "Floating"}, {"Purpúre%1$s", "Purple"}, {"Errante%2$s", "Drifting"}, {"Perdid%1$s", "Lost"},
                        {"Mud%1$s", "Mute"}, {"Solitári%1$s", "Lonely"}, {"Infinit%1$s", "Endless"}},
                new String[][]{{"Trazid%1$s através do vazio %3$s.", "Carried across the void %3$s."}, {"As flores %3$s cantam ao vê-l%1$s.", "The blossoms %3$s sing to see %4$s."},
                        {"Os shulkers %3$s %1$s vigiam em silêncio.", "The shulkers %3$s watch %4$s in silence."}, {"Só o silêncio %3$s %1$s conhece.", "Only the silence %3$s knows %4$s."},
                        {"Encontrad%1$s nos confins %3$s.", "Found at the edges %3$s."}}),
        FOREST(
                new String[][]{{"do Bosque", "Grove"}, {"da Clareira", "Glade"}, {"dos Carvalhos", "Oaks"}, {"das Raízes", "Roots"}, {"do Musgo", "Moss"},
                        {"da Copa", "Canopy"}, {"dos Galhos", "Boughs"}, {"da Seiva", "Sap"}, {"do Cervo", "Stag"}, {"das Folhas", "Leaves"}},
                new String[][]{{"Antig%1$s", "Ancient"}, {"Verdejante%2$s", "Verdant"}, {"Sombri%1$s", "Shaded"}, {"Sussurrante%2$s", "Whispering"}, {"Profund%1$s", "Deep"},
                        {"Perdid%1$s", "Lost"}, {"Esquecid%1$s", "Forgotten"}, {"Sagrad%1$s", "Sacred"}},
                new String[][]{{"As sombras %3$s lembram del%1$s.", "The shadows %3$s remember %4$s."}, {"Os ventos %3$s falam del%1$s.", "The winds %3$s speak of %4$s."},
                        {"Temperad%1$s no orvalho %3$s.", "Tempered in the dew %3$s."}, {"Os lobos %3$s respeitam quem %1$s carrega.", "The wolves %3$s respect who carries %4$s."},
                        {"Nascid%1$s à luz verde %3$s.", "Born in the green light %3$s."}}),
        PLAINS(
                new String[][]{{"dos Campos", "Fields"}, {"do Vento", "Wind"}, {"da Colheita", "Harvest"}, {"do Trigo", "Wheat"}, {"da Campina", "Meadow"},
                        {"dos Girassóis", "Sunflowers"}, {"do Horizonte", "Horizon"}, {"da Estrada", "Road"}, {"do Pastor", "Shepherd"}, {"da Aldeia", "Village"}},
                new String[][]{{"Dourad%1$s", "Golden"}, {"Abert%1$s", "Open"}, {"Seren%1$s", "Serene"}, {"Long%1$s", "Long"}, {"Calm%1$s", "Calm"},
                        {"Humilde%2$s", "Humble"}, {"Ensolarad%1$s", "Sunlit"}, {"Infinit%1$s", "Endless"}},
                new String[][]{{"Feit%1$s sem pressa, sob o sol %3$s.", "Made without haste, under the sun %3$s."}, {"As canções %3$s falam del%1$s.", "The songs %3$s speak of %4$s."},
                        {"Os aldeões %3$s juram por el%1$s.", "The villagers %3$s swear by %4$s."}, {"O vento %3$s passou por el%1$s.", "The wind %3$s passed over %4$s."},
                        {"Temperad%1$s na chuva %3$s.", "Tempered in the rain %3$s."}}),
        DESERT(
                new String[][]{{"das Dunas", "Dunes"}, {"do Sol", "Sun"}, {"da Areia", "Sand"}, {"do Oásis", "Oasis"}, {"dos Faraós", "Pharaohs"},
                        {"da Miragem", "Mirage"}, {"do Escorpião", "Scorpion"}, {"do Templo", "Temple"}, {"da Caravana", "Caravan"}, {"do Cânion", "Canyon"}},
                new String[][]{{"Escaldante%2$s", "Scorching"}, {"Dourad%1$s", "Gilded"}, {"Sedent%1$s", "Parched"}, {"Enterrad%1$s", "Buried"}, {"Antig%1$s", "Ancient"},
                        {"Ofuscante%2$s", "Blinding"}, {"Silencios%1$s", "Silent"}, {"Esquecid%1$s", "Forgotten"}},
                new String[][]{{"O sol %3$s %1$s endureceu.", "The sun %3$s hardened %4$s."}, {"Desenterrad%1$s da areia %3$s.", "Unearthed from the sand %3$s."},
                        {"As caravanas %3$s contam sobre el%1$s.", "The caravans %3$s tell of %4$s."}, {"Feit%1$s no calor branco %3$s.", "Made in the white heat %3$s."},
                        {"Os túmulos %3$s guardam sua história.", "The tombs %3$s keep the story."}}),
        SNOW(
                new String[][]{{"do Inverno", "Winter"}, {"da Nevasca", "Blizzard"}, {"do Gelo", "Ice"}, {"dos Pinheiros", "Pines"}, {"da Geada", "Frost"},
                        {"do Urso", "Bear"}, {"da Aurora", "Aurora"}, {"do Lobo", "Wolf"}, {"das Neves", "Snows"}, {"do Silêncio", "Silence"}},
                new String[][]{{"Antig%1$s", "Ancient"}, {"Branc%1$s", "White"}, {"Gelad%1$s", "Frozen"}, {"Etern%1$s", "Everlasting"}, {"Cortante%2$s", "Biting"},
                        {"Pálid%1$s", "Pale"}, {"Mud%1$s", "Mute"}, {"Solitári%1$s", "Lonely"}},
                new String[][]{{"Temperad%1$s na neve %3$s.", "Tempered in the snow %3$s."}, {"O frio %3$s nunca saiu del%1$s.", "The cold %3$s never left %4$s."},
                        {"Os lobos %3$s uivam ao vê-l%1$s.", "The wolves %3$s howl to see %4$s."}, {"Forjad%1$s na longa noite %3$s.", "Forged in the long night %3$s."},
                        {"Quem %1$s carrega não teme o vento %3$s.", "Who carries %4$s fears no wind %3$s."}}),
        SWAMP(
                new String[][]{{"do Pântano", "Bog"}, {"da Lama", "Mud"}, {"das Bruxas", "Witches"}, {"do Lodo", "Mire"}, {"dos Mangues", "Mangroves"},
                        {"do Sapo", "Frog"}, {"da Névoa", "Fog"}, {"das Águas", "Waters"}, {"das Raízes", "Roots"}, {"do Caldeirão", "Cauldron"}},
                new String[][]{{"Turv%1$s", "Murky"}, {"Podre%2$s", "Rotten"}, {"Afundad%1$s", "Sunken"}, {"Enevoad%1$s", "Misty"}, {"Verde%2$s", "Green"},
                        {"Maldit%1$s", "Cursed"}, {"Encharcad%1$s", "Sodden"}, {"Esquecid%1$s", "Forgotten"}},
                new String[][]{{"Temperad%1$s na água %3$s.", "Tempered in the water %3$s."}, {"As velhas %3$s falam del%1$s baixinho.", "The crones %3$s whisper of %4$s."},
                        {"Puxad%1$s do fundo %3$s.", "Pulled from the depths %3$s."}, {"A névoa %3$s ainda gruda nel%1$s.", "The fog %3$s still clings to %4$s."},
                        {"Os sapos %3$s calam ao vê-l%1$s.", "The frogs %3$s fall silent to see %4$s."}}),
        JUNGLE(
                new String[][]{{"da Selva", "Jungle"}, {"da Onça", "Jaguar"}, {"dos Cipós", "Lianas"}, {"do Templo", "Temple"}, {"da Chuva", "Rain"},
                        {"dos Papagaios", "Parrots"}, {"do Bambu", "Bamboo"}, {"do Ídolo", "Idol"}, {"das Copas", "Canopies"}, {"dos Ancestrais", "Ancestors"}},
                new String[][]{{"Profund%1$s", "Deep"}, {"Verdejante%2$s", "Verdant"}, {"Escondid%1$s", "Hidden"}, {"Sagrad%1$s", "Sacred"}, {"Úmid%1$s", "Humid"},
                        {"Perdid%1$s", "Lost"}, {"Antig%1$s", "Ancient"}, {"Indomad%1$s", "Untamed"}},
                new String[][]{{"Os tambores %3$s tocam por el%1$s.", "The drums %3$s beat for %4$s."}, {"Encontrad%1$s nas ruínas %3$s.", "Found in the ruins %3$s."},
                        {"A chuva %3$s nunca %1$s enferrujou.", "The rain %3$s never rusted %4$s."}, {"Feit%1$s em segredo, no coração %3$s.", "Made in secret, at the heart %3$s."},
                        {"Os caçadores %3$s pagariam caro por el%1$s.", "The hunters %3$s would pay dearly for %4$s."}}),
        SAVANNA(
                new String[][]{{"da Savana", "Savanna"}, {"das Acácias", "Acacias"}, {"do Búfalo", "Buffalo"}, {"da Seca", "Drought"}, {"do Capim", "Tallgrass"},
                        {"do Planalto", "Plateau"}, {"dos Nômades", "Nomads"}, {"da Manada", "Herd"}, {"do Crepúsculo", "Dusk"}, {"do Poente", "Sunset"}},
                new String[][]{{"Alaranjad%1$s", "Amber"}, {"Sedent%1$s", "Thirsting"}, {"Dourad%1$s", "Golden"}, {"Ardente%2$s", "Burning"}, {"Vast%1$s", "Vast"},
                        {"Sec%1$s", "Dry"}, {"Errante%2$s", "Wandering"}, {"Antig%1$s", "Ancient"}},
                new String[][]{{"Os nômades %3$s %1$s levaram longe.", "The nomads %3$s carried %4$s far."}, {"Temperad%1$s ao sol poente %3$s.", "Tempered in the setting sun %3$s."},
                        {"A seca %3$s só %1$s fez mais dur%1$s.", "The drought %3$s only made %4$s harder."}, {"As manadas %3$s abrem caminho para el%1$s.", "The herds %3$s part before %4$s."},
                        {"Nascid%1$s da poeira %3$s.", "Born of the dust %3$s."}}),
        MOUNTAIN(
                new String[][]{{"da Montanha", "Mountain"}, {"dos Picos", "Peaks"}, {"do Cume", "Summit"}, {"da Garganta", "Gorge"}, {"das Escarpas", "Crags"},
                        {"da Águia", "Eagle"}, {"do Desfiladeiro", "Pass"}, {"do Penhasco", "Cliff"}, {"dos Anões", "Dwarves"}, {"da Pedra", "Stone"}},
                new String[][]{{"Alt%1$s", "High"}, {"Partid%1$s", "Broken"}, {"Cinzent%1$s", "Grey"}, {"Solitári%1$s", "Lonely"}, {"Ventos%1$s", "Windswept"},
                        {"Antig%1$s", "Ancient"}, {"Imponente%2$s", "Towering"}, {"Nevad%1$s", "Snowcapped"}},
                new String[][]{{"Forjad%1$s no alto %3$s.", "Forged on the heights %3$s."}, {"As águias %3$s rondam sobre el%1$s.", "The eagles %3$s circle over %4$s."},
                        {"O vento %3$s afiou cada canto.", "The wind %3$s honed every edge."}, {"Talhad%1$s na rocha %3$s.", "Carved in the rock %3$s."},
                        {"Nenhuma avalanche %3$s %1$s moveu.", "No avalanche %3$s ever moved %4$s."}}),
        OCEAN(
                new String[][]{{"do Mar", "Sea"}, {"da Maré", "Tide"}, {"do Naufrágio", "Wreck"}, {"das Ondas", "Waves"}, {"do Farol", "Lighthouse"},
                        {"da Baía", "Bay"}, {"dos Corais", "Corals"}, {"do Afogado", "Drowned"}, {"da Tempestade", "Storm"}, {"das Profundezas", "Deeps"}},
                new String[][]{{"Negr%1$s", "Black"}, {"Salgad%1$s", "Salted"}, {"Afundad%1$s", "Sunken"}, {"Revolt%1$s", "Raging"}, {"Profund%1$s", "Deep"},
                        {"Esquecid%1$s", "Forgotten"}, {"Silencios%1$s", "Silent"}, {"Antig%1$s", "Ancient"}},
                new String[][]{{"O sal %3$s nunca %1$s corroeu.", "The salt %3$s never ate away %4$s."}, {"Trazid%1$s à praia pela maré %3$s.", "Washed ashore by the tide %3$s."},
                        {"Os marujos %3$s contam sobre el%1$s.", "The sailors %3$s tell of %4$s."}, {"Temperad%1$s na água fria %3$s.", "Tempered in the cold water %3$s."},
                        {"Os afogados %3$s ainda %1$s procuram.", "The drowned %3$s still seek %4$s."}}),
        CAVES(
                new String[][]{{"das Cavernas", "Caverns"}, {"dos Veios", "Veins"}, {"das Estalactites", "Stalactites"}, {"do Eco", "Echo"}, {"da Galeria", "Gallery"},
                        {"do Mineiro", "Miner"}, {"da Escuridão", "Dark"}, {"do Guardião", "Warden"}, {"das Geodas", "Geodes"}, {"do Túnel", "Tunnel"}},
                new String[][]{{"Profund%1$s", "Deep"}, {"Escur%1$s", "Dark"}, {"Soterrad%1$s", "Buried"}, {"Antig%1$s", "Ancient"}, {"Silencios%1$s", "Silent"},
                        {"Úmid%1$s", "Damp"}, {"Perdid%1$s", "Lost"}, {"Esquecid%1$s", "Forgotten"}},
                new String[][]{{"O eco %3$s ainda vive nel%1$s.", "The echo %3$s still lives within %4$s."}, {"Forjad%1$s à luz de tocha, no fundo %3$s.", "Forged by torchlight, at the bottom %3$s."},
                        {"Os mineiros %3$s jamais %1$s esqueceram.", "The miners %3$s never forgot %4$s."}, {"Nenhum sol tocou as paredes %3$s.", "No sun ever touched the walls %3$s."},
                        {"Arrancad%1$s da escuridão %3$s.", "Torn from the darkness %3$s."}});

        public final String[][] nouns, adjectives, lines;

        Region(String[][] nouns, String[][] adjectives, String[][] lines) {
            this.nouns = nouns;
            this.adjectives = adjectives;
            this.lines = lines;
        }

        /** The region of a biome (its path, like "snowy_taiga"), in the "nether", the "end" or anywhere else. */
        public static Region of(String dimension, String biome) {
            if (dimension.equals("nether")) {
                return switch (biome) {
                    case "soul_sand_valley" -> SOUL_SAND;
                    case "crimson_forest" -> CRIMSON;
                    case "warped_forest" -> WARPED;
                    case "basalt_deltas" -> BASALT;
                    default -> NETHER_WASTES;
                };
            }
            if (dimension.equals("end")) return biome.equals("the_end") ? END_CENTER : END_OUTER;
            if (biome.contains("cave") || biome.equals("deep_dark")) return CAVES;
            if (biome.contains("ocean") || biome.contains("beach") || biome.contains("shore") || biome.contains("river")) return OCEAN;
            if (biome.contains("snow") || biome.contains("frozen") || biome.contains("ice") || biome.equals("grove")) return SNOW;
            if (biome.contains("jungle")) return JUNGLE;
            if (biome.contains("swamp")) return SWAMP;
            if (biome.contains("desert") || biome.contains("badlands")) return DESERT;
            if (biome.contains("savanna")) return SAVANNA;
            if (biome.contains("peaks") || biome.contains("slopes") || biome.contains("windswept") || biome.contains("stony")) return MOUNTAIN;
            if (biome.contains("forest") || biome.contains("taiga") || biome.contains("birch") || biome.contains("garden")) return FOREST;
            return PLAINS;
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** How high it was made (in the Overworld: away from the surface, the height gives the title its adjective). */
    public enum Altitude {
        SKY(new String[][]{{"Alt%1$s", "High"}, {"Celeste%2$s", "Celestial"}, {"Nublad%1$s", "Clouded"}, {"Etére%1$s", "Ethereal"}, {"Suspens%1$s", "Suspended"}, {"Ventos%1$s", "Windswept"}}),
        SURFACE(new String[0][]),
        UNDERGROUND(new String[][]{{"Soterrad%1$s", "Buried"}, {"Escondid%1$s", "Hidden"}, {"Subterrâne%1$s", "Subterranean"}, {"Silencios%1$s", "Silent"}, {"Encovad%1$s", "Hollowed"}, {"Obscur%1$s", "Obscure"}}),
        ABYSS(new String[][]{{"Sem Fim", "Endless"}, {"Negr%1$s", "Black"}, {"Sepultad%1$s", "Entombed"}, {"Afundad%1$s", "Sunken"}, {"Etern%1$s", "Eternal"}, {"Mais Profund%1$s", "Deepest"}});

        public final String[][] adjectives;

        Altitude(String[][] adjectives) {
            this.adjectives = adjectives;
        }

        public static Altitude of(int y) {
            return y >= 120 ? SKY : y >= 40 ? SURFACE : y >= 0 ? UNDERGROUND : ABYSS;
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** What kind of thing it is: the second line of the story speaks of what it is for. */
    public enum Use {
        BLADE(new String[][]{{"Feit%1$s para decidir duelos.", "Made to settle duels."}, {"O fio corta antes da palavra terminar.", "The edge cuts before the word is done."},
                {"Leve na mão, pesad%1$s na história.", "Light in the hand, heavy in history."}, {"Nunca saiu da bainha sem motivo.", "Never drawn without reason."},
                {"Cada corte é uma promessa cumprida.", "Every cut is a promise kept."}, {"Afiad%1$s para quem não recua.", "Honed for those who do not back down."}}),
        HEAVY(new String[][]{{"Feit%1$s para quebrar o que não se dobra.", "Made to break what will not bend."}, {"Cada golpe é um trovão.", "Every blow is thunder."},
                {"Escudos viram lascas diante del%1$s.", "Shields turn to splinters before %4$s."}, {"Pesad%1$s como uma sentença.", "Heavy as a verdict."},
                {"Portões e ossos têm o mesmo fim.", "Gates and bones meet the same end."}, {"Não pede passagem: abre.", "It asks no passage: it makes one."}}),
        POLE(new String[][]{{"Alcança antes de ser alcançad%1$s.", "It strikes before it is struck."}, {"Mantém a morte a uma boa distância.", "Keeps death at a good distance."},
                {"Feit%1$s para segurar a linha.", "Made to hold the line."}, {"Cavaleiros aprenderam a respeitá-l%1$s.", "Riders learned to respect %4$s."},
                {"Long%1$s como a memória dos sobreviventes.", "Long as the memory of survivors."}, {"Uma ponta, uma chance.", "One point, one chance."}}),
        PICKAXE(new String[][]{{"Feit%1$s para abrir caminho na rocha.", "Made to open a way through rock."}, {"Nenhum veio se esconde del%1$s.", "No vein hides from %4$s."},
                {"A pedra cede antes do segundo golpe.", "Stone gives way before the second blow."}, {"Guia dos mineiros que voltam para casa.", "Guide of the miners who come back home."},
                {"Onde bate, a montanha escuta.", "Where it strikes, the mountain listens."}, {"Cada diamante tem medo del%1$s.", "Every diamond fears %4$s."}}),
        AXE(new String[][]{{"Feit%1$s para derrubar gigantes de madeira.", "Made to fell wooden giants."}, {"O tronco mais velho cai no terceiro golpe.", "The oldest trunk falls on the third blow."},
                {"As florestas conhecem o som del%1$s.", "The forests know the sound of %4$s."}, {"Cheira a seiva e a trabalho bem feito.", "Smells of sap and work well done."},
                {"Lenhadores %1$s herdam de pai para filho.", "Woodcutters hand %4$s down from parent to child."}, {"Nenhuma árvore lhe resiste.", "No tree resists %4$s."}}),
        SHOVEL(new String[][]{{"Feit%1$s para mover a terra e o que ela esconde.", "Made to move the earth and what it hides."}, {"Cava fundo, e cava rápido.", "Digs deep, and digs fast."},
                {"Já desenterrou reis e tesouros.", "Has dug up kings and treasures."}, {"A areia abre caminho para el%1$s.", "Sand parts before %4$s."},
                {"Nenhum túmulo é fundo demais.", "No grave is too deep."}, {"O chão conhece o seu peso.", "The ground knows its weight."}}),
        HOE(new String[][]{{"Feit%1$s para quem planta o amanhã.", "Made for those who plant tomorrow."}, {"Onde passa, brota.", "Where it passes, things grow."},
                {"A terra agradece cada sulco.", "The soil is thankful for every furrow."}, {"Já alimentou mais gente que muito rei.", "Has fed more people than many a king."},
                {"Uma colheita farta começa aqui.", "A rich harvest begins here."}, {"A chuva segue os seus sulcos.", "The rain follows its furrows."}}),
        SMITH(new String[][]{{"Feit%1$s para fazer nascer outras lendas.", "Made to give birth to other legends."}, {"A bigorna canta quando %1$s encontra.", "The anvil sings when it meets %4$s."},
                {"Não há metal que não %1$s obedeça.", "No metal disobeys %4$s."}, {"Ferreiros brigam para herdá-l%1$s.", "Smiths fight to inherit %4$s."},
                {"Conhece o fogo como ninguém.", "Knows the fire like nothing else."}, {"Cada obra-prima começa aqui.", "Every masterpiece begins here."}}),
        ARMOR(new String[][]{{"Feit%1$s para voltar para casa.", "Made to come back home."}, {"Nenhuma lâmina passou por el%1$s.", "No blade has passed through %4$s."},
                {"Proteção de quem não recua.", "Protection for those who do not retreat."}, {"Marcad%1$s por golpes que ninguém viveu para contar.", "Marked by blows no one lived to tell of."},
                {"Pesad%1$s para o inimigo, leve%2$s para quem %1$s veste.", "Heavy to the enemy, light to the wearer."}, {"Vestid%1$s por quem nunca caiu.", "Worn by those who never fell."}}),
        SHIELD(new String[][]{{"Feit%1$s para ficar de pé.", "Made to stay standing."}, {"Para quem %1$s ergue, flecha é chuva.", "To who raises %4$s, arrows are rain."},
                {"Uma muralha que cabe no braço.", "A wall that fits on the arm."}, {"Nenhum golpe passou del%1$s.", "No blow has gone past %4$s."},
                {"Erguid%1$s antes do medo.", "Raised before fear."}, {"Amassad%1$s, nunca vencid%1$s.", "Dented, never defeated."}}),
        HORSE(new String[][]{{"Feit%1$s para longas estradas.", "Made for long roads."}, {"Cavalos andam mais altos com el%1$s.", "Horses walk prouder with %4$s."},
                {"O galope soa como trovão.", "The gallop sounds like thunder."}, {"Feit%1$s para quem nunca para.", "Made for those who never stop."},
                {"Nenhuma estrada é longa demais.", "No road is too long."}, {"O cavalo sabe o que carrega.", "The horse knows what it carries."}}),
        REGALIA(new String[][]{{"Feit%1$s para ser vist%1$s de longe.", "Made to be seen from afar."}, {"Reis já mataram por menos.", "Kings have killed for less."},
                {"Quem %1$s usa nunca passa despercebido.", "Who wears %4$s never goes unnoticed."}, {"Um aviso, mais que um enfeite.", "A warning more than an ornament."},
                {"Pesad%1$s como o poder.", "Heavy as power."}, {"Os súditos baixam os olhos diante del%1$s.", "Subjects lower their eyes before %4$s."}});

        public final String[][] lines;

        Use(String[][] lines) {
            this.lines = lines;
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Use of(ForgedKind kind) {
            return switch (kind) {
                case PICKAXE -> PICKAXE;
                case AXE -> AXE;
                case SHOVEL -> SHOVEL;
                case HOE -> HOE;
                case HAMMER, TONGS -> SMITH;
                case LONGSWORD, KATANA, RAPIER, GREATSWORD, DAGGER, STILETTO, CLEAVER, DOUBLE_BLADE -> BLADE;
                case FLANGED_MACE, WARHAMMER, WAR_AXE -> HEAVY;
                case PIKE, HALBERD, GLAIVE, SCYTHE, FORGED_TRIDENT, LANCE -> POLE;
                case SHIELD -> SHIELD;
                case HORSE_ARMOR, HORSESHOES -> HORSE;
                case CROWN, HALO, HORNS, SCEPTER, SAMURAI_MASK -> REGALIA;
                default -> ARMOR;
            };
        }
    }

    /** How the item itself is called in a title: Portuguese (and its gender) and English. */
    public record Name(String portuguese, Gender gender, String english) {}

    public static Name name(ForgedKind kind) {
        return switch (kind) {
            case PICKAXE -> new Name("Picareta", Gender.F, "Pickaxe");
            case AXE -> new Name("Machado", Gender.M, "Axe");
            case SHOVEL -> new Name("Pá", Gender.F, "Shovel");
            case HOE -> new Name("Enxada", Gender.F, "Hoe");
            case HAMMER -> new Name("Martelo", Gender.M, "Hammer");
            case TONGS -> new Name("Tenaz", Gender.F, "Tongs");
            case LONGSWORD -> new Name("Espada Longa", Gender.F, "Long Sword");
            case KATANA -> new Name("Katana", Gender.F, "Katana");
            case RAPIER -> new Name("Rapieira", Gender.F, "Rapier");
            case GREATSWORD -> new Name("Montante", Gender.M, "Greatsword");
            case DAGGER -> new Name("Adaga", Gender.F, "Dagger");
            case STILETTO -> new Name("Punhal", Gender.M, "Stiletto");
            case PIKE -> new Name("Pique", Gender.M, "Pike");
            case HALBERD -> new Name("Alabarda", Gender.F, "Halberd");
            case GLAIVE -> new Name("Glaive", Gender.F, "Glaive");
            case FLANGED_MACE -> new Name("Maça Flangeada", Gender.F, "Flanged Mace");
            case WARHAMMER -> new Name("Martelo de Guerra", Gender.M, "Warhammer");
            case WAR_AXE -> new Name("Machado de Guerra", Gender.M, "War Axe");
            case CLEAVER -> new Name("Cutelo", Gender.M, "Cleaver");
            case SCYTHE -> new Name("Foice", Gender.F, "Scythe");
            case FORGED_TRIDENT -> new Name("Tridente", Gender.M, "Trident");
            case LANCE -> new Name("Lança de Cavaleiro", Gender.F, "Knight's Lance");
            case DOUBLE_BLADE -> new Name("Lâmina Dupla", Gender.F, "Double Blade");
            case HELMET -> new Name("Capacete", Gender.M, "Helmet");
            case SAMURAI_HELMET -> new Name("Capacete Samurai", Gender.M, "Samurai Helmet");
            case SAMURAI_MASK -> new Name("Máscara Oni", Gender.F, "Oni Mask");
            case SAMURAI_HELMET_MASK -> new Name("Capacete Samurai com Máscara", Gender.M, "Masked Samurai Helmet");
            case CHESTPLATE -> new Name("Peitoral", Gender.M, "Chestplate");
            case LEGGINGS -> new Name("Calças", Gender.FP, "Leggings");
            case BOOTS -> new Name("Botas", Gender.FP, "Boots");
            case SHIELD -> new Name("Escudo", Gender.M, "Shield");
            case HORSE_ARMOR -> new Name("Armadura de Cavalo", Gender.F, "Horse Armor");
            case HORSESHOES -> new Name("Ferraduras", Gender.FP, "Horseshoes");
            case MAIL_COIF -> new Name("Coifa de Malha", Gender.F, "Mail Coif");
            case MAIL_SHIRT -> new Name("Camisa de Malha", Gender.F, "Mail Shirt");
            case MAIL_LEGGINGS -> new Name("Calças de Malha", Gender.FP, "Mail Leggings");
            case MAIL_BOOTS -> new Name("Botas de Malha", Gender.FP, "Mail Boots");
            case CROWN -> new Name("Coroa", Gender.F, "Crown");
            case HALO -> new Name("Auréola", Gender.F, "Halo");
            case HORNS -> new Name("Chifres", Gender.MP, "Horns");
            case SCEPTER -> new Name("Cetro", Gender.M, "Scepter");
        };
    }

    /** Takes each text of the bank: its key, in Portuguese and in English. */
    public interface Sink {
        void add(String key, String portuguese, String english);
    }

    /** Every text of the bank, for the language files. */
    public static void texts(Sink sink) {
        sink.add("legend.metallurgia.epithet", "%1$s %2$s", "of the %2$s %1$s");
        for (ForgedKind kind : ForgedKind.values()) sink.add(kindKey(kind), name(kind).portuguese(), name(kind).english());
        for (Region region : Region.values()) {
            all(sink, "noun." + region.key(), region.nouns);
            all(sink, "adj." + region.key(), region.adjectives);
            story(sink, "line." + region.key(), region.lines);
        }
        for (Altitude altitude : Altitude.values()) all(sink, "adj." + altitude.key(), altitude.adjectives);
        for (Use use : Use.values()) story(sink, "use." + use.key(), use.lines);
    }

    private static void all(Sink sink, String group, String[][] words) {
        for (int i = 0; i < words.length; i++) sink.add("legend.metallurgia." + group + "." + i, words[i][0], words[i][1]);
    }

    /** The word "ele/ela" with its ending in the slot of the plain ending (el + o would be "elo"). */
    private static final Pattern PRONOUN = Pattern.compile("\\b([nd]?)el%1\\$s");

    /**
     * A line of a story. One that says "nele/dele/ele" uses a slot of its own, under a key of its own; its old key stays, with no
     * pronoun, for the items made before (they keep only the four words they were written with).
     */
    private static void story(Sink sink, String group, String[][] lines) {
        for (int i = 0; i < lines.length; i++) {
            String key = "legend.metallurgia." + group + "." + i, portuguese = lines[i][0];
            if (!PRONOUN.matcher(portuguese).find()) {
                sink.add(key, portuguese, lines[i][1]);
                continue;
            }
            sink.add(key, portuguese.replace("nel%1$s", "nesta peça").replace("del%1$s", "desta peça").replace("el%1$s", "esta peça"), lines[i][1]);
            sink.add(key + ".p", PRONOUN.matcher(portuguese).replaceAll("$1el%5\\$s"), lines[i][1]);
        }
    }

    /** The key of a line of a story, as it is written on a new item. */
    public static String storyKey(String group, String[][] lines, int index) {
        String key = "legend.metallurgia." + group + "." + index;
        return PRONOUN.matcher(lines[index][0]).find() ? key + ".p" : key;
    }

    public static String kindKey(ForgedKind kind) {
        return "legend.metallurgia.kind." + kind.name().toLowerCase(Locale.ROOT);
    }

    private LegendWords() {}
}
