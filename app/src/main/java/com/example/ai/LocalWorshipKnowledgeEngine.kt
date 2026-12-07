package com.example.ai

/**
 * Motor de conhecimento ministerial e musical para a RecOnLine IA.
 * Fornece respostas didáticas, ricas, biblicamente fundamentadas e tecnicamente precisas
 * mesmo quando offline ou como complemento inteligente às respostas do modelo generativo.
 */
object LocalWorshipKnowledgeEngine {

    data class KnowledgeResponse(
        val text: String,
        val suggestedFollowUps: List<String>,
        val categoryBadge: String
    )

    fun findBestResponse(query: String): KnowledgeResponse {
        val q = query.lowercase().trim()

        return when {
            // Banda / Ministério de louvor / Instrumentos de base (bateria, baixo, guitarra)
            containsAny(q, "banda", "bateria", "contrabaixo", "guitarra", "ensaio", "equipe de louvor", "entrosamento", "transição de louvor") ||
            (q.contains("baixo") && q.contains("bateria")) -> {
                KnowledgeResponse(
                    text = """
                    🎸 **COORDENAÇÃO E DINÂMICA DE BANDA NO LOUVOR (RecOnLine IA)**

                    Tocar em uma banda de igreja exige muito mais sensibilidade e escuta mútua do que técnica pura. Veja as diretrizes essenciais:

                    ### 1. O Triângulo de Ouro: Bateria, Baixo e Violão
                    * **Bumbo e Baixo Sincronizados:** O baixista deve colar seu ataque rítmico no bumbo da bateria (*kick*). Isso cria peso sólido e limpo na acústica do templo.
                    * **Violão como Condução Acústica:** O violão traz o ritmo percussivo das cordas. Se a bateria estiver cheia, o violão deve ser mais leve para não embolar as frequências médias.

                    ### 2. Teclado e Guitarra: Criando Ambiência (Worship)
                    * **Teclado (Pads):** O som contínuo de *Pad* suave no fundo preenche os vazios e ajuda o ministro nas orações e ministração. Evite usar a mão esquerda pesada em regiões graves para não competir com o contrabaixo!
                    * **Guitarra Ambiência:** Uso sábio de *Dotted Eighth Delay* (colcheia pontuada) e *Reverb Shimmer* moderado. No louvor, menos notas tocadas com o timbre certo valem mais do que solos rápidos.

                    ### 3. Dinâmica de Crescendo e Queda:
                    * **Intro/Verso 1:** Arranjo acústico e minimalista (piano + violão + pratos suaves).
                    * **Refrão:** Entrada da condução de baixo e caixa da bateria.
                    * **Ponte/Clímax:** Banda completa com intensidade máxima.
                    * **Queda (Momento Espontâneo):** Apenas pad e violão dedilhado para que as **vozes da igreja** sejam o instrumento mais alto do templo!

                    ### 4. Transições Suaves entre Canções:
                    * Use acordes de passagem e notas pedais na mesma tonalidade (ou no tom relativo) para evitar pausas constrangedoras.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Dicas de timbres worship para teclado e guitarra",
                        "Como fazer ensaios mais rápidos e produtivos?",
                        "Como controlar o volume da bateria no templo?"
                    ),
                    categoryBadge = "Banda de Louvor"
                )
            }

            // Separação de voz / vocal / naipes
            containsAny(q, "separação de voz", "separar voz", "soprano", "contralto", "tenor", "segunda voz", "terça", "sexta", "naipe", "abrir voz", "harmonia vocal") ||
            (q.contains("baixo") && (q.contains("voz") || q.contains("coral") || q.contains("canto") || q.contains("cantor"))) -> {
                KnowledgeResponse(
                    text = """
                    🎙️ **GUIA DE SEPARAÇÃO DE VOZES NO LOUVOR (RecOnLine IA)**

                    A harmonia vocal enriquece o louvor congregacional e eleva a beleza do culto ao Senhor. Veja como estruturar:

                    ### 1. Classificação dos 4 Naipes Básicos:
                    * **Soprano (Voz Aguda Feminina):** Geralmente conduz a melodia principal (1ª voz). Tessitura média: C4 a A5.
                    * **Contralto (Voz Grave Feminina):** Faz a harmonia intermediária, geralmente uma terça abaixo ou sexta abaixo da melodia. Cria o "corpo" do arranjo vocal. Tessitura: F3 a D5.
                    * **Tenor (Voz Aguda Masculina):** Canta a melodia oitavada abaixo do soprano ou faz contra-cantos e terças superiores masculinas. Tessitura: C3 a G4.
                    * **Baixo (Voz Grave Masculina):** Faz a sustentação harmônica (fundamentais e quintas dos acordes), ancorando o acorde com peso e firmeza. Tessitura: E2 a C4.

                    ### 2. Regras Práticas para Montar Arranjos:
                    1. **Harmonia em Terças:** O método mais comum no louvor. Se o Soprano canta a nota **Mi**, o Contralto pode cantar o **Dó** (terça abaixo) ou **Sol** (terça acima).
                    2. **Uníssono Dinâmico:** Não cante em vozes a música inteira! Comece estrofes em uníssono (todos na mesma nota melódica) para dar clareza à letra, e abra as vozes no **Refrão** ou clímax.
                    3. **Equilíbrio de Volume:** A voz principal nunca pode ser encoberta pelas aberturas vocais.

                    ### 3. Aquecimento e Afinação:
                    * Faça vibração de lábios (*brrr*) e língua (*trrr*) em escalas de 5 notas antes do ensaio.
                    * Beba bastante água em temperatura ambiente e evite pigarrear.

                    📖 *Fundamento Bíblico:* "Cantai-lhe um cântico novo; tocai bem e com júbilo." (Salmos 33:3)
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Como aquecer a voz antes do culto?",
                        "Como treinar contraltos que perdem o tom?",
                        "Exemplo prático de abertura para refrão"
                    ),
                    categoryBadge = "Vocal & Naipes"
                )
            }

            // Adoração vs Louvor / Bíblia
            containsAny(q, "adoração", "louvor", "bíblia", "biblicamente", "salmo", "davi", "culto", "levita", "teologia", "espírito e em verdade") -> {
                KnowledgeResponse(
                    text = """
                    ⛪ **LOUVOR E ADORAÇÃO: FUNDAMENTAÇÃO BÍBLICA (RecOnLine IA)**

                    Biblicamente, há distinções ricas e profundas entre Louvor e Adoração:

                    ### 1. Louvor (Agradecimento e Celebração Externa)
                    * **Termos Originais:** No hebraico bíblico temos *Yadah* (estender as mãos em gratidão), *Tehillah* (cântico de exaltação) e *Halal* (celebrar com júbilo - raiz de Aleluia!).
                    * **Foco:** Louvamos a Deus pelo que Ele **FAZ** (suas obras poderosas, livramentos, milagres e bênçãos).
                    * **Expressão:** É exuberante, alegre, comunitário e visível. (Salmos 150:1-6).

                    ### 2. Adoração (Entrega Total e Intimidade)
                    * **Termos Originais:** Hebraico *Shachah* e grego *Proskuneo* (prostrar-se, curvar-se em reverência, beijar a mão).
                    * **Foco:** Adoramos a Deus por quem Ele **É** (Sua santidade, soberania, amor eterno e majestade).
                    * **Essência:** Não é apenas um ritmo lento ou uma música introspectiva; é um **estilo de vida** de submissão e obediência.
                    * Jesus declarou: *"Os verdadeiros adoradores adorarão o Pai em espírito e em verdade"* (João 4:23-24).

                    ### 3. A Ordem no Culto:
                    * O apóstolo Paulo orienta: *"Faça-se tudo para edificação"* e *"com decência e ordem"* (1 Coríntios 14:26, 40).
                    * O ministério de louvor não é um show para aplausos humanos, mas uma oferta de gratidão ao Todo-Poderoso e um canal para conduzir a igreja à presença de Deus.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Qual o papel dos levitas no Antigo Testamento?",
                        "Como escolher repertório focado na Palavra?",
                        "Versículos sobre louvor congregacional"
                    ),
                    categoryBadge = "Teologia & Bíblia"
                )
            }

            // Coral / Regência
            containsAny(q, "coral", "regência", "regente", "ensaio de coral", "coro", "uníssono") -> {
                KnowledgeResponse(
                    text = """
                    👥 **MANUAL PRÁTICO PARA CORAIS E REGÊNCIA (RecOnLine IA)**

                    Um coral é uma das mais belas manifestações do louvor na casa do Senhor (1 Crônicas 25).

                    ### 1. Posicionamento Estratégico dos Naipes:
                    * **Formação Tradicional (da esquerda para a direita de quem assiste):**
                      - Frente: Sopranos (à esquerda) | Contraltos (à direita)
                      - Atrás: Tenores (à esquerda) | Baixos (à direita)
                    * Essa disposição facilita a audição cruzada e o equilíbrio harmônico.

                    ### 2. Fundamentos da Regência Básica:
                    * **Postura:** Braços abertos acolhendo o coro, olhar constante nos integrantes, sem prender os olhos apenas na partitura/letra.
                    * **Padrões de Compassos:**
                      - **Compasso Quaternário (4/4):** 1 (desce), 2 (esquerda), 3 (direita), 4 (sobe).
                      - **Compasso Ternário (3/4):** 1 (desce), 2 (fora/direita), 3 (sobe).
                      - **Compasso Binário (2/4):** 1 (desce), 2 (sobe em arco).
                    * **Entradas (Levare/Anacruse):** Respire audivelmente com o grupo no tempo imediatamente anterior à primeira nota.

                    ### 3. Dicção e Projeção Coletiva:
                    * Corais cantam **palavras**, não apenas notas. As consoantes finais (R, S, M, N) devem ser pronunciadas e cortadas rigorosamente juntas pelo gesto do regente.
                    * Exercite a abertura vertical da boca (formato de "bocejo") para enriquecer os harmônicos.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Exercícios de respiração para coral",
                        "Como iniciar um coral de jovens ou irmãs?",
                        "Repertório clássico para datas comemorativas"
                    ),
                    categoryBadge = "Coral & Regência"
                )
            }

            // Hinos e História
            containsAny(q, "hino", "harpa", "harpa cristã", "cantor cristão", "história de hino", "tradicional") -> {
                KnowledgeResponse(
                    text = """
                    🎼 **HINOS TRADICIONAIS DA FÉ & HARPA CRISTÃ (RecOnLine IA)**

                    Os hinos clássicos carregam rica teologia bíblica e nasceram frequentemente em momentos de profunda provação e fé inabalável.

                    ### 1. Histórias Inspiradoras dos Grandes Hinos:
                    * **"Sou Feliz com Jesus" (It Is Well With My Soul):**
                      Escrito por Horatio Spafford em 1873 após perder seus bens no grande incêndio de Chicago e suas quatro filhas no naufrágio do navio Ville du Havre. Ao passar pelo local exato do naufrágio, escreveu: *"Se a paz, a mais doce, me der gozo aqui, se as dores mais fortes vierem a mim... Sou feliz com Jesus!"*
                    * **"Castelo Forte" (Ein feste Burg ist unser Gott):**
                      Composto por Martinho Lutero durante a Reforma Protestante, baseado no Salmo 46 (*"Deus é o nosso refúgio e fortaleza"*). Tornou-se o hino da coragem cristã.
                    * **"Porque Ele Vive" (Because He Lives):**
                      Escrito por Bill e Gloria Gaither nos anos 70, em meio a incertezas mundiais e no nascimento de seu filho, declarando a vitória de Cristo sobre a morte e o medo do amanhã.

                    ### 2. A Harpa Cristã no Brasil:
                    * Lançada oficialmente em 1922 em Recife/PE com 418 hinos (hoje com 640), adaptando ricas melodias europeias e americanas com letras fervorosas pentecostais e evangelísticas.

                    ### 3. Como Tocar Hinos na Banda Moderna:
                    * Preserve a melodia consagrada e a letra fiel.
                    * Atualize a levada rítmica (adicionando levada pop/worship em 4/4 ou mantendo o compasso 6/8 e 3/4 com bateria fluida).
                    * Substitua acordes retos por acordes com sétima maior (7M) e nona (9) para modernizar o brilho harmônico.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Cifras rearmonizadas de hinos da Harpa",
                        "História do hino 'Grandioso És Tu'",
                        "Como incluir hinos no culto de domingo"
                    ),
                    categoryBadge = "Hinos & História"
                )
            }

            // Instrumentos musicais & Teoria
            containsAny(q, "instrumento", "violão", "teclado", "guitarra", "baixo", "campo harmônico", "escala", "cifra", "afinação") -> {
                KnowledgeResponse(
                    text = """
                    🎹 **INSTRUMENTOS MUSICAIS & TEORIA HARMÔNICA (RecOnLine IA)**

                    Aprimorar a habilidade técnica é mandamento bíblico: *"Tocai bem e com júbilo"* (Sl 33:3).

                    ### 1. Teclado / Piano no Louvor:
                    * **Acordes Abertos (Open Voicings):** Em vez de tocar tríades fechadas na mão direita (ex: C-E-G), abra as vozes (ex: Fundamental e Quinta na mão esquerda; Terça, Quinta e Nona na mão direita).
                    * **Uso da Nona (add9):** Acordes como C(add9), G(add9), F(add9) conferem aquela sonoridade moderna de adoração reflexiva.

                    ### 2. Violão Congregacional:
                    * Use o **Capotraste (Braçadeira)** para aproveitar a ressonância de cordas soltas (tocar em E, G ou D forma shapes maravilhosos).
                    * Ritmo constante de marcação: O violão define o andamento (BPM) para toda a congregação cantar com segurança.

                    ### 3. Campo Harmônico Maior no Louvor:
                    * Tom de Sol Maior (G) — O tom mais usado em louvores:
                      - I: **G** (Tônica / Repouso)
                      - ii: **Am** (Subdominante menor)
                      - iii: **Bm** (Tônica relativa)
                      - IV: **C** (Subdominante / Movimento)
                      - V: **D** (Dominante / Tensão de volta para o G)
                      - vi: **Em** (Relativa menor / Emoção e profundidade)
                      - vii°: **F#m7(b5)** (Sensível)

                    ### 4. Modulações Elegantes:
                    * Subir meio tom (ex: C -> C#) ou um tom inteiro (ex: G -> A):
                    * Toque a dominante do novo tom (V7 ou V/novo tom) durante o compasso de transição.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Como usar o capotraste no violão gospel?",
                        "Voicings de piano para momentos de oração",
                        "Dicas para regulagem de som e retorno acústico"
                    ),
                    categoryBadge = "Instrumentos & Teoria"
                )
            }

            // Secular vs Bíblico
            containsAny(q, "secular", "secularmente", "música secular", "mundo", "teoria musical") -> {
                KnowledgeResponse(
                    text = """
                    🌐 **MÚSICA: PERSPECTIVA SECULAR VS. BÍBLICA (RecOnLine IA)**

                    Como conciliar o conhecimento musical secular (técnico) com a espiritualidade cristã?

                    ### 1. A Música como Criação de Deus:
                    * As notas musicais, as leis físicas da acústica, as ondas sonoras e a harmonia foram criadas por Deus, não pelo homem.
                    * O estudo secular de **teoria musical**, percepção, partitura e técnica instrumental é um dom comum e legítimo que os músicos cristãos devem aproveitar para crescer em excelência.

                    ### 2. Onde Está a Diferença Vital?
                    * **No Propósito e no Alvo:**
                      - Na música secular/comercial, o objetivo é frequentemente o lucro, a exaltação do artista, o entretenimento puramente sensorial ou mensagens mundanas.
                      - Na música cristã, o objetivo primordial é a **Glória de Deus**, a ministração aos corações, o arrependimento, a edificação do corpo de Cristo e a celebração das verdades eternas.
                    * **Na Fonte de Inspiração:** O louvor bíblico brota de uma vida cheia do Espírito Santo (Efésios 5:18-19).

                    ### 3. Princípio do Equilíbrio:
                    * Nem desleixo técnico sob pretexto de "apenas espiritualidade", nem frieza técnica sem unção e oração.
                    * Seja o melhor músico tecnicamente que você puder, com o coração mais humilde e consagrado ao Senhor Jesus.
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Cristão pode estudar métodos seculares de música?",
                        "Como manter a humildade no ministério de louvor?",
                        "O que Paulo ensina em Efésios 5:19 sobre cânticos?"
                    ),
                    categoryBadge = "Secular & Bíblico"
                )
            }

            // Resposta de Boas-Vindas e Ajuda Geral
            else -> {
                KnowledgeResponse(
                    text = """
                    Graça e Paz! Sou a **RecOnLine IA**, seu agente inteligente e conselheiro ministerial na Rádio RecOnLine. 🎵✨

                    Estou pronto para orientar você, seu grupo de louvor, coral, banda e ministério pastoral nos seguintes temas:

                    1. 🎙️ **Separação de Vozes:** Soprano, Contralto, Tenor e Baixo; harmonização em terças e sextas; aquecimento e saúde vocal.
                    2. ⛪ **Adoração & Louvor Bíblico:** Diferença bíblica, Salmos, papel dos levitas, postura espiritual e ordem no culto.
                    3. 👥 **Corais & Regência:** Divisão de naipes, marcação de compassos, dinâmica de ensaio e dicção coletiva.
                    4. 🎸 **Banda & Ministério:** Bateria, baixo, violão, teclado, guitarra, ambiências worship e dinâmica de volume.
                    5. 🎹 **Instrumentos & Teoria:** Cifras, campo harmônico, modulações, voicings e escalas.
                    6. 🎼 **Hinos da Fé:** Harpa Cristã, histórias dos hinos clássicos e arranjos modernos.
                    7. 🌐 **Perspectiva Secular & Bíblica:** Excelência técnica com integridade espiritual.

                    Como posso ajudar seu ministério ou seus estudos hoje? Escolha um tópico acima ou digite sua dúvida específica!
                    """.trimIndent(),
                    suggestedFollowUps = listOf(
                        "Como separar vozes para Soprano e Contralto?",
                        "Qual a diferença bíblica entre louvor e adoração?",
                        "Dicas para entrosar bateria e baixo na igreja",
                        "Como reger um coral na igreja?"
                    ),
                    categoryBadge = "RecOnLine IA"
                )
            }
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it, ignoreCase = true) }
    }
}
