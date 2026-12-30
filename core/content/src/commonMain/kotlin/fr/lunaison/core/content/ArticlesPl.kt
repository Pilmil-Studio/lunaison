package fr.lunaison.core.content

/**
 * Artykuły w języku polskim, przetłumaczone z tekstów oryginalnych.
 * Identyczna struktura, identyfikatory i źródła kliniczne (w tym wytyczne PTGiP).
 */
internal object ArticlesPl {

    val cycle = Article(
        id = "cycle",
        title = "Zrozumieć swój cykl",
        summary = "Co dzieje się w trakcie cyklu i dlaczego Twój cykl nie musi wyglądać dokładnie tak jak w podręcznikach.",
        sections = listOf(
            Section(
                "Czym jest cykl?",
                listOf(
                    "Cykl trwa od pierwszego dnia miesiączki do pierwszego dnia kolejnego krwawienia. Pierwszy dzień to dzień wyraźnego krwawienia: samo plamienie się nie liczy.",
                    "W trakcie cyklu stężenie dwóch hormonów wydzielanych przez jajniki, estrogenów i progesteronu, rośnie i spada. Przygotowują one błonę śluzową macicy na ewentualną ciążę. Jeśli do niej nie dojdzie, błona się złuszcza: to właśnie miesiączka.",
                ),
            ),
            Section(
                "Cztery fazy",
                listOf(
                    "Miesiączka: błona śluzowa macicy ulega złuszczeniu. Poziom hormonów jest najniższy.",
                    "Faza folikularna: pęcherzyk dojrzewa w jajniku, a stężenie estrogenów rośnie.",
                    "Owulacja: jajnik uwalnia komórkę jajową. Nie następuje w ściśle określonym dniu.",
                    "Faza lutealna: progesteron dominuje aż do kolejnej miesiączki. Objawy przedmiesiączkowe pojawiają się najczęściej pod koniec tej fazy.",
                ),
            ),
            Section(
                "Cykl 28-dniowy to średnia, a nie reguła",
                listOf(
                    "Badanie ponad 600 000 cykli wykazało średnią długość 29,3 dnia i zaledwie 13% cykli trwających dokładnie 28 dni. Owulacja nie u każdego przypada na 14. dzień: to faza przedowulacyjna różni się najbardziej u poszczególnych osób.",
                    "U dorosłych cykl od 24 do 38 dni oraz krwawienie trwające do 8 dni mieszczą się w normie. Różnica kilku dni między kolejnymi cyklami jest naturalna.",
                    "W okresie dojrzewania, przez pierwsze lata, cykle bywają nieregularne: większość trwa od 21 do 45 dni.",
                ),
            ),
            Section(
                "Jak Lunaison wylicza przewidywania",
                listOf(
                    "Lunaison analizuje Twoje miesiączki i oblicza typową długość ostatnich cykli. Im więcej cykli zapiszesz, tym dokładniejsze są szacunki. Owulację wylicza się na około 13 dni przed kolejnym krwawieniem, ponieważ ta część cyklu jest najbardziej stabilna.",
                    "Te szacunki ułatwiają organizację. Nie służą do zapobiegania ciąży.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.FIGO_2018, Sources.ACOG_ADOLESCENTS_2015),
    )

    val pain = Article(
        id = "douleurs",
        title = "Łagodzenie bólu miesiączkowego",
        summary = "Co ma potwierdzoną skuteczność, co może pomóc i kiedy ból powinien skłonić do wizyty u lekarza.",
        sections = listOf(
            Section(
                "Skąd bierze się ból",
                listOf(
                    "Podczas miesiączki macica wytwarza prostaglandyny. Substancje te powodują jej skurcze, aby usunąć złuszczającą się błonę, a skurcze te wywołują ból. Dlatego leki hamujące wydzielanie prostaglandyn przynoszą ulgę.",
                ),
            ),
            Section(
                "Leki przeciwzapalne",
                listOf(
                    "Niesteroidowe leki przeciwzapalne (NLPZ), takie jak ibuprofen, łagodzą ból skuteczniej niż paracetamol. W badaniach klinicznych wyraźną ulgę odczuła połowa badanych, w porównaniu z niespełna jedną na pięć osób przyjmujących placebo.",
                    "Działają najlepiej przyjęte na samym początku bólu lub krwawienia. Stosuj się do ulotki. Skonsultuj się z lekarzem lub farmaceutą w przypadku chorób żołądka, nerek, astmy czy podejrzenia ciąży.",
                ),
            ),
            Section(
                "Ciepło",
                listOf(
                    "Termofor lub kompres rozgrzewający na podbrzuszu rozluźnia mięśnie. W badaniach efekt był porównywalny ze środkami przeciwbólowymi. Uważaj na oparzenia: nie przykładaj silnego ciepła bezpośrednio na skórę.",
                ),
            ),
            Section(
                "Aktywność fizyczna",
                listOf(
                    "Regularny umiarkowany ruch, około 3 razy w tygodniu po 45-60 minut, może zmniejszyć nasilenie bólu. Spacer, pływanie, joga: wybierz to, co sprawia Ci przyjemność.",
                ),
            ),
            Section(
                "Imbir",
                listOf(
                    "Niewielkie badania sugerują, że sproszkowany imbir przyjmowany w pierwszych dniach krwawienia może zmniejszać ból. Dowody są skromne, ale warto spróbować jako uzupełnienie.",
                ),
            ),
            Section(
                "Tabletka a ból miesiączkowy",
                listOf(
                    "Dwuskładnikowa tabletka antykoncepcyjna umiarkowanie zmniejsza pierwotny ból miesiączkowy (przegląd Cochrane z 21 badań), ale nie usuwa go u każdej osoby i może wywoływać działania niepożądane, takie jak plamienia, bóle głowy lub nudności.",
                    "Krwawienie w przerwie między blistrami to krwawienie z odstawienia, a nie cykl z owulacją. Utrzymujący się ból mimo antykoncepcji hormonalnej wymaga konsultacji lekarskiej, aby nie przeoczyć np. endometriozy.",
                ),
            ),
            Section(
                "Kiedy zgłosić się do lekarza",
                listOf(
                    "Ból miesiączkowy jest częsty, ale ból, który uniemożliwia normalną naukę lub pracę, nie ustępuje po lekach przeciwzapalnych lub nasila się z wiekiem, nie jest czymś naturalnym. Może wskazywać na endometriozę lub inną przyczynę wymagającą leczenia.",
                    "Porozmawiaj o tym z ginekologiem lub położną. Zapisuj swoje dolegliwości w Lunaison: dokładny dziennik jest bezcenną pomocą podczas wizyty.",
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
        title = "Dieta a cykl",
        summary = "Przede wszystkim żelazo. Poza tym rzetelne wskazówki i brak cudownych diet.",
        sections = listOf(
            Section(
                "Żelazo",
                listOf(
                    "Wraz z krwią traci się żelazo. Osoby miesiączkujące potrzebują go więcej: Europejski Urząd ds. Bezpieczeństwa Żywności (EFSA) zaleca 16 mg dziennie jako wartość referencyjną. Obfite miesiączki mogą prowadzić do niedoboru żelaza, zmęczenia i osłabienia.",
                    "Najlepiej przyswajalne żelazo znajduje się w mięsie i rybach. Rośliny strączkowe (soczewica, ciecierzyca), tofu, pełnoziarniste zboża i zielone warzywa również je zawierają. Łącz je z witaminą C (cytrusy, papryka, kiwi) i unikaj picia kawy oraz herbaty w trakcie tych posiłków.",
                    "Nie przyjmuj preparatów żelaza bez zalecenia lekarza: proste badanie krwi wykaże, czy suplementacja jest konieczna.",
                ),
            ),
            Section(
                "Kwasy omega-3",
                listOf(
                    "Kwasy omega-3 obecne w tłustych rybach morskich (sardynki, makrela, łosoś), orzechach włoskich i oleju rzepakowym lub lnianym łagodziły ból w kilku próbach klinicznych. Warto włączyć je do codziennej diety.",
                ),
            ),
            Section(
                "Wapń",
                listOf(
                    "Badanie wykazało, że odpowiednia podaż wapnia zmniejszała objawy zespołu napięcia przedmiesiączkowego. Nabiał, woda wysokozmineralizowana, migdały i tofu to świetne źródła.",
                ),
            ),
            Section(
                "Czego nauka nie potwierdza",
                listOf(
                    "Żaden produkt spożywczy nie likwiduje bólu miesiączkowego jak za dotknięciem czarodziejskiej różdżki, a restrykcyjne diety zmieniające jadłospis w każdej fazie cyklu nie mają potwierdzenia w rzetelnych badaniach. Urozmaicona dieta, nawodnienie i regularne posiłki to najlepsza podstawa.",
                ),
            ),
            Section(
                "Sport a fazy cyklu",
                listOf(
                    "Metaanaliza wydolności sportowej w różnych fazach cyklu wykazuje jedynie bardzo niewielki średni efekt przy dużych różnicach indywidualnych. Dostosowanie wysiłku do realnego samopoczucia sprawdza się lepiej niż sztywny plan pod fazy.",
                ),
            ),
        ),
        sources = listOf(Sources.EFSA_IRON_2015, Sources.OMEGA3_2022, Sources.CALCIUM_PMS_1998, Sources.GINGER_2015, ResearchSources.MCNULTY_EXERCISE_2020),
    )

    val pms = Article(
        id = "spm",
        title = "Zespół napięcia przedmiesiączkowego (PMS)",
        summary = "Objawy dni poprzedzających miesiączkę, co może pomóc i kiedy warto poprosić o wsparcie.",
        sections = listOf(
            Section(
                "O czym mowa",
                listOf(
                    "W dniach przed krwawieniem wiele osób doświadcza tkliwości piersi, wzdęć, zmęczenia, drażliwości lub obniżonego nastroju. Zwykle mijają one w pierwszych dniach miesiączki.",
                    "Zapisywanie ich w Lunaison pozwala sprawdzić, czy powtarzają się w każdym cyklu. Ekran główny podpowiada, jakie objawy pojawiały się wcześniej w Twojej obecnej fazie.",
                ),
            ),
            Section(
                "Co może pomóc",
                listOf(
                    "Regularny ruch, odpowiednia ilość snu i stałe pory posiłków przynoszą ulgę. Odpowiednia dawka wapnia zmniejszała nasilenie objawów w badaniach klinicznych.",
                    "Świadomość, że ten czas nadchodzi, pozwala zaplanować mniej obciążające dni i uprzedzić bliskich, co pozwala uniknąć wielu napięć.",
                ),
            ),
            Section(
                "Kiedy szukać pomocy",
                listOf(
                    "Jeśli Twój nastrój drastycznie spada, a lęk lub złość niszczą relacje lub pracę, skonsultuj się z lekarzem. Ciężką postać, przedmiesiączkowe zaburzenie dysforyczne (PMDD), można skutecznie leczyć. W razie kryzysu psychicznego zadzwoń pod bezpłatny numer 116 123 (Kryzysowy Telefon Zaufania w Polsce) lub 112.",
                ),
            ),
            Section(
                "Zapisywanie dzień po dniu przez dwa cykle",
                listOf(
                    "Z pamięci najlepiej pamięta się trudne dni i łatwo przypisać każde zmęczenie lub zdenerwowanie hormonom. Prowadzenie dziennika przez co najmniej dwa pełne cykle pozwala porównać końcówkę cyklu z jego początkiem.",
                    "Taki obraz pomaga przygotować się do wizyty lekarskiej przy nasilonych objawach lub podejrzeniu PMDD. Dzień bez wpisu nie oznacza braku objawów.",
                ),
            ),
        ),
        sources = listOf(Sources.CALCIUM_PMS_1998, Sources.COCHRANE_EXERCISE_2019, ResearchSources.CPASS_PMDD_2017, ResearchSources.LI_VARIATION_2020),
    )

    val consult = Article(
        id = "consulter",
        title = "Kiedy udać się do lekarza",
        summary = "Sygnały wymagające konsultacji medycznej oraz sytuacje nagłe.",
        sections = listOf(
            Section(
                "Umówienie wizyty",
                listOf(
                    "Skonsultuj się z ginekologiem lub lekarzem rodzinnym, jeśli zauważasz:",
                    "ból, który uniemożliwia codzienne aktywności lub nie ustępuje po lekach przeciwzapalnych;",
                    "krwawienia trwające dłużej niż 8 dni lub tak obfite, że wymagają wymiany podpaski czy tamponu co 1-2 godziny, albo ze skrzepami o średnicy powyżej 2,5 cm;",
                    "cykle u dorosłych regularnie krótsze niż 24 dni lub dłuższe niż 38 dni (21 i 45 dni u nastolatek);",
                    "brak miesiączki przez ponad trzy miesiące (po wykluczeniu ciąży);",
                    "krwawienia między miesiączkami lub po stosunku;",
                    "nietypowe zmęczenie i duszności przy obfitych krwawieniach, mogące świadczyć o anemii z niedoboru żelaza.",
                ),
            ),
            Section(
                "Endometrioza",
                listOf(
                    "Endometrioza dotyka około jednej na dziesięć osób miesiączkujących. Według wytycznych PTGiP i badań, diagnoza trwa średnio od 7 do 12 lat, często przez bagatelizowanie dolegliwości bólowych. Bardzo bolesne miesiączki, ból podczas współżycia czy oddawania moczu w czasie krwawienia to powody, by domagać się rzetelnej diagnostyki.",
                ),
            ),
            Section(
                "Kiedy dzwonić pod numer alarmowy 112",
                listOf(
                    "Nagły, bardzo silny ból podbrzusza, zwłaszcza gdy istnieje możliwość ciąży.",
                    "Bardzo obfite krwawienie z omdleniem, zawrotami głowy lub silną bladością.",
                    "Gorączka połączona z silnym bólem podbrzusza.",
                    "Nagła gorączka, wymioty, biegunka, wysypka przypominająca oparzenie słoneczne lub zasłabnięcie podczas noszenia tamponu lub kubeczka: natychmiast go wyjmij i wezwij pogotowie (podejrzenie wstrząsu toksycznego).",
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
        title = "Środki higieniczne a TSS",
        summary = "Bezpieczne korzystanie z tamponów i kubeczków w celu uniknięcia rzadkiego, lecz groźnego powikłania.",
        sections = listOf(
            Section(
                "Zespół wstrząsu toksycznego (TSS)",
                listOf(
                    "To rzadka infekcja wywołana przez toksynę gronkowca złocistego. Jest związana ze zbyt długim pozostawianiem środków higienicznych wewnątrz ciała.",
                ),
            ),
            Section(
                "Zasady bezpieczeństwa",
                listOf(
                    "Myj ręce przed wymianą i po wymianie podpaski, tamponu lub kubeczka.",
                    "Przestrzegaj maksymalnego czasu noszenia podanego na ulotce i nie przekraczaj go w nocy: do snu lepiej wybrać podpaskę lub majtki menstruacyjne.",
                    "Stosuj najmniejszy stopień chłonności odpowiadający Twojemu krwawieniu i używaj tamponów wyłącznie w trakcie miesiączki.",
                ),
            ),
            Section(
                "Objawy ostrzegawcze",
                listOf(
                    "Nagła gorączka, wymioty, biegunka, wysypka jak po słońcu lub zawroty głowy podczas używania tamponu lub kubeczka: wyjmij produkt i natychmiast wezwij pomoc medyczną.",
                ),
            ),
        ),
        sources = listOf(Sources.ANSES_TSS_2025),
    )

    val predictions = Article(
        id = "previsions",
        title = "Co mówią przewidywania",
        summary = "Wskazówki przydatne w planowaniu, ale w żadnym wypadku nie metoda antykoncepcji.",
        sections = listOf(
            Section(
                "Przedział dat, a nie jeden dzień",
                listOf(
                    "Nawet przy bardzo regularnym cyklu jego długość waha się o kilka dni. Lunaison wskazuje prawdopodobny zakres dat, który staje się dokładniejszy wraz z liczbą zanotowanych cykli.",
                ),
            ),
            Section(
                "To nie jest antykoncepcja",
                listOf(
                    "Owulacji nie da się przewidzieć bezbłędnie: Lunaison szacuje ją na podstawie wcześniejszych miesięcy, z marginesem błędu. Metody kalendarzowe zawodzą: około jedna na cztery osoby zachodzi w ciążę w ciągu roku ich typowego stosowania. W celu zapobiegania ciąży skonsultuj się ze specjalistą.",
                ),
            ),
            Section(
                "Spóźniająca się miesiączka",
                listOf(
                    "Opóźnienie może wynikać ze stresu, podróży, infekcji, wahań wagi, intensywnego sportu, karmienia piersią lub ciąży. Jeśli ciąża jest możliwa, test z moczu jest zwykle wiarygodny od dnia spodziewanej miesiączki.",
                ),
            ),
            Section(
                "Zmienność i brakujące wpisy",
                listOf(
                    "Duże badania populacyjne pokazują wyraźną zmienność między osobami i kolejnymi cyklami. Pusty dzień w aplikacji nigdy nie oznacza braku objawów ani krwawienia.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, ResearchSources.GRIEGER_2020, ResearchSources.LI_VARIATION_2020),
    )

    val partners = Article(
        id = "entourage",
        title = "Dla bliskich i partnerów",
        summary = "Zrozumienie, przez co przechodzi organizm w trakcie cyklu, i jak pomagać bez narzucania się.",
        sections = listOf(
            Section(
                "Warto wiedzieć",
                listOf(
                    "Miesiączka i dni ją poprzedzające mogą wiązać się z realnym bólem, zmęczeniem i zmianami nastroju. Nie są to wymysły ani przesada.",
                    "Każdy cykl i każda osoba są inne. Najlepszym sposobem, by dowiedzieć się, co pomaga, jest spokojne i życzliwe pytanie. Możesz też przeczytać artykuły o bólu miesiączkowym i PMS, aby lepiej zrozumieć, co się dzieje.",
                ),
            ),
            Section(
                "Co często pomaga",
                listOf(
                    "Przejęcie codziennych obowiązków domowych bez czekania na prośbę.",
                    "Zaproponowanie ciepłego kompresu, posiłku, chwili spokoju lub po prostu swojej obecności.",
                    "Unikanie kąśliwych uwag o nastroju: komentarze w stylu « Chyba masz okres » ranią, zamiast pomagać.",
                ),
            ),
            Section(
                "Co może niechcący zranić",
                listOf(
                    "Jakościowe badanie ENDOPART opisuje u partnerów poczucie bezradności, niepokój i brak rzetelnych informacji. Prace nad bólem w relacjach pokazują też, że uznanie cierpienia buduje bliskość, a bagatelizowanie izoluje.",
                    "W praktyce zaufanie chroni pytanie o konkretną potrzebę, akceptacja zmian planów bez pretensji, unikanie nieproszonych rad medycznych oraz niekontrolowanie udostępniania w aplikacji.",
                ),
            ),
            Section(
                "Co otrzymujesz",
                listOf(
                    "Jeśli otrzymujesz wiadomość z Lunaison, to dlatego, że dana osoba sama zdecydowała się ją wysłać w tym momencie. Nic nie jest udostępniane automatycznie. Uszanuj także dni, w których nic nie jest udostępniane: to jej pełne prawo.",
                ),
            ),
        ),
        sources = listOf(ResearchSources.ENDOPART_2017, ResearchSources.CANO_WILLIAMS_PAIN_2010),
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Obserwacja śluzu i temperatury",
        summary = "Jak śledzić oznaki owulacji w Lunaison, co może zaburzać pomiary i jakie są ich granice.",
        sections = listOf(
            Section(
                "Śluz szyjkowy",
                listOf(
                    "Pod wpływem estrogenów wydzielina z szyjki macicy zmienia się w trakcie cyklu. Tuż po miesiączce odczucie jest często suche, a potem śluz staje się kremowy lub lepki.",
                    "Przed owulacją śluz staje się obfitszy, przejrzysty i rozciągliwy, jak surowe białko jaja. Po owulacji progesteron szybko sprawia, że znów staje się suchy lub gęsty.",
                ),
            ),
            Section(
                "Podstawowa temperatura ciała",
                listOf(
                    "Temperaturę mierzy się rano po przebudzeniu, przed wstaniem z łóżka, najlepiej o stałej porze i tym samym termometrem. Po owulacji progesteron podnosi temperaturę spoczynkową o około 0,2 do 0,5 °C aż do kolejnej miesiączki.",
                    "Pojedynczy wynik mogą zaburzyć różne czynniki: gorączka lub infekcja, bardzo krótka albo niespokojna noc, alkohol wieczorem, podróż lub duża zmiana godziny pobudki. W razie potrzeby zanotuj ten kontekst w komentarzu.",
                ),
            ),
            Section(
                "Co Lunaison robi z Twoją temperaturą",
                listOf(
                    "Lunaison szuka trwałego wzrostu: trzech kolejnych pomiarów powyżej sześciu poprzednich, przy czym trzeci jest co najmniej o 0,2 °C wyższy. Potrzeba więc co najmniej sześciu pomiarów przed wzrostem; dni bez pomiaru nie przeszkadzają.",
                    "Wzrost potwierdza po fakcie, że owulacja prawdopodobnie nastąpiła dzień przed pierwszym wysokim pomiarem; nie przewiduje jej. Miesiączka zwykle zaczyna się 10 do 16 dni później. Lunaison przyjmuje 13 dni, dopóki nie zmierzy co najmniej dwóch Twoich cykli, a potem używa Twojej własnej wartości; data następnej miesiączki staje się wtedy dokładniejsza.",
                    "Zafałszowany pomiar (gorączka, krótka noc, alkohol, inna godzina wstania) może wywołać fałszywy wzrost: lepiej go nie zapisywać albo go usunąć. Wartości poza zakresem 35,0–37,8 °C są pomijane.",
                    "To obliczenie nie zastępuje metody poznanej z wykwalifikowaną instruktorką lub instruktorem i nie jest antykoncepcją.",
                ),
            ),
            Section(
                "Do czego służy ta obserwacja",
                listOf(
                    "Oba sygnały pozwalają potwierdzić po fakcie, że owulacja wystąpiła, lub lepiej wyznaczyć dni płodne przy staraniach o ciążę. Sama obserwacja bez ustrukturyzowanej nauki nie jest jednak niezawodną metodą antykoncepcji.",
                ),
            ),
            Section(
                "Termometr bazalny a zegarek lub pierścień",
                listOf(
                    "Zegarki i pierścienie mierzą nocną temperaturę skóry, która często oddaje dwufazowy trend, lecz mocniej zależy od temperatury pokoju i snu. Nie zastępuje porannej temperatury bazalnej w metodzie objawowo-termicznej.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, Sources.FRANK_HERRMANN_2007, ResearchSources.SHILAIH_WEARABLE_2018),
    )

    val transitions = Article(
        id = "transitions",
        title = "Pierwsze miesiączki, odstawienie tabletki i połóg",
        summary = "Dlaczego cykle bywają nieregularne w okresach zmian hormonalnych i jak dostosować Lunaison.",
        sections = listOf(
            Section(
                "Pierwsze lata (okres dojrzewania)",
                listOf(
                    "Przez pierwsze dwa do trzech lat po pierwszej miesiączce komunikacja między mózgiem a jajnikami stopniowo dojrzewa. Cykle trwające od 21 do 45 dni, czasem bez owulacji, mieszczą się w normie dla tego wieku.",
                ),
            ),
            Section(
                "Po odstawieniu antykoncepcji hormonalnej",
                listOf(
                    "Krwawienie podczas przyjmowania tabletki dwuskładnikowej nie jest naturalną miesiączką, lecz krwawieniem z odstawienia w przerwie. Po zakończeniu stosowania powrót owulacji i własnego rytmu cyklu może zająć od kilku tygodni do kilku miesięcy.",
                ),
            ),
            Section(
                "Połóg i karmienie piersią",
                listOf(
                    "Po porodzie powrót miesiączki przebiega bardzo różnie. Wyłączne i częste karmienie piersią często opóźnia owulację, ale pierwsza owulacja może pojawić się jeszcze przed pierwszym krwawieniem.",
                    "W czasie ciąży, karmienia piersią lub ciągłej antykoncepcji wybierz odpowiednią sytuację w Ustawienia > Moja sytuacja: prognozy zostaną wtedy wstrzymane. Gdy cykle wrócą nieregularnie, wybierz zamiast tego „Nieregularne cykle”.",
                ),
            ),
            Section(
                "Perimenopauza",
                listOf(
                    "W okresie przejściowym przed menopauzą długość cykli staje się bardziej zmienna: utrzymujące się różnice o 7 dni lub więcej między kolejnymi cyklami, a następnie przerwy 60-dniowe lub dłuższe, to kryteria opisane w międzynarodowym systemie STRAW+10, często wraz z uderzeniami gorąca, nocnymi potami czy zaburzeniami snu.",
                    "Lunaison nie stawia diagnozy perimenopauzy. Jeśli cykle stają się bardzo zmienne, włączenie opcji „Nieregularne cykle” w ustawieniach ogranicza mylące prognozy i zachowuje czytelny zapis na wizytę.",
                ),
            ),
        ),
        sources = listOf(Sources.ACOG_ADOLESCENTS_2015, Sources.FIGO_2018, Sources.BULL_2019, ResearchSources.STRAW10_2012),
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Tabletka: jak zmniejszyć obciążenie psychiczne",
        summary = "Dlaczego lęk przed pominięciem dawki jest tak częsty, jakie fakty warto znać z wyprzedzeniem i jak odciążyć codzienność.",
        sections = listOf(
            Section(
                "Dlaczego ten niepokój jest tak powszechny",
                listOf(
                    "Pamiętanie o tabletce o stałej porze każdego dnia roku to realne obciążenie psychiczne. Wątpliwość, czy przyjęło się dzisiejszą czy wczorajszą dawkę, zdarza się często. Pominięte tabletki to jedna z przyczyn różnicy między skutecznością przy stosowaniu idealnym a typowym: to nie brak odpowiedzialności.",
                    "Stres nasila się przede wszystkim w niepewności. Gdy nie znasz dokładnego okna tolerancji swojej tabletki ani postępowania w razie opóźnienia, nawet dwudziestominutowy poślizg potrafi wywołać panikę.",
                ),
            ),
            Section(
                "Poznaj swoje zasady zanim zdarzy się pominięcie",
                listOf(
                    "Przeczytaj raz na spokojnie ulotkę swojej tabletki i zapamiętaj jedną liczbę: okno tolerancji. Francuskie ubezpieczenie zdrowotne podaje, że przy tabletce dwuskładnikowej (estrogen i progestagen) antykoncepcja pozostaje skuteczna, jeśli opóźnienie wynosi mniej niż 12 godzin. Przy tabletkach jednoskładnikowych okno to 3 godziny dla lewonorgestrelu i 12 godzin dla dezogestrelu. Zasady mogą się różnić zależnie od tabletki i kraju: rozstrzyga ulotka.",
                    "Świadomość jasnego planu awaryjnego od razu uspokaja: postępuj według ulotki (przyjmij pominiętą tabletkę jak najszybciej i stosuj prezerwatywę przez 7 dni, jeśli jest to zalecane). Po ryzykownym współżyciu antykoncepcja awaryjna pozostaje możliwa przez 3 do 5 dni zależnie od metody, a farmaceuta, położna lub lekarz pomogą bez oceniania.",
                ),
            ),
            Section(
                "Odciąż pamięć w codziennym rytmie",
                listOf(
                    "Opieraj się na nawykach zamiast samej silnej woli. Połącz przyjmowanie tabletki z czynnością wykonywaną automatycznie (mycie zębów, poranna kawa, podłączanie telefonu wieczorem) i trzymaj blister na widoku właśnie tam.",
                    "Pozwól, by pilnowały tego zewnętrzne podpowiedzi. Dni tygodnia nadrukowane na blistrze od razu rozwiewają wątpliwości. W Lunaison na Androidzie stałe przypomnienie utrzymuje powiadomienie przypięte i ponawia je, dopóki nie wybierzesz „Przyjęte” lub „Nie przyjęto”, dzięki czemu odruchowe przesunięcie nie skasuje zadania.",
                    "Jeśli jesteś w związku, ten ciężar nie musi spoczywać na jednej osobie. Wspólne przypomnienie, zapasowe prezerwatywy pod ręką bez zbędnego napięcia czy wspólne wizyty pomagają podzielić odpowiedzialność.",
                ),
            ),
            Section(
                "Gdy stres nadal jest zbyt duży",
                listOf(
                    "Stosowanie tabletki nie powinno oznaczać życia w ciągłym napięciu. Jeśli obawa przed pominięciem wciąż Ci ciąży mimo rutyn i przypomnień, rozmowa z położną lub lekarzem jest w pełni zasadna.",
                    "Czasem dużą ulgę przynosi zmiana pory, wybór preparatu o szerszym oknie tolerancji albo rozważenie metody wymagającej mniej codziennej uwagi (plaster, krążek, implant, wkładka, prezerwatywy lub inne). Dobra antykoncepcja to ta, która pasuje do Twojego życia.",
                ),
            ),
        ),
        sources = listOf(Sources.AMELI_CONTRACEPTION, Sources.TRUSSELL_2011),
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
