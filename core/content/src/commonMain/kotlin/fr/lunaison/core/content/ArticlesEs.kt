package fr.lunaison.core.content

/** Fichas en español. Frases cortas, lenguaje cotidiano primero, sin raya larga. */
internal object ArticlesEs {

    val cycle = Article(
        id = "cycle",
        title = "Entender tu ciclo",
        summary = "Qué ocurre durante un ciclo y por qué el tuyo no tiene por qué parecerse al de los libros.",
        sections = listOf(
            Section(
                "¿Qué es un ciclo?",
                listOf(
                    "Un ciclo va desde el primer día de una regla hasta el primer día de la siguiente. El primer día es el primer día de sangrado real: un manchado ligero no cuenta.",
                    "Durante el ciclo, dos hormonas producidas por los ovarios, los estrógenos y la progesterona, suben y bajan. Preparan la pared del útero (endometrio) para un posible embarazo. Si no hay embarazo, esa pared se elimina: eso es la regla.",
                ),
            ),
            Section(
                "Las cuatro fases",
                listOf(
                    "Durante la regla: la pared del útero se elimina. Las hormonas están en su nivel más bajo.",
                    "Después de la regla (fase folicular): un óvulo se prepara en un ovario y los estrógenos suben.",
                    "Ovulación: el ovario libera un óvulo. No ocurre en una fecha fija.",
                    "Antes de la regla (fase lútea): la progesterona toma el relevo hasta la siguiente regla. Las molestias premenstruales suelen aparecer al final de este periodo.",
                ),
            ),
            Section(
                "El ciclo de 28 días es una media, no una norma",
                listOf(
                    "Un estudio de más de 600 000 ciclos encontró una duración media de 29,3 días y solo un 13 % de ciclos de 28 días exactos. La ovulación no ocurre el día 14 para todo el mundo: sobre todo varía el tiempo previo a la ovulación.",
                    "En la edad adulta, un ciclo de 24 a 38 días y una regla de 8 días o menos están dentro de lo habitual. Una diferencia de unos días entre un ciclo y otro es normal.",
                    "En la adolescencia, los primeros años tras la primera regla, el cuerpo aún encuentra su ritmo. Los ciclos sin ovulación son frecuentes y una duración de 21 a 45 días es normal a esa edad.",
                ),
            ),
            Section(
                "Deporte y fases del ciclo",
                listOf(
                    "Los estudios que agrupan muchos resultados muestran que el rendimiento deportivo varía muy poco según la fase del ciclo. Adaptar el esfuerzo a tu energía real del día es más útil que seguir un plan rígido por fases.",
                ),
            ),
            Section(
                "Cómo calcula Lunaison sus estimaciones",
                listOf(
                    "Lunaison observa tus reglas y calcula la duración habitual de tus últimos ciclos. Cuantos más ciclos anotes, más fiable será la estimación. La ovulación se estima unos 13 días antes de la siguiente regla, porque esta última parte varía poco.",
                    "Estas estimaciones ayudan a organizarse. No sirven para evitar un embarazo.",
                ),
            ),
        ),
        sources = ArticlesFr.cycle.sources,
    )

    val pain = Article(
        id = "douleurs",
        title = "Aliviar el dolor de regla",
        summary = "Qué funciona con pruebas, qué puede ayudar y cuándo conviene consultar.",
        sections = listOf(
            Section(
                "De dónde viene el dolor",
                listOf(
                    "Durante la regla, el útero se contrae para expulsar su pared (endometrio) por unas sustancias naturales llamadas prostaglandinas. Esas contracciones aprietan brevemente los vasos sanguíneos y al músculo le falta un poco de oxígeno, como en un calambre. Por eso los antiinflamatorios (que frenan estas sustancias) y el calor (que relaja el músculo) ayudan bien.",
                ),
            ),
            Section(
                "Los antiinflamatorios",
                listOf(
                    "Los antiinflamatorios, como el ibuprofeno, suelen aliviar mejor que el paracetamol. En los ensayos ofrecieron un alivio claro a cerca de la mitad de las personas, frente a menos de una de cada cinco con placebo.",
                    "Funcionan mejor tomados al principio del dolor o al comenzar la regla. Sigue el prospecto. Consulta en la farmacia o al médico si tienes problemas de estómago, riñón, asma, posible embarazo u otra medicación.",
                ),
            ),
            Section(
                "El calor",
                listOf(
                    "Una bolsa de agua caliente o un parche térmico en el bajo vientre alivia el dolor. En los estudios su efecto fue parecido al de los antiinflamatorios, aunque hay pocos ensayos. Cuidado con las quemaduras: nunca pongas calor muy fuerte directo sobre la piel.",
                ),
            ),
            Section(
                "Moverse",
                listOf(
                    "Una actividad física regular, unas tres sesiones de 45 a 60 minutos por semana, puede reducir claramente el dolor menstrual. Las pruebas son modestas, pero el riesgo es bajo y aporta otros beneficios. Caminar, nadar, yoga: elige lo que te vaya bien.",
                ),
            ),
            Section(
                "El jengibre",
                listOf(
                    "Unos pocos ensayos pequeños sugieren que el jengibre en polvo, tomado los primeros días, reduce el dolor. Las pruebas son débiles. Puede probarse, sin sustituir un tratamiento eficaz.",
                ),
            ),
            Section(
                "La píldora y el dolor",
                listOf(
                    "La píldora combinada reduce de media moderadamente el dolor de regla, pero no lo quita a todo el mundo. También puede causar efectos secundarios (sangrados irregulares, dolor de cabeza, náuseas).",
                    "El sangrado de la pausa entre envases no es una regla verdadera: viene de dejar las hormonas unos días. Si el dolor sigue con la píldora, consulta para no pasar por alto una causa como la endometriosis.",
                ),
            ),
            Section(
                "Cuándo consultar",
                listOf(
                    "El dolor menstrual es frecuente, pero un dolor que te impide ir a clase o al trabajo, que no cede con antiinflamatorios o que empeora con los años no es normal. Puede indicar endometriosis u otra causa que tiene tratamiento.",
                    "Háblalo con tu médico, matrona o ginecólogo. Anota tus dolores en Lunaison: un historial claro ayuda mucho en consulta.",
                ),
            ),
        ),
        sources = ArticlesFr.pain.sources,
    )

    val food = Article(
        id = "alimentation",
        title = "Alimentación y regla",
        summary = "El hierro ante todo. Para lo demás, pistas modestas y sin dietas milagro.",
        sections = listOf(
            Section(
                "El hierro",
                listOf(
                    "La regla hace perder hierro. Las necesidades son mayores en personas que menstrúan: 16 mg al día es la referencia europea. Las reglas abundantes pueden vaciar las reservas de hierro (ferritina), a veces incluso sin anemia, causando cansancio y falta de aire.",
                    "El hierro que mejor se absorbe está en la carne, el pescado y el marisco. Las legumbres (lentejas, garbanzos), el tofu, los cereales integrales y las verduras verdes también lo aportan. Combínalos con vitamina C (cítricos, pimiento, kiwi) y evita el té o el café en esas comidas.",
                    "No tomes suplementos de hierro sin consejo médico: un análisis de sangre indica si hace falta.",
                ),
            ),
            Section(
                "Los omega-3",
                listOf(
                    "Los omega-3, presentes en el pescado azul (sardina, caballa, salmón), las nueces y el aceite de colza, redujeron un poco el dolor menstrual en varios ensayos. Incluirlos en una dieta variada es sencillo y seguro.",
                ),
            ),
            Section(
                "El calcio",
                listOf(
                    "Un ensayo mostró que un buen aporte de calcio reducía las molestias antes de la regla. Lácteos, aguas ricas en calcio, almendras, verduras verdes y tofu son buenas fuentes.",
                ),
            ),
            Section(
                "Lo que no sabemos",
                listOf(
                    "Ningún alimento quita el dolor de regla, y las dietas que cambian todo el menú según cada fase no tienen base sólida. Una alimentación variada, suficiente agua y comidas regulares son la mejor base.",
                ),
            ),
        ),
        sources = ArticlesFr.food.sources,
    )

    val pms = Article(
        id = "spm",
        title = "El síndrome premenstrual",
        summary = "Síntomas de los días previos a la regla, qué puede ayudar y cuándo pedir apoyo.",
        sections = listOf(
            Section(
                "De qué hablamos",
                listOf(
                    "En los días previos a la regla, muchas personas notan pechos sensibles, hinchazón, cansancio, irritabilidad o bajón de ánimo. Estas molestias suelen desaparecer los primeros días de sangrado.",
                    "Anotarlas en Lunaison permite ver si se repiten cada ciclo. El inicio te muestra lo que suele volver en la fase actual.",
                ),
            ),
            Section(
                "Qué puede ayudar",
                listOf(
                    "La actividad física regular, dormir bien y comer a horarios regulares suelen ayudar. Un buen aporte de calcio también redujo estas molestias en un ensayo. Si sientes mucho cansancio o ánimo bajo, la falta de hierro puede sumarse: un análisis puede comprobarlo.",
                    "Saber que llega ese periodo también ayuda: planificar menos cosas o avisar a tu entorno evita tensiones.",
                ),
            ),
            Section(
                "Cuándo pedir ayuda",
                listOf(
                    "Si en esos días tu ánimo se hunde o la ansiedad y el enfado dañan tus relaciones o tu trabajo, habla con un médico. Existe una forma muy intensa (trastorno disfórico premenstrual) que provoca gran tristeza o enfado antes de la regla, y se trata. Si aparecen pensamientos oscuros, no esperes: llama al 024 en España o al 112 en Europa.",
                ),
            ),
            Section(
                "Anotar día a día durante dos ciclos",
                listOf(
                    "La memoria recuerda sobre todo los días difíciles y es fácil culpar de todo a las hormonas. Anotar cómo te sientes cada día durante al menos dos ciclos completos ayuda a comparar el final con el inicio del ciclo.",
                    "Es una referencia muy útil en consulta cuando los síntomas son fuertes. Un día sin anotaciones nunca significa ausencia de síntomas.",
                ),
            ),
        ),
        sources = ArticlesFr.pms.sources,
    )

    val consult = Article(
        id = "consulter",
        title = "Cuándo consultar",
        summary = "Señales para pedir cita médica y cómo hacerte escuchar en consulta.",
        sections = listOf(
            Section(
                "Pedir cita",
                listOf(
                    "Con tu médico, matrona o ginecólogo, si notas:",
                    "dolor que te impide hacer tus actividades o que no cede con antiinflamatorios;",
                    "reglas que duran más de 8 días, o tan abundantes que cambias de protección cada 1 o 2 horas, o con coágulos de más de 2,5 cm;",
                    "ciclos habitualmente menores de 24 días o mayores de 38 días en adultas (21 y 45 días en adolescentes);",
                    "más de tres meses sin regla, sin embarazo;",
                    "sangrados entre reglas o tras una relación, o flujo inusual (olor fuerte, picor, ardor, color amarillo o verde);",
                    "cansancio inusual o falta de aire con reglas abundantes, posible señal de falta de hierro (incluso sin anemia).",
                ),
            ),
            Section(
                "Preparar la consulta",
                listOf(
                    "Si temes que no tomen en serio tu dolor, lleva una frase corta con tus notas: «Estos son mis tres últimos ciclos. Este dolor me impide trabajar dos días al mes.»",
                    "También puedes preguntar: «¿Qué causas vamos a revisar y conviene mirar mis reservas de hierro (ferritina)?» Si no te sientes escuchada, pedir una segunda opinión es tu derecho.",
                ),
            ),
            Section(
                "La endometriosis",
                listOf(
                    "La endometriosis afecta a cerca de una de cada diez personas que menstrúan. Todavía tarda de media entre 7 y 12 años en diagnosticarse, muchas veces porque se normaliza el dolor. Reglas muy dolorosas o dolor en las relaciones o al ir al baño durante la regla merecen atención.",
                ),
            ),
            Section(
                "Llamar al 112 o ir a urgencias",
                listOf(
                    "Dolor repentino y muy fuerte en el bajo vientre, sobre todo si es posible un embarazo.",
                    "Sangrado muy abundante con malestar, mareo o palidez.",
                    "Fiebre con dolor en el bajo vientre.",
                    "Fiebre repentina, vómitos, sarpullido o mareo usando tampón o copa: retíralo y llama al 112, puede ser un síndrome de shock tóxico.",
                ),
            ),
        ),
        sources = ArticlesFr.consult.sources,
    )

    val heavyBleedingCauses = Article(
        id = "fibromes",
        title = "Reglas muy abundantes: miomas y otras causas",
        summary = "Qué puede explicar unas reglas muy abundantes o largas y por qué existen soluciones.",
        sections = listOf(
            Section(
                "¿Cuándo se consideran demasiado abundantes?",
                listOf(
                    "Reglas de más de 8 días, que obligan a cambiar protección cada 1 o 2 horas, levantarse de noche o expulsar coágulos mayores de 2,5 cm merecen consulta médica. No tienes que resignarte.",
                ),
            ),
            Section(
                "Causas frecuentes",
                listOf(
                    "Miomas (fibromas): bultos benignos (no cancerosos) en el músculo del útero. Son muy frecuentes y pueden hacer la regla más abundante o causar sensación de peso en el bajo vientre.",
                    "Pólipos: pequeños crecimientos benignos en la pared del útero que pueden causar sangrados entre reglas o mayor flujo.",
                    "Trastornos de la coagulación (como la enfermedad de von Willebrand): la sangre coagula un poco peor. Si tus reglas son muy abundantes desde la primera vez, o tienes moratones o sangrados nasales frecuentes, coméntalo al médico.",
                ),
            ),
            Section(
                "El hierro y las pruebas",
                listOf(
                    "Un sangrado abundante vacía poco a poco el hierro (ferritina) y causa cansancio, irritabilidad y falta de aire, incluso antes de que aparezca anemia.",
                    "Un análisis de sangre y, si hace falta, una ecografía suelen encontrar la causa. Hay tratamientos para reducir el flujo y recuperar el hierro.",
                ),
            ),
        ),
        sources = ArticlesFr.heavyBleedingCauses.sources,
    )

    val discharge = Article(
        id = "pertes",
        title = "Flujo normal o infección: cómo diferenciarlos",
        summary = "Reconocer el flujo normal que cambia con el ciclo y las señales para consultar.",
        sections = listOf(
            Section(
                "El flujo normal",
                listOf(
                    "Tener flujo blanco o transparente (moco cervical) es normal: limpia y protege la vagina. Su textura cambia durante el ciclo, de más seco a más fluido y elástico cerca de la ovulación.",
                    "No huele mal ni provoca picor ni ardor.",
                ),
            ),
            Section(
                "Señales de posible infección",
                listOf(
                    "Consulta con tu médico, matrona o centro de salud sexual si notas un cambio inusual: olor fuerte, color amarillo, verde o gris, o textura espesa como leche cortada.",
                    "Picor, ardor al orinar, dolor en el bajo vientre o sangrado entre reglas también son motivos de consulta. Algunas infecciones de transmisión sexual (ITS) pueden causarlo y se tratan bien.",
                ),
            ),
            Section(
                "Cuidados diarios",
                listOf(
                    "Lava solo la parte externa con agua tibia y jabón suave sin perfume. Evita geles perfumados, toallitas perfumadas y lavados internos: alteran la flora natural.",
                    "Si estás embarazada y tu flujo cambia de aspecto u olor, avisa cuanto antes a tu matrona o médico.",
                ),
            ),
        ),
        sources = ArticlesFr.discharge.sources,
    )

    val protection = Article(
        id = "protections",
        title = "Protecciones y shock tóxico",
        summary = "Cómo usar tampones y copas para reducir un riesgo poco común pero grave.",
        sections = listOf(
            Section(
                "El síndrome de shock tóxico menstrual",
                listOf(
                    "Es una infección rara causada por una toxina producida por la bacteria estafilococo dorado. Se relaciona con llevar demasiado tiempo una protección interna, como tampón o copa.",
                ),
            ),
            Section(
                "Buenos hábitos",
                listOf(
                    "Lávate las manos antes y después de cambiar de protección.",
                    "Respeta el tiempo máximo del prospecto y no lo superes por la noche: usa compresa o braga menstrual para dormir si hace falta.",
                    "Elige la absorción más baja adecuada a tu flujo y usa tampones solo durante la regla.",
                ),
            ),
            Section(
                "Señales de alerta",
                listOf(
                    "Fiebre repentina, vómitos o diarrea, sarpullido parecido a una quemadura solar, malestar o mareo con una protección interna: retírala y llama al 112.",
                ),
            ),
        ),
        sources = ArticlesFr.protection.sources,
    )

    val predictions = Article(
        id = "previsions",
        title = "Lo que pueden decir las previsiones",
        summary = "Estimaciones útiles para organizarse, no un método anticonceptivo.",
        sections = listOf(
            Section(
                "Un intervalo, no una fecha exacta",
                listOf(
                    "Incluso en personas muy regulares, el ciclo varía unos días. Por eso Lunaison muestra un intervalo probable que se ajusta al anotar más ciclos.",
                ),
            ),
            Section(
                "No es un anticonceptivo",
                listOf(
                    "La ovulación no se ve: Lunaison la estima a partir de tus reglas con margen de error. Los métodos de calendario fallan a menudo: hasta una de cada cuatro personas se queda embarazada en un año. Tras un parto, puede haber ovulación antes de que vuelva la regla. Para evitar un embarazo, consulta con un profesional o un centro de salud sexual.",
                ),
            ),
            Section(
                "Un retraso",
                listOf(
                    "Un retraso puede deberse a estrés, viaje, enfermedad, cambios de peso, deporte intenso, lactancia o embarazo. Si es posible un embarazo, una prueba de orina suele ser fiable desde el primer día de retraso y aún más unos días después.",
                ),
            ),
            Section(
                "Los ciclos cambian",
                listOf(
                    "Estudios con miles de personas muestran que cada ciclo varía un poco de un mes a otro. Un día sin registro nunca significa ausencia de síntomas o sangrado.",
                ),
            ),
        ),
        sources = ArticlesFr.predictions.sources,
    )

    val partners = Article(
        id = "entourage",
        title = "Para tu entorno",
        summary = "Entender lo que vive una persona durante su ciclo y cómo apoyar sin invadir.",
        sections = listOf(
            Section(
                "Qué conviene saber",
                listOf(
                    "La regla y los días previos pueden traer dolor, cansancio y cambios de ánimo muy reales. No son exageraciones ni están «en la cabeza».",
                    "Cada ciclo y cada persona son distintos. La mejor forma de saber qué ayuda es preguntar. También puedes leer las fichas sobre dolor y síndrome premenstrual.",
                ),
            ),
            Section(
                "Qué suele ayudar",
                listOf(
                    "Hacerte cargo de tareas cotidianas sin esperar a que te lo pidan.",
                    "Ofrecer una bolsa de agua caliente, comida, calma o simplemente compañía.",
                    "No comentar el ánimo: «debes de tener la regla» duele más de lo que ayuda.",
                ),
            ),
            Section(
                "Qué puede herir sin querer",
                listOf(
                    "Muchas parejas se sienten perdidas o preocupadas. Decir «te creo» y «¿qué te ayudaría?» refuerza la confianza. Minimizar el dolor o decir «exageras» aísla más.",
                    "Preguntar por necesidades concretas, aceptar cambios de plan sin reproches, evitar consejos médicos no pedidos y no vigilar la app ayudan a mantener la calma.",
                ),
            ),
            Section(
                "Lo que recibes",
                listOf(
                    "Si alguien te envía un mensaje desde Lunaison, lo eligió en ese momento. Nada se comparte automáticamente. Respeta también el día en que deje de compartir.",
                ),
            ),
        ),
        sources = ArticlesFr.partners.sources,
    )

    val symptothermie = Article(
        id = "symptothermie",
        title = "Observar tu flujo (moco) y temperatura",
        summary = "Cómo seguir señales de ovulación en Lunaison, qué altera las mediciones y sus límites.",
        sections = listOf(
            Section(
                "El flujo blanco (moco cervical)",
                listOf(
                    "Por efecto de los estrógenos, el flujo cambia a lo largo del ciclo. Tras la regla suele haber sensación seca o poco húmeda, y luego se vuelve cremoso o pegajoso.",
                    "Cerca de la ovulación se vuelve más abundante, claro y elástico, como clara de huevo cruda. Después, la progesterona lo vuelve seco o espeso. Si huele fuerte o pica, consulta la ficha «Flujo normal o infección».",
                ),
            ),
            Section(
                "La temperatura al despertar (basal)",
                listOf(
                    "Se toma por la mañana al despertar, antes de levantarte, si es posible a la misma hora y con el mismo termómetro. Tras la ovulación, la progesterona la sube entre 0,2 y 0,5 °C hasta la siguiente regla.",
                    "Puede alterarse por fiebre, noche corta, alcohol el día anterior, viaje o cambio de hora al despertar. Anota el contexto si hace falta.",
                ),
            ),
            Section(
                "Qué hace Lunaison con tu temperatura",
                listOf(
                    "Busca una subida mantenida: tres medidas seguidas por encima de las seis anteriores, con la tercera al menos 0,2 °C más alta. Hacen falta seis medidas previas; los días sin dato no estorban.",
                    "Una subida sugiere después que probablemente hubo ovulación, sin poder fijar el día exacto; no la predice antes. La regla suele llegar 10 a 16 días después. Lunaison usa 13 días hasta medir al menos dos de tus ciclos.",
                    "Un dato alterado puede crear una falsa subida: mejor no anotarlo o borrarlo. Los valores fuera de 35,0–37,8 °C se ignoran.",
                    "Este cálculo no sustituye un método aprendido con formación ni es anticonceptivo.",
                ),
            ),
            Section(
                "Para qué sirve este seguimiento",
                listOf(
                    "Estas dos señales sugieren después que probablemente hubo ovulación y ayudan a localizar los días fértiles al buscar embarazo. Observar sin formación no sustituye un anticonceptivo fiable.",
                ),
            ),
            Section(
                "Termómetro o reloj inteligente",
                listOf(
                    "Los relojes y anillos miden la temperatura de la piel por la noche. Suele mostrar el cambio en dos niveles, pero varía más con el ambiente o el sueño. No sustituye la temperatura al despertar.",
                ),
            ),
        ),
        sources = ArticlesFr.symptothermie.sources,
    )

    val transitions = Article(
        id = "transitions",
        title = "Primeras reglas, dejar la píldora y posparto",
        summary = "Por qué los ciclos son irregulares en grandes cambios y cómo ajustar Lunaison.",
        sections = listOf(
            Section(
                "Los primeros años (adolescencia)",
                listOf(
                    "Durante los dos o tres años tras la primera regla, el cuerpo ajusta su ritmo. Ciclos de 21 a 45 días, a veces sin ovulación, son normales a esa edad.",
                ),
            ),
            Section(
                "Tras dejar la anticoncepción hormonal",
                listOf(
                    "El sangrado con píldora combinada no es una regla real, sino por la pausa entre envases. Al dejarla, el ciclo natural puede tardar semanas o meses en regularse.",
                ),
            ),
            Section(
                "Posparto y lactancia",
                listOf(
                    "Tras un parto, el regreso de la regla varía mucho. La lactancia exclusiva y frecuente suele retrasar la ovulación, pero la primera puede llegar antes de la primera regla.",
                    "Durante embarazo, lactancia o anticoncepción continua, elige esa opción en Ajustes > Mi situación: las previsiones se pausan. Si vuelven ciclos irregulares, elige «Ciclos irregulares».",
                ),
            ),
            Section(
                "Perimenopausia",
                listOf(
                    "En los años previos a la menopausia, la duración cambia más: diferencias de una semana o más entre ciclos, luego pausas de dos meses o más sin regla, a veces con sofocos, sudores nocturnos o mal sueño.",
                    "Lunaison no diagnostica perimenopausia. Si tus ciclos varían mucho, activar «Ciclos irregulares» evita fechas engañosas y mantiene un historial claro.",
                ),
            ),
        ),
        sources = ArticlesFr.transitions.sources,
    )

    val pillCalm = Article(
        id = "pilule-serenite",
        title = "Píldora: aliviar la carga mental",
        summary = "Por qué preocupa tanto olvidarla, qué tener claro y cómo llevarlo con más calma.",
        sections = listOf(
            Section(
                "Por qué es tan común preocuparse",
                listOf(
                    "Recordar una pastilla cada día a la misma hora exige atención. Dudar si la tomaste hoy o ayer es normal: olvidar le pasa a cualquiera, no es falta de cuidado.",
                    "La ansiedad suele nacer de la incertidumbre. Sin conocer el margen de tu píldora, hasta veinte minutos de retraso pueden asustar sin motivo.",
                ),
            ),
            Section(
                "Tener referencias claras",
                listOf(
                    "Lee una vez el prospecto con calma para recordar su margen de tolerancia. En general, sigue protegiendo con menos de 12 horas de retraso en píldora combinada y 3, 12 o 24 horas (drospirenona) en píldora de solo progestágeno según el nombre del envase. Pregunta en farmacia si dudas: el prospecto manda.",
                    "Si pasaste ese margen, consulta la ficha «Anticoncepción y regla» para ver los pasos. Tras una relación de riesgo, la anticoncepción de urgencia sigue siendo opción entre 3 y 5 días según el método.",
                ),
            ),
            Section(
                "Aligerar el día a día",
                listOf(
                    "Apóyate en rutinas en lugar de solo en la memoria. Une la toma a un gesto diario (lavarte los dientes, café, cargar el móvil) y deja el envase a la vista.",
                    "Los días impresos en el blíster resuelven dudas al instante. En Lunaison para Android, el recordatorio persistente sigue visible hasta marcar «Tomada» o «No tomada».",
                    "Si tienes pareja, esa carga no tiene por qué recaer en una sola persona. Compartir un recordatorio o tener preservativos de respaldo ayuda.",
                ),
            ),
            Section(
                "Si el estrés sigue pesando mucho",
                listOf(
                    "Tomar la píldora no debería ser una preocupación constante. Si el miedo al olvido pesa demasiado, hablar con una matrona, médico o ginecólogo es totalmente válido.",
                    "Cambiar la hora o probar otro método menos exigente (parche, anillo, implante, DIU, preservativos u otro) suele aliviar mucho. El mejor método es el que encaja con tu vida.",
                ),
            ),
        ),
        sources = ArticlesFr.pillCalm.sources,
    )

    val all: List<Article> = listOf(cycle, pain, pms, food, consult, heavyBleedingCauses, discharge, protection, predictions, symptothermie, transitions, pillCalm, partners)
}
