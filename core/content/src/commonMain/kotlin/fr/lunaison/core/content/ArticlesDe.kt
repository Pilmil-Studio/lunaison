package fr.lunaison.core.content

/**
 * Artikel auf Deutsch, übersetzt aus den Originaltexten.
 * Identische Struktur, Identifikatoren und klinische Quellen.
 */
internal object ArticlesDe {

    val cycle = Article(
        id = "cycle",
        title = "Den Zyklus verstehen",
        summary = "Was während eines Zyklus geschieht und warum der eigene nicht zwingend wie im Lehrbuch verläuft.",
        sections = listOf(
            Section(
                "Was ist ein Zyklus?",
                listOf(
                    "Ein Zyklus reicht vom ersten Tag einer Blutung bis zum ersten Tag der nächsten Blutung. Der erste Tag ist der erste Tag einer echten Blutung: leichte Schmierblutungen zählen noch nicht mit.",
                    "Während eines Zyklus steigen und fallen zwei von den Eierstöcken gebildete Hormone: Östrogen und Progesteron. Sie bereiten die Gebärmutterschleimhaut auf eine mögliche Schwangerschaft vor. Bleibt diese aus, wird die Schleimhaut abgestoßen: das ist die Periode.",
                ),
            ),
            Section(
                "Die vier Phasen",
                listOf(
                    "Die Periode: Die Gebärmutterschleimhaut wird abgestoßen. Die Hormone sind auf ihrem Tiefststand.",
                    "Die Follikelphase: Ein Follikel reift im Eierstock heran und das Östrogen steigt an.",
                    "Der Eisprung: Der Eierstock gibt eine Eizelle frei. Dies geschieht nicht an einem festen Kalendertag.",
                    "Die Lutealphase: Progesteron dominiert bis zur nächsten Blutung. Prämenstruelle Symptome treten häufig am Ende dieser Phase auf.",
                ),
            ),
            Section(
                "Der 28-Tage-Zyklus ist ein Durchschnittswert, keine Norm",
                listOf(
                    "Eine Studie mit über 600 000 Zyklen ermittelte eine durchschnittliche Zykluslänge von 29,3 Tagen und nur 13 % Zyklen von exakt 28 Tagen. Der Eisprung findet nicht bei allen am 14. Tag statt: Vor allem die Phase vor dem Eisprung variiert von Mensch zu Mensch.",
                    "Bei Erwachsenen liegen Zyklen von 24 bis 38 Tagen und eine Blutungsdauer von bis zu 8 Tagen im Normalbereich. Schwankungen von wenigen Tagen von Monat zu Monat sind völlig normal.",
                    "In der Jugendzeit sind die Zyklen in den ersten Jahren oft unregelmäßig: Die meisten dauern zwischen 21 und 45 Tagen.",
                ),
            ),
            Section(
                "Wie Lunaison seine Schätzungen berechnet",
                listOf(
                    "Lunaison erfasst deine Perioden und berechnet die übliche Länge deiner letzten Zyklen. Je mehr Zyklen du einträgst, desto verlässlicher wird die Schätzung. Der Eisprung wird etwa 13 Tage vor der nächsten Periode vermutet, da dieser letzte Zyklusabschnitt kaum schwankt.",
                    "Diese Schätzungen helfen bei der Alltagsorganisation. Sie eignen sich ausdrücklich nicht zur Verhütung.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.FIGO_2018, Sources.ACOG_ADOLESCENTS_2015),
    )

    val pain = Article(
        id = "douleurs",
        title = "Regelschmerzen lindern",
        summary = "Was nachweislich hilft, was unterstützen kann und wann Schmerzen ärztlich abgeklärt werden sollten.",
        sections = listOf(
            Section(
                "Woher der Schmerz kommt",
                listOf(
                    "Während der Periode bildet die Gebärmutter Prostaglandine. Diese Botenstoffe sorgen dafür, dass sie sich zusammenzieht, um die Schleimhaut abzustoßen, was Schmerzen verursachen kann. Deshalb sind Wirkstoffe, die Prostaglandine hemmen, besonders wirksam.",
                ),
            ),
            Section(
                "Entzündungshemmende Schmerzmittel",
                listOf(
                    "Nichtsteroidale Antirheumatika (NSAR) wie Ibuprofen lindern Regelschmerzen besser als Paracetamol. In Studien brachten sie rund der Hälfte der Betroffenen spürbare Erleichterung, verglichen mit weniger als einem Fünftel unter Placebo.",
                    "Sie wirken am besten, wenn sie direkt bei Beginn der Schmerzen oder der Blutung eingenommen werden. Beachte stets die Packungsbeilage und halte Rücksprache mit Arzt oder Apotheke bei Magen-, Nierenproblemen, Asthma oder möglicher Schwangerschaft.",
                ),
            ),
            Section(
                "Wärme",
                listOf(
                    "Eine Wärmflasche oder ein Wärmepflaster auf dem Unterbauch entspannt die Muskulatur. In Studien war der lindernde Effekt vergleichbar mit Schmerzmitteln. Vorsicht vor Verbrennungen: Wärme niemals zu heiß direkt auf die ungeschützte Haut auflegen.",
                ),
            ),
            Section(
                "Bewegung",
                listOf(
                    "Regelmäßige körperliche Aktivität, etwa drei Einheiten von 45 bis 60 Minuten pro Woche, kann die Schmerzintensität nachweislich verringern. Spazierengehen, Schwimmen oder sanftes Yoga: Wähle, was dir gut tut.",
                ),
            ),
            Section(
                "Ingwer",
                listOf(
                    "Kleinere Studien weisen darauf hin, dass Ingwerpulver in den ersten Tagen der Blutung Schmerzen lindern kann. Die wissenschaftliche Beweislage ist begrenzt, ein Versuch kann sich aber lohnen.",
                ),
            ),
            Section(
                "Die Pille und Regelschmerzen",
                listOf(
                    "Die Kombinationspille lindert primäre Regelschmerzen im Durchschnitt mäßig (Cochrane-Übersicht mit 21 Studien), beseitigt sie jedoch nicht bei allen und kann Nebenwirkungen wie Zwischenblutungen, Kopfschmerzen oder Übelkeit verursachen.",
                    "Blutungen in der Einnahmepause sind Entzugsblutungen und kein Zyklus mit Eisprung. Anhaltende Schmerzen trotz hormoneller Verhütung sollten ärztlich abgeklärt werden, damit Ursachen wie Endometriose nicht übersehen werden.",
                ),
            ),
            Section(
                "Wann ärztlicher Rat wichtig ist",
                listOf(
                    "Regelschmerzen kommen häufig vor. Schmerzen jedoch, die dich an Schule, Studium oder Arbeit hindern, auf Schmerzmittel nicht ansprechen oder über die Jahre zunehmen, sind nicht normal. Sie können auf Endometriose oder andere behandelbare Ursachen hinweisen.",
                    "Sprich mit deiner gynäkologischen Praxis. Notiere deine Beschwerden in Lunaison: Ein präziser Verlauf ist im Gespräch eine wertvolle Hilfe.",
                ),
            ),
        ),
        sources = listOf(
            Sources.COCHRANE_NSAIDS_2015,
            Sources.HEAT_2018,
            Sources.COCHRANE_EXERCISE_2019,
            Sources.GINGER_2015,
            Sources.ACOG_DYSMENORRHEA_2018,
            Sources.ESHRE_ENDOMETRIOSIS_2022,
            ResearchSources.COCHRANE_COCP_2023,
        ),
    )

    val food = Article(
        id = "alimentation",
        title = "Ernährung und Zyklus",
        summary = "Eisen an erster Stelle. Ansonsten fundierte Orientierung und keine Wunderdiäten.",
        sections = listOf(
            Section(
                "Eisen",
                listOf(
                    "Durch die Blutung geht Eisen verloren. Menstruierende Menschen haben daher einen erhöhten Bedarf: Die Europäische Behörde für Lebensmittelsicherheit (EFSA) empfiehlt 16 mg täglich als Richtwert. Starke Blutungen können zu Eisenmangel führen, der sich durch Müdigkeit und Abgeschlagenheit äußert.",
                    "Am besten verwertbares Eisen findet sich in Fleisch und Fisch. Hülsenfrüchte (Linsen, Kichererbsen), Tofu, Vollkorngetreide und grünes Gemüse sind ebenfalls gute Quellen. Kombiniere sie mit Vitamin C (Zitrusfrüchte, Paprika, Beeren) und trinke keinen Kaffee oder schwarzen Tee zu den Mahlzeiten.",
                    "Nimm Eisenpräparate nie ohne ärztliche Anweisung ein: Ein einfacher Bluttest zeigt zuverlässig, ob Bedarf besteht.",
                ),
            ),
            Section(
                "Omega-3-Fettsäuren",
                listOf(
                    "Omega-3-Fettsäuren aus fettem Fisch (Lachs, Makrele, Hering), Walnüssen und Lein- oder Rapsöl konnten Regelschmerzen in mehreren Studien leicht verringern. Eine ausgewogene Ernährung deckt diesen Bedarf unkompliziert ab.",
                ),
            ),
            Section(
                "Calcium",
                listOf(
                    "Eine Studie zeigte, dass eine ausreichende Calciumzufuhr prämenstruelle Beschwerden mildern kann. Milchprodukte, calciumreiches Mineralwasser, Mandeln, Grünkohl und Tofu sind verlässliche Quellen.",
                ),
            ),
            Section(
                "Was wissenschaftlich nicht belegt ist",
                listOf(
                    "Kein Lebensmittel lässt Schmerzen völlig verschwinden, und Ernährungspläne, die für jede Zyklusphase strikt alles umwerfen, entbehren solider wissenschaftlicher Grundlagen. Regelmäßige Mahlzeiten, ausreichend Wasser und Vielfalt bleiben die beste Basis.",
                ),
            ),
            Section(
                "Sport und Zyklusphasen",
                listOf(
                    "Eine Metaanalyse zur sportlichen Leistung nach Zyklusphase zeigt im Mittel nur einen sehr geringen Effekt bei starken individuellen Unterschieden. Die Belastung an das tatsächliche Befinden anzupassen ist sinnvoller als ein starrer Phasenplan.",
                ),
            ),
        ),
        sources = listOf(Sources.EFSA_IRON_2015, Sources.OMEGA3_2022, Sources.CALCIUM_PMS_1998, Sources.GINGER_2015, ResearchSources.MCNULTY_EXERCISE_2020),
    )

    val pms = Article(
        id = "spm",
        title = "Das prämenstruelle Syndrom",
        summary = "Symptome in den Tagen vor der Blutung, was Linderung verschafft und wann Hilfe nötig ist.",
        sections = listOf(
            Section(
                "Worum es sich handelt",
                listOf(
                    "In den Tagen vor der Periode spüren viele Menschen empfindliche Brüste, ein Völlegefühl, Erschöpfung, Reizbarkeit oder gedrückte Stimmung. Diese Symptome klingen mit dem Einsetzen der Blutung meist rasch ab.",
                    "Indem du sie in Lunaison festhältst, erkennst du, ob sie in jedem Zyklus wiederkehren. Die Startseite zeigt dir an, was für deine aktuelle Phase typisch ist.",
                ),
            ),
            Section(
                "Was helfen kann",
                listOf(
                    "Regelmäßige Bewegung, verlässlicher Schlaf und geregelte Mahlzeiten federn die Beschwerden oft ab. Auch eine gute Calciumversorgung zeigte in Studien positive Effekte.",
                    "Zu wissen, dass diese Tage bevorstehen, nimmt bereits Druck: Plane anstehende Termine etwas lockerer und informiere dein Umfeld.",
                ),
            ),
            Section(
                "Wann professionelle Unterstützung wichtig ist",
                listOf(
                    "Wenn deine Stimmung vor der Blutung massiv einbricht oder Ängste und Wut deinen Alltag belasten, suche ärztlichen Rat. Eine schwere Form, die prämenstruelle dysphorische Störung (PMDS), lässt sich gezielt behandeln. Bei akuten Krisen oder suizidalen Gedanken wende dich sofort an die TelefonSeelsorge unter 116 123 (Deutschland) oder den Notruf 112.",
                ),
            ),
            Section(
                "Tägliche Aufzeichnung über zwei Zyklen",
                listOf(
                    "In der Rückschau fallen belastende Tage besonders auf, und Erschöpfung oder Ärger werden schnell allein den Hormonen zugeschrieben. Ein Tagebuch über mindestens zwei vollständige Zyklen vergleicht das Zyklusende mit dem Zyklusbeginn.",
                    "Das hilft bei der Vorbereitung auf ein Arztgespräch, wenn Beschwerden stark sind oder ein Verdacht auf PMDS besteht. Ein Tag ohne Eintrag bedeutet nicht, dass keine Beschwerden vorlagen.",
                ),
            ),
        ),
        sources = listOf(Sources.CALCIUM_PMS_1998, Sources.COCHRANE_EXERCISE_2019, ResearchSources.CPASS_PMDD_2017, ResearchSources.LI_VARIATION_2020),
    )

    val consult = Article(
        id = "consulter",
        title = "Wann zum Arzt?",
        summary = "Anhaltspunkte für eine fachliche Abklärung und akute Warnsignale.",
        sections = listOf(
            Section(
                "Einen Termin vereinbaren",
                listOf(
                    "Sprich mit deiner Ärztin, deinem Arzt oder deiner Hebamme, wenn du Folgendes bemerkst:",
                    "Schmerzen, die dich im Alltag einschränken oder auf übliche Schmerzmittel nicht ansprechen;",
                    "Blutungen, die länger als 8 Tage anhalten oder so stark sind, dass Binde oder Tampon alle 1 bis 2 Stunden gewechselt werden müssen, oder Blutkoageln größer als 2,5 cm;",
                    "Zyklen, die bei Erwachsenen regelmäßig kürzer als 24 Tage oder länger als 38 Tage sind (21 bis 45 Tage in der Jugend);",
                    "mehr als drei Monate Ausbleiben der Periode außerhalb einer Schwangerschaft;",
                    "Zwischenblutungen oder Blutungen nach dem Geschlechtsverkehr;",
                    "ungewöhnliche Erschöpfung oder Atemnot bei starken Blutungen als mögliches Zeichen von Eisenmangel.",
                ),
            ),
            Section(
                "Endometriose",
                listOf(
                    "Endometriose betrifft etwa jede zehnte menstruierende Person. Bis zur Diagnose vergehen im Schnitt 7 bis 12 Jahre, oft weil Schmerzen fälschlicherweise als normal abgetan werden. Sehr starke Krämpfe, Schmerzen beim Geschlechtsverkehr oder beim Wasserlassen während der Periode sind triftige Gründe, auf einer Abklärung zu bestehen.",
                ),
            ),
            Section(
                "Den Notruf (112) wählen",
                listOf(
                    "Plötzliche, heftigste Schmerzen im Unterbauch, insbesondere wenn eine Schwangerschaft denkbar ist.",
                    "Sehr starke Blutung mit Ohnmacht, Schwindel oder ausgeprägter Blässe.",
                    "Fieber in Verbindung mit Unterleibsschmerzen.",
                    "Plötzliches hohes Fieber, Erbrechen, sonnenbrandähnlicher Hautausschlag oder Kreislaufkollaps beim Tragen eines Tampons oder einer Menstruationstasse: Sofort entfernen und 112 wählen (Verdacht auf toxisches Schocksyndrom).",
                ),
            ),
        ),
        sources = listOf(
            Sources.FIGO_2018,
            Sources.MSD_PARAMETERS,
            Sources.NHS_HEAVY_PERIODS,
            Sources.ACOG_ADOLESCENTS_2015,
            Sources.ENDOMETRIOSIS_2024,
            Sources.ACOG_DYSMENORRHEA_2018,
            Sources.ESHRE_ENDOMETRIOSIS_2022,
            Sources.PTGIP_ENDOMETRIOSIS_2024,
            Sources.AWMF_DGGG_ENDOMETRIOSIS_2020,
            Sources.SANIDAD_ES_ENDOMETRIOSIS_2013,
            Sources.MOZ_UA_ENDOMETRIOSIS_2016,
        ),
    )

    val protection = Article(
        id = "protections",
        title = "Periodenprodukte und TSS",
        summary = "Tampons und Tassen sicher anwenden, um seltene, aber ernste Risiken zu vermeiden.",
        sections = listOf(
            Section(
                "Das toxische Schocksyndrom (TSS)",
                listOf(
                    "TSS ist eine seltene Infektion, die durch Gifte des Bakteriums Staphylococcus aureus ausgelöst wird. Sie steht im Zusammenhang mit zu langem Tragen von internen Periodenprodukten wie Tampons oder Menstruationstassen.",
                ),
            ),
            Section(
                "Wichtige Hygieneregeln",
                listOf(
                    "Wasche dir vor und nach dem Wechseln der Periodenprodukte gründlich die Hände.",
                    "Halte die maximale Tragedauer der Packungsbeilage genau ein und überschreite sie nachts nicht: Nutze zum Schlafen lieber Binden oder Periodenunterwäsche.",
                    "Wähle immer die kleinste Saugstärke, die für deine Blutung ausreicht, und verwende Tampons ausschließlich während der Menstruation.",
                ),
            ),
            Section(
                "Warnzeichen",
                listOf(
                    "Plötzliches Fieber, Erbrechen, Durchfall, sonnenbrandartiger Ausschlag oder Schwindel beim Tragen von Tampons oder Tassen: Produkt sofort entfernen und umgehend den Notdienst rufen.",
                ),
            ),
        ),
        sources = listOf(Sources.ANSES_TSS_2025),
    )

    val predictions = Article(
        id = "previsions",
        title = "Was Prognosen leisten können",
        summary = "Nützliche Schätzungen für die Alltagsplanung, keine Methode zur Empfängnisverhütung.",
        sections = listOf(
            Section(
                "Ein Zeitraum, kein fester Stichtag",
                listOf(
                    "Selbst bei Menschen mit sehr regelmäßigem Zyklus schwankt die Dauer um einige Tage. Lunaison zeigt daher einen wahrscheinlichen Zeitraum an, der sich präzisiert, je mehr Zyklen eingetragen werden.",
                ),
            ),
            Section(
                "Keine Verhütung",
                listOf(
                    "Der Eisprung lässt sich nicht auf den Tag genau vorhersehen: Lunaison schätzt ihn anhand früherer Zyklen mit einer Fehlertoleranz. Kalenderbasierte Methoden versagen in der Praxis häufig: Bis zu eine von vier Personen wird bei typischer Anwendung innerhalb eines Jahres schwanger. Zur Verhütung wende dich an eine gynäkologische Fachberatung.",
                ),
            ),
            Section(
                "Wenn die Periode ausbleibt",
                listOf(
                    "Eine Verzögerung kann viele Ursachen haben: Stress, Reisen, Infekte, Gewichtsveränderungen, intensiver Sport, Stillzeit oder Schwangerschaft. Ist eine Schwangerschaft möglich, liefert ein Urintest ab dem Fälligkeitstag meist ein verlässliches Ergebnis.",
                ),
            ),
            Section(
                "Schwankungen und fehlende Einträge",
                listOf(
                    "Große Studien zeigen deutliche Unterschiede zwischen Personen und zwischen einzelnen Zyklen. Ein leerer Tag in der App bedeutet niemals automatisch, dass keine Symptome oder Blutungen auftraten.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, ResearchSources.GRIEGER_2020, ResearchSources.LI_VARIATION_2020),
    )

    val partners = Article(
        id = "entourage",
        title = "Für Partner und Bezugspersonen",
        summary = "Verstehen, was der Körper im Zyklus leistet, und aufmerksam unterstützen, ohne aufdringlich zu sein.",
        sections = listOf(
            Section(
                "Hintergrundwissen",
                listOf(
                    "Die Periode und die Tage davor können mit realen Schmerzen, Erschöpfung und Stimmungsschwankungen einhergehen. Das ist weder Einbildung noch Übertreibung.",
                    "Jeder Zyklus verläuft anders und jeder Mensch reagiert individuell. Was wirklich hilft, erfährt man am besten durch offenes, zugewandtes Nachfragen. Du kannst auch die Artikel über Regelschmerzen und PMS lesen, um besser zu verstehen, was passiert.",
                ),
            ),
            Section(
                "Was oft entlastet",
                listOf(
                    "Alltagsaufgaben übernehmen, ohne erst auf Aufforderung zu warten.",
                    "Eine Wärmflasche, eine stärkende Mahlzeit, Ruhe oder einfach verlässliche Gesellschaft anbieten.",
                    "Die Stimmung nicht abwertend kommentieren: Bemerkungen wie « Hast du etwa deine Tage? » verletzen, statt zu helfen.",
                ),
            ),
            Section(
                "Was ungewollt verletzen kann",
                listOf(
                    "Die qualitative ENDOPART-Studie beschreibt bei Partnern häufig Hilflosigkeit, Sorge und fehlende Informationen. Forschung zu Schmerz in Partnerschaften zeigt zudem, dass Validierung Nähe fördert, während Herunterspielen oder fehlende Anerkennung eher isolieren.",
                    "Im Alltag helfen konkrete Nachfragen, Verständnis bei geänderten Plänen ohne Vorwürfe, der Verzicht auf ungebetene medizinische Ratschläge und Respekt davor, dass das Teilen in der App nie überwacht oder eingefordert wird.",
                ),
            ),
            Section(
                "Was geteilt wird",
                listOf(
                    "Wenn dir jemand eine Nachricht aus Lunaison sendet, geschieht das immer ganz bewusst und manuell in diesem Moment. Es wird nichts automatisch übertragen. Respektiere auch Tage, an denen nichts geteilt wird: Das ist das gute Recht der Person.",
                ),
            ),
        ),
        sources = listOf(ResearchSources.ENDOPART_2017, ResearchSources.CANO_WILLIAMS_PAIN_2010),
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Zervixschleim und Basaltemperatur beobachten",
        summary = "Wie man Eisprungzeichen in Lunaison verfolgt, was die Werte verfälschen kann und wo die Grenzen liegen.",
        sections = listOf(
            Section(
                "Der Zervixschleim",
                listOf(
                    "Unter dem Einfluss von Östrogenen verändert sich das Sekret des Gebärmutterhalses im Laufe des Zyklus. Direkt nach der Periode fühlt es sich oft trocken an, danach wird der Schleim cremig oder zäh.",
                    "Kurz vor dem Eisprung wird der Schleim reichlicher, klar und spinnbar, ähnlich wie rohes Eiweiß. Nach dem Eisprung macht das Progesteron ihn rasch wieder trocken oder dickflüssig.",
                ),
            ),
            Section(
                "Die Basaltemperatur",
                listOf(
                    "Die Basaltemperatur wird morgens direkt nach dem Aufwachen vor dem Aufstehen gemessen, idealerweise zur gleichen Uhrzeit mit demselben Thermometer. Nach dem Eisprung hebt Progesteron die Ruhetemperatur um etwa 0,2 bis 0,5 °C bis zur nächsten Periode an.",
                    "Mehrere Faktoren können einen einzelnen Wert verfälschen: Fieber oder Infekt, eine sehr kurze oder unruhige Nacht, Alkohol am Vorabend, Reisen oder eine stark verschobene Aufwachzeit. Notiere diesen Kontext bei Bedarf im Kommentar.",
                ),
            ),
            Section(
                "Was Lunaison mit deiner Temperatur macht",
                listOf(
                    "Lunaison sucht einen anhaltenden Anstieg: drei Messwerte in Folge über den sechs vorherigen, der dritte mindestens 0,2 °C höher. Es braucht also mindestens sechs Messwerte vor dem Anstieg; Tage ohne Messung stören nicht.",
                    "Ein Anstieg bestätigt im Nachhinein, dass der Eisprung wahrscheinlich am Tag vor dem ersten hohen Messwert stattfand; er sagt ihn nicht voraus. Die Periode folgt meist 10 bis 16 Tage später. Lunaison rechnet mit 13 Tagen, bis sie mindestens zwei deiner Zyklen gemessen hat, und nutzt danach deinen eigenen Wert; das Datum der nächsten Periode wird dann genauer.",
                    "Ein verfälschter Messwert (Fieber, kurze Nacht, Alkohol, verschobene Aufwachzeit) kann einen falschen Anstieg erzeugen: Besser nicht eintragen oder löschen. Werte außerhalb von 35,0–37,8 °C werden ignoriert.",
                    "Diese Berechnung ersetzt keine Methode, die man mit einer ausgebildeten Fachperson gelernt hat, und ist keine Verhütung.",
                ),
            ),
            Section(
                "Wozu diese Beobachtung dient",
                listOf(
                    "Beide Hinweise helfen, im Nachhinein zu bestätigen, ob ein Eisprung stattgefunden hat, oder bei Kinderwunsch das fruchtbare Fenster besser einzugrenzen. Ohne strukturierte Schulung ist die Selbstbeobachtung allein jedoch keine zuverlässige Verhütungsmethode.",
                ),
            ),
            Section(
                "Basalthermometer oder Wearable",
                listOf(
                    "Uhren und Ringe messen die nächtliche Hauttemperatur, die oft einen zweiphasigen Verlauf zeigt, aber stärker von Raumtemperatur und Schlaf beeinflusst wird. Sie ersetzt nicht die Aufwachtemperatur für eine symptothermale Methode.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, Sources.FRANK_HERRMANN_2007, ResearchSources.SHILAIH_WEARABLE_2018),
    )

    val transitions = Article(
        id = "transitions",
        title = "Erste Periode, Pille absetzen und Postpartum",
        summary = "Warum Zyklen in hormonellen Übergangsphasen unregelmäßig sind und wie man Lunaison anpasst.",
        sections = listOf(
            Section(
                "Die ersten Jahre (Jugendalter)",
                listOf(
                    "In den ersten zwei bis drei Jahren nach der ersten Periode reift das Zusammenspiel zwischen Gehirn und Eierstöcken schrittweise heran. Zyklen zwischen 21 und 45 Tagen, teils auch ohne Eisprung, gehören in diesem Alter zum normalen Rahmen.",
                ),
            ),
            Section(
                "Nach dem Absetzen hormoneller Verhütung",
                listOf(
                    "Blutungen unter der Kombinationspille sind keine natürlichen Perioden, sondern Entzugsblutungen in der Einnahmepause. Nach dem Absetzen können Eisprung und eigener Zyklus einige Wochen bis mehrere Monate brauchen, bis sie ihren Rhythmus finden.",
                ),
            ),
            Section(
                "Nach der Geburt und in der Stillzeit",
                listOf(
                    "Nach einer Entbindung setzt die Periode sehr unterschiedlich wieder ein. Häufiges, ausschließliches Stillen verzögert oft den Eisprung, doch ein erster Eisprung kann bereits vor der ersten Blutung stattfinden.",
                    "Während Schwangerschaft, Stillzeit oder durchgehender Verhütung wählst du in Einstellungen > Meine Situation die passende Situation: Die Vorhersagen werden dann pausiert. Wenn die Zyklen unregelmäßig wieder einsetzen, wähle stattdessen „Unregelmäßige Zyklen“.",
                ),
            ),
            Section(
                "Perimenopause",
                listOf(
                    "In der Übergangszeit vor der Menopause schwankt die Zykluslänge oft stärker: anhaltende Sprünge von 7 Tagen oder mehr zwischen aufeinanderfolgenden Zyklen und später Abstände von 60 Tagen oder mehr ohne Blutung sind Anhaltspunkte der internationalen STRAW+10-Kriterien, häufig begleitet von Hitzewallungen, Nachtschweiß oder schlechterem Schlaf.",
                    "Lunaison stellt keine Perimenopause-Diagnose. Wenn die Zyklen sehr wechselhaft werden, vermeidet der Modus „Unregelmäßige Zyklen“ irreführende Prognosen und erhält zugleich einen klaren Verlauf für die Beratung.",
                ),
            ),
        ),
        sources = listOf(Sources.ACOG_ADOLESCENTS_2015, Sources.FIGO_2018, Sources.BULL_2019, ResearchSources.STRAW10_2012),
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Pille: mentale Last verringern",
        summary = "Warum die Angst vor dem Vergessen so verbreitet ist, welche Fakten Ruhe geben und wie sich der Alltag entlasten lässt.",
        sections = listOf(
            Section(
                "Warum diese Sorge so häufig ist",
                listOf(
                    "Jeden Tag des Jahres zu einer festen Zeit an eine Tablette zu denken, bedeutet eine echte mentale Belastung. Zu zweifeln, ob man die heutige oder gestrige Tablette genommen hat, ist häufig. Vergessene Tabletten gehören zu den Gründen für den Unterschied zwischen der Wirksamkeit bei perfekter und bei typischer Anwendung: Das ist keine Nachlässigkeit.",
                    "Unruhe wächst vor allem aus Unsicherheit. Wer das genaue Zeitfenster der eigenen Pille oder das Vorgehen bei einer Verspätung nicht kennt, gerät schon bei zwanzig Minuten Verzug schnell in Panik.",
                ),
            ),
            Section(
                "Die eigenen Eckdaten vorab kennen",
                listOf(
                    "Schau einmal in Ruhe in die Packungsbeilage und merk dir eine einzige Zahl: das Einnahmefenster. Laut der französischen Krankenversicherung bleibt die Verhütung mit einer Kombinationspille (Östrogen und Gestagen) bei weniger als 12 Stunden Verspätung wirksam. Bei reinen Gestagenpillen beträgt das Fenster 3 Stunden mit Levonorgestrel und 12 Stunden mit Desogestrel. Die Regeln können je nach Pille und Land abweichen: Maßgeblich ist deine Packungsbeilage.",
                    "Zu wissen, dass es einen klaren Plan B gibt, nimmt sofort Druck heraus: Folge der Packungsbeilage (vergessene Tablette nachnehmen und bei Bedarf 7 Tage zusätzlich mit Kondom verhüten). Nach einer riskanten Lücke ist je nach Methode bis zu 3 bis 5 Tage lang eine Notfallverhütung möglich, und Apotheken, Hebammen, Ärztinnen, Ärzte oder Beratungsstellen helfen ohne Vorwürfe.",
                ),
            ),
            Section(
                "Den Alltag spürbar entlasten",
                listOf(
                    "Verlass dich auf feste Routinen statt auf reine Willenskraft. Kopple die Einnahme an eine Handlung, die ohnehin automatisch abläuft (Zähneputzen, Morgenkaffee, Handy abends laden) und leg den Blister sichtbar genau dorthin.",
                    "Lass äußere Hilfen mitdenken. Die Wochentage auf dem Blister klären Zweifel auf einen Blick. In Lunaison hält unter Android die dauerhafte Erinnerung die Benachrichtigung angeheftet und meldet sich wieder, bis du „Genommen“ oder „Nicht genommen“ antippst, sodass ein reflexhaftes Wegwischen sie nicht löscht.",
                    "In einer Partnerschaft muss diese Verantwortung nicht allein auf einer Person lasten. Eine geteilte Erinnerung, griffbereite Ersatzkondome ohne Drama oder gemeinsame Arzttermine verteilen die Last.",
                ),
            ),
            Section(
                "Wenn der Stress trotzdem zu groß bleibt",
                listOf(
                    "Die Pille zu nehmen sollte nicht bedeuten, ständig angespannt zu sein. Wenn die Sorge vor dem Vergessen trotz Routinen und Erinnerungen bestehen bleibt, ist es völlig legitim, das mit einer Hebamme oder Ärztin bzw. einem Arzt zu besprechen.",
                    "Manchmal helfen schon eine andere Uhrzeit, ein Präparat mit größerem Zeitfenster oder eine Methode mit weniger täglicher Verantwortung (Pflaster, Vaginalring, Implantat, Spirale, Kondome oder andere). Die richtige Verhütung ist schlicht die, die zu deinem Alltag passt.",
                ),
            ),
        ),
        sources = listOf(Sources.AMELI_CONTRACEPTION, Sources.TRUSSELL_2011),
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
