package fr.lunaison.core.content

/**
 * Artículos en español, traducidos de los artículos originales.
 * Misma estructura, mismos identificadores y mismas fuentes clínicas.
 */
internal object ArticlesEs {

    val cycle = Article(
        id = "cycle",
        title = "Comprender el ciclo",
        summary = "Qué ocurre durante un ciclo y por qué el tuyo no siempre se parece al de los manuales.",
        sections = listOf(
            Section(
                "¿Qué es un ciclo?",
                listOf(
                    "Un ciclo va desde el primer día de una regla hasta el primer día de la siguiente. El primer día es el de sangrado real: las simples manchas no cuentan.",
                    "Durante el ciclo, dos hormonas producidas por los ovarios, los estrógenos y la progesterona, suben y bajan. Preparan el endometrio para un posible embarazo. Sin embarazo, esa capa se desprende: es la menstruación.",
                ),
            ),
            Section(
                "Las cuatro fases",
                listOf(
                    "La menstruación: la pared del útero se desprende. Las hormonas están en su nivel más bajo.",
                    "La fase folicular: un folículo madura en un ovario y los estrógenos aumentan.",
                    "La ovulación: el ovario libera un óvulo. No ocurre en una fecha fija.",
                    "La fase lútea: predomina la progesterona hasta la siguiente regla. Los síntomas premenstruales suelen aparecer al final de esta fase.",
                ),
            ),
            Section(
                "El ciclo de 28 días es una media, no una norma",
                listOf(
                    "Un estudio de más de 600 000 ciclos halló una duración media de 29,3 días, y solo un 13 % de ciclos de exactamente 28 días. La ovulación no ocurre el día 14 en todo el mundo: varía sobre todo la fase previa a la ovulación.",
                    "En personas adultas, un ciclo de 24 a 38 días y una menstruación de hasta 8 días entran en los rangos habituales. Una variación de unos días entre ciclos es normal.",
                    "Durante la adolescencia, en los primeros años, los ciclos suelen ser irregulares: la mayoría duran entre 21 y 45 días.",
                ),
            ),
            Section(
                "Cómo calcula Lunaison sus estimaciones",
                listOf(
                    "Lunaison observa tus reglas y calcula la duración habitual de tus últimos ciclos. Cuantos más ciclos anotes, más fiable será la estimación. La ovulación se calcula unos 13 días antes de la regla siguiente, ya que esta última parte varía poco.",
                    "Estas estimaciones ayudan a organizarse. No sirven para evitar un embarazo.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.FIGO_2018, Sources.ACOG_ADOLESCENTS_2015),
    )

    val pain = Article(
        id = "douleurs",
        title = "Aliviar el dolor menstrual",
        summary = "Lo que ha demostrado eficacia, lo que puede ayudar y cuándo el dolor debe motivar una consulta.",
        sections = listOf(
            Section(
                "De dónde procede el dolor",
                listOf(
                    "Durante la regla, el útero produce prostaglandinas. Estas sustancias hacen que se contraiga para expulsar el endometrio, y esas contracciones duelen. Por eso los fármacos que bloquean las prostaglandinas son eficaces.",
                ),
            ),
            Section(
                "Los antiinflamatorios",
                listOf(
                    "Los antiinflamatorios no esteroideos, como el ibuprofeno, alivian mejor que el paracetamol. En los ensayos clínicos, aportaron un alivio claro a cerca de la mitad de las personas, frente a menos de una de cada cinco con placebo.",
                    "Son más eficaces si se toman al inicio del dolor o al empezar la regla. Respeta el prospecto. Consulta a tu médico o farmacéutico si tienes problemas gástricos, renales, asma, posible embarazo u otro tratamiento.",
                ),
            ),
            Section(
                "El calor",
                listOf(
                    "Una bolsa de agua caliente o un parche térmico en el bajo vientre calma el dolor. En los estudios, el efecto fue comparable al de los antiinflamatorios. Precaución con las quemaduras: nunca apliques calor excesivo directo en la piel.",
                ),
            ),
            Section(
                "Moverse",
                listOf(
                    "Una actividad física regular, unas tres sesiones de 45 minutos a una hora por semana, puede reducir la intensidad del dolor menstrual. Los estudios son modestos, pero el riesgo es bajo y aporta muchos otros beneficios. Caminar, nadar, yoga: elige lo que mejor te siente.",
                ),
            ),
            Section(
                "El jengibre",
                listOf(
                    "Algunos ensayos pequeños sugieren que el jengibre en polvo, tomado los primeros días de la regla, reduce el dolor. Las pruebas son limitadas, pero puede probarse sin sustituir a un tratamiento eficaz.",
                ),
            ),
            Section(
                "La píldora y el dolor menstrual",
                listOf(
                    "La píldora combinada reduce de media moderadamente el dolor menstrual primario (revisión Cochrane de 21 ensayos), pero no lo elimina en todas las personas y puede causar efectos adversos como sangrados irregulares, dolor de cabeza o náuseas.",
                    "El sangrado en la pausa entre envases es por deprivación, no una menstruación ovulatoria. Si el dolor persiste con anticoncepción hormonal, conviene consultarlo para no pasar por alto una causa como la endometriosis.",
                ),
            ),
            Section(
                "Cuándo consultar",
                listOf(
                    "El dolor menstrual es frecuente, pero un dolor que te impide ir a clase o trabajar, que no cede con antiinflamatorios o que empeora con los años no es normal. Puede indicar endometriosis u otra causa tratable.",
                    "Habla de ello con tu médico, matrona o ginecólogo. Anota tus síntomas en Lunaison: un historial preciso ayuda mucho en consulta.",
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
        title = "Alimentación y menstruación",
        summary = "El hierro ante todo. En lo demás, pautas sencillas y ninguna dieta milagrosa.",
        sections = listOf(
            Section(
                "El hierro",
                listOf(
                    "La regla implica pérdida de hierro. En personas que menstrúan, las necesidades son mayores: la Autoridad Europea de Seguridad Alimentaria fija 16 mg al día como ingesta de referencia. Reglas abundantes pueden causar déficit de hierro, fatiga y falta de aire.",
                    "El hierro mejor asimilado procede de carne, pescado y marisco. Legumbres (lentejas, garbanzos), tofu, cereales integrales y verduras de hoja verde también lo contienen. Combínalos con vitamina C (cítricos, pimientos, kiwi) y evita té o café durante esas comidas.",
                    "No tomes suplementos de hierro sin prescripción médica: un simple análisis de sangre indica si son necesarios.",
                ),
            ),
            Section(
                "Los omega-3",
                listOf(
                    "Los ácidos grasos omega-3 presentes en pescados azules (sardina, caballa, salmón), nueces y aceite de colza o lino redujeron el dolor en varios ensayos. El efecto es moderado. Incluirlos en una dieta variada siempre es beneficioso.",
                ),
            ),
            Section(
                "El calcio",
                listOf(
                    "Un ensayo clínico demostró que un aporte adecuado de calcio reduce los síntomas premenstruales. Lácteos, aguas ricas en calcio, almendras, verduras verdes y tofu son buenas fuentes.",
                ),
            ),
            Section(
                "Lo que la ciencia aún no avala",
                listOf(
                    "Ningún alimento elimina por completo el dolor menstrual, y las dietas que cambian todo el menú según cada fase del ciclo no descansan en estudios sólidos. Una alimentación equilibrada, suficiente agua y horarios regulares son la mejor base.",
                ),
            ),
            Section(
                "Deporte y fases del ciclo",
                listOf(
                    "Un metaanálisis sobre el rendimiento deportivo según la fase del ciclo muestra solo un efecto medio muy pequeño y grandes diferencias individuales. Ajustar el esfuerzo a la energía real del día resulta más útil que un plan rígido por fase.",
                ),
            ),
        ),
        sources = listOf(Sources.EFSA_IRON_2015, Sources.OMEGA3_2022, Sources.CALCIUM_PMS_1998, Sources.GINGER_2015, ResearchSources.MCNULTY_EXERCISE_2020),
    )

    val pms = Article(
        id = "spm",
        title = "Síndrome premenstrual",
        summary = "Los síntomas de los días previos a la regla, qué puede aliviar y cuándo pedir ayuda.",
        sections = listOf(
            Section(
                "De qué se trata",
                listOf(
                    "En los días previos a la regla, muchas personas notan tensión mamaria, hinchazón, cansancio, irritabilidad o bajo estado de ánimo. Suelen desaparecer en los primeros días del sangrado.",
                    "Anotarlos en Lunaison permite comprobar si se repiten en cada ciclo. La pantalla de inicio te muestra lo que suele coincidir con tu fase actual.",
                ),
            ),
            Section(
                "Qué puede ayudar",
                listOf(
                    "Actividad física regular, descanso suficiente y comidas regulares ayudan con frecuencia. Un aporte adecuado de calcio redujo los síntomas en ensayos clínicos.",
                    "Saber que el período se acerca también tranquiliza: programar menos exigencias esos días o avisar al entorno evita tensiones.",
                ),
            ),
            Section(
                "Cuándo pedir ayuda",
                listOf(
                    "Si tu estado de ánimo se desploma, o si la ansiedad o la irritabilidad dañan tus relaciones o tu trabajo, consulta a un profesional. Una forma grave, el trastorno disfórico premenstrual, tiene tratamiento. Y si surgen pensamientos oscuros, no esperes: llama al 024 en España, al 3114 en Francia, o al 112 en toda Europa.",
                ),
            ),
            Section(
                "Registro día a día durante dos ciclos",
                listOf(
                    "De memoria se recuerdan sobre todo los días difíciles, y resulta fácil atribuir cualquier cansancio o enfado a las hormonas. Un diario anotado durante al menos dos ciclos completos permite comparar el final del ciclo con el principio.",
                    "Este registro ayuda a preparar una consulta cuando los síntomas son intensos o se sospecha un trastorno disfórico premenstrual. Un día sin anotación no significa ausencia de síntomas.",
                ),
            ),
        ),
        sources = listOf(Sources.CALCIUM_PMS_1998, Sources.COCHRANE_EXERCISE_2019, ResearchSources.CPASS_PMDD_2017, ResearchSources.LI_VARIATION_2020),
    )

    val consult = Article(
        id = "consulter",
        title = "Cuándo consultar",
        summary = "Puntos de referencia para solicitar consejo médico y señales de alarma urgentes.",
        sections = listOf(
            Section(
                "Pedir cita médica",
                listOf(
                    "Con tu médico de cabecera, matrona o ginecólogo si observas:",
                    "dolores que te impiden realizar tus actividades habituales o que no ceden con antiinflamatorios;",
                    "reglas que duran más de 8 días, tan abundantes que obligan a cambiar de compresa o tampón cada 1 o 2 horas, o con coágulos de más de 2,5 cm;",
                    "ciclos con frecuencia más cortos de 24 días o más largos de 38 días en adultas (21 y 45 días en adolescentes);",
                    "más de tres meses sin regla, descartando embarazo;",
                    "sangrados entre reglas o tras las relaciones sexuales;",
                    "fatiga inusual o falta de aire junto con menstruaciones abundantes, posible signo de falta de hierro.",
                ),
            ),
            Section(
                "La endometriosis",
                listOf(
                    "La endometriosis afecta a cerca de una de cada diez personas menstruantes. Según los estudios, el diagnóstico tarda entre 7 y 12 años, con frecuencia por normalizar el dolor. Reglas muy dolorosas, dolor en las relaciones o al evacuar durante la menstruación: son motivos válidos para insistir en una valoración.",
                ),
            ),
            Section(
                "Llamar a urgencias (112)",
                listOf(
                    "Dolor brusco y muy intenso en el bajo vientre, especialmente ante la posibilidad de un embarazo.",
                    "Hemorragia muy abundante con mareos, palidez o desmayo.",
                    "Fiebre junto a dolor abdominal bajo.",
                    "Fiebre repentina, vómitos, diarrea, erupción cutánea o mareo mientras usas tampón o copa: retíralo y llama de inmediato al 112, puede ser un choque tóxico.",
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
        title = "Protecciones y choque tóxico",
        summary = "Utilizar tampones y copas correctamente para prevenir un riesgo infrecuente pero grave.",
        sections = listOf(
            Section(
                "El choque tóxico menstrual",
                listOf(
                    "Es una infección infrecuente causada por una toxina del estafilococo dorado. Está vinculada al uso prolongado de productos internos como tampones o copas.",
                ),
            ),
            Section(
                "Buenas prácticas",
                listOf(
                    "Lávate las manos antes y después de manipular tu protección.",
                    "Respeta el tiempo máximo de uso indicado en el envase y no lo superes por la noche: opta por compresas o bragas menstruales para dormir.",
                    "Usa la menor absorción necesaria para tu flujo y emplea tampones solo durante los días de sangrado.",
                ),
            ),
            Section(
                "Signos de alarma",
                listOf(
                    "Fiebre brusca, vómitos, diarrea, erupción similar a una quemadura solar o mareo llevando una protección interna: retírala y avisa a los servicios de urgencias.",
                ),
            ),
        ),
        sources = listOf(Sources.ANSES_TSS_2025),
    )

    val predictions = Article(
        id = "previsions",
        title = "Qué dicen las previsiones",
        summary = "Estimaciones útiles para organizarse, nunca un método anticonceptivo.",
        sections = listOf(
            Section(
                "Un intervalo, no un día fijo",
                listOf(
                    "Incluso en ciclos muy regulares, la duración varía unos días de un mes a otro. Lunaison muestra un intervalo probable de fechas que se ajusta a medida que anotas más ciclos.",
                ),
            ),
            Section(
                "No es anticoncepción",
                listOf(
                    "La ovulación no avisa con exactitud: Lunaison la estima a partir de tus reglas anteriores, con un margen de error. Los métodos basados en calendarios fallan con frecuencia: hasta una de cada cuatro personas se queda embarazada en un año de uso habitual. Para evitar un embarazo, consulta a un profesional sanitario.",
                ),
            ),
            Section(
                "Un retraso",
                listOf(
                    "Un retraso puede deberse a múltiples factores: estrés, viajes, enfermedad, cambio de peso, deporte intenso, lactancia o embarazo. Si un embarazo es posible, un test en orina suele ser fiable desde la fecha esperada de la regla, y más aún unos días después.",
                ),
            ),
            Section(
                "Variabilidad y días sin registro",
                listOf(
                    "Las grandes cohortes muestran una amplia variabilidad entre personas y entre ciclos. Un día en blanco en la aplicación nunca equivale a ausencia de síntomas o de sangrado.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, ResearchSources.GRIEGER_2020, ResearchSources.LI_VARIATION_2020),
    )

    val partners = Article(
        id = "entourage",
        title = "Para la pareja y el entorno",
        summary = "Comprender lo que experimenta una persona durante su ciclo y cómo apoyar sin invadir.",
        sections = listOf(
            Section(
                "Lo que conviene saber",
                listOf(
                    "La menstruación y los días previos pueden acompañarse de dolor, cansancio y cambios de humor totalmente reales. No son exageraciones ni están en la cabeza.",
                    "Cada ciclo es diferente y cada persona también. La única forma de saber qué ayuda es preguntar con empatía. También puedes leer las fichas sobre el dolor menstrual y el síndrome premenstrual para entender mejor lo que ocurre.",
                ),
            ),
            Section(
                "Lo que suele ayudar",
                listOf(
                    "Asumir tareas cotidianas sin esperar a que te lo pidan.",
                    "Ofrecer una bolsa caliente, comida reconfortante, tranquilidad o simplemente compañía.",
                    "No juzgar el estado de ánimo: comentarios como \"debes de tener la regla\" hieren más que ayudan.",
                ),
            ),
            Section(
                "Lo que puede doler sin querer",
                listOf(
                    "El estudio cualitativo ENDOPART describe con frecuencia impotencia, preocupación y falta de información en las parejas. La literatura sobre el dolor en pareja señala también que validar fortalece la cercanía, mientras que invalidar o minimizar aísla.",
                    "En la práctica, preguntar qué ayuda en concreto, aceptar cambios de planes sin reproches, evitar consejos médicos no pedidos y no vigilar ni exigir el uso compartido en la aplicación protegen la confianza.",
                ),
            ),
            Section(
                "Lo que recibes",
                listOf(
                    "Si alguien te comparte información desde Lunaison, es porque ha decidido hacerlo en ese momento puntual. Nada se envía automáticamente. Respeta también el momento en que decida no compartir nada: es su derecho.",
                ),
            ),
        ),
        sources = listOf(ResearchSources.ENDOPART_2017, ResearchSources.CANO_WILLIAMS_PAIN_2010),
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Observar el moco cervical y la temperatura",
        summary = "Cómo seguir los signos de ovulación en Lunaison, qué puede alterar las mediciones y sus límites.",
        sections = listOf(
            Section(
                "El moco cervical",
                listOf(
                    "Por efecto de los estrógenos, las secreciones del cuello uterino cambian a lo largo del ciclo. Justo después de la regla, la sensación suele ser seca, y luego el flujo se vuelve cremoso o pegajoso.",
                    "Al acercarse la ovulación, el moco se vuelve más abundante, transparente y elástico, como clara de huevo cruda. Tras la ovulación, la progesterona hace que vuelva a ser seco o espeso rápidamente.",
                ),
            ),
            Section(
                "La temperatura basal",
                listOf(
                    "La temperatura basal se toma al despertar por la mañana, antes de levantarse, idealmente a la misma hora y con el mismo termómetro. Después de la ovulación, la progesterona eleva la temperatura en reposo unos 0,2 a 0,5 °C hasta la regla siguiente.",
                    "Varios factores pueden alterar una medición aislada: fiebre o infección, una noche muy corta o agitada, consumo de alcohol la víspera, viajes o un cambio grande de horario al despertar. Anota ese contexto si hace falta.",
                ),
            ),
            Section(
                "Qué hace Lunaison con tu temperatura",
                listOf(
                    "Lunaison busca una subida sostenida: tres registros seguidos por encima de los seis anteriores, el tercero al menos 0,2 °C más alto. Por eso necesita al menos seis registros antes de la subida; los días sin registro no estorban.",
                    "Una subida confirma a posteriori que la ovulación probablemente ocurrió el día anterior al primer registro alto; no la predice. La regla suele llegar de 10 a 16 días después. Lunaison cuenta 13 días mientras no haya medido al menos dos de tus ciclos y luego usa tu propio valor: la fecha de tu próxima regla se vuelve más precisa.",
                    "Un registro alterado (fiebre, noche corta, alcohol, hora de despertar distinta) puede crear una falsa subida: es mejor no anotarlo, o borrarlo. Los valores fuera de 35,0–37,8 °C se ignoran.",
                    "Este cálculo no sustituye un método aprendido con una persona formada y no es un anticonceptivo.",
                ),
            ),
            Section(
                "Para qué sirve este seguimiento",
                listOf(
                    "Ambos indicadores ayudan a confirmar a posteriori que hubo ovulación o a orientar mejor la ventana fértil en un proyecto de embarazo. Sin embargo, la autoobservación sin formación estructurada no es un método anticonceptivo fiable.",
                ),
            ),
            Section(
                "Termómetro basal o reloj inteligente",
                listOf(
                    "Los relojes y anillos miden la temperatura cutánea nocturna, que suele mostrar la tendencia bifásica pero fluctúa más según la temperatura ambiental o el sueño. No sustituye a la temperatura basal al despertar en un método sintotérmico.",
                ),
            ),
        ),
        sources = listOf(Sources.BULL_2019, Sources.TRUSSELL_2011, Sources.FRANK_HERRMANN_2007, ResearchSources.SHILAIH_WEARABLE_2018),
    )

    val transitions = Article(
        id = "transitions",
        title = "Primeras reglas, dejar la píldora y posparto",
        summary = "Por qué los ciclos son irregulares en las transiciones hormonales y cómo adaptar Lunaison.",
        sections = listOf(
            Section(
                "Los primeros años (adolescencia)",
                listOf(
                    "Durante los dos o tres años posteriores a la primera regla, la comunicación entre el cerebro y los ovarios madura poco a poco. Ciclos de entre 21 y 45 días, a veces sin ovulación, entran dentro de la normalidad a esa edad.",
                ),
            ),
            Section(
                "Tras dejar un anticonceptivo hormonal",
                listOf(
                    "El sangrado con píldora combinada no es una regla natural, sino un sangrado por deprivación durante la pausa. Al dejarla, la ovulación y el ciclo espontáneo pueden tardar desde unas semanas hasta unos meses en estabilizarse.",
                ),
            ),
            Section(
                "Posparto y lactancia",
                listOf(
                    "Después del parto, el regreso de la regla varía mucho de una persona a otra. La lactancia materna exclusiva y frecuente suele retrasar la ovulación, aunque una primera ovulación puede ocurrir antes del primer sangrado.",
                    "Durante el embarazo, la lactancia o una anticoncepción continua, elige la situación correspondiente en Ajustes > Mi situación: las previsiones quedan entonces en pausa. Cuando los ciclos vuelvan de forma irregular, elige en su lugar «Ciclos irregulares».",
                ),
            ),
            Section(
                "Perimenopausia",
                listOf(
                    "Durante la transición hacia la menopausia, la duración de los ciclos suele volverse más variable: cambios persistentes de 7 días o más entre ciclos seguidos, y luego pausas de 60 días o más sin sangrado, son referencias descritas en los criterios internacionales STRAW+10, a menudo junto a sofocos, sudores nocturnos o sueño alterado.",
                    "Lunaison no diagnostica la perimenopausia. Si tus ciclos cambian mucho, activar «Ciclos irregulares» en ajustes evita fechas previstas engañosas y mantiene un historial claro para consulta.",
                ),
            ),
        ),
        sources = listOf(Sources.ACOG_ADOLESCENTS_2015, Sources.FIGO_2018, Sources.BULL_2019, ResearchSources.STRAW10_2012),
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Píldora: aliviar la carga mental",
        summary = "Por qué el miedo a olvidarla es tan frecuente, qué datos claros conviene conocer y cómo reducir la presión diaria.",
        sections = listOf(
            Section(
                "Por qué esta preocupación es tan habitual",
                listOf(
                    "Acordarse de tomar una pastilla cada día a una hora fija durante todo el año supone una carga mental real. Dudar de si tomaste la de hoy o la de ayer es frecuente. Los olvidos forman parte de lo que explica la diferencia de eficacia entre el uso perfecto y el uso habitual: no es una falta de cuidado.",
                    "La angustia crece sobre todo con la incertidumbre. Cuando no conoces el margen exacto de tu píldora ni qué hacer si te retrasas, un desvío de veinte minutos puede parecer una urgencia.",
                ),
            ),
            Section(
                "Conocer tus referencias antes de un olvido",
                listOf(
                    "Consulta una vez con calma el prospecto de tu píldora para recordar una sola cifra: su margen de tolerancia. El seguro médico público de Francia indica que, con una píldora combinada (estrógeno y progestágeno), la anticoncepción sigue siendo eficaz si el retraso es menor de 12 horas. En las de solo progestágeno, el margen es de 3 horas con levonorgestrel y de 12 horas con desogestrel. Las pautas pueden variar según la píldora y el país: manda el prospecto.",
                    "Saber que existe un plan claro si se supera ese plazo calma de inmediato: sigue el prospecto (tomar el comprimido olvidado cuanto antes y usar preservativo durante 7 días si se indica). Si hubo una relación de riesgo, la anticoncepción de urgencia es posible hasta 3 o 5 días según el método, y farmacias, matronas, médicas o centros de salud sexual orientan sin juzgar.",
                ),
            ),
            Section(
                "Aliviar la carga mental en el día a día",
                listOf(
                    "Apóyate en tus rutinas más que en la fuerza de voluntad. Asocia la toma a un gesto que ya haces en automático (cepillarte los dientes, el café de la mañana, poner a cargar el teléfono por la noche) y deja el blíster a la vista en ese lugar.",
                    "Deja que los apoyos externos recuerden por ti. Los días impresos en el blíster resuelven la duda de un vistazo. En Lunaison, en Android, el recordatorio persistente mantiene la notificación fija y vuelve a avisar hasta que pulses «Tomado» o «No tomada», para que deslizarla por reflejo no la borre.",
                    "Si tienes pareja, la anticoncepción no tiene por qué recaer en una sola persona. Compartir el recordatorio, tener preservativos de respaldo sin dramatizar o acompañar a las consultas ayuda a repartir el peso.",
                ),
            ),
            Section(
                "Si el estrés sigue pesando demasiado",
                listOf(
                    "Tomar la píldora no debería implicar vivir en alerta constante. Si el miedo a olvidarla te agobia pese a las rutinas y avisos, hablarlo con una matrona, médica o ginecóloga es totalmente legítimo.",
                    "A veces basta con cambiar de horario, pasar a una fórmula con mayor margen o valorar métodos con menos carga diaria (parche, anillo, implante, DIU, preservativos u otros) para sentir un gran alivio. El mejor método es simplemente el que encaja con tu vida.",
                ),
            ),
        ),
        sources = listOf(Sources.AMELI_CONTRACEPTION, Sources.TRUSSELL_2011),
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
