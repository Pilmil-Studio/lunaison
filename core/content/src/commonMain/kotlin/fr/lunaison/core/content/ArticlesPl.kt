package fr.lunaison.core.content

/** Artykuły po polsku. Krótkie zdania, najpierw język codzienny, bez pauzy em-dash. */
internal object ArticlesPl {

    val cycle = Article(
        id = "cycle",
        title = "Zrozumieć swój cykl",
        summary = "Co dzieje się podczas cyklu i dlaczego Twój nie musi wyglądać jak z podręcznika.",
        sections = listOf(
            Section(
                "Czym jest cykl?",
                listOf(
                    "Cykl trwa od pierwszego dnia jednej miesiączki do pierwszego dnia następnej. Pierwszy dzień to pierwszy dzień prawdziwego krwawienia: lekkie plamienie się nie liczy.",
                    "W trakcie cyklu dwa hormony wytwarzane przez jajniki, estrogeny i progesteron, rosną i spadają. Przygotowują błonę śluzową macicy (endometrium) na ewentualną ciążę. Bez ciąży błona się złuszcza: to właśnie miesiączka.",
                ),
            ),
            Section(
                "Cztery fazy",
                listOf(
                    "Podczas miesiączki: błona śluzowa macicy się złuszcza. Hormony są najniżej.",
                    "Po miesiączce (faza folikularna): w jajniku przygotowuje się komórka jajowa i rośnie poziom estrogenów.",
                    "Owulacja: jajnik uwalnia komórkę jajową. Nie ma stałego dnia.",
                    "Przed miesiączką (faza lutealna): progesteron przejmuje kontrolę aż do kolejnej miesiączki. Dolegliwości przedmiesiączkowe pojawiają się często pod koniec tego czasu.",
                ),
            ),
            Section(
                "28 dni to średnia, nie norma",
                listOf(
                    "Badanie ponad 600 000 cykli wykazało średnią długość 29,3 dnia i tylko 13 % cykli dokładnie 28-dniowych. Owulacja nie wypada u wszystkich w 14. dniu: najbardziej różni się czas przed owulacją.",
                    "U dorosłych cykl trwający 24 do 38 dni i miesiączka do 8 dni mieszczą się w typowych ramach. Kilka dni różnicy między cyklami jest normalne.",
                    "W okresie dojrzewania, przez pierwsze lata po pierwszej miesiączce, ciało dopiero szuka swojego rytmu. Cykle bez owulacji są częste, a długość 21 do 45 dni jest w tym wieku normalna.",
                ),
            ),
            Section(
                "Sport i fazy cyklu",
                listOf(
                    "Badania zbierające wiele wyników pokazują, że wydolność sportowa prawie nie zmienia się w zależności od fazy cyklu. Lepiej dopasować wysiłek do dzisiejszej energii niż trzymać się sztywnego planu faz.",
                ),
            ),
            Section(
                "Jak Lunaison szacuje terminy",
                listOf(
                    "Lunaison obserwuje Twoje miesiączki i oblicza zwykłą długość ostatnich cykli. Im więcej cykli zapiszesz, tym pewniejsza prognoza. Owulacja jest szacowana około 13 dni przed następną miesiączką, bo ta część cyklu mało się zmienia.",
                    "Te szacunki pomagają w planowaniu. Nie służą do unikania ciąży.",
                ),
            ),
        ),
        sources = ArticlesFr.cycle.sources,
    )

    val pain = Article(
        id = "douleurs",
        title = "Łagodzenie bólu miesiączkowego",
        summary = "Co ma potwierdzone działanie, co może pomóc i kiedy warto iść do lekarza.",
        sections = listOf(
            Section(
                "Skąd bierze się ból",
                listOf(
                    "Podczas miesiączki macica kurczy się, by wydalić błonę śluzową (endometrium), pod wpływem naturalnych substancji zwanych prostaglandynami. Skurcze na chwilę uciskają naczynia krwionośne i mięśniowi brakuje tlenu, jak przy silnym skurczu. Dlatego leki przeciwzapalne i ciepło dobrze łagodzą ból.",
                ),
            ),
            Section(
                "Leki przeciwzapalne",
                listOf(
                    "Leki przeciwzapalne, takie jak ibuprofen, zwykle pomagają lepiej niż paracetamol. W badaniach przynosiły wyraźną ulgę około połowie osób, wobec mniej niż jednej na pięć przy placebo.",
                    "Najlepiej działają wzięte od razu na początku bólu lub miesiączki. Przestrzegaj ulotki. Zapytaj farmaceutę lub lekarza przy problemach z żołądkiem, nerkami, astmą, możliwej ciąży lub innych lekach.",
                ),
            ),
            Section(
                "Ciepło",
                listOf(
                    "Termofor lub plaster rozgrzewający na podbrzuszu łagodzi ból. W badaniach efekt był zbliżony do leków przeciwzapalnych, choć badań jest wciąż mało. Uważaj na oparzenia: nigdy nie przykładaj bardzo gorącego źródła bezpośrednio do skóry.",
                ),
            ),
            Section(
                "Ruch",
                listOf(
                    "Regularna aktywność fizyczna, około trzy sesje po 45 do 60 minut tygodniowo, może wyraźnie zmniejszyć ból miesiączkowy. Dowody są umiarkowane, ale ryzyko małe. Spacer, pływanie, joga: wybierz to, co Ci odpowiada.",
                ),
            ),
            Section(
                "Imbir",
                listOf(
                    "Kilka małych badań sugeruje, że sproszkowany imbir w pierwszych dniach zmniejsza ból. Dowody są słabe. Można spróbować, ale nie zastąpi skutecznego leczenia.",
                ),
            ),
            Section(
                "Tabletki a ból",
                listOf(
                    "Tabletka dwuskładnikowa średnio umiarkowanie zmniejsza ból miesiączkowy, ale nie u każdego. Może też dawać działania niepożądane (nieregularne krwawienia, bóle głowy, nudności).",
                    "Krwawienie w przerwie między opakowaniami nie jest prawdziwą miesiączką: wynika z przerwy w hormonach. Jeśli ból mimo tabletek się utrzymuje, warto go skonsultować.",
                ),
            ),
            Section(
                "Kiedy iść do lekarza",
                listOf(
                    "Bolesne miesiączki są częste, ale ból, który zatrzymuje w domu, nie ustępuje po lekach przeciwzapalnych lub nasila się z latami, nie jest normalny. Może oznaczać endometriozę lub inną przyczynę, którą da się leczyć.",
                    "Porozmawiaj z lekarzem, położną lub ginekologiem. Zapisuj bóle w Lunaison: czytelna historia bardzo pomaga na wizycie.",
                ),
            ),
        ),
        sources = ArticlesFr.pain.sources,
    )

    val food = Article(
        id = "alimentation",
        title = "Dieta i miesiączka",
        summary = "Przede wszystkim żelazo. Co do reszty: skromne wskazówki i bez cudownych diet.",
        sections = listOf(
            Section(
                "Żelazo",
                listOf(
                    "Podczas miesiączki tracisz żelazo. Europejska norma dzienna to 16 mg. Obfite miesiączki mogą wyczerpać zapasy żelaza (ferrytynę), czasem nawet bez anemii, co powoduje zmęczenie i zadyszkę.",
                    "Najlepiej wchłania się żelazo z mięsa, ryb i owoców morza. Rośliny strączkowe (soczewica, ciecierzyca), tofu, pełne ziarna i zielone warzywa też je zawierają. Łącz je z witaminą C (cytrusy, papryka, kiwi) i unikaj herbaty czy kawy podczas posiłku.",
                    "Nie bierz suplementów żelaza bez porady lekarza: proste badanie krwi pokaże, czy są potrzebne.",
                ),
            ),
            Section(
                "Omega-3",
                listOf(
                    "Kwasy omega-3 z tłustych ryb (sardynka, makrela, łosoś), orzechów włoskich i oleju rzepakowego nieco zmniejszały ból miesiączkowy w kilku badaniach. Warto włączyć je do urozmaiconej diety.",
                ),
            ),
            Section(
                "Wapń",
                listOf(
                    "Jedno badanie pokazało, że dobry poziom wapnia zmniejszał dolegliwości przed miesiączką. Nabiał, woda bogata w wapń, migdały, zielone warzywa i tofu to dobre źródła.",
                ),
            ),
            Section(
                "Czego nie wiemy",
                listOf(
                    "Żaden produkt nie usuwa bólu miesiączkowego, a diety zmieniające cały jadłospis na każdą fazę cyklu nie mają solidnych dowodów. Urozmaicona dieta, woda i regularne posiłki to najlepsza podstawa.",
                ),
            ),
        ),
        sources = ArticlesFr.food.sources,
    )

    val pms = Article(
        id = "spm",
        title = "Zespół napięcia przedmiesiączkowego",
        summary = "Objawy w dniach przed miesiączką, co może pomóc i kiedy prosić o wsparcie.",
        sections = listOf(
            Section(
                "O czym mówimy",
                listOf(
                    "W dniach przed miesiączką wiele osób odczuwa tkliwe piersi, wzdęcia, zmęczenie, drażliwość lub obniżony nastrój. Objawy zwykle mijają w pierwszych dniach krwawienia.",
                    "Zapisywanie ich w Lunaison pozwala zobaczyć, czy wracają co cykl. Ekran główny pokazuje częste objawy w obecnej fazie.",
                ),
            ),
            Section(
                "Co może pomóc",
                listOf(
                    "Regularny ruch, dobry sen i regularne posiłki często pomagają. Dobry poziom wapnia również pomógł w badaniu. Jeśli bardzo doskwiera Ci zmęczenie lub smutek, niedobór żelaza może się dokładać: badanie krwi to sprawdzi.",
                    "Świadomość, że ten czas się zbliża, też ułatwia: lżejszy plan dnia lub uprzedzenie bliskich zmniejsza napięcie.",
                ),
            ),
            Section(
                "Kiedy szukać pomocy",
                listOf(
                    "Jeśli nastrój załamuje się w tych dniach, albo lęk i złość niszczą relacje lub pracę, porozmawiaj z lekarzem. Bardzo silna postać (przedmiesiączkowe zaburzenie dysforyczne) jest uleczalna. Jeśli pojawiają się czarne myśli, nie czekaj: zadzwoń pod 116 123 (Polska) lub 112 w Europie.",
                ),
            ),
            Section(
                "Notowanie dzień po dniu przez dwa cykle",
                listOf(
                    "Pamięć najlepiej trzyma trudne dni i łatwo zrzucić wszystko na hormony. Codzienne krótkie notatki przez co najmniej dwa pełne cykle pomagają porównać koniec cyklu z jego początkiem.",
                    "To bardzo przydatne na wizycie lekarskiej. Pusty dzień nigdy nie oznacza braku objawów.",
                ),
            ),
        ),
        sources = ArticlesFr.pms.sources,
    )

    val consult = Article(
        id = "consulter",
        title = "Kiedy udać się do lekarza",
        summary = "Sygnały wymagające porady lekarskiej i jak zadbać, by zostać wysłuchaną.",
        sections = listOf(
            Section(
                "Umów wizytę",
                listOf(
                    "U lekarza rodzinnego, położnej lub ginekologa, jeśli zauważysz:",
                    "ból, który uniemożliwia codzienne zajęcia lub nie ustępuje po lekach przeciwzapalnych;",
                    "miesiączki trwające dłużej niż 8 dni, lub tak obfite, że zmieniasz ochronę co 1 do 2 godzin, albo skrzepy większe niż ok. 2,5 cm;",
                    "cykle regularnie krótsze niż 24 dni lub dłuższe niż 38 dni u dorosłych (21 i 45 dni u nastolatek);",
                    "brak miesiączki przez ponad trzy miesiące bez ciąży;",
                    "krwawienia między miesiączkami lub po stosunku, albo nietypową wydzielinę (silny zapach, świąd, pieczenie, kolor żółty lub zielony);",
                    "nietypowe zmęczenie lub zadyszkę przy obfitych miesiączkach, możliwy znak niedoboru żelaza (nawet bez anemii).",
                ),
            ),
            Section(
                "Przygotowanie do wizyty",
                listOf(
                    "Jeśli obawiasz się, że ból zostanie zlekceważony, przygotuj jedno krótkie zdanie z notatek: „Oto moje trzy ostatnie cykle. Ten ból wyłącza mnie z pracy na dwa dni w miesiącu.”",
                    "Możesz też zapytać: „Jakie przyczyny sprawdzamy i czy warto zbadać poziom żelaza (ferrytynę)?” Masz prawo poprosić o drugą opinię.",
                ),
            ),
            Section(
                "Endometrioza",
                listOf(
                    "Endometrioza dotyczy około jednej na dziesięć miesiączkujących osób. Diagnoza wciąż zajmuje średnio 7 do 12 lat, często bo ból jest bagatelizowany. Bardzo bolesne miesiączki, ból przy stosunku lub podczas korzystania z toalety w trakcie miesiączki zasługują na wysłuchanie.",
                ),
            ),
            Section(
                "Zadzwoń pod 112 lub jedź na SOR",
                listOf(
                    "Nagły, bardzo silny ból w dole brzucha, zwłaszcza jeśli możliwa jest ciąża.",
                    "Bardzo obfite krwawienie z osłabieniem, zawrotami głowy lub bladością.",
                    "Gorączka z bólem w dole brzucha.",
                    "Nagła gorączka, wymioty, wysypka lub omdlenie podczas noszenia tamponu lub kubeczka: wyjmij go i zadzwoń pod 112 (możliwy zespół wstrząsu toksycznego).",
                ),
            ),
        ),
        sources = ArticlesFr.consult.sources,
    )

    val heavyBleedingCauses = Article(
        id = "fibromes",
        title = "Bardzo obfite miesiączki: mięśniaki i inne przyczyny",
        summary = "Co może wyjaśniać bardzo obfite lub długie miesiączki i dlaczego są rozwiązania.",
        sections = listOf(
            Section(
                "Kiedy krwawienie jest zbyt obfite?",
                listOf(
                    "Miesiączka dłuższa niż 8 dni, konieczność zmiany ochrony co 1 do 2 godzin, wstawanie w nocy lub skrzepy większe niż ok. 2,5 cm wymagają wizyty lekarskiej. Nie musisz się z tym godzić.",
                ),
            ),
            Section(
                "Częste przyczyny",
                listOf(
                    "Mięśniaki: łagodne (nienowotworowe) guzki w mięśniu macicy. Są bardzo częste i mogą nasilać krwawienia lub dawać uczucie ciężaru w podbrzuszu.",
                    "Polipy: małe łagodne narośla na błonie śluzowej macicy, mogące powodować krwawienia między miesiączkami lub obfitszy przepływ.",
                    "Zaburzenia krzepnięcia (np. choroba von Willebranda): krew krzepnie nieco słabiej. Jeśli miesiączki są bardzo obfite od samego początku, łatwo robią Ci się siniaki lub miewasz krwotoki z nosa, powiedz o tym lekarzowi.",
                ),
            ),
            Section(
                "Żelazo i badania",
                listOf(
                    "Obfite krwawienia stopniowo opróżniają zapasy żelaza (ferrytynę), powodując zmęczenie, rozdrażnienie i zadyszkę, czasem jeszcze przed anemią.",
                    "Proste badanie krwi i w razie potrzeby USG często wskazują przyczynę. Są leczenia zmniejszające krwawienie i uzupełniające żelazo.",
                ),
            ),
        ),
        sources = ArticlesFr.heavyBleedingCauses.sources,
    )

    val discharge = Article(
        id = "pertes",
        title = "Prawidłowa wydzielina czy infekcja?",
        summary = "Jak rozpoznać zdrową wydzielinę zmieniającą się w cyklu i kiedy iść do lekarza.",
        sections = listOf(
            Section(
                "Prawidłowa wydzielina",
                listOf(
                    "Biała lub przejrzysta wydzielina (śluz szyjkowy) jest całkowicie normalna: oczyszcza i chroni pochwę. Jej konsystencja zmienia się w cyklu, od bardziej suchej do rzadszej i rozciągliwej w okolicy owulacji.",
                    "Nie ma przykrego zapachu i nie powoduje świądu ani pieczenia.",
                ),
            ),
            Section(
                "Objawy możliwej infekcji",
                listOf(
                    "Idź do lekarza, położnej lub poradni zdrowia seksualnego, jeśli zauważysz silny zapach, żółty, zielony lub szary kolor albo gęstą, grudkowatą konsystencję.",
                    "Świąd, pieczenie przy oddawaniu moczu, ból w dole brzucha lub krwawienia między miesiączkami również wymagają sprawdzenia. Niektóre infekcje przenoszone drogą płciową (STI) łatwo zbadać i leczyć.",
                ),
            ),
            Section(
                "Codzienna higiena",
                listOf(
                    "Myj tylko zewnętrzne okolice ciepłą wodą i łagodnym, bezzapachowym mydłem. Unikaj perfumowanych żeli, chusteczek i irygacji pochwy: zaburzają naturalną florę.",
                    "W ciąży każdą zmianę wyglądu lub zapachu wydzieliny zgłoś szybko położnej lub lekarzowi.",
                ),
            ),
        ),
        sources = ArticlesFr.discharge.sources,
    )

    val protection = Article(
        id = "protections",
        title = "Środki higieniczne i wstrząs toksyczny",
        summary = "Jak bezpiecznie używać tamponów i kubeczków, by ograniczyć rzadkie ale groźne ryzyko.",
        sections = listOf(
            Section(
                "Menstruacyjny zespół wstrząsu toksycznego",
                listOf(
                    "To rzadkie zakażenie wywołane toksyną bakterii (gronkowiec złocisty). Wiąże się ze zbyt długim noszeniem tamponu lub kubeczka.",
                ),
            ),
            Section(
                "Dobre nawyki",
                listOf(
                    "Myj ręce przed zmianą ochrony i po niej.",
                    "Przestrzegaj maksymalnego czasu noszenia z ulotki i nie przekraczaj go w nocy: do spania lepsza jest podpaska lub majtki menstruacyjne.",
                    "Wybieraj najmniejszą potrzebną chłonność i używaj tamponów tylko podczas miesiączki.",
                ),
            ),
            Section(
                "Objawy alarmowe",
                listOf(
                    "Nagła gorączka, wymioty lub biegunka, wysypka podobna do oparzenia słonecznego, osłabienie lub zawroty głowy z tamponem lub kubeczkiem: wyjmij go i zadzwoń pod 112.",
                ),
            ),
        ),
        sources = ArticlesFr.protection.sources,
    )

    val predictions = Article(
        id = "previsions",
        title = "Co mówią przewidywania",
        summary = "Przydatne szacunki do planowania, ale nie metoda antykoncepcji.",
        sections = listOf(
            Section(
                "Przedział, nie jedna data",
                listOf(
                    "Nawet przy regularnych cyklach długość waha się o kilka dni. Lunaison pokazuje więc prawdopodobny przedział dat, który zawęża się wraz z kolejnymi zapisami.",
                ),
            ),
            Section(
                "Nie antykoncepcja",
                listOf(
                    "Owulacji nie widać: Lunaison szacuje ją na podstawie miesiączek z marginesem błędu. Metody kalendarzykowe często zawodzą: nawet jedna na cztery osoby zachodzi w ciążę w ciągu roku. Po porodzie owulacja może też wystąpić przed pierwszą miesiączką. W sprawie antykoncepcji porozmawiaj z lekarzem.",
                ),
            ),
            Section(
                "Opóźnienie",
                listOf(
                    "Powodem może być stres, podróż, choroba, zmiana wagi, intensywny sport, karmienie piersią lub ciąża. Jeśli ciąża jest możliwa, test z moczu jest zwykle wiarygodny od dnia spodziewanej miesiączki, a jeszcze bardziej kilka dni później.",
                ),
            ),
            Section(
                "Cykle się zmieniają",
                listOf(
                    "Badania tysięcy osób pokazują, że każdy cykl trochę różni się od poprzedniego. Dzień bez wpisu nigdy nie oznacza braku objawów ani krwawienia.",
                ),
            ),
        ),
        sources = ArticlesFr.predictions.sources,
    )

    val partners = Article(
        id = "entourage",
        title = "Dla bliskich i partnerów",
        summary = "Jak zrozumieć, co przeżywa osoba w trakcie cyklu, i pomagać bez narzucania się.",
        sections = listOf(
            Section(
                "Co warto wiedzieć",
                listOf(
                    "Miesiączka i dni przed nią mogą wiązać się z realnym bólem, zmęczeniem i wahaniami nastroju. To nie przesada ani „siedzenie w głowie”.",
                    "Każdy cykl jest inny. Najlepiej po prostu zapytać, co pomoże. Warto też przeczytać artykuły o bólu i PMS.",
                ),
            ),
            Section(
                "Co często pomaga",
                listOf(
                    "Przejęcie codziennych obowiązków bez czekania na prośbę.",
                    "Zaproponowanie termoforu, posiłku, spokoju albo po prostu obecności.",
                    "Niekomentowanie nastroju: „pewnie masz okres” rani zamiast pomagać.",
                ),
            ),
            Section(
                "Co może niechcący zranić",
                listOf(
                    "Wiele osób partnerskich czuje bezradność lub niepewność. Proste „wierzę Ci” i „co Ci pomoże?” buduje zaufanie. Bagatelizowanie bólu izoluje.",
                    "Pytanie o konkretne potrzeby, akceptacja zmiany planów bez wyrzutów, unikanie nieproszonych rad medycznych i niekontrolowanie aplikacji dają spokój.",
                ),
            ),
            Section(
                "Co otrzymujesz",
                listOf(
                    "Jeśli ktoś wysyła Ci wiadomość z Lunaison, zrobił to świadomie w tym momencie. Nic nie jest udostępniane automatycznie. Uszanuj też dzień, gdy przestanie.",
                ),
            ),
        ),
        sources = ArticlesFr.partners.sources,
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Obserwacja wydzieliny (śluzu) i temperatury",
        summary = "Jak śledzić objawy owulacji w Lunaison, co zaburza pomiar i jakie są ograniczenia.",
        sections = listOf(
            Section(
                "Wydzielina (śluz szyjkowy)",
                listOf(
                    "Pod wpływem estrogenów wydzielina zmienia się w cyklu. Po miesiączce często jest sucho, potem wydzielina staje się kremowa lub lepka.",
                    "Blisko owulacji jest obfitsza, przejrzysta i rozciągliwa jak surowe białko jaja. Po owulacji progesteron szybko ją zagęszcza. Przy silnym zapachu lub świądzie przeczytaj „Prawidłowa wydzielina czy infekcja?”.",
                ),
            ),
            Section(
                "Temperatura po przebudzeniu (podstawowa)",
                listOf(
                    "Mierzy się ją rano po przebudzeniu przed wstaniem z łóżka, najlepiej o tej samej porze tym samym termometrem. Po owulacji progesteron podnosi ją o ok. 0,2 do 0,5 °C.",
                    "Pomiar mogą zaburzyć gorączka, krótka noc, alkohol dzień wcześniej, podróż lub inna pora pobudki.",
                ),
            ),
            Section(
                "Co Lunaison robi z temperaturą",
                listOf(
                    "Szuka trwałego wzrostu: trzech pomiarów z rzędu powyżej sześciu poprzednich, gdzie trzeci jest o co najmniej 0,2 °C wyższy. Przerwy wcześniej nie przeszkadzają.",
                    "Wzrost sugeruje po fakcie, że owulacja prawdopodobnie miała miejsce, bez dokładnego wskazywania dnia. Miesiączka zwykle pojawia się 10 do 16 dni później. Lunaison przyjmuje 13 dni do czasu zmierzenia co najmniej dwóch cykli.",
                    "Zaburzony pomiar może dać fałszywy wzrost: lepiej go nie wpisywać lub usunąć. Wartości spoza 35,0–37,8 °C są pomijane.",
                    "To obliczenie nie zastępuje metody wyuczonej na kursie i nie jest antykoncepcją.",
                ),
            ),
            Section(
                "Do czego służy ta obserwacja",
                listOf(
                    "Oba objawy sugerują po fakcie prawdopodobną owulację i pomagają wyczuć dni płodne przy staraniach o ciążę. Sama obserwacja bez szkolenia nie jest skuteczną antykoncepcją.",
                ),
            ),
            Section(
                "Termometr czy smartwatch",
                listOf(
                    "Zegarki i pierścienie mierzą w nocy temperaturę skóry. Często pokazują trend dwustopniowy, ale bardziej zależą od temperatury pokoju i snu. Nie zastępują temperatury po przebudzeniu.",
                ),
            ),
        ),
        sources = ArticlesFr.symptothermie.sources,
    )

    val transitions = Article(
        id = "transitions",
        title = "Pierwsza miesiączka, odstawienie tabletek i połóg",
        summary = "Dlaczego cykle są nieregularne przy dużych zmianach i jak ustawić Lunaison.",
        sections = listOf(
            Section(
                "Pierwsze lata (dojrzewanie)",
                listOf(
                    "Przez dwa do trzech lat po pierwszej miesiączce ciało stopniowo ustala rytm. Cykle 21 do 45 dni, czasem bez owulacji, są wtedy normalne.",
                ),
            ),
            Section(
                "Po odstawieniu antykoncepcji hormonalnej",
                listOf(
                    "Krwawienie przy tabletce dwuskładnikowej nie jest prawdziwą miesiączką, lecz efektem przerwy. Po odstawieniu naturalny cykl może wracać do rytmu przez tygodnie lub miesiące.",
                ),
            ),
            Section(
                "Połóg i karmienie piersią",
                listOf(
                    "Po porodzie powrót miesiączki bywa bardzo różny. Częste wyłączne karmienie piersią opóźnia owulację, ale pierwsza może pojawić się jeszcze przed pierwszą miesiączką.",
                    "W ciąży, podczas karmienia lub stałej antykoncepcji wybierz odpowiednią opcję w Ustawienia > Moja sytuacja: prognozy się zatrzymają. Gdy cykle wrócą nieregularnie, wybierz „Nieregularne cykle”.",
                ),
            ),
            Section(
                "Perimenopauza",
                listOf(
                    "W latach przed menopauzą długość cyklu częściej się zmienia: różnice tygodnia lub więcej między cyklami, potem przerwy dwumiesięczne i dłuższe, czasem z uderzeniami gorąca, nocnymi potami lub słabszym snem.",
                    "Lunaison nie stawia diagnozy. „Nieregularne cykle” zapobiegają mylącym datom i dają przejrzystą historię dla lekarza.",
                ),
            ),
        ),
        sources = ArticlesFr.transitions.sources,
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Tabletki: mniejsze obciążenie psychiczne",
        summary = "Dlaczego strach przed pominięciem jest tak częsty i jak ułatwić sobie codzienność.",
        sections = listOf(
            Section(
                "Dlaczego to zmartwienie jest tak częste",
                listOf(
                    "Codzienne pamiętanie o tabletce o stałej porze przez cały rok wymaga uwagi. Wątpliwość, czy wzięłaś dzisiejszą, zdarza się każdemu: zapomnienie nie oznacza braku odpowiedzialności.",
                    "Niepokój bierze się głównie z niepewności. Bez znajomości okna czasowego nawet dwadzieścia minut spóźnienia potrafi wywołać panikę.",
                ),
            ),
            Section(
                "Spokojne trzymanie się zasad",
                listOf(
                    "Przeczytaj raz ulotkę w spokoju dla jednej liczby: okna tolerancji. Zwykle ochrona trwa poniżej 12 godzin przy tabletce dwuskładnikowej oraz 3, 12 lub 24 godzin (drospirenon) przy minipigułce zależnie od składu. W razie wątpliwości zapytaj farmaceutę: ulotka jest wiążąca.",
                    "Jeśli okno minęło, zajrzyj do artykułu „Antykoncepcja i miesiączka”. Po ryzykownym stosunku antykoncepcja awaryjna jest możliwa przez 3 do 5 dni zależnie od metody.",
                ),
            ),
            Section(
                "Odciążenie na co dzień",
                listOf(
                    "Oprzyj się na nawykach zamiast samej pamięci. Połącz tabletkę z codzienną czynnością (mycie zębów, poranna kawa, ładowanie telefonu) i zostaw blister na widoku.",
                    "Dni nadrukowane na blistrze od razu rozwiewają wątpliwości. W Lunaison na Androidzie stałe przypomnienie zostaje na ekranie, dopóki nie klikniesz „Wzięta” lub „Nie wzięta”.",
                    "W związku ten ciężar nie musi spoczywać na jednej osobie. Wspólne przypomnienie lub prezerwatywy zapasowe bardzo pomagają.",
                ),
            ),
            Section(
                "Gdy stres pozostaje zbyt duży",
                listOf(
                    "Branie tabletek nie powinno oznaczać ciągłego lęku. Porozmawiaj z położną, lekarzem lub ginekologiem, jeśli strach dalej Ci ciąży.",
                    "Zmiana godziny lub inna metoda wymagająca mniej codziennej uwagi (plaster, pierścień, implant, wkładka, prezerwatywy) często daje dużą ulgę. Dobra antykoncepcja pasuje do Twojego życia.",
                ),
            ),
        ),
        sources = ArticlesFr.pillCalm.sources,
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, heavyBleedingCauses, discharge, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
