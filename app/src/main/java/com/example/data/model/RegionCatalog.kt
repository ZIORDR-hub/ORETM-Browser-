package com.example.data.model

enum class RegionContinent(
    val displayName: String,
    val accentHex: Long
) {
    EUROPE("Европа", 0xFF38BDF8),
    ASIA("Азия", 0xFFF59E0B),
    AFRICA("Африка", 0xFF10B981),
    NORTH_AMERICA("Северная и Центральная Америка", 0xFF8B5CF6),
    SOUTH_AMERICA("Южная Америка", 0xFFEC4899)
}

enum class RegionOption(
    val countryName: String,
    val cityName: String,
    val continent: RegionContinent,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val currencyCode: String,
    val useFahrenheit: Boolean = false,
    val localSearchHints: List<String> = emptyList(),
    val customSubtitle: String? = null,
    val omitCityInLabel: Boolean = false,
    val isEasterEgg: Boolean = false
) {
    // 1. Европа (Германия — первыми)
    GERMANY_BERLIN(
        countryName = "Германия",
        cityName = "Берлин",
        continent = RegionContinent.EUROPE,
        latitude = 52.5200,
        longitude = 13.4050,
        timezone = "Europe/Berlin",
        currencyCode = "EUR",
        localSearchHints = listOf("Wetter Berlin", "BVG", "DB Bahn", "Wikipedia DE")
    ),
    GERMANY(
        countryName = "Германия",
        cityName = "Фрайберг",
        continent = RegionContinent.EUROPE,
        latitude = 50.9119,
        longitude = 13.3428,
        timezone = "Europe/Berlin",
        currencyCode = "EUR",
        localSearchHints = listOf("Wetter Freiberg", "TU Bergakademie", "DB Bahn", "Wikipedia DE")
    ),
    GERMANY_DRESDEN(
        countryName = "Германия",
        cityName = "Дрезден",
        continent = RegionContinent.EUROPE,
        latitude = 51.0504,
        longitude = 13.7373,
        timezone = "Europe/Berlin",
        currencyCode = "EUR",
        localSearchHints = listOf("Wetter Dresden", "DVB", "DB Bahn", "Wikipedia DE")
    ),
    RUSSIA(
        countryName = "Россия",
        cityName = "Москва",
        continent = RegionContinent.EUROPE,
        latitude = 55.7558,
        longitude = 37.6173,
        timezone = "Europe/Moscow",
        currencyCode = "RUB",
        localSearchHints = listOf("Погода Москва", "Новости сегодня", "Карты", "Курс рубля"),
        customSubtitle = "А мы не в блокировке"
    ),
    UK(
        countryName = "Великобритания",
        cityName = "Лондон",
        continent = RegionContinent.EUROPE,
        latitude = 51.5072,
        longitude = -0.1276,
        timezone = "Europe/London",
        currencyCode = "GBP",
        localSearchHints = listOf("London Weather", "BBC News", "TfL Tube", "GBP Rate")
    ),
    FRANCE(
        countryName = "Франция",
        cityName = "Париж",
        continent = RegionContinent.EUROPE,
        latitude = 48.8566,
        longitude = 2.3522,
        timezone = "Europe/Paris",
        currencyCode = "EUR",
        localSearchHints = listOf("Meteo Paris", "SNCF", "Le Monde", "Wikipedia FR")
    ),
    SPAIN(
        countryName = "Испания",
        cityName = "Мадрид",
        continent = RegionContinent.EUROPE,
        latitude = 40.4168,
        longitude = -3.7038,
        timezone = "Europe/Madrid",
        currencyCode = "EUR",
        localSearchHints = listOf("El Tiempo Madrid", "Renfe", "Noticias ES", "Wikipedia ES")
    ),
    ITALY(
        countryName = "Италия",
        cityName = "Рим",
        continent = RegionContinent.EUROPE,
        latitude = 41.9028,
        longitude = 12.4964,
        timezone = "Europe/Rome",
        currencyCode = "EUR",
        localSearchHints = listOf("Meteo Roma", "Trenitalia", "ANSA", "Wikipedia IT")
    ),
    POLAND(
        countryName = "Польша",
        cityName = "Варшава",
        continent = RegionContinent.EUROPE,
        latitude = 52.2297,
        longitude = 21.0122,
        timezone = "Europe/Warsaw",
        currencyCode = "PLN",
        localSearchHints = listOf("Pogoda Warszawa", "PKP Intercity", "PLN Kurs", "Wikipedia PL")
    ),
    UKRAINE(
        countryName = "Украина",
        cityName = "Киев",
        continent = RegionContinent.EUROPE,
        latitude = 50.4501,
        longitude = 30.5234,
        timezone = "Europe/Kyiv",
        currencyCode = "UAH",
        localSearchHints = listOf("Погода Київ", "Курс гривні", "Новини", "Wikipedia UK")
    ),
    BELARUS(
        countryName = "Беларусь",
        cityName = "Минск",
        continent = RegionContinent.EUROPE,
        latitude = 53.9045,
        longitude = 27.5615,
        timezone = "Europe/Minsk",
        currencyCode = "BYN",
        localSearchHints = listOf("Погода Минск", "Курс BYN", "Транспорт", "Wikipedia")
    ),
    NETHERLANDS(
        countryName = "Нидерланды",
        cityName = "Амстердам",
        continent = RegionContinent.EUROPE,
        latitude = 52.3676,
        longitude = 4.9041,
        timezone = "Europe/Amsterdam",
        currencyCode = "EUR",
        localSearchHints = listOf("Weer Amsterdam", "NS Trein", "NOS Nieuws", "Wikipedia NL")
    ),
    BELGIUM(
        countryName = "Бельгия",
        cityName = "Брюссель",
        continent = RegionContinent.EUROPE,
        latitude = 50.8503,
        longitude = 4.3517,
        timezone = "Europe/Brussels",
        currencyCode = "EUR",
        localSearchHints = listOf("Meteo Bruxelles", "SNCB", "STIB", "Wikipedia")
    ),
    SWITZERLAND(
        countryName = "Швейцария",
        cityName = "Цюрих",
        continent = RegionContinent.EUROPE,
        latitude = 47.3769,
        longitude = 8.5417,
        timezone = "Europe/Zurich",
        currencyCode = "CHF",
        localSearchHints = listOf("Wetter Zurich", "SBB CFF FFS", "SRF News", "CHF Kurs")
    ),
    AUSTRIA(
        countryName = "Австрия",
        cityName = "Вена",
        continent = RegionContinent.EUROPE,
        latitude = 48.2082,
        longitude = 16.3738,
        timezone = "Europe/Vienna",
        currencyCode = "EUR",
        localSearchHints = listOf("Wetter Wien", "OBB", "ORF News", "Wikipedia DE")
    ),
    CZECHIA(
        countryName = "Чехия",
        cityName = "Прага",
        continent = RegionContinent.EUROPE,
        latitude = 50.0755,
        longitude = 14.4378,
        timezone = "Europe/Prague",
        currencyCode = "CZK",
        localSearchHints = listOf("Pocasi Praha", "PID", "CZK Kurz", "Wikipedia CS")
    ),
    SWEDEN(
        countryName = "Швеция",
        cityName = "Стокгольм",
        continent = RegionContinent.EUROPE,
        latitude = 59.3293,
        longitude = 18.0686,
        timezone = "Europe/Stockholm",
        currencyCode = "SEK",
        localSearchHints = listOf("Vader Stockholm", "SL", "SVT Nyheter", "SEK Kurs")
    ),
    NORWAY(
        countryName = "Норвегия",
        cityName = "Осло",
        continent = RegionContinent.EUROPE,
        latitude = 59.9139,
        longitude = 10.7522,
        timezone = "Europe/Oslo",
        currencyCode = "NOK",
        localSearchHints = listOf("Yr Oslo", "Ruter", "NRK", "NOK Kurs")
    ),
    FINLAND(
        countryName = "Финляндия",
        cityName = "Хельсинки",
        continent = RegionContinent.EUROPE,
        latitude = 60.1699,
        longitude = 24.9384,
        timezone = "Europe/Helsinki",
        currencyCode = "EUR",
        localSearchHints = listOf("Saa Helsinki", "HSL", "Yle News", "Wikipedia FI")
    ),
    DENMARK(
        countryName = "Дания",
        cityName = "Копенгаген",
        continent = RegionContinent.EUROPE,
        latitude = 55.6761,
        longitude = 12.5683,
        timezone = "Europe/Copenhagen",
        currencyCode = "DKK",
        localSearchHints = listOf("Vejr Kobenhavn", "DSB", "DR Nyheder", "DKK Kurs")
    ),
    PORTUGAL(
        countryName = "Португалия",
        cityName = "Лиссабон",
        continent = RegionContinent.EUROPE,
        latitude = 38.7223,
        longitude = -9.1393,
        timezone = "Europe/Lisbon",
        currencyCode = "EUR",
        localSearchHints = listOf("Tempo Lisboa", "CP Comboios", "RTP", "Wikipedia PT")
    ),
    GREECE(
        countryName = "Греция",
        cityName = "Афины",
        continent = RegionContinent.EUROPE,
        latitude = 37.9838,
        longitude = 23.7275,
        timezone = "Europe/Athens",
        currencyCode = "EUR",
        localSearchHints = listOf("Weather Athens", "OASA", "ERT News", "Wikipedia EL")
    ),
    HUNGARY(
        countryName = "Венгрия",
        cityName = "Будапешт",
        continent = RegionContinent.EUROPE,
        latitude = 47.4979,
        longitude = 19.0402,
        timezone = "Europe/Budapest",
        currencyCode = "HUF",
        localSearchHints = listOf("Idojaras Budapest", "BKK", "HUF Rate", "Wikipedia HU")
    ),
    ROMANIA(
        countryName = "Румыния",
        cityName = "Бухарест",
        continent = RegionContinent.EUROPE,
        latitude = 44.4268,
        longitude = 26.1025,
        timezone = "Europe/Bucharest",
        currencyCode = "RON",
        localSearchHints = listOf("Vremea Bucuresti", "CFR", "RON Curs", "Wikipedia RO")
    ),
    BULGARIA(
        countryName = "Болгария",
        cityName = "София",
        continent = RegionContinent.EUROPE,
        latitude = 42.6977,
        longitude = 23.3219,
        timezone = "Europe/Sofia",
        currencyCode = "BGN",
        localSearchHints = listOf("Време София", "БНБ", "Транспорт", "Wikipedia BG")
    ),
    SERBIA(
        countryName = "Сербия",
        cityName = "Белград",
        continent = RegionContinent.EUROPE,
        latitude = 44.7866,
        longitude = 20.4489,
        timezone = "Europe/Belgrade",
        currencyCode = "RSD",
        localSearchHints = listOf("Vreme Beograd", "RTS", "RSD Kurs", "Wikipedia SR")
    ),
    CROATIA(
        countryName = "Хорватия",
        cityName = "Загреб",
        continent = RegionContinent.EUROPE,
        latitude = 45.8150,
        longitude = 15.9819,
        timezone = "Europe/Zagreb",
        currencyCode = "EUR",
        localSearchHints = listOf("Vrijeme Zagreb", "HRT", "ZET", "Wikipedia HR")
    ),
    SLOVAKIA(
        countryName = "Словакия",
        cityName = "Братислава",
        continent = RegionContinent.EUROPE,
        latitude = 48.1486,
        longitude = 17.1077,
        timezone = "Europe/Bratislava",
        currencyCode = "EUR",
        localSearchHints = listOf("Pocasie Bratislava", "IMHD", "ZSSK", "Wikipedia SK")
    ),
    SLOVENIA(
        countryName = "Словения",
        cityName = "Любляна",
        continent = RegionContinent.EUROPE,
        latitude = 46.0569,
        longitude = 14.5058,
        timezone = "Europe/Ljubljana",
        currencyCode = "EUR",
        localSearchHints = listOf("Vreme Ljubljana", "LPP", "RTV SLO", "Wikipedia SL")
    ),
    IRELAND(
        countryName = "Ирландия",
        cityName = "Дублин",
        continent = RegionContinent.EUROPE,
        latitude = 53.3498,
        longitude = -6.2603,
        timezone = "Europe/Dublin",
        currencyCode = "EUR",
        localSearchHints = listOf("Dublin Weather", "Met Eireann", "Dublin Bus", "RTE")
    ),
    ICELAND(
        countryName = "Исландия",
        cityName = "Рейкьявик",
        continent = RegionContinent.EUROPE,
        latitude = 64.1466,
        longitude = -21.9426,
        timezone = "Atlantic/Reykjavik",
        currencyCode = "ISK",
        localSearchHints = listOf("Vedur Reykjavik", "RUV", "Road IS", "ISK Rate")
    ),
    LITHUANIA(
        countryName = "Литва",
        cityName = "Вильнюс",
        continent = RegionContinent.EUROPE,
        latitude = 54.6872,
        longitude = 25.2797,
        timezone = "Europe/Vilnius",
        currencyCode = "EUR",
        localSearchHints = listOf("Orai Vilnius", "LRT", "JUDU", "Wikipedia LT")
    ),
    LATVIA(
        countryName = "Латвия",
        cityName = "Рига",
        continent = RegionContinent.EUROPE,
        latitude = 56.9496,
        longitude = 24.1052,
        timezone = "Europe/Riga",
        currencyCode = "EUR",
        localSearchHints = listOf("Laikapstakli Riga", "LSM", "Rigas Satiksme", "Wikipedia LV")
    ),
    ESTONIA(
        countryName = "Эстония",
        cityName = "Таллин",
        continent = RegionContinent.EUROPE,
        latitude = 59.4370,
        longitude = 24.7536,
        timezone = "Europe/Tallinn",
        currencyCode = "EUR",
        localSearchHints = listOf("Ilm Tallinn", "ERR", "Elron", "Wikipedia ET")
    ),
    MOLDOVA(
        countryName = "Молдова",
        cityName = "Кишинёв",
        continent = RegionContinent.EUROPE,
        latitude = 47.0105,
        longitude = 28.8638,
        timezone = "Europe/Chisinau",
        currencyCode = "MDL",
        localSearchHints = listOf("Meteo Chisinau", "MDL Curs", "Moldova News", "Wikipedia")
    ),
    ALBANIA(
        countryName = "Албания",
        cityName = "Тирана",
        continent = RegionContinent.EUROPE,
        latitude = 41.3275,
        longitude = 19.8187,
        timezone = "Europe/Tirane",
        currencyCode = "ALL",
        localSearchHints = listOf("Moti Tirane", "ALL Rate", "Visit Albania", "Wikipedia SQ")
    ),
    NORTH_MACEDONIA(
        countryName = "Северная Македония",
        cityName = "Скопье",
        continent = RegionContinent.EUROPE,
        latitude = 41.9981,
        longitude = 21.4254,
        timezone = "Europe/Skopje",
        currencyCode = "MKD",
        localSearchHints = listOf("Време Скопје", "MKD Rate", "JSP Skopje", "Wikipedia MK")
    ),
    MONTENEGRO(
        countryName = "Черногория",
        cityName = "Подгорица",
        continent = RegionContinent.EUROPE,
        latitude = 42.4304,
        longitude = 19.2594,
        timezone = "Europe/Podgorica",
        currencyCode = "EUR",
        localSearchHints = listOf("Vrijeme Podgorica", "RTCG", "Visit Montenegro", "Wikipedia")
    ),
    BOSNIA(
        countryName = "Босния и Герцеговина",
        cityName = "Сараево",
        continent = RegionContinent.EUROPE,
        latitude = 43.8563,
        longitude = 18.4131,
        timezone = "Europe/Sarajevo",
        currencyCode = "BAM",
        localSearchHints = listOf("Vrijeme Sarajevo", "BAM Rate", "Visit BiH", "Wikipedia BS")
    ),
    LUXEMBOURG(
        countryName = "Люксембург",
        cityName = "Люксембург",
        continent = RegionContinent.EUROPE,
        latitude = 49.6116,
        longitude = 6.1319,
        timezone = "Europe/Luxembourg",
        currencyCode = "EUR",
        localSearchHints = listOf("Meteo Luxembourg", "Mobiliteit", "RTL LU", "Wikipedia"),
        omitCityInLabel = true
    ),
    MALTA(
        countryName = "Мальта",
        cityName = "Валлетта",
        continent = RegionContinent.EUROPE,
        latitude = 35.8989,
        longitude = 14.5146,
        timezone = "Europe/Malta",
        currencyCode = "EUR",
        localSearchHints = listOf("Malta Weather", "Visit Malta", "Times of Malta", "Wikipedia")
    ),
    CYPRUS(
        countryName = "Кипр",
        cityName = "Никосия",
        continent = RegionContinent.EUROPE,
        latitude = 35.1856,
        longitude = 33.3823,
        timezone = "Asia/Nicosia",
        currencyCode = "EUR",
        localSearchHints = listOf("Cyprus Weather", "Cyprus Mail", "Visit Cyprus", "Wikipedia")
    ),

    // 2. Азия (КНДР — в самом конце как секретная пасхалка)
    KAZAKHSTAN(
        countryName = "Казахстан",
        cityName = "Астана",
        continent = RegionContinent.ASIA,
        latitude = 51.1694,
        longitude = 71.4491,
        timezone = "Asia/Almaty",
        currencyCode = "KZT",
        localSearchHints = listOf("Погода Астана", "Курс тенге", "eGov KZ", "Новости Казахстана")
    ),
    KAZAKHSTAN_ALMATY(
        countryName = "Казахстан",
        cityName = "Алматы",
        continent = RegionContinent.ASIA,
        latitude = 43.2389,
        longitude = 76.8897,
        timezone = "Asia/Almaty",
        currencyCode = "KZT",
        localSearchHints = listOf("Погода Алматы", "Курс тенге", "Метро Алматы", "Новости KZ")
    ),
    TURKEY(
        countryName = "Турция",
        cityName = "Стамбул",
        continent = RegionContinent.ASIA,
        latitude = 41.0082,
        longitude = 28.9784,
        timezone = "Europe/Istanbul",
        currencyCode = "TRY",
        localSearchHints = listOf("Istanbul Hava", "Doviz Kuru", "Wikipedia TR", "Istanbul Metro")
    ),
    TURKEY_ANKARA(
        countryName = "Турция",
        cityName = "Анкара",
        continent = RegionContinent.ASIA,
        latitude = 39.9334,
        longitude = 32.8597,
        timezone = "Europe/Istanbul",
        currencyCode = "TRY",
        localSearchHints = listOf("Ankara Hava", "Doviz Kuru", "EGO", "Wikipedia TR")
    ),
    CHINA(
        countryName = "Китай",
        cityName = "Шанхай",
        continent = RegionContinent.ASIA,
        latitude = 31.2304,
        longitude = 121.4737,
        timezone = "Asia/Shanghai",
        currencyCode = "CNY",
        localSearchHints = listOf("Shanghai Weather", "CNY Rate", "GitHub Trending", "Wikipedia")
    ),
    CHINA_BEIJING(
        countryName = "Китай",
        cityName = "Пекин",
        continent = RegionContinent.ASIA,
        latitude = 39.9042,
        longitude = 116.4074,
        timezone = "Asia/Shanghai",
        currencyCode = "CNY",
        localSearchHints = listOf("Beijing Weather", "CNY Rate", "Beijing Metro", "Wikipedia")
    ),
    UZBEKISTAN(
        countryName = "Узбекистан",
        cityName = "Ташкент",
        continent = RegionContinent.ASIA,
        latitude = 41.2995,
        longitude = 69.2401,
        timezone = "Asia/Tashkent",
        currencyCode = "UZS",
        localSearchHints = listOf("Погода Ташкент", "Курс сума", "Новости UZ", "Справочник")
    ),
    JAPAN(
        countryName = "Япония",
        cityName = "Токио",
        continent = RegionContinent.ASIA,
        latitude = 35.6762,
        longitude = 139.6503,
        timezone = "Asia/Tokyo",
        currencyCode = "JPY",
        localSearchHints = listOf("Tokyo Weather", "JPY Exchange", "JR Transit", "Wikipedia JP")
    ),
    SOUTH_KOREA(
        countryName = "Южная Корея",
        cityName = "Сеул",
        continent = RegionContinent.ASIA,
        latitude = 37.5665,
        longitude = 126.9780,
        timezone = "Asia/Seoul",
        currencyCode = "KRW",
        localSearchHints = listOf("Seoul Weather", "KRW Rate", "Seoul Metro", "Tech Korea")
    ),
    MALAYSIA(
        countryName = "Малайзия",
        cityName = "Куала-Лумпур",
        continent = RegionContinent.ASIA,
        latitude = 3.1390,
        longitude = 101.6869,
        timezone = "Asia/Kuala_Lumpur",
        currencyCode = "MYR",
        localSearchHints = listOf("KL Weather", "MYR Rate", "RapidKL", "Wikipedia")
    ),
    UAE(
        countryName = "ОАЭ",
        cityName = "Дубай",
        continent = RegionContinent.ASIA,
        latitude = 25.2048,
        longitude = 55.2708,
        timezone = "Asia/Dubai",
        currencyCode = "AED",
        localSearchHints = listOf("Dubai Weather", "RTA Metro", "AED Rate", "Visit Dubai")
    ),
    SAUDI_ARABIA(
        countryName = "Саудовская Аравия",
        cityName = "Эр-Рияд",
        continent = RegionContinent.ASIA,
        latitude = 24.7136,
        longitude = 46.6753,
        timezone = "Asia/Riyadh",
        currencyCode = "SAR",
        localSearchHints = listOf("Riyadh Weather", "SAR Rate", "Visit Saudi", "Wikipedia")
    ),
    QATAR(
        countryName = "Катар",
        cityName = "Доха",
        continent = RegionContinent.ASIA,
        latitude = 25.2854,
        longitude = 51.5310,
        timezone = "Asia/Qatar",
        currencyCode = "QAR",
        localSearchHints = listOf("Doha Weather", "QAR Rate", "Doha Metro", "Visit Qatar")
    ),
    AZERBAIJAN(
        countryName = "Азербайджан",
        cityName = "Баку",
        continent = RegionContinent.ASIA,
        latitude = 40.4093,
        longitude = 49.8671,
        timezone = "Asia/Baku",
        currencyCode = "AZN",
        localSearchHints = listOf("Погода Баку", "Курс маната", "Метро Баку", "Wikipedia AZ")
    ),
    GEORGIA(
        countryName = "Грузия",
        cityName = "Тбилиси",
        continent = RegionContinent.ASIA,
        latitude = 41.7151,
        longitude = 44.8271,
        timezone = "Asia/Tbilisi",
        currencyCode = "GEL",
        localSearchHints = listOf("Погода Тбилиси", "Курс лари", "Новости Грузии", "Wikipedia KA")
    ),
    ARMENIA(
        countryName = "Армения",
        cityName = "Ереван",
        continent = RegionContinent.ASIA,
        latitude = 40.1792,
        longitude = 44.4991,
        timezone = "Asia/Yerevan",
        currencyCode = "AMD",
        localSearchHints = listOf("Погода Ереван", "Курс драма", "Новости Армении", "Wikipedia HY")
    ),
    KYRGYZSTAN(
        countryName = "Кыргызстан",
        cityName = "Бишкек",
        continent = RegionContinent.ASIA,
        latitude = 42.8746,
        longitude = 74.5698,
        timezone = "Asia/Bishkek",
        currencyCode = "KGS",
        localSearchHints = listOf("Погода Бишкек", "Курс сома", "Новости KG", "Wikipedia")
    ),
    TAJIKISTAN(
        countryName = "Таджикистан",
        cityName = "Душанбе",
        continent = RegionContinent.ASIA,
        latitude = 38.5598,
        longitude = 68.7870,
        timezone = "Asia/Dushanbe",
        currencyCode = "TJS",
        localSearchHints = listOf("Погода Душанбе", "Курс сомони", "Новости TJ", "Wikipedia")
    ),
    TURKMENISTAN(
        countryName = "Туркменистан",
        cityName = "Ашхабад",
        continent = RegionContinent.ASIA,
        latitude = 37.9601,
        longitude = 58.3261,
        timezone = "Asia/Ashgabat",
        currencyCode = "TMT",
        localSearchHints = listOf("Погода Ашхабад", "Курс TMT", "Новости", "Wikipedia")
    ),
    INDIA(
        countryName = "Индия",
        cityName = "Нью-Дели",
        continent = RegionContinent.ASIA,
        latitude = 28.6139,
        longitude = 77.2090,
        timezone = "Asia/Kolkata",
        currencyCode = "INR",
        localSearchHints = listOf("Delhi Weather", "INR Rate", "Tech India", "Wikipedia IN")
    ),
    INDONESIA(
        countryName = "Индонезия",
        cityName = "Джакарта",
        continent = RegionContinent.ASIA,
        latitude = -6.2088,
        longitude = 106.8456,
        timezone = "Asia/Jakarta",
        currencyCode = "IDR",
        localSearchHints = listOf("Jakarta Weather", "IDR Rate", "TransJakarta", "Wikipedia ID")
    ),
    THAILAND(
        countryName = "Таиланд",
        cityName = "Бангкок",
        continent = RegionContinent.ASIA,
        latitude = 13.7563,
        longitude = 100.5018,
        timezone = "Asia/Bangkok",
        currencyCode = "THB",
        localSearchHints = listOf("Bangkok Weather", "THB Rate", "BTS Skytrain", "Wikipedia TH")
    ),
    VIETNAM(
        countryName = "Вьетнам",
        cityName = "Ханой",
        continent = RegionContinent.ASIA,
        latitude = 21.0285,
        longitude = 105.8542,
        timezone = "Asia/Ho_Chi_Minh",
        currencyCode = "VND",
        localSearchHints = listOf("Hanoi Weather", "VND Rate", "Vietnam News", "Wikipedia VI")
    ),
    SINGAPORE(
        countryName = "Сингапур",
        cityName = "Сингапур",
        continent = RegionContinent.ASIA,
        latitude = 1.3521,
        longitude = 103.8198,
        timezone = "Asia/Singapore",
        currencyCode = "SGD",
        localSearchHints = listOf("SG Weather", "SGD Rate", "MRT Singapore", "Wikipedia"),
        omitCityInLabel = true
    ),
    PHILIPPINES(
        countryName = "Филиппины",
        cityName = "Манила",
        continent = RegionContinent.ASIA,
        latitude = 14.5995,
        longitude = 120.9842,
        timezone = "Asia/Manila",
        currencyCode = "PHP",
        localSearchHints = listOf("Manila Weather", "PHP Rate", "PAGASA", "Wikipedia")
    ),
    PAKISTAN(
        countryName = "Пакистан",
        cityName = "Исламабад",
        continent = RegionContinent.ASIA,
        latitude = 33.6844,
        longitude = 73.0479,
        timezone = "Asia/Karachi",
        currencyCode = "PKR",
        localSearchHints = listOf("Islamabad Weather", "PKR Rate", "Dawn News", "Wikipedia")
    ),
    IRAN(
        countryName = "Иран",
        cityName = "Тегеран",
        continent = RegionContinent.ASIA,
        latitude = 35.6892,
        longitude = 51.3890,
        timezone = "Asia/Tehran",
        currencyCode = "IRR",
        localSearchHints = listOf("Tehran Weather", "IRR Rate", "Tehran Metro", "Wikipedia FA")
    ),
    IRAQ(
        countryName = "Ирак",
        cityName = "Багдад",
        continent = RegionContinent.ASIA,
        latitude = 33.3152,
        longitude = 44.3661,
        timezone = "Asia/Baghdad",
        currencyCode = "IQD",
        localSearchHints = listOf("Baghdad Weather", "IQD Rate", "News", "Wikipedia AR")
    ),
    ISRAEL(
        countryName = "Израиль",
        cityName = "Тель-Авив",
        continent = RegionContinent.ASIA,
        latitude = 32.0853,
        longitude = 34.7818,
        timezone = "Asia/Jerusalem",
        currencyCode = "ILS",
        localSearchHints = listOf("Tel Aviv Weather", "ILS Rate", "Israel Railways", "Wikipedia")
    ),
    JORDAN(
        countryName = "Иордания",
        cityName = "Амман",
        continent = RegionContinent.ASIA,
        latitude = 31.9454,
        longitude = 35.9284,
        timezone = "Asia/Amman",
        currencyCode = "JOD",
        localSearchHints = listOf("Amman Weather", "JOD Rate", "Visit Jordan", "Wikipedia")
    ),
    MONGOLIA(
        countryName = "Монголия",
        cityName = "Улан-Батор",
        continent = RegionContinent.ASIA,
        latitude = 47.8864,
        longitude = 106.9057,
        timezone = "Asia/Ulaanbaatar",
        currencyCode = "MNT",
        localSearchHints = listOf("Ulaanbaatar Weather", "MNT Rate", "Montsame", "Wikipedia MN")
    ),
    NEPAL(
        countryName = "Непал",
        cityName = "Катманду",
        continent = RegionContinent.ASIA,
        latitude = 27.7172,
        longitude = 85.3240,
        timezone = "Asia/Kathmandu",
        currencyCode = "NPR",
        localSearchHints = listOf("Kathmandu Weather", "NPR Rate", "Visit Nepal", "Wikipedia")
    ),
    SRI_LANKA(
        countryName = "Шри-Ланка",
        cityName = "Коломбо",
        continent = RegionContinent.ASIA,
        latitude = 6.9271,
        longitude = 79.8612,
        timezone = "Asia/Colombo",
        currencyCode = "LKR",
        localSearchHints = listOf("Colombo Weather", "LKR Rate", "Visit Sri Lanka", "Wikipedia")
    ),
    CAMBODIA(
        countryName = "Камбоджа",
        cityName = "Пномпень",
        continent = RegionContinent.ASIA,
        latitude = 11.5564,
        longitude = 104.9282,
        timezone = "Asia/Phnom_Penh",
        currencyCode = "KHR",
        localSearchHints = listOf("Phnom Penh Weather", "KHR Rate", "Visit Cambodia", "Wikipedia")
    ),
    LAOS(
        countryName = "Лаос",
        cityName = "Вьентьян",
        continent = RegionContinent.ASIA,
        latitude = 17.9757,
        longitude = 102.6331,
        timezone = "Asia/Vientiane",
        currencyCode = "LAK",
        localSearchHints = listOf("Vientiane Weather", "LAK Rate", "Visit Laos", "Wikipedia")
    ),
    MYANMAR(
        countryName = "Мьянма",
        cityName = "Янгон",
        continent = RegionContinent.ASIA,
        latitude = 16.8409,
        longitude = 96.1735,
        timezone = "Asia/Yangon",
        currencyCode = "MMK",
        localSearchHints = listOf("Yangon Weather", "MMK Rate", "News", "Wikipedia")
    ),
    BANGLADESH(
        countryName = "Бангладеш",
        cityName = "Дакка",
        continent = RegionContinent.ASIA,
        latitude = 23.8103,
        longitude = 90.4125,
        timezone = "Asia/Dhaka",
        currencyCode = "BDT",
        localSearchHints = listOf("Dhaka Weather", "BDT Rate", "Daily Star", "Wikipedia BN")
    ),
    OMAN(
        countryName = "Оман",
        cityName = "Маскат",
        continent = RegionContinent.ASIA,
        latitude = 23.5880,
        longitude = 58.3829,
        timezone = "Asia/Muscat",
        currencyCode = "OMR",
        localSearchHints = listOf("Muscat Weather", "OMR Rate", "Visit Oman", "Wikipedia")
    ),
    KUWAIT(
        countryName = "Кувейт",
        cityName = "Эль-Кувейт",
        continent = RegionContinent.ASIA,
        latitude = 29.3759,
        longitude = 47.9774,
        timezone = "Asia/Kuwait",
        currencyCode = "KWD",
        localSearchHints = listOf("Kuwait Weather", "KWD Rate", "KUNA News", "Wikipedia")
    ),
    BAHRAIN(
        countryName = "Бахрейн",
        cityName = "Манама",
        continent = RegionContinent.ASIA,
        latitude = 26.2285,
        longitude = 50.5860,
        timezone = "Asia/Bahrain",
        currencyCode = "BHD",
        localSearchHints = listOf("Manama Weather", "BHD Rate", "Visit Bahrain", "Wikipedia")
    ),
    LEBANON(
        countryName = "Ливан",
        cityName = "Бейрут",
        continent = RegionContinent.ASIA,
        latitude = 33.8938,
        longitude = 35.5018,
        timezone = "Asia/Beirut",
        currencyCode = "LBP",
        localSearchHints = listOf("Beirut Weather", "LBP Rate", "News", "Wikipedia")
    ),
    NORTH_KOREA(
        countryName = "КНДР",
        cityName = "Пхеньян",
        continent = RegionContinent.ASIA,
        latitude = 39.0392,
        longitude = 125.7625,
        timezone = "Asia/Pyongyang",
        currencyCode = "KPW",
        localSearchHints = listOf("Секретная пасхалка", "ТРЕВОГА"),
        customSubtitle = "Секретная пасхалка • Не нажимай",
        isEasterEgg = true
    ),

    // 3. Африка (Сахара + ЮАР, Сомали и Эфиопия)
    SOUTH_AFRICA(
        countryName = "ЮАР",
        cityName = "Йоханнесбург",
        continent = RegionContinent.AFRICA,
        latitude = -26.2041,
        longitude = 28.0473,
        timezone = "Africa/Johannesburg",
        currencyCode = "ZAR",
        localSearchHints = listOf("Joburg Weather", "ZAR Rate", "Gautrain", "Wikipedia")
    ),
    SOUTH_AFRICA_CAPE_TOWN(
        countryName = "ЮАР",
        cityName = "Кейптаун",
        continent = RegionContinent.AFRICA,
        latitude = -33.9249,
        longitude = 18.4241,
        timezone = "Africa/Johannesburg",
        currencyCode = "ZAR",
        localSearchHints = listOf("Cape Town Weather", "ZAR Rate", "Table Mountain", "Wikipedia")
    ),
    SOMALIA(
        countryName = "Сомали",
        cityName = "Могадишо",
        continent = RegionContinent.AFRICA,
        latitude = 2.0469,
        longitude = 45.3182,
        timezone = "Africa/Mogadishu",
        currencyCode = "SOS",
        localSearchHints = listOf("Mogadishu Weather", "SOS Rate", "Somalia News", "Wikipedia")
    ),
    ETHIOPIA(
        countryName = "Эфиопия",
        cityName = "Аддис-Абеба",
        continent = RegionContinent.AFRICA,
        latitude = 9.0320,
        longitude = 38.7469,
        timezone = "Africa/Addis_Ababa",
        currencyCode = "ETB",
        localSearchHints = listOf("Addis Ababa Weather", "ETB Rate", "Ethiopian News", "Wikipedia")
    ),
    EGYPT(
        countryName = "Египет",
        cityName = "Каир",
        continent = RegionContinent.AFRICA,
        latitude = 30.0444,
        longitude = 31.2357,
        timezone = "Africa/Cairo",
        currencyCode = "EGP",
        localSearchHints = listOf("Cairo Weather", "EGP Rate", "Visit Egypt", "Wikipedia AR")
    ),
    MOROCCO(
        countryName = "Марокко",
        cityName = "Рабат",
        continent = RegionContinent.AFRICA,
        latitude = 34.0209,
        longitude = -6.8416,
        timezone = "Africa/Casablanca",
        currencyCode = "MAD",
        localSearchHints = listOf("Meteo Rabat", "MAD Rate", "ONCF", "Wikipedia")
    ),
    ALGERIA(
        countryName = "Алжир",
        cityName = "Алжир",
        continent = RegionContinent.AFRICA,
        latitude = 36.7538,
        longitude = 3.0588,
        timezone = "Africa/Algiers",
        currencyCode = "DZD",
        localSearchHints = listOf("Meteo Alger", "DZD Rate", "Algerie News", "Wikipedia")
    ),
    TUNISIA(
        countryName = "Тунис",
        cityName = "Тунис",
        continent = RegionContinent.AFRICA,
        latitude = 36.8065,
        longitude = 10.1815,
        timezone = "Africa/Tunis",
        currencyCode = "TND",
        localSearchHints = listOf("Meteo Tunis", "TND Rate", "Visit Tunisia", "Wikipedia")
    ),
    LIBYA(
        countryName = "Ливия",
        cityName = "Триполи",
        continent = RegionContinent.AFRICA,
        latitude = 32.8872,
        longitude = 13.1913,
        timezone = "Africa/Tripoli",
        currencyCode = "LYD",
        localSearchHints = listOf("Tripoli Weather", "LYD Rate", "Libya News", "Wikipedia")
    ),
    MAURITANIA(
        countryName = "Мавритания",
        cityName = "Нуакшот",
        continent = RegionContinent.AFRICA,
        latitude = 18.0735,
        longitude = -15.9582,
        timezone = "Africa/Nouakchott",
        currencyCode = "MRU",
        localSearchHints = listOf("Nouakchott Weather", "MRU Rate", "Mauritania", "Wikipedia")
    ),
    MALI(
        countryName = "Мали",
        cityName = "Бамако",
        continent = RegionContinent.AFRICA,
        latitude = 12.6392,
        longitude = -8.0029,
        timezone = "Africa/Bamako",
        currencyCode = "XOF",
        localSearchHints = listOf("Meteo Bamako", "XOF Rate", "Mali News", "Wikipedia")
    ),
    NIGER(
        countryName = "Нигер",
        cityName = "Ниамей",
        continent = RegionContinent.AFRICA,
        latitude = 13.5116,
        longitude = 2.1254,
        timezone = "Africa/Niamey",
        currencyCode = "XOF",
        localSearchHints = listOf("Meteo Niamey", "XOF Rate", "Niger News", "Wikipedia")
    ),
    CHAD(
        countryName = "Чад",
        cityName = "Нджамена",
        continent = RegionContinent.AFRICA,
        latitude = 12.1348,
        longitude = 15.0557,
        timezone = "Africa/Ndjamena",
        currencyCode = "XAF",
        localSearchHints = listOf("Ndjamena Weather", "XAF Rate", "Chad News", "Wikipedia")
    ),
    SUDAN(
        countryName = "Судан",
        cityName = "Хартум",
        continent = RegionContinent.AFRICA,
        latitude = 15.5007,
        longitude = 32.5599,
        timezone = "Africa/Khartoum",
        currencyCode = "SDG",
        localSearchHints = listOf("Khartoum Weather", "SDG Rate", "Sudan News", "Wikipedia")
    ),

    // 4. Северная и Центральная Америка
    USA(
        countryName = "США",
        cityName = "Нью-Йорк",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 40.7128,
        longitude = -74.0060,
        timezone = "America/New_York",
        currencyCode = "USD",
        useFahrenheit = true,
        localSearchHints = listOf("NYC Weather", "Tech News", "S&P 500", "Wikipedia EN")
    ),
    USA_WASHINGTON(
        countryName = "США",
        cityName = "Вашингтон",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 38.9072,
        longitude = -77.0369,
        timezone = "America/New_York",
        currencyCode = "USD",
        useFahrenheit = true,
        localSearchHints = listOf("DC Weather", "WMATA Metro", "US News", "Wikipedia EN")
    ),
    CANADA(
        countryName = "Канада",
        cityName = "Торонто",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 43.6532,
        longitude = -79.3832,
        timezone = "America/Toronto",
        currencyCode = "CAD",
        localSearchHints = listOf("Toronto Weather", "TTC", "CAD Rate", "CBC News")
    ),
    MEXICO(
        countryName = "Мексика",
        cityName = "Мехико",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 19.4326,
        longitude = -99.1332,
        timezone = "America/Mexico_City",
        currencyCode = "MXN",
        localSearchHints = listOf("Clima CDMX", "MXN Rate", "Metro CDMX", "Wikipedia ES")
    ),
    CUBA(
        countryName = "Куба",
        cityName = "Гавана",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 23.1136,
        longitude = -82.3666,
        timezone = "America/Havana",
        currencyCode = "CUP",
        localSearchHints = listOf("Clima Habana", "CUP Rate", "Visit Cuba", "Wikipedia ES")
    ),
    DOMINICAN_REPUBLIC(
        countryName = "Доминиканская Республика",
        cityName = "Санто-Доминго",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 18.4861,
        longitude = -69.9312,
        timezone = "America/Santo_Domingo",
        currencyCode = "DOP",
        localSearchHints = listOf("Clima Santo Domingo", "DOP Rate", "Visit DR", "Wikipedia")
    ),
    JAMAICA(
        countryName = "Ямайка",
        cityName = "Кингстон",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 17.9712,
        longitude = -76.7936,
        timezone = "America/Jamaica",
        currencyCode = "JMD",
        localSearchHints = listOf("Kingston Weather", "JMD Rate", "Visit Jamaica", "Wikipedia")
    ),
    PANAMA(
        countryName = "Панама",
        cityName = "Панама",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 8.9824,
        longitude = -79.5199,
        timezone = "America/Panama",
        currencyCode = "PAB",
        localSearchHints = listOf("Clima Panama", "PAB Rate", "Metro Panama", "Wikipedia")
    ),
    COSTA_RICA(
        countryName = "Коста-Рика",
        cityName = "Сан-Хосе",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 9.9281,
        longitude = -84.0907,
        timezone = "America/Costa_Rica",
        currencyCode = "CRC",
        localSearchHints = listOf("Clima San Jose", "CRC Rate", "Visit Costa Rica", "Wikipedia")
    ),
    GUATEMALA(
        countryName = "Гватемала",
        cityName = "Гватемала",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 14.6349,
        longitude = -90.5069,
        timezone = "America/Guatemala",
        currencyCode = "GTQ",
        localSearchHints = listOf("Clima Guatemala", "GTQ Rate", "Prensa Libre", "Wikipedia")
    ),
    HONDURAS(
        countryName = "Гондурас",
        cityName = "Тегусигальпа",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 14.0723,
        longitude = -87.1921,
        timezone = "America/Tegucigalpa",
        currencyCode = "HNL",
        localSearchHints = listOf("Clima Tegucigalpa", "HNL Rate", "Honduras News", "Wikipedia")
    ),
    EL_SALVADOR(
        countryName = "Сальвадор",
        cityName = "Сан-Сальвадор",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 13.6929,
        longitude = -89.2182,
        timezone = "America/El_Salvador",
        currencyCode = "USD",
        localSearchHints = listOf("Clima San Salvador", "USD Rate", "El Salvador", "Wikipedia")
    ),
    NICARAGUA(
        countryName = "Никарагуа",
        cityName = "Манагуа",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 12.1150,
        longitude = -86.2362,
        timezone = "America/Managua",
        currencyCode = "NIO",
        localSearchHints = listOf("Clima Managua", "NIO Rate", "Nicaragua News", "Wikipedia")
    ),
    HAITI(
        countryName = "Гаити",
        cityName = "Порт-о-Пренс",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 18.5944,
        longitude = -72.3074,
        timezone = "America/Port-au-Prince",
        currencyCode = "HTG",
        localSearchHints = listOf("Port-au-Prince Weather", "HTG Rate", "Haiti News", "Wikipedia")
    ),
    BAHAMAS(
        countryName = "Багамы",
        cityName = "Нассау",
        continent = RegionContinent.NORTH_AMERICA,
        latitude = 25.0343,
        longitude = -77.3963,
        timezone = "America/Nassau",
        currencyCode = "BSD",
        localSearchHints = listOf("Nassau Weather", "BSD Rate", "Visit Bahamas", "Wikipedia")
    ),

    // 5. Южная Америка
    BRAZIL(
        countryName = "Бразилия",
        cityName = "Сан-Паулу",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -23.5505,
        longitude = -46.6333,
        timezone = "America/Sao_Paulo",
        currencyCode = "BRL",
        localSearchHints = listOf("Clima Sao Paulo", "BRL Cotacao", "Noticias BR", "Wikipedia PT")
    ),
    BRAZIL_BRASILIA(
        countryName = "Бразилия",
        cityName = "Бразилиа",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -15.8267,
        longitude = -47.9218,
        timezone = "America/Sao_Paulo",
        currencyCode = "BRL",
        localSearchHints = listOf("Clima Brasilia", "BRL Cotacao", "Noticias BR", "Wikipedia PT")
    ),
    ARGENTINA(
        countryName = "Аргентина",
        cityName = "Буэнос-Айрес",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -34.6037,
        longitude = -58.3816,
        timezone = "America/Argentina/Buenos_Aires",
        currencyCode = "ARS",
        localSearchHints = listOf("Clima Buenos Aires", "ARS Rate", "Subte", "Wikipedia ES")
    ),
    CHILE(
        countryName = "Чили",
        cityName = "Сантьяго",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -33.4489,
        longitude = -70.6693,
        timezone = "America/Santiago",
        currencyCode = "CLP",
        localSearchHints = listOf("Clima Santiago", "CLP Rate", "Metro Santiago", "Wikipedia")
    ),
    COLOMBIA(
        countryName = "Колумбия",
        cityName = "Богота",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = 4.7110,
        longitude = -74.0721,
        timezone = "America/Bogota",
        currencyCode = "COP",
        localSearchHints = listOf("Clima Bogota", "COP Rate", "TransMilenio", "Wikipedia ES")
    ),
    PERU(
        countryName = "Перу",
        cityName = "Лима",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -12.0464,
        longitude = -77.0428,
        timezone = "America/Lima",
        currencyCode = "PEN",
        localSearchHints = listOf("Clima Lima", "PEN Rate", "Visit Peru", "Wikipedia ES")
    ),
    VENEZUELA(
        countryName = "Венесуэла",
        cityName = "Каракас",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = 10.4806,
        longitude = -66.9036,
        timezone = "America/Caracas",
        currencyCode = "VES",
        localSearchHints = listOf("Clima Caracas", "VES Rate", "Metro Caracas", "Wikipedia")
    ),
    ECUADOR(
        countryName = "Эквадор",
        cityName = "Кито",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -0.1807,
        longitude = -78.4678,
        timezone = "America/Guayaquil",
        currencyCode = "USD",
        localSearchHints = listOf("Clima Quito", "USD Rate", "Visit Ecuador", "Wikipedia")
    ),
    BOLIVIA(
        countryName = "Боливия",
        cityName = "Ла-Пас",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -16.4897,
        longitude = -68.1193,
        timezone = "America/La_Paz",
        currencyCode = "BOB",
        localSearchHints = listOf("Clima La Paz", "BOB Rate", "Mi Teleferico", "Wikipedia")
    ),
    PARAGUAY(
        countryName = "Парагвай",
        cityName = "Асунсьон",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -25.2637,
        longitude = -57.5759,
        timezone = "America/Asuncion",
        currencyCode = "PYG",
        localSearchHints = listOf("Clima Asuncion", "PYG Rate", "Paraguay News", "Wikipedia")
    ),
    URUGUAY(
        countryName = "Уругвай",
        cityName = "Монтевидео",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = -34.9011,
        longitude = -56.1645,
        timezone = "America/Montevideo",
        currencyCode = "UYU",
        localSearchHints = listOf("Clima Montevideo", "UYU Rate", "Visit Uruguay", "Wikipedia")
    ),
    GUYANA(
        countryName = "Гайана",
        cityName = "Джорджтаун",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = 6.8013,
        longitude = -58.1551,
        timezone = "America/Guyana",
        currencyCode = "GYD",
        localSearchHints = listOf("Georgetown Weather", "GYD Rate", "Guyana News", "Wikipedia")
    ),
    SURINAME(
        countryName = "Суринам",
        cityName = "Парамарибо",
        continent = RegionContinent.SOUTH_AMERICA,
        latitude = 5.8520,
        longitude = -55.2038,
        timezone = "America/Paramaribo",
        currencyCode = "SRD",
        localSearchHints = listOf("Paramaribo Weather", "SRD Rate", "Suriname News", "Wikipedia")
    );

    val formattedLabel: String
        get() = if (omitCityInLabel) countryName else "$countryName ($cityName)"
}
