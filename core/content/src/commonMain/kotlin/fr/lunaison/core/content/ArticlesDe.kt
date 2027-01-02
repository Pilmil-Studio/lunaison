package fr.lunaison.core.content

/** Artikel auf Deutsch. Kurze Sätze, Alltagssprache zuerst, kein Geviertstrich. */
internal object ArticlesDe {

    val cycle = Article(
        id = "cycle",
        title = "Den eigenen Zyklus verstehen",
        summary = "Was in einem Zyklus passiert und warum deiner nicht dem Lehrbuch entsprechen muss.",
        sections = listOf(
            Section(
                "Was ist ein Zyklus?",
                listOf(
                    "Ein Zyklus dauert vom ersten Tag einer Periode bis zum ersten Tag der nächsten. Tag eins ist der erste Tag mit echter Blutung: leichte Schmierblutungen zählen nicht.",
                    "Während eines Zyklus steigen und sinken zwei Hormone aus den Eierstöcken, Östrogen und Progesteron. Sie bereiten die Gebärmutterschleimhaut (Endometrium) auf eine mögliche Schwangerschaft vor. Ohne Schwangerschaft wird sie abgestoßen: das ist die Periode.",
                ),
            ),
            Section(
                "Die vier Phasen",
                listOf(
                    "Während der Periode: Die Gebärmutterschleimhaut wird abgestoßen. Die Hormone sind am niedrigsten.",
                    "Nach der Periode (Follikelphase): Im Eierstock reift eine Eizelle heran und Östrogen steigt.",
                    "Eisprung: Der Eierstock gibt eine Eizelle frei. Ein festes Datum gibt es dafür nicht.",
                    "Vor der Periode (Lutealphase): Progesteron übernimmt bis zur nächsten Periode. Beschwerden vor der Periode zeigen sich oft am Ende dieser Zeit.",
                ),
            ),
            Section(
                "28 Tage sind ein Durchschnitt, keine Pflicht",
                listOf(
                    "Eine Studie mit über 600 000 Zyklen fand eine mittlere Länge von 29,3 Tagen; nur 13 % dauerten genau 28 Tage. Der Eisprung ist nicht bei allen an Tag 14: Vor allem die Zeit davor schwankt von Person zu Person.",
                    "Bei Erwachsenen liegen Zyklen von 24 bis 38 Tagen und Perioden bis 8 Tage im üblichen Rahmen. Einige Tage Schwankung zwischen zwei Zyklen sind normal.",
                    "In der Jugend, in den ersten Jahren nach der ersten Periode, findet der Körper noch seinen Rhythmus. Zyklen ohne Eisprung sind häufig, und 21 bis 45 Tage sind in diesem Alter normal.",
                ),
            ),
            Section(
                "Sport und Zyklusphasen",
                listOf(
                    "Studien, die viele Ergebnisse zusammenfassen, zeigen nur sehr geringe Unterschiede bei der sportlichen Leistung je nach Phase. Richte dein Training lieber nach deiner heutigen Energie statt nach einem starren Phasenplan.",
                ),
            ),
            Section(
                "Wie Lunaison schätzt",
                listOf(
                    "Lunaison beobachtet deine Perioden und berechnet die übliche Länge deiner letzten Zyklen. Je mehr Zyklen du einträgst, desto verlässlicher wird die Schätzung. Der Eisprung wird etwa 13 Tage vor der nächsten Periode geschätzt, weil dieser letzte Abschnitt wenig schwankt.",
                    "Diese Schätzungen helfen beim Planen. Zur Verhütung sind sie nicht geeignet.",
                ),
            ),
        ),
        sources = ArticlesFr.cycle.sources,
    )

    val pain = Article(
        id = "douleurs",
        title = "Regelschmerzen lindern",
        summary = "Was nachweislich hilft, was unterstützen kann und wann du zum Arzt gehen solltest.",
        sections = listOf(
            Section(
                "Woher die Schmerzen kommen",
                listOf(
                    "Während der Periode zieht sich die Gebärmutter zusammen, um ihre Schleimhaut (Endometrium) abzustoßen. Ausgelöst wird das durch Botenstoffe namens Prostaglandine. Dabei werden Blutgefäße kurz abgedrückt und der Muskel bekommt weniger Sauerstoff, ähnlich wie bei einem Krampf. Deshalb helfen Entzündungshemmer und Wärme oft gut.",
                ),
            ),
            Section(
                "Entzündungshemmer",
                listOf(
                    "Entzündungshemmer wie Ibuprofen wirken oft besser als Paracetamol. In Studien brachten sie etwa der Hälfte der Personen spürbare Linderung, gegenüber weniger als einer von fünf mit Placebo.",
                    "Am besten wirken sie gleich bei Beginn der Schmerzen oder der Blutung. Bitte Packungsbeilage beachten. Frage in Apotheke oder Praxis nach bei Magen-, Nieren- oder Asthmaproblemen, möglicher Schwangerschaft oder anderen Medikamenten.",
                ),
            ),
            Section(
                "Wärme",
                listOf(
                    "Eine Wärmflasche oder ein Wärmepflaster auf dem Unterbauch lindert Schmerzen. In Studien war die Wirkung ähnlich wie bei Entzündungshemmern, auch wenn es noch wenige Studien gibt. Vorsicht vor Verbrennungen: Nie sehr starke Wärme direkt auf die Haut legen.",
                ),
            ),
            Section(
                "Bewegung",
                listOf(
                    "Regelmäßige Bewegung, etwa dreimal 45 bis 60 Minuten pro Woche, kann Regelschmerzen deutlich verringern. Die Belege sind begrenzt, das Risiko aber gering. Spazieren, Schwimmen, Yoga: Wähle, was dir guttut.",
                ),
            ),
            Section(
                "Ingwer",
                listOf(
                    "Einige kleine Studien deuten darauf hin, dass Ingwerpulver an den ersten Tagen Schmerzen mindert. Die Belege sind schwach. Ein Versuch kann sich lohnen, ersetzt aber keine wirksame Behandlung.",
                ),
            ),
            Section(
                "Pille und Schmerzen",
                listOf(
                    "Die Kombinationspille lindert Regelschmerzen im Schnitt mäßig, aber nicht bei allen. Nebenwirkungen sind möglich (Zwischenblutungen, Kopfschmerzen, Übelkeit).",
                    "Die Blutung in der Pillenpause ist keine echte Periode, sondern eine Folge der Hormonpause. Bleiben starke Schmerzen trotz Pille, lass sie ärztlich abklären, um etwa Endometriose nicht zu übersehen.",
                ),
            ),
            Section(
                "Wann zum Arzt?",
                listOf(
                    "Schmerzen sind häufig, aber wenn sie dich von Schule oder Arbeit abhalten, nicht auf Entzündungshemmer ansprechen oder über Jahre stärker werden, sind sie nicht normal. Eine behandelbare Ursache wie Endometriose kann dahinterstecken.",
                    "Sprich mit Ärztin, Arzt oder Hebamme. Einträge in Lunaison helfen in der Sprechstunde.",
                ),
            ),
        ),
        sources = ArticlesFr.pain.sources,
    )

    val food = Article(
        id = "alimentation",
        title = "Ernährung und Periode",
        summary = "Vor allem Eisen. Sonst nur kleine Hinweise und keine Wunderdiät.",
        sections = listOf(
            Section(
                "Eisen",
                listOf(
                    "Durch die Periode verlierst du Eisen. Der europäische Richtwert liegt bei 16 mg pro Tag. Starke Blutungen können die Eisenspeicher (Ferritin) leeren, manchmal auch ohne Blutarmut, was müde und kurzatmig macht.",
                    "Am besten aufgenommen wird Eisen aus Fleisch, Fisch und Meeresfrüchten. Auch Hülsenfrüchte (Linsen, Kichererbsen), Tofu, Vollkorn und grünes Gemüse enthalten Eisen. Kombiniere sie mit Vitamin C (Zitrusfrüchte, Paprika, Kiwi) und vermeide Tee oder Kaffee direkt dazu.",
                    "Nimm Eisenpräparate nicht ohne ärztlichen Rat: Ein Bluttest zeigt, ob du sie brauchst.",
                ),
            ),
            Section(
                "Omega-3",
                listOf(
                    "Omega-3-Fettsäuren aus fettem Fisch (Sardine, Makrele, Lachs), Walnüssen und Rapsöl haben in mehreren Studien Regelschmerzen leicht verringert. In einer abwechslungsreichen Ernährung sind sie unkompliziert und sicher.",
                ),
            ),
            Section(
                "Kalzium",
                listOf(
                    "Eine Studie zeigte, dass genug Kalzium Beschwerden vor der Periode minderte. Milchprodukte, kalziumreiches Wasser, Mandeln, grünes Gemüse und Tofu sind gute Quellen.",
                ),
            ),
            Section(
                "Was wir nicht wissen",
                listOf(
                    "Kein Lebensmittel lässt Regelschmerzen verschwinden. Diäten, die für jede Zyklusphase alles umstellen, haben keine solide Grundlage. Abwechslungsreiche Kost, genug Wasser und regelmäßige Mahlzeiten sind die beste Basis.",
                ),
            ),
        ),
        sources = ArticlesFr.food.sources,
    )

    val pms = Article(
        id = "spm",
        title = "Prämenstruelles Syndrom",
        summary = "Beschwerden in den Tagen vor der Periode, was helfen kann und wann du Hilfe holen solltest.",
        sections = listOf(
            Section(
                "Worum geht es?",
                listOf(
                    "Vor der Periode spüren viele empfindliche Brüste, Völlegefühl, Müdigkeit, Gereiztheit oder gedrückte Stimmung. Meist klingt das in den ersten Tagen der Blutung ab.",
                    "Mit Lunaison erkennst du, ob das in jedem Zyklus wiederkehrt. Die Startseite zeigt häufige Muster der aktuellen Phase.",
                ),
            ),
            Section(
                "Was helfen kann",
                listOf(
                    "Regelmäßige Bewegung, genug Schlaf und feste Mahlzeiten helfen oft. Auch genug Kalzium half in einer Studie. Bei großer Müdigkeit oder Tief kann Eisenmangel mitspielen: Ein Bluttest schafft Klarheit.",
                    "Auch zu wissen, dass diese Tage kommen, hilft: weniger vornehmen oder Bescheid sagen nimmt Druck raus.",
                ),
            ),
            Section(
                "Wann Hilfe holen?",
                listOf(
                    "Wenn die Stimmung stark absackt oder Angst und Wut Beziehungen oder Arbeit belasten, sprich mit einer Ärztin oder einem Arzt. Eine sehr schwere Form (prämenstruelle dysphorische Störung) ist behandelbar. Bei dunklen Gedanken warte nicht: In Deutschland TelefonSeelsorge 0800 111 0 111, europaweit 112.",
                ),
            ),
            Section(
                "Zwei Zyklen lang täglich notieren",
                listOf(
                    "Aus der Erinnerung bleiben vor allem schwere Tage hängen. Tägliche kurze Notizen über mindestens zwei volle Zyklen zeigen den Unterschied zwischen Zyklusende und -anfang.",
                    "Das hilft sehr in der ärztlichen Beratung. Ein leerer Tag bedeutet nie, dass es keine Beschwerden gab.",
                ),
            ),
        ),
        sources = ArticlesFr.pms.sources,
    )

    val consult = Article(
        id = "consulter",
        title = "Wann zum Arzt?",
        summary = "Woran du erkennst, dass ein Termin sinnvoll ist, und wie du dich gut vertreten kannst.",
        sections = listOf(
            Section(
                "Einen Termin vereinbaren",
                listOf(
                    "Bei Hausärztin, Hausarzt, Hebamme oder Gynäkologie, wenn du bemerkst:",
                    "Schmerzen, die deinen Alltag stoppen oder trotz Entzündungshemmern bleiben;",
                    "Perioden länger als 8 Tage, oder so stark, dass du alle 1 bis 2 Stunden wechseln musst, oder Blutklumpen größer als etwa 2,5 cm;",
                    "Zyklen regelmäßig kürzer als 24 oder länger als 38 Tage bei Erwachsenen (21 und 45 Tage bei Jugendlichen);",
                    "mehr als drei Monate keine Periode ohne Schwangerschaft;",
                    "Zwischenblutungen, Blutungen nach dem Sex oder ungewöhnlicher Ausfluss (starker Geruch, Juckreiz, Brennen, gelb oder grün);",
                    "ungewöhnliche Müdigkeit oder Atemnot bei starken Perioden, als Hinweis auf Eisenmangel (auch ohne Blutarmut).",
                ),
            ),
            Section(
                "Den Termin vorbereiten",
                listOf(
                    "Wenn du Sorge hast, nicht ernst genommen zu werden, halte einen kurzen Satz aus deinen Notizen bereit: „Hier sind meine letzten drei Zyklen. Diese Schmerzen halten mich zwei Tage im Monat von der Arbeit ab.“",
                    "Du kannst auch fragen: „Welche Ursachen prüfen wir, und sollten wir meinen Eisenspeicher (Ferritin) testen?“ Eine zweite Meinung einzuholen ist dein Recht.",
                ),
            ),
            Section(
                "Endometriose",
                listOf(
                    "Etwa eine von zehn menstruierenden Personen hat Endometriose. Bis zur Diagnose vergehen oft 7 bis 12 Jahre, weil Schmerzen abgetan werden. Starke Regelschmerzen, Schmerzen beim Sex oder beim Toilettengang während der Periode verdienen Gehör.",
                ),
            ),
            Section(
                "Notruf 112 oder Notaufnahme",
                listOf(
                    "Plötzliche, sehr starke Schmerzen im Unterbauch, besonders bei möglicher Schwangerschaft.",
                    "Sehr starke Blutung mit Schwäche, Schwindel oder Blässe.",
                    "Fieber mit Schmerzen im Unterbauch.",
                    "Plötzliches Fieber, Erbrechen, Hautausschlag oder Schwindel beim Tragen von Tampon oder Tasse: sofort entfernen und 112 rufen (Verdacht auf toxisches Schocksyndrom).",
                ),
            ),
        ),
        sources = ArticlesFr.consult.sources,
    )

    val heavyBleedingCauses = Article(
        id = "fibromes",
        title = "Sehr starke Perioden: Myome und andere Ursachen",
        summary = "Was sehr starke oder lange Blutungen erklären kann und warum es Hilfe gibt.",
        sections = listOf(
            Section(
                "Wann ist eine Blutung zu stark?",
                listOf(
                    "Blutungen über 8 Tage, Wechseln alle 1 bis 2 Stunden, nächtliches Aufstehen oder Klumpen größer als 2,5 cm sollten ärztlich geprüft werden. Das musst du nicht einfach aushalten.",
                ),
            ),
            Section(
                "Häufige Ursachen",
                listOf(
                    "Myome (Fibrome): gutartige Knoten in der Gebärmuttermuskulatur. Sie sind sehr häufig und können starke Perioden oder Druckgefühl im Unterbauch verursachen.",
                    "Polypen: kleine gutartige Wucherungen in der Schleimhaut, die Zwischenblutungen oder stärkere Perioden auslösen können.",
                    "Gerinnungsstörungen (z. B. von-Willebrand-Syndrom): das Blut gerinnt etwas langsamer. Waren deine Perioden von Anfang an sehr stark oder hast du oft blaue Flecken oder Nasenbluten, sprich das an.",
                ),
            ),
            Section(
                "Eisen und Untersuchungen",
                listOf(
                    "Starke Blutungen leeren die Eisenspeicher (Ferritin) und machen müde, reizbar und kurzatmig, oft schon vor einer Blutarmut.",
                    "Ein Bluttest und bei Bedarf ein Ultraschall finden häufig die Ursache. Es gibt Behandlungen, die die Blutung mindern und Eisen auffüllen.",
                ),
            ),
        ),
        sources = ArticlesFr.heavyBleedingCauses.sources,
    )

    val discharge = Article(
        id = "pertes",
        title = "Normaler Ausfluss oder Infektion?",
        summary = "Erkennen, wie sich gesunder Ausfluss im Zyklus ändert und wann du zum Arzt solltest.",
        sections = listOf(
            Section(
                "Normaler Ausfluss",
                listOf(
                    "Weißer oder klarer Ausfluss (Zervixschleim) ist völlig normal: Er reinigt und schützt die Scheide. Im Zyklus verändert er sich von eher trocken zu klar und dehnbar um den Eisprung.",
                    "Er riecht nicht unangenehm und verursacht weder Juckreiz noch Brennen.",
                ),
            ),
            Section(
                "Zeichen für eine mögliche Infektion",
                listOf(
                    "Lass dich ärztlich untersuchen bei starkem Geruch, gelber, grüner oder grauer Farbe oder dick-bröckeliger Konsistenz.",
                    "Auch Juckreiz, Brennen beim Wasserlassen, Unterbauchschmerzen oder Zwischenblutungen sind Gründe für einen Termin. Sexuell übertragbare Infektionen (STI) lassen sich gut testen und behandeln.",
                ),
            ),
            Section(
                "Pflege im Alltag",
                listOf(
                    "Wasche nur außen mit warmem Wasser und milder, unparfümierter Seife. Vermeide parfümierte Gels, Tücher und Scheidenspülungen: Sie stören das natürliche Gleichgewicht.",
                    "In der Schwangerschaft solltest du bei jeder Veränderung von Ausfluss oder Geruch rasch Hebamme oder Arzt informieren.",
                ),
            ),
        ),
        sources = ArticlesFr.discharge.sources,
    )

    val protection = Article(
        id = "protections",
        title = "Hygieneartikel und toxisches Schocksyndrom",
        summary = "Tampons und Tassen sicher nutzen, um ein seltenes aber ernstes Risiko zu senken.",
        sections = listOf(
            Section(
                "Das toxische Schocksyndrom",
                listOf(
                    "Eine seltene Infektion durch ein Gift bestimmter Bakterien (Staphylococcus aureus). Sie hängt damit zusammen, dass Tampon oder Tasse zu lange getragen werden.",
                ),
            ),
            Section(
                "Gute Gewohnheiten",
                listOf(
                    "Hände vor und nach dem Wechseln waschen.",
                    "Maximale Tragedauer laut Packung einhalten und nachts nicht überschreiten: zum Schlafen lieber Binde oder Periodenunterwäsche nutzen.",
                    "Immer die kleinste nötige Saugstärke wählen und Tampons nur während der Periode verwenden.",
                ),
            ),
            Section(
                "Warnzeichen",
                listOf(
                    "Plötzliches Fieber, Erbrechen oder Durchfall, sonnenbrandähnlicher Ausschlag, Schwäche oder Schwindel mit Tampon oder Tasse: sofort entfernen und 112 rufen.",
                ),
            ),
        ),
        sources = ArticlesFr.protection.sources,
    )

    val predictions = Article(
        id = "previsions",
        title = "Was Prognosen leisten können",
        summary = "Nützliche Schätzungen zum Planen, aber keine Verhütungsmethode.",
        sections = listOf(
            Section(
                "Ein Zeitraum, kein festes Datum",
                listOf(
                    "Selbst bei sehr regelmäßigen Zyklen schwankt die Länge um einige Tage. Darum zeigt Lunaison einen wahrscheinlichen Bereich, der mit mehr Einträgen genauer wird.",
                ),
            ),
            Section(
                "Keine Verhütung",
                listOf(
                    "Der Eisprung ist nicht sichtbar: Lunaison schätzt ihn aus deinen Perioden mit Fehlerbereich. Kalendermethoden versagen oft im Alltag: bis zu etwa eine von vier Personen wird in einem Jahr schwanger. Nach einer Geburt kann ein Eisprung auch vor der ersten Periode stattfinden. Für sichere Verhütung lass dich ärztlich beraten.",
                ),
            ),
            Section(
                "Eine Verspätung",
                listOf(
                    "Viele Gründe sind möglich: Stress, Reisen, Krankheit, Gewichtsveränderung, intensiver Sport, Stillzeit oder Schwangerschaft. Ein Urintest ist meist ab dem erwarteten Tag zuverlässig, noch mehr ein paar Tage später.",
                ),
            ),
            Section(
                "Zyklen schwanken natürlich",
                listOf(
                    "Studien mit tausenden Personen zeigen, dass sich Zyklen von Monat zu Monat leicht verändern. Ein Tag ohne Eintrag bedeutet nie, dass es keine Symptome oder Blutung gab.",
                ),
            ),
        ),
        sources = ArticlesFr.predictions.sources,
    )

    val partners = Article(
        id = "entourage",
        title = "Für Partner und Umfeld",
        summary = "Verstehen, was eine Person im Zyklus erlebt, und helfen ohne aufdringlich zu sein.",
        sections = listOf(
            Section(
                "Was wichtig ist",
                listOf(
                    "Die Periode und die Tage davor können echte Schmerzen, Müdigkeit und Stimmungswechsel bringen. Sie sind weder übertrieben noch „nur im Kopf“.",
                    "Jeder Zyklus ist anders. Frag einfach, was hilft. Die Artikel zu Schmerzen und PMS erklären mehr.",
                ),
            ),
            Section(
                "Was oft hilft",
                listOf(
                    "Alltagsaufgaben übernehmen, ohne erst gefragt zu werden.",
                    "Eine Wärmflasche, Essen, Ruhe oder einfach Nähe anbieten.",
                    "Stimmung nicht kommentieren: „Du hast wohl deine Tage“ verletzt mehr als es hilft.",
                ),
            ),
            Section(
                "Was unabsichtlich verletzen kann",
                listOf(
                    "Viele Partner fühlen sich hilflos oder unsicher. Ein einfaches „Ich glaube dir“ und „Was würde dir helfen?“ schafft Vertrauen. Schmerzen herunterzuspielen isoliert.",
                    "Nach konkreten Wünschen fragen, Planänderungen ohne Vorwurf annehmen, keine ungebetenen Medizintipps geben und die App nicht überwachen hilft sehr.",
                ),
            ),
            Section(
                "Was du bekommst",
                listOf(
                    "Wenn dir jemand aus Lunaison schreibt, war das eine bewusste Entscheidung. Nichts wird automatisch geteilt. Respektiere es auch, wenn nichts mehr geteilt wird.",
                ),
            ),
        ),
        sources = ArticlesFr.partners.sources,
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Ausfluss (Schleim) und Temperatur beobachten",
        summary = "Eisprungzeichen in Lunaison verfolgen, Störfaktoren und Grenzen.",
        sections = listOf(
            Section(
                "Der Ausfluss (Zervixschleim)",
                listOf(
                    "Durch Östrogen verändert sich der Schleim im Zyklus. Nach der Periode fühlt es sich oft trocken an, später cremig oder klebrig.",
                    "Um den Eisprung wird er reichlicher, klar und dehnbar wie rohes Eiweiß. Danach macht Progesteron ihn rasch wieder trocken oder fest. Bei starkem Geruch oder Juckreiz lies „Normaler Ausfluss oder Infektion?“.",
                ),
            ),
            Section(
                "Die Aufwachtemperatur (Basaltemperatur)",
                listOf(
                    "Morgens direkt nach dem Aufwachen vor dem Aufstehen messen, möglichst zur gleichen Zeit mit demselben Thermometer. Nach dem Eisprung hebt Progesteron sie um etwa 0,2 bis 0,5 °C.",
                    "Fieber, wenig Schlaf, Alkohol am Vorabend, Reisen oder ungewohnte Aufwachzeiten können einzelne Werte verfälschen.",
                ),
            ),
            Section(
                "Was Lunaison mit deinen Werten macht",
                listOf(
                    "Gesucht wird ein anhaltender Anstieg: drei Werte in Folge über den sechs davor, der dritte mindestens 0,2 °C höher. Lücken vorher stören nicht.",
                    "Ein Anstieg deutet im Nachhinein darauf hin, dass wahrscheinlich ein Eisprung stattgefunden hat, ohne den genauen Tag festzulegen. Die Periode folgt meist 10 bis 16 Tage später. Lunaison nutzt 13 Tage, bis mindestens zwei eigene Zyklen gemessen sind.",
                    "Ein gestörter Wert kann einen falschen Anstieg erzeugen: besser weglassen oder löschen. Werte außerhalb von 35,0–37,8 °C werden ignoriert.",
                    "Diese Rechnung ersetzt keine gelernte Methode und ist keine Verhütung.",
                ),
            ),
            Section(
                "Wofür das gut ist",
                listOf(
                    "Beide Zeichen deuten im Nachhinein auf einen wahrscheinlichen Eisprung hin und helfen bei Kinderwunsch. Ohne Anleitung ist das keine sichere Verhütung.",
                ),
            ),
            Section(
                "Thermometer oder Smartwatch",
                listOf(
                    "Uhren und Ringe messen nachts die Hauttemperatur. Sie zeigt oft den Verlauf in zwei Stufen, schwankt aber stärker mit Raumtemperatur und Schlaf. Sie ersetzt nicht die Aufwachtemperatur.",
                ),
            ),
        ),
        sources = ArticlesFr.symptothermie.sources,
    )

    val transitions = Article(
        id = "transitions",
        title = "Erste Periode, Pille absetzen und Wochenbett",
        summary = "Warum Zyklen bei großen Übergängen unregelmäßig sind und wie du Lunaison anpasst.",
        sections = listOf(
            Section(
                "Die ersten Jahre (Jugend)",
                listOf(
                    "In den zwei bis drei Jahren nach der ersten Periode spielt sich der Körper erst ein. Zyklen von 21 bis 45 Tagen, teils ohne Eisprung, sind dann normal.",
                ),
            ),
            Section(
                "Nach hormoneller Verhütung",
                listOf(
                    "Blutungen unter der Kombinationspille sind keine echte Periode, sondern eine Folge der Pause. Nach dem Absetzen kann es Wochen oder Monate dauern, bis der natürliche Zyklus seinen Rhythmus findet.",
                ),
            ),
            Section(
                "Wochenbett und Stillzeit",
                listOf(
                    "Nach einer Geburt kehrt die Periode sehr unterschiedlich zurück. Häufiges ausschließliches Stillen bremst den Eisprung oft, aber der erste Eisprung kann vor der ersten Periode passieren.",
                    "Wähle in Einstellungen > Meine Situation Schwangerschaft, Stillzeit oder durchgehende Verhütung: dann pausieren die Prognosen. Bei unregelmäßigen Zyklen nutze „Unregelmäßige Zyklen“.",
                ),
            ),
            Section(
                "Perimenopause",
                listOf(
                    "In den Jahren vor den Wechseljahren schwanken Zyklen stärker: Unterschiede von einer Woche oder mehr, später Pausen von zwei Monaten oder länger, teils mit Hitzewallungen, Nachtschweiß oder schlechtem Schlaf.",
                    "Lunaison stellt keine Diagnose. „Unregelmäßige Zyklen“ vermeidet falsche Termine und hält eine klare Übersicht bereit.",
                ),
            ),
        ),
        sources = ArticlesFr.transitions.sources,
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Pille: den Kopf entlasten",
        summary = "Warum die Angst vor dem Vergessen so häufig ist und wie der Alltag leichter wird.",
        sections = listOf(
            Section(
                "Warum diese Sorge so häufig ist",
                listOf(
                    "Das ganze Jahr jeden Tag zur selben Zeit an eine Tablette zu denken kostet Kraft. Zu zweifeln, ob man sie genommen hat, ist ganz normal: Vergessen passiert jedem mal.",
                    "Angst entsteht meist durch Unklarheit. Wer das Zeitfenster nicht kennt, gerät schon bei zwanzig Minuten Verspätung unnötig in Panik.",
                ),
            ),
            Section(
                "Klare Orientierung behalten",
                listOf(
                    "Lies die Packungsbeilage einmal in Ruhe für eine Zahl: das Zeitfenster. Meist bleibt der Schutz unter 12 Stunden bei der Kombinationspille, und 3, 12 oder 24 Stunden (Drospirenon) bei der Minipille je nach Wirkstoff. Frag in der Apotheke nach, wenn du unsicher bist.",
                    "Wurde das Fenster überschritten, schau in den Artikel „Verhütung und Periode“. Nach ungeschütztem Verkehr ist Notfallverhütung je nach Methode bis 3 oder 5 Tage möglich.",
                ),
            ),
            Section(
                "Den Alltag leichter machen",
                listOf(
                    "Verlass dich auf Gewohnheiten statt nur aufs Gedächtnis. Kopple die Einnahme an etwas Tägliches (Zähneputzen, Morgenkaffee, Handy laden) und leg die Packung sichtbar dorthin.",
                    "Die Wochentage auf der Packung nehmen Zweifel sofort weg. Auf Android bleibt die Erinnerung von Lunaison stehen, bis du „Genommen“ oder „Nicht genommen“ tippst.",
                    "In einer Beziehung muss diese Last nicht allein auf dir liegen. Gemeinsame Erinnerungen oder Kondome als Reserve helfen.",
                ),
            ),
            Section(
                "Wenn der Stress zu groß bleibt",
                listOf(
                    "Die Pille sollte nicht ständige Angst bedeuten. Sprich offen mit Hebamme, Ärztin oder Arzt, wenn dir die Sorge zusetzt.",
                    "Eine andere Uhrzeit oder eine andere Methode (Pflaster, Ring, Implantat, Spirale, Kondome) bringt oft spürbare Erleichterung. Die richtige Verhütung passt zu deinem Leben.",
                ),
            ),
        ),
        sources = ArticlesFr.pillCalm.sources,
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, heavyBleedingCauses, discharge, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
