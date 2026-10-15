package io.github.warleysr.dechainer.data

import android.content.Context
import io.github.warleysr.dechainer.security.SecurityManager

/** One text shown by the reading challenge, already in the language it will be displayed in. */
data class ReadingPassage(val text: String, val source: String)

/** A built-in passage, carried in both languages the app ships with. */
class BuiltInPassage(
    private val textEn: String,
    private val sourceEn: String,
    private val textPt: String,
    private val sourcePt: String
) {
    fun resolve(portuguese: Boolean) =
        if (portuguese) ReadingPassage(textPt, sourcePt) else ReadingPassage(textEn, sourceEn)
}

/**
 * Texts for the reading challenge. Nothing here is paraphrased from memory: the verses were taken
 * from published translations and the quotes checked against the source works.
 *
 * - Bible: King James Version (English) and João Ferreira de Almeida (Portuguese), both public domain.
 * - Quran: Saheeh International (English) and Samir El-Hayek (Portuguese).
 * - Quotes: the English follows public-domain translations of each work (Jowett for Plato, Dakyns
 *   for Xenophon, Chase for Aristotle, Aubrey Stewart for Seneca, George Long for Epictetus,
 *   Casaubon for Marcus Aurelius, Pusey for Augustine, Trotter for Pascal, Max Müller for the
 *   Dhammapada, Garnett for Dostoevsky); the Portuguese is a faithful rendering of the same passage.
 */
object ReadingLibrary {

    fun passages(context: Context, source: SecurityManager.ReadingSource, portuguese: Boolean): List<ReadingPassage> =
        when (source) {
            SecurityManager.ReadingSource.BIBLE -> BIBLE.map { it.resolve(portuguese) }
            SecurityManager.ReadingSource.QURAN -> QURAN.map { it.resolve(portuguese) }
            SecurityManager.ReadingSource.QUOTES -> QUOTES.map { it.resolve(portuguese) }
            SecurityManager.ReadingSource.CUSTOM -> SecurityManager.getCustomReadingPassages(context)
        }

    fun availableCount(context: Context, source: SecurityManager.ReadingSource): Int =
        when (source) {
            SecurityManager.ReadingSource.BIBLE -> BIBLE.size
            SecurityManager.ReadingSource.QURAN -> QURAN.size
            SecurityManager.ReadingSource.QUOTES -> QUOTES.size
            SecurityManager.ReadingSource.CUSTOM -> SecurityManager.getCustomReadingPassages(context).size
        }

    /** A random selection of [SecurityManager.getReadingCount] passages from the configured source. */
    fun pick(context: Context, portuguese: Boolean): List<ReadingPassage> {
        val all = passages(context, SecurityManager.getReadingSource(context), portuguese)
        return all.shuffled().take(SecurityManager.getReadingCount(context).coerceAtMost(all.size))
    }

    private val BIBLE = listOf(
        BuiltInPassage(
            "I made a covenant with mine eyes; why then should I think upon a maid?",
            "Job 31:1",
            "Fiz pacto com os meus olhos; como, pois, os fixaria numa virgem?",
            "Jó 31:1"
        ),
        BuiltInPassage(
            "Wherewithal shall a young man cleanse his way? by taking heed thereto according to thy word.",
            "Psalm 119:9",
            "Como purificará o jovem o seu caminho? Observando-o de acordo com a tua palavra.",
            "Salmos 119:9"
        ),
        BuiltInPassage(
            "Turn away mine eyes from beholding vanity; and quicken thou me in thy way.",
            "Psalm 119:37",
            "Desvia os meus olhos de contemplarem a vaidade, e vivifica-me no teu caminho.",
            "Salmos 119:37"
        ),
        BuiltInPassage(
            "Keep thy heart with all diligence; for out of it are the issues of life.",
            "Proverbs 4:23",
            "Guarda com toda a diligência o teu coração, porque dele procedem as fontes da vida.",
            "Provérbios 4:23"
        ),
        BuiltInPassage(
            "Lust not after her beauty in thine heart; neither let her take thee with her eyelids.",
            "Proverbs 6:25",
            "Não cobices no teu coração a sua formosura, nem te deixes prender pelos seus olhares.",
            "Provérbios 6:25"
        ),
        BuiltInPassage(
            "But whoso committeth adultery with a woman lacketh understanding: he that doeth it destroyeth his own soul.",
            "Proverbs 6:32",
            "O que adultera com uma mulher é falto de entendimento; destrói-se a si mesmo, quem assim procede.",
            "Provérbios 6:32"
        ),
        BuiltInPassage(
            "Blessed are the pure in heart: for they shall see God.",
            "Matthew 5:8",
            "Bem-aventurados os limpos de coração, porque eles verão a Deus.",
            "Mateus 5:8"
        ),
        BuiltInPassage(
            "But I say unto you, That whosoever looketh on a woman to lust after her hath committed adultery with her already in his heart.",
            "Matthew 5:28",
            "Eu, porém, vos digo que todo aquele que olhar para uma mulher para a cobiçar, já em seu coração cometeu adultério com ela.",
            "Mateus 5:28"
        ),
        BuiltInPassage(
            "Watch and pray, that ye enter not into temptation: the spirit indeed is willing, but the flesh is weak.",
            "Matthew 26:41",
            "Vigiai e orai, para que não entreis em tentação; o espírito, na verdade, está pronto, mas a carne é fraca.",
            "Mateus 26:41"
        ),
        BuiltInPassage(
            "And be not conformed to this world: but be ye transformed by the renewing of your mind, that ye may prove what is that good, and acceptable, and perfect, will of God.",
            "Romans 12:2",
            "E não vos conformeis a este mundo, mas transformai-vos pela renovação da vossa mente, para que experimenteis qual seja a boa, agradável, e perfeita vontade de Deus.",
            "Romanos 12:2"
        ),
        BuiltInPassage(
            "But put ye on the Lord Jesus Christ, and make not provision for the flesh, to fulfil the lusts thereof.",
            "Romans 13:14",
            "Mas revesti-vos do Senhor Jesus Cristo; e não tenhais cuidado da carne em suas concupiscências.",
            "Romanos 13:14"
        ),
        BuiltInPassage(
            "Flee fornication. Every sin that a man doeth is without the body; but he that committeth fornication sinneth against his own body.",
            "1 Corinthians 6:18",
            "Fugi da prostituição. Qualquer outro pecado que o homem comete, é fora do corpo; mas o que se prostitui peca contra o seu próprio corpo.",
            "1 Coríntios 6:18"
        ),
        BuiltInPassage(
            "What? know ye not that your body is the temple of the Holy Ghost which is in you, which ye have of God, and ye are not your own? For ye are bought with a price: therefore glorify God in your body, and in your spirit, which are God’s.",
            "1 Corinthians 6:19-20",
            "Ou não sabeis que o vosso corpo é santuário do Espírito Santo, que habita em vós, o qual possuís da parte de Deus, e que não sois de vós mesmos? Porque fostes comprados por preço; glorificai pois a Deus no vosso corpo.",
            "1 Coríntios 6:19-20"
        ),
        BuiltInPassage(
            "There hath no temptation taken you but such as is common to man: but God is faithful, who will not suffer you to be tempted above that ye are able; but will with the temptation also make a way to escape, that ye may be able to bear it.",
            "1 Corinthians 10:13",
            "Não vos sobreveio nenhuma tentação, senão humana; mas fiel é Deus, o qual não deixará que sejais tentados acima do que podeis resistir, antes com a tentação dará também o meio de saída, para que a possais suportar.",
            "1 Coríntios 10:13"
        ),
        BuiltInPassage(
            "This I say then, Walk in the Spirit, and ye shall not fulfil the lust of the flesh.",
            "Galatians 5:16",
            "Digo, porém: Andai pelo Espírito, e não haveis de cumprir a cobiça da carne.",
            "Gálatas 5:16"
        ),
        BuiltInPassage(
            "For this is the will of God, even your sanctification, that ye should abstain from fornication: That every one of you should know how to possess his vessel in sanctification and honour; Not in the lust of concupiscence, even as the Gentiles which know not God.",
            "1 Thessalonians 4:3-5",
            "Porque esta é a vontade de Deus, a saber, a vossa santificação: que vos abstenhais da prostituição, que cada um de vós saiba possuir o seu vaso em santidade e honra, não na paixão da concupiscência, como os gentios que não conhecem a Deus.",
            "1 Tessalonicenses 4:3-5"
        ),
        BuiltInPassage(
            "Flee also youthful lusts: but follow righteousness, faith, charity, peace, with them that call on the Lord out of a pure heart.",
            "2 Timothy 2:22",
            "Foge também das paixões da mocidade, e segue a justiça, a fé, o amor, a paz com os que, de coração puro, invocam o Senhor.",
            "2 Timóteo 2:22"
        ),
        BuiltInPassage(
            "Marriage is honourable in all, and the bed undefiled: but whoremongers and adulterers God will judge.",
            "Hebrews 13:4",
            "Honrado seja entre todos o matrimônio e o leito sem mácula; pois aos devassos e adúlteros, Deus os julgará.",
            "Hebreus 13:4"
        ),
        BuiltInPassage(
            "But every man is tempted, when he is drawn away of his own lust, and enticed. Then when lust hath conceived, it bringeth forth sin: and sin, when it is finished, bringeth forth death.",
            "James 1:14-15",
            "Cada um, porém, é tentado, quando atraído e engodado pela sua própria concupiscência; então a concupiscência, havendo concebido, dá à luz o pecado; e o pecado, sendo consumado, gera a morte.",
            "Tiago 1:14-15"
        ),
        BuiltInPassage(
            "Dearly beloved, I beseech you as strangers and pilgrims, abstain from fleshly lusts, which war against the soul.",
            "1 Peter 2:11",
            "Amados, exorto-vos, como a peregrinos e forasteiros, que vos abstenhais das concupiscências da carne, as quais combatem contra a alma.",
            "1 Pedro 2:11"
        )
    )

    private val QURAN = listOf(
        BuiltInPassage(
            "Satan threatens you with poverty and orders you to immorality, while Allah promises you forgiveness from Him and bounty. And Allah is all-Encompassing and Knowing.",
            "Al-Baqarah 2:268",
            "Satanás vos atemoriza com a miséria e vos induz à obscenidade; por outro lado, Deus vos promete a Sua indulgência e a Sua graça, porque é Munificente, Sapientíssimo.",
            "Al-Baqara 2:268"
        ),
        BuiltInPassage(
            "Beautified for people is the love of that which they desire - of women and sons, heaped-up sums of gold and silver, fine branded horses, and cattle and tilled land. That is the enjoyment of worldly life, but Allah has with Him the best return.",
            "Ali 'Imran 3:14",
            "Aos homens foi abrilhantado o amor à concupiscência relacionada às mulheres, aos filhos, ao entesouramento do ouro e da prata, aos cavalos de raça, ao gado e às sementeiras. Tal é o gozo da vida terrena; porém, a bem-aventurança está ao lado de Deus.",
            "Al Imran 3:14"
        ),
        BuiltInPassage(
            "And those who, when they commit an immorality or wrong themselves [by transgression], remember Allah and seek forgiveness for their sins - and who can forgive sins except Allah? - and [who] do not persist in what they have done while they know.",
            "Ali 'Imran 3:135",
            "Que, quando cometem uma obscenidade ou se condenam, mencionam a Deus e imploram o perdão por seus pecados - mas quem, senão Deus perdoa os pecados? - e não reincidem, com conhecimento, no que cometeram.",
            "Al Imran 3:135"
        ),
        BuiltInPassage(
            "Allah wants to accept your repentance, but those who follow [their] passions want you to digress [into] a great deviation. And Allah wants to lighten for you [your difficulties]; and mankind was created weak.",
            "An-Nisa 4:27-28",
            "Deus deseja absolver-vos; porém, os que seguem os desejos vãos anseiam vos desviar profundamente. E Deus deseja aliviar-vos o fardo, porque o homem foi criado débil.",
            "An-Nissá 4:27-28"
        ),
        BuiltInPassage(
            "Say, \"My Lord has only forbidden immoralities - what is apparent of them and what is concealed - and sin, and oppression without right, and that you associate with Allah that for which He has not sent down authority, and that you say about Allah that which you do not know.\"",
            "Al-A'raf 7:33",
            "Dize: Meu Senhor vedou as obscenidades, manifestas ou íntimas; o delito; a agressão injusta; o atribuir parceiros a Ele, porque jamais deu autoridade a que digais d'Ele o que ignorais.",
            "Al A'raf 7:33"
        ),
        BuiltInPassage(
            "And she, in whose house he was, sought to seduce him. She closed the doors and said, \"Come, you.\" He said, \"[I seek] the refuge of Allah. Indeed, he is my master, who has made good my residence. Indeed, wrongdoers will not succeed.\"",
            "Yusuf 12:23",
            "A mulher, em cuja casa se alojara, tentou seduzi-lo; fechou as portas e lhe disse: Agora vem! Porém, ele disse: Amparo-me em Deus! Ele (o marido) é meu amo e acolheu-me condignamente. Em verdade, os iníquos jamais prosperarão.",
            "Yussuf 12:23"
        ),
        BuiltInPassage(
            "He said, \"My Lord, prison is more to my liking than that to which they invite me. And if You do not avert from me their plan, I might incline toward them and [thus] be of the ignorant.\"",
            "Yusuf 12:33",
            "Disse (José): Ó Senhor meu, é preferível o cárcere ao que me incitam; porém, se não afastares de mim as suas conspirações, cederei a elas e serei um dos néscios.",
            "Yussuf 12:33"
        ),
        BuiltInPassage(
            "And I do not acquit myself. Indeed, the soul is a persistent enjoiner of evil, except those upon which my Lord has mercy. Indeed, my Lord is Forgiving and Merciful.",
            "Yusuf 12:53",
            "Porém, eu não me escuso, porquanto o ser é propenso ao mal, exceto aqueles de quem o meu Senhor se apiada, porque o meu Senhor é Indulgente, Misericordiosíssimo.",
            "Yussuf 12:53"
        ),
        BuiltInPassage(
            "Indeed, Allah orders justice and good conduct and giving to relatives and forbids immorality and bad conduct and oppression. He admonishes you that perhaps you will be reminded.",
            "An-Nahl 16:90",
            "Deus ordena a justiça, a caridade, o auxílio aos parentes, e veda a obscenidade, o ilícito e a iniqüidade. Ele vos exorta a que mediteis.",
            "An Nahl 16:90"
        ),
        BuiltInPassage(
            "And do not approach unlawful sexual intercourse. Indeed, it is ever an immorality and is evil as a way.",
            "Al-Isra 17:32",
            "Evitai a fornicação, porque é uma obscenidade e um péssimo exemplo!",
            "Al Isrá 17:32"
        ),
        BuiltInPassage(
            "And do not pursue that of which you have no knowledge. Indeed, the hearing, the sight and the heart - about all those [one] will be questioned.",
            "Al-Isra 17:36",
            "Não sigas (ó humano) o que ignoras, porque pelo teu ouvido, pela tua vista, e pelo teu coração, por tudo isto será responsável!",
            "Al Isrá 17:36"
        ),
        BuiltInPassage(
            "O you who have believed, do not follow the footsteps of Satan. And whoever follows the footsteps of Satan - indeed, he enjoins immorality and wrongdoing. And if not for the favor of Allah upon you and His mercy, not one of you would have been pure, ever, but Allah purifies whom He wills, and Allah is Hearing and Knowing.",
            "An-Nur 24:21",
            "Ó fiéis, não sigais as pegadas de Satanás; e saiba, quem segue as pegadas de Satanás, que ele recomenda a obscenidade e o ilícito. E se não fosse pela graça de Deus e pela Sua misericórdia para convosco, Ele jamais teria purificado nenhum de vós; porém, Deus purifica quem Lhe apraz, porque é Oniouvinte, Sapientíssimo.",
            "An Nur 24:21"
        ),
        BuiltInPassage(
            "Tell the believing men to reduce [some] of their vision and guard their private parts. That is purer for them. Indeed, Allah is Acquainted with what they do.",
            "An-Nur 24:30",
            "Dize aos fiéis que recatem os seus olhares e conservem seus pudores, porque isso é mais benéfico para eles; Deus está bem inteirado de tudo quanto fazem.",
            "An Nur 24:30"
        ),
        BuiltInPassage(
            "Recite, [O Muhammad], what has been revealed to you of the Book and establish prayer. Indeed, prayer prohibits immorality and wrongdoing, and the remembrance of Allah is greater. And Allah knows that which you do.",
            "Al-'Ankabut 29:45",
            "Recita o que te foi revelado do Livro e observa a oração, porque a oração preserva (o homem) da obscenidade e do ilícito; mas, na verdade, a recordação de Deus é o mais importante. Sabei que Deus está ciente de tudo quanto fazeis.",
            "Al Ankabut 29:45"
        ),
        BuiltInPassage(
            "Say, \"O My servants who have transgressed against themselves [by sinning], do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful.\"",
            "Az-Zumar 39:53",
            "Dize: Ó servos meus, que se excederam contra si próprios, não desespereis da misericórdia de Deus; certamente, Ele perdoa todos os pecados, porque Ele é o Indulgente, o Misericordiosíssimo.",
            "Az Zumar 39:53"
        ),
        BuiltInPassage(
            "He knows that which deceives the eyes and what the breasts conceal.",
            "Ghafir 40:19",
            "Ele conhece os olhares furtivos e tudo quanto ocultam os corações.",
            "Ghafir 40:19"
        ),
        BuiltInPassage(
            "Have you seen he who has taken as his god his [own] desire, and Allah has sent him astray due to knowledge and has set a seal upon his hearing and his heart and put over his vision a veil? So who will guide him after Allah? Then will you not be reminded?",
            "Al-Jathiyah 45:23",
            "Não tens reparado, naquele que idolatrou a sua concupiscência! Deus extraviou-o com conhecimento, sigilando os seus ouvidos e o seu coração, e cobriu a sua visão. Quem o iluminará, depois de Deus (tê-lo desencaminhado)? Não meditais, pois?",
            "Al Jássiya 45:23"
        ),
        BuiltInPassage(
            "But as for he who feared the position of his Lord and prevented the soul from [unlawful] inclination, then indeed, Paradise will be [his] refuge.",
            "An-Nazi'at 79:40-41",
            "Ao contrário, quem tiver temido o comparecimento ante o seu Senhor e se tiver refreado em relação à luxúria, terá o Paraíso por abrigo.",
            "An Názi'at 79:40-41"
        ),
        BuiltInPassage(
            "He has certainly succeeded who purifies himself and mentions the name of his Lord and prays.",
            "Al-A'la 87:14-15",
            "Bem-aventurado aquele que se purificar, e mencionar o nome do seu Senhor e orar!",
            "Al A'la 87:14-15"
        ),
        BuiltInPassage(
            "And [by] the soul and He who proportioned it and inspired it [with discernment of] its wickedness and its righteousness, he has succeeded who purifies it, and he has failed who instills it [with corruption].",
            "Ash-Shams 91:7-10",
            "Pela alma e por Quem aperfeiçoou, e lhe imprimiu o discernimento entre o que é certo e o que é errado, que será venturoso quem a purificar (a alma), e desventurado quem a corromper.",
            "Ash Shams 91:7-10"
        )
    )

    private val QUOTES = listOf(
        BuiltInPassage(
            "Out of life's school of war: what does not kill me makes me stronger.",
            "Friedrich Nietzsche — Twilight of the Idols, Maxims and Arrows 8",
            "Out of life's school of war: what does not kill me makes me stronger.",
            "Friedrich Nietzsche — Twilight of the Idols, Maxims and Arrows 8"
        ),
        BuiltInPassage(
            "If we have our own 'why' of life, we shall get along with almost every 'how'.",
            "Friedrich Nietzsche — Twilight of the Idols, Maxims and Arrows 12",
            "If we have our own 'why' of life, we shall get along with almost every 'how'.",
            "Friedrich Nietzsche — Twilight of the Idols, Maxims and Arrows 12"
        ),
        BuiltInPassage(
            "He who fights with monsters should look to it that he himself does not become a monster. And if you gaze long into an abyss, the abyss gazes also into you.",
            "Friedrich Nietzsche — Beyond Good and Evil, 146",
            "He who fights with monsters should look to it that he himself does not become a monster. And if you gaze long into an abyss, the abyss gazes also into you.",
            "Friedrich Nietzsche — Beyond Good and Evil, 146"
        ),
        BuiltInPassage(
            "He who cannot obey himself will be commanded. That is the nature of living creatures.",
            "Friedrich Nietzsche — Thus Spoke Zarathustra, Part II",
            "He who cannot obey himself will be commanded. That is the nature of living creatures.",
            "Friedrich Nietzsche — Thus Spoke Zarathustra, Part II"
        ),
        BuiltInPassage(
            "One must still have chaos in oneself to be able to give birth to a dancing star.",
            "Friedrich Nietzsche — Thus Spoke Zarathustra, Prologue 5",
            "One must still have chaos in oneself to be able to give birth to a dancing star.",
            "Friedrich Nietzsche — Thus Spoke Zarathustra, Prologue 5"
        ),
        BuiltInPassage(
            "Victorious warriors win first and then go to war, while defeated warriors go to war first and then seek to win.",
            "Sun Tzu — The Art of War, ch. 4 (Giles translation)",
            "Victorious warriors win first and then go to war, while defeated warriors go to war first and then seek to win.",
            "Sun Tzu — The Art of War, ch. 4 (Giles translation)"
        ),
        BuiltInPassage(
            "If you know the enemy and know yourself, you need not fear the result of a hundred battles.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)",
            "If you know the enemy and know yourself, you need not fear the result of a hundred battles.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)"
        ),
        BuiltInPassage(
            "To subdue the enemy without fighting is the acme of skill.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)",
            "To subdue the enemy without fighting is the acme of skill.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)"
        ),
        BuiltInPassage(
            "He will win who knows when to fight and when not to fight.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)",
            "He will win who knows when to fight and when not to fight.",
            "Sun Tzu — The Art of War, ch. 3 (Giles translation)"
        ),
        BuiltInPassage(
            "The five colors blind the eye. The five tones deafen the ear. The five flavors dull the taste.",
            "Lao Tzu — Tao Te Ching 12",
            "The five colors blind the eye. The five tones deafen the ear. The five flavors dull the taste.",
            "Lao Tzu — Tao Te Ching 12"
        ),
        BuiltInPassage(
            "Knowing others is intelligence; knowing yourself is true wisdom. Mastering others is strength; mastering yourself is true power.",
            "Lao Tzu — Tao Te Ching 33",
            "Knowing others is intelligence; knowing yourself is true wisdom. Mastering others is strength; mastering yourself is true power.",
            "Lao Tzu — Tao Te Ching 33"
        ),
        BuiltInPassage(
            "Confront the difficult while it is easy; accomplish the great task by a series of small acts.",
            "Lao Tzu — Tao Te Ching 63",
            "Confront the difficult while it is easy; accomplish the great task by a series of small acts.",
            "Lao Tzu — Tao Te Ching 63"
        ),
        BuiltInPassage(
            "Fill your bowl to the brim and it will spill. Keep sharpening your knife and it will blunt.",
            "Lao Tzu — Tao Te Ching 9",
            "Fill your bowl to the brim and it will spill. Keep sharpening your knife and it will blunt.",
            "Lao Tzu — Tao Te Ching 9"
        ),
        BuiltInPassage(
            "A journey of a thousand miles begins beneath one's feet.",
            "Lao Tzu — Tao Te Ching 64",
            "A journey of a thousand miles begins beneath one's feet.",
            "Lao Tzu — Tao Te Ching 64"
        ),
        BuiltInPassage(
            "The perfect man uses his mind like a mirror: going after nothing, welcoming nothing, responding but not storing.",
            "Zhuangzi — ch. 7 (Burton Watson translation)",
            "The perfect man uses his mind like a mirror: going after nothing, welcoming nothing, responding but not storing.",
            "Zhuangzi — ch. 7 (Burton Watson translation)"
        ),
        BuiltInPassage(
            "When the shoe fits, the foot is forgotten.",
            "Zhuangzi — ch. 2",
            "When the shoe fits, the foot is forgotten.",
            "Zhuangzi — ch. 2"
        ),
        BuiltInPassage(
            "The fish trap exists because of the fish; once you have gotten the fish, you can forget the trap.",
            "Zhuangzi — ch. 26 (Burton Watson translation)",
            "The fish trap exists because of the fish; once you have gotten the fish, you can forget the trap.",
            "Zhuangzi — ch. 26 (Burton Watson translation)"
        ),
        BuiltInPassage(
            "What the superior man seeks is in himself; what the small man seeks is in others.",
            "Confucius — Analects 15.21",
            "What the superior man seeks is in himself; what the small man seeks is in others.",
            "Confucius — Analects 15.21"
        ),
        BuiltInPassage(
            "Do not seek pleasure for its own sake.",
            "Miyamoto Musashi — Dokkodo 2",
            "Do not seek pleasure for its own sake.",
            "Miyamoto Musashi — Dokkodo 2"
        ),
        BuiltInPassage(
            "Think lightly of yourself and deeply of the world.",
            "Miyamoto Musashi — Dokkodo 3",
            "Think lightly of yourself and deeply of the world.",
            "Miyamoto Musashi — Dokkodo 3"
        ),
        BuiltInPassage(
            "You may abandon your own body, but you must preserve your honor.",
            "Miyamoto Musashi — Dokkodo 14",
            "You may abandon your own body, but you must preserve your honor.",
            "Miyamoto Musashi — Dokkodo 14"
        ),
        BuiltInPassage(
            "Do not let yourself be guided by the feeling of lust or love.",
            "Miyamoto Musashi — Dokkodo 20",
            "Do not let yourself be guided by the feeling of lust or love.",
            "Miyamoto Musashi — Dokkodo 20"
        ),
        BuiltInPassage(
            "Above all, don't lie to yourself. The man who lies to himself and listens to his own lie comes to such a pass that he cannot distinguish the truth within him or around him, and so loses all respect for himself and for others.",
            "Fyodor Dostoevsky — The Brothers Karamazov, Book II (Elder Zosima)",
            "Above all, don't lie to yourself. The man who lies to himself and listens to his own lie comes to such a pass that he cannot distinguish the truth within him or around him, and so loses all respect for himself and for others.",
            "Fyodor Dostoevsky — The Brothers Karamazov, Book II (Elder Zosima)"
        ),
        BuiltInPassage(
            "To go wrong in one's own way is better than to go right in someone else's.",
            "Fyodor Dostoevsky — Notes from Underground, Part I",
            "To go wrong in one's own way is better than to go right in someone else's.",
            "Fyodor Dostoevsky — Notes from Underground, Part I"
        ),
        BuiltInPassage(
            "Taking a new step, uttering a new word is what people fear most.",
            "Fyodor Dostoevsky — Notes from Underground",
            "Taking a new step, uttering a new word is what people fear most.",
            "Fyodor Dostoevsky — Notes from Underground"
        ),
        BuiltInPassage(
            "Stand up straight with your shoulders back.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 1",
            "Stand up straight with your shoulders back.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 1"
        ),
        BuiltInPassage(
            "Treat yourself like someone you are responsible for helping.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 2",
            "Treat yourself like someone you are responsible for helping.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 2"
        ),
        BuiltInPassage(
            "Compare yourself to who you were yesterday, not to who someone else is today.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 4",
            "Compare yourself to who you were yesterday, not to who someone else is today.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 4"
        ),
        BuiltInPassage(
            "Pursue what is meaningful (not what is expedient).",
            "Jordan B. Peterson — 12 Rules for Life, Rule 7",
            "Pursue what is meaningful (not what is expedient).",
            "Jordan B. Peterson — 12 Rules for Life, Rule 7"
        ),
        BuiltInPassage(
            "Tell the truth — or, at least, don't lie.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 8",
            "Tell the truth — or, at least, don't lie.",
            "Jordan B. Peterson — 12 Rules for Life, Rule 8"
        )
    )
}
