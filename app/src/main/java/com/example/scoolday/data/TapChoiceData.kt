package com.example.scoolday.data

/**
 * Generic content item for the tap-a-choice engine (TapChoiceGameScreen): a single prompt
 * with several tappable options, one of which is correct. Powers several of the newer
 * subject mini-games (Balance It, Element Hunt, Flag Match, Landmark Match, Sentence
 * Doctor, Who Am I, Math Maze) that all share the exact same "read prompt, tap the right
 * option" interaction but differ only in their content pool.
 */
data class TapChoiceItem(
    val id: String,
    val grade: Grade,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = "",
    /**
     * What to read aloud instead of [prompt], when set. Needed for prompts that embed an
     * emoji whose accessibility description IS the answer (e.g. a country flag emoji is
     * often read aloud by the TTS engine as "flag of India") -- speaking [prompt] directly
     * would give the answer away before the options are even shown.
     */
    val speechText: String? = null
)

private fun balanceItPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("balance_g7_1", Grade.G7, "Balance: __ H2 + O2 -> 2 H2O", listOf("1", "2", "3", "4"), 1, "2H2 + O2 -> 2H2O balances both H and O atoms."),
    TapChoiceItem("balance_g7_2", Grade.G7, "Balance: Mg + __ O2 -> 2 MgO", listOf("1", "2", "1/2", "3"), 2, "2Mg + O2 -> 2MgO, so per single Mg it's O2/2."),
    TapChoiceItem("balance_g7_3", Grade.G7, "Balance: __ Na + Cl2 -> 2 NaCl", listOf("1", "2", "3", "4"), 1, "2Na + Cl2 -> 2NaCl balances sodium and chlorine."),
    TapChoiceItem("balance_g7_4", Grade.G7, "Which law does balancing equations obey?", listOf("Law of conservation of mass", "Newton's third law", "Law of gravitation", "Ohm's law"), 0, "Atoms are neither created nor destroyed in a chemical reaction."),
    TapChoiceItem("balance_g7_5", Grade.G7, "Balance: N2 + __ H2 -> 2 NH3", listOf("1", "2", "3", "4"), 2, "N2 + 3H2 -> 2NH3 balances nitrogen and hydrogen."),
    TapChoiceItem("balance_g8_1", Grade.G8, "Balance: __ Fe + O2 -> 2 Fe2O3 (coefficients only)", listOf("2", "3", "4", "6"), 2, "4Fe + 3O2 -> 2Fe2O3; iron needs 4 to match 2x2 in Fe2O3."),
    TapChoiceItem("balance_g8_2", Grade.G8, "Balance: CH4 + __ O2 -> CO2 + 2 H2O", listOf("1", "2", "3", "4"), 1, "CH4 + 2O2 -> CO2 + 2H2O balances C, H and O."),
    TapChoiceItem("balance_g8_3", Grade.G8, "Balance: __ Al + 3 Cl2 -> 2 AlCl3", listOf("1", "2", "3", "4"), 1, "2Al + 3Cl2 -> 2AlCl3 balances aluminium and chlorine."),
    TapChoiceItem("balance_g8_4", Grade.G8, "In a balanced equation, mass of reactants equals mass of...", listOf("products", "catalyst", "solvent", "container"), 0, "Total mass stays the same before and after the reaction."),
    TapChoiceItem("balance_g8_5", Grade.G8, "Balance: Zn + __ HCl -> ZnCl2 + H2", listOf("1", "2", "3", "4"), 1, "Zn + 2HCl -> ZnCl2 + H2 balances Cl and H."),
    TapChoiceItem("balance_g9_1", Grade.G9, "Balance: __ KClO3 -> 2 KCl + 3 O2", listOf("1", "2", "3", "4"), 1, "2KClO3 -> 2KCl + 3O2 balances K, Cl and O."),
    TapChoiceItem("balance_g9_2", Grade.G9, "Balance: 2 Na + 2 H2O -> 2 NaOH + __ H2", listOf("1", "2", "3", "4"), 0, "2Na + 2H2O -> 2NaOH + H2 balances hydrogen."),
    TapChoiceItem("balance_g9_3", Grade.G9, "Balance: __ Al + 3 H2SO4 -> Al2(SO4)3 + 3 H2", listOf("1", "2", "3", "4"), 1, "2Al + 3H2SO4 -> Al2(SO4)3 + 3H2 balances aluminium."),
    TapChoiceItem("balance_g9_4", Grade.G9, "A skeletal equation becomes balanced once...", listOf("atom counts match on both sides", "colors change", "it is heated", "it is written in words"), 0, "Balancing means equal numbers of each atom on both sides."),
    TapChoiceItem("balance_g9_5", Grade.G9, "Balance: C3H8 + 5 O2 -> 3 CO2 + __ H2O", listOf("2", "3", "4", "6"), 2, "C3H8 + 5O2 -> 3CO2 + 4H2O balances carbon, hydrogen and oxygen."),
    TapChoiceItem("balance_g10_1", Grade.G10, "Balance: __ Fe + 3 O2 -> 2 Fe2O3 (double check with 4)", listOf("2", "3", "4", "6"), 2, "4Fe + 3O2 -> 2Fe2O3 is the fully balanced form."),
    TapChoiceItem("balance_g10_2", Grade.G10, "Balance: MnO2 + __ HCl -> MnCl2 + Cl2 + 2 H2O", listOf("2", "4", "6", "8"), 1, "MnO2 + 4HCl -> MnCl2 + Cl2 + 2H2O balances chlorine and hydrogen."),
    TapChoiceItem("balance_g10_3", Grade.G10, "Balance: __ Al + 3 CuSO4 -> Al2(SO4)3 + 3 Cu", listOf("1", "2", "3", "4"), 1, "2Al + 3CuSO4 -> Al2(SO4)3 + 3Cu balances aluminium and copper."),
    TapChoiceItem("balance_g10_4", Grade.G10, "Balance: C2H6 + __ O2 -> 2 CO2 + 3 H2O", listOf("2", "3", "4", "7/2"), 3, "C2H6 + 7/2 O2 -> 2CO2 + 3H2O, often written as 2C2H6 + 7O2 -> 4CO2 + 6H2O."),
    TapChoiceItem("balance_g10_5", Grade.G10, "Balance: __ Pb(NO3)2 -> 2 PbO + 4 NO2 + O2", listOf("1", "2", "3", "4"), 1, "2Pb(NO3)2 -> 2PbO + 4NO2 + O2 balances lead, nitrogen and oxygen.")
)
val balanceItPool: List<TapChoiceItem> = balanceItPoolImpl()

private fun elementHuntPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("elem_g7_1", Grade.G7, "Which element has the symbol 'O'?", listOf("Oxygen", "Osmium", "Gold", "Iron"), 0),
    TapChoiceItem("elem_g7_2", Grade.G7, "Which element has the symbol 'Na'?", listOf("Nitrogen", "Sodium", "Nickel", "Neon"), 1),
    TapChoiceItem("elem_g7_3", Grade.G7, "Which element has the symbol 'Fe'?", listOf("Fluorine", "Iron", "Francium", "Lead"), 1),
    TapChoiceItem("elem_g7_4", Grade.G7, "Which element has the symbol 'K'?", listOf("Krypton", "Potassium", "Carbon", "Calcium"), 1),
    TapChoiceItem("elem_g7_5", Grade.G7, "Which element has the symbol 'Ag'?", listOf("Silver", "Argon", "Gold", "Aluminium"), 0),
    TapChoiceItem("elem_g8_1", Grade.G8, "Which element has the symbol 'Cu'?", listOf("Copper", "Curium", "Chromium", "Cobalt"), 0),
    TapChoiceItem("elem_g8_2", Grade.G8, "Which element has the symbol 'Pb'?", listOf("Phosphorus", "Lead", "Platinum", "Palladium"), 1),
    TapChoiceItem("elem_g8_3", Grade.G8, "Which element has the symbol 'Au'?", listOf("Silver", "Aluminium", "Gold", "Argon"), 2),
    TapChoiceItem("elem_g8_4", Grade.G8, "Which element has the symbol 'Sn'?", listOf("Tin", "Sulphur", "Sodium", "Silicon"), 0),
    TapChoiceItem("elem_g8_5", Grade.G8, "Which element has the symbol 'Hg'?", listOf("Helium", "Hydrogen", "Mercury", "Hafnium"), 2),
    TapChoiceItem("elem_g9_1", Grade.G9, "The most abundant gas in Earth's atmosphere is...", listOf("Oxygen", "Nitrogen", "Carbon dioxide", "Argon"), 1),
    TapChoiceItem("elem_g9_2", Grade.G9, "Which element is a noble gas?", listOf("Neon", "Nitrogen", "Sodium", "Sulphur"), 0),
    TapChoiceItem("elem_g9_3", Grade.G9, "The lightest element is...", listOf("Helium", "Hydrogen", "Lithium", "Carbon"), 1),
    TapChoiceItem("elem_g9_4", Grade.G9, "Which of these is a metalloid?", listOf("Silicon", "Sodium", "Sulphur", "Silver"), 0),
    TapChoiceItem("elem_g9_5", Grade.G9, "Which element has atomic number 1?", listOf("Helium", "Hydrogen", "Oxygen", "Carbon"), 1),
    TapChoiceItem("elem_g10_1", Grade.G10, "Which element has the symbol 'Si'?", listOf("Silver", "Silicon", "Sulphur", "Selenium"), 1),
    TapChoiceItem("elem_g10_2", Grade.G10, "Which element is used in fluorescent bulbs and neon signs?", listOf("Neon", "Nitrogen", "Nickel", "Niobium"), 0),
    TapChoiceItem("elem_g10_3", Grade.G10, "Which family do Li, Na, K belong to?", listOf("Alkali metals", "Halogens", "Noble gases", "Alkaline earth metals"), 0),
    TapChoiceItem("elem_g10_4", Grade.G10, "Which element has the symbol 'Cl'?", listOf("Calcium", "Chlorine", "Chromium", "Carbon"), 1),
    TapChoiceItem("elem_g10_5", Grade.G10, "Which of these is a halogen?", listOf("Fluorine", "Sodium", "Magnesium", "Argon"), 0)
)
val elementHuntPool: List<TapChoiceItem> = elementHuntPoolImpl()

private fun flagMatchPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("flag_ad", Grade.G6, "🇦🇩 This flag belongs to...", listOf("Saint Lucia", "Andorra", "Algeria", "Russia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ae", Grade.G6, "🇦🇪 This flag belongs to...", listOf("Ecuador", "Rwanda", "Liechtenstein", "United Arab Emirates"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_af", Grade.G6, "🇦🇫 This flag belongs to...", listOf("Saudi Arabia", "Estonia", "Sri Lanka", "Afghanistan"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ag", Grade.G6, "🇦🇬 This flag belongs to...", listOf("Egypt", "Liberia", "Solomon Islands", "Antigua and Barbuda"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_al", Grade.G6, "🇦🇱 This flag belongs to...", listOf("Eritrea", "Lesotho", "Seychelles", "Albania"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_am", Grade.G6, "🇦🇲 This flag belongs to...", listOf("Lithuania", "Sudan", "Armenia", "Spain"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ao", Grade.G6, "🇦🇴 This flag belongs to...", listOf("Ethiopia", "Luxembourg", "Angola", "Sweden"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ar", Grade.G6, "🇦🇷 This flag belongs to...", listOf("Finland", "Argentina", "Latvia", "Singapore"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_at", Grade.G6, "🇦🇹 This flag belongs to...", listOf("Fiji", "Slovenia", "Austria", "Libya"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_au", Grade.G6, "🇦🇺 This flag belongs to...", listOf("Micronesia", "Australia", "Morocco", "Slovakia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_az", Grade.G6, "🇦🇿 This flag belongs to...", listOf("Monaco", "Sierra Leone", "Azerbaijan", "France"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ba", Grade.G6, "🇧🇦 This flag belongs to...", listOf("Moldova", "Gabon", "San Marino", "Bosnia and Herzegovina"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bb", Grade.G6, "🇧🇧 This flag belongs to...", listOf("Montenegro", "United Kingdom", "Senegal", "Barbados"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bd", Grade.G6, "🇧🇩 This flag belongs to...", listOf("Grenada", "Bangladesh", "Madagascar", "Somalia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_be", Grade.G6, "🇧🇪 This flag belongs to...", listOf("Marshall Islands", "Georgia", "Suriname", "Belgium"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bf", Grade.G6, "🇧🇫 This flag belongs to...", listOf("South Sudan", "Burkina Faso", "North Macedonia", "Ghana"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bg", Grade.G6, "🇧🇬 This flag belongs to...", listOf("Sao Tome and Principe", "Bulgaria", "Mali", "Gambia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bh", Grade.G6, "🇧🇭 This flag belongs to...", listOf("Bahrain", "Myanmar", "Guinea", "El Salvador"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bi", Grade.G6, "🇧🇮 This flag belongs to...", listOf("Burundi", "Mongolia", "Equatorial Guinea", "Syria"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bj", Grade.G6, "🇧🇯 This flag belongs to...", listOf("Mauritania", "Eswatini", "Greece", "Benin"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bn", Grade.G6, "🇧🇳 This flag belongs to...", listOf("Chad", "Guatemala", "Malta", "Brunei"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bo", Grade.G6, "🇧🇴 This flag belongs to...", listOf("Bolivia", "Mauritius", "Togo", "Guinea-Bissau"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_br", Grade.G6, "🇧🇷 This flag belongs to...", listOf("Guyana", "Thailand", "Maldives", "Brazil"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bs", Grade.G6, "🇧🇸 This flag belongs to...", listOf("Honduras", "Malawi", "Tajikistan", "Bahamas"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bt", Grade.G6, "🇧🇹 This flag belongs to...", listOf("Mexico", "Bhutan", "Croatia", "Timor-Leste"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bw", Grade.G6, "🇧🇼 This flag belongs to...", listOf("Botswana", "Malaysia", "Turkmenistan", "Haiti"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_by", Grade.G6, "🇧🇾 This flag belongs to...", listOf("Belarus", "Hungary", "Tunisia", "Mozambique"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_bz", Grade.G6, "🇧🇿 This flag belongs to...", listOf("Indonesia", "Namibia", "Belize", "Tonga"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ca", Grade.G6, "🇨🇦 This flag belongs to...", listOf("Turkey", "Niger", "Canada", "Ireland"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cd", Grade.G6, "🇨🇩 This flag belongs to...", listOf("Israel", "Trinidad and Tobago", "Nigeria", "DR Congo"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cf", Grade.G6, "🇨🇫 This flag belongs to...", listOf("Nicaragua", "Tuvalu", "Central African Republic", "India"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cg", Grade.G6, "🇨🇬 This flag belongs to...", listOf("Iraq", "Congo", "Netherlands", "Tanzania"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ch", Grade.G6, "🇨🇭 This flag belongs to...", listOf("Switzerland", "Iran", "Norway", "Ukraine"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ci", Grade.G6, "🇨🇮 This flag belongs to...", listOf("Uganda", "Ivory Coast", "Nepal", "Iceland"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cl", Grade.G6, "🇨🇱 This flag belongs to...", listOf("Nauru", "United States", "Italy", "Chile"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cm", Grade.G6, "🇨🇲 This flag belongs to...", listOf("New Zealand", "Uruguay", "Cameroon", "Jamaica"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cn", Grade.G6, "🇨🇳 This flag belongs to...", listOf("Jordan", "Oman", "China", "Uzbekistan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_co", Grade.G6, "🇨🇴 This flag belongs to...", listOf("Colombia", "Japan", "Vatican City", "Panama"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cr", Grade.G6, "🇨🇷 This flag belongs to...", listOf("Kenya", "Saint Vincent and the Grenadines", "Peru", "Costa Rica"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cu", Grade.G6, "🇨🇺 This flag belongs to...", listOf("Kyrgyzstan", "Venezuela", "Papua New Guinea", "Cuba"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cv", Grade.G6, "🇨🇻 This flag belongs to...", listOf("Philippines", "Cabo Verde", "Cambodia", "Vietnam"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cy", Grade.G6, "🇨🇾 This flag belongs to...", listOf("Vanuatu", "Cyprus", "Kiribati", "Pakistan"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_cz", Grade.G6, "🇨🇿 This flag belongs to...", listOf("Czechia", "Comoros", "Poland", "Samoa"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_de", Grade.G6, "🇩🇪 This flag belongs to...", listOf("Portugal", "Saint Kitts and Nevis", "Yemen", "Germany"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_dj", Grade.G6, "🇩🇯 This flag belongs to...", listOf("Djibouti", "Palau", "South Korea", "South Africa"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_dk", Grade.G6, "🇩🇰 This flag belongs to...", listOf("Zambia", "Paraguay", "Kuwait", "Denmark"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_dm", Grade.G6, "🇩🇲 This flag belongs to...", listOf("Kazakhstan", "Qatar", "Dominica", "Zimbabwe"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_do", Grade.G6, "🇩🇴 This flag belongs to...", listOf("Romania", "Dominican Republic", "Andorra", "Laos"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_dz", Grade.G6, "🇩🇿 This flag belongs to...", listOf("Algeria", "Serbia", "Lebanon", "United Arab Emirates"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ec", Grade.G6, "🇪🇨 This flag belongs to...", listOf("Russia", "Afghanistan", "Saint Lucia", "Ecuador"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ee", Grade.G6, "🇪🇪 This flag belongs to...", listOf("Estonia", "Rwanda", "Liechtenstein", "Antigua and Barbuda"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_eg", Grade.G6, "🇪🇬 This flag belongs to...", listOf("Sri Lanka", "Egypt", "Saudi Arabia", "Albania"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_er", Grade.G6, "🇪🇷 This flag belongs to...", listOf("Eritrea", "Solomon Islands", "Liberia", "Armenia"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_es", Grade.G6, "🇪🇸 This flag belongs to...", listOf("Seychelles", "Angola", "Lesotho", "Spain"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_et", Grade.G6, "🇪🇹 This flag belongs to...", listOf("Ethiopia", "Argentina", "Sudan", "Lithuania"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_fi", Grade.G6, "🇫🇮 This flag belongs to...", listOf("Sweden", "Luxembourg", "Finland", "Austria"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_fj", Grade.G6, "🇫🇯 This flag belongs to...", listOf("Latvia", "Singapore", "Fiji", "Australia"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_fm", Grade.G6, "🇫🇲 This flag belongs to...", listOf("Slovenia", "Libya", "Azerbaijan", "Micronesia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_fr", Grade.G6, "🇫🇷 This flag belongs to...", listOf("Bosnia and Herzegovina", "France", "Slovakia", "Morocco"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ga", Grade.G6, "🇬🇦 This flag belongs to...", listOf("Sierra Leone", "Gabon", "Barbados", "Monaco"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gb", Grade.G6, "🇬🇧 This flag belongs to...", listOf("Bangladesh", "United Kingdom", "Moldova", "San Marino"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gd", Grade.G6, "🇬🇩 This flag belongs to...", listOf("Montenegro", "Belgium", "Grenada", "Senegal"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ge", Grade.G6, "🇬🇪 This flag belongs to...", listOf("Madagascar", "Somalia", "Burkina Faso", "Georgia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gh", Grade.G6, "🇬🇭 This flag belongs to...", listOf("Marshall Islands", "Bulgaria", "Ghana", "Suriname"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gm", Grade.G6, "🇬🇲 This flag belongs to...", listOf("Bahrain", "North Macedonia", "Gambia", "South Sudan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gn", Grade.G6, "🇬🇳 This flag belongs to...", listOf("Mali", "Guinea", "Sao Tome and Principe", "Burundi"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gq", Grade.G6, "🇬🇶 This flag belongs to...", listOf("Benin", "Myanmar", "El Salvador", "Equatorial Guinea"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gr", Grade.G6, "🇬🇷 This flag belongs to...", listOf("Greece", "Syria", "Mongolia", "Brunei"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gt", Grade.G6, "🇬🇹 This flag belongs to...", listOf("Eswatini", "Mauritania", "Guatemala", "Bolivia"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gw", Grade.G6, "🇬🇼 This flag belongs to...", listOf("Brazil", "Chad", "Guinea-Bissau", "Malta"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_gy", Grade.G6, "🇬🇾 This flag belongs to...", listOf("Mauritius", "Guyana", "Bahamas", "Togo"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_hn", Grade.G6, "🇭🇳 This flag belongs to...", listOf("Thailand", "Maldives", "Honduras", "Bhutan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_hr", Grade.G6, "🇭🇷 This flag belongs to...", listOf("Tajikistan", "Malawi", "Croatia", "Botswana"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ht", Grade.G6, "🇭🇹 This flag belongs to...", listOf("Timor-Leste", "Mexico", "Belarus", "Haiti"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_hu", Grade.G6, "🇭🇺 This flag belongs to...", listOf("Belize", "Malaysia", "Hungary", "Turkmenistan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_id", Grade.G6, "🇮🇩 This flag belongs to...", listOf("Canada", "Indonesia", "Mozambique", "Tunisia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ie", Grade.G6, "🇮🇪 This flag belongs to...", listOf("Ireland", "Tonga", "DR Congo", "Namibia"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_il", Grade.G6, "🇮🇱 This flag belongs to...", listOf("Central African Republic", "Turkey", "Niger", "Israel"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_in", Grade.G6, "🇮🇳 This flag belongs to...", listOf("Nigeria", "India", "Congo", "Trinidad and Tobago"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_iq", Grade.G6, "🇮🇶 This flag belongs to...", listOf("Nicaragua", "Switzerland", "Iraq", "Tuvalu"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ir", Grade.G6, "🇮🇷 This flag belongs to...", listOf("Iran", "Ivory Coast", "Tanzania", "Netherlands"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_is", Grade.G6, "🇮🇸 This flag belongs to...", listOf("Norway", "Iceland", "Ukraine", "Chile"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_it", Grade.G6, "🇮🇹 This flag belongs to...", listOf("Italy", "Cameroon", "Uganda", "Nepal"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_jm", Grade.G6, "🇯🇲 This flag belongs to...", listOf("Nauru", "Jamaica", "United States", "China"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_jo", Grade.G6, "🇯🇴 This flag belongs to...", listOf("Uruguay", "Jordan", "Colombia", "New Zealand"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_jp", Grade.G6, "🇯🇵 This flag belongs to...", listOf("Oman", "Japan", "Uzbekistan", "Costa Rica"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ke", Grade.G6, "🇰🇪 This flag belongs to...", listOf("Vatican City", "Cuba", "Panama", "Kenya"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kg", Grade.G6, "🇰🇬 This flag belongs to...", listOf("Cabo Verde", "Kyrgyzstan", "Saint Vincent and the Grenadines", "Peru"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kh", Grade.G6, "🇰🇭 This flag belongs to...", listOf("Venezuela", "Cyprus", "Cambodia", "Papua New Guinea"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ki", Grade.G6, "🇰🇮 This flag belongs to...", listOf("Kiribati", "Philippines", "Czechia", "Vietnam"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_km", Grade.G6, "🇰🇲 This flag belongs to...", listOf("Comoros", "Germany", "Pakistan", "Vanuatu"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kn", Grade.G6, "🇰🇳 This flag belongs to...", listOf("Poland", "Saint Kitts and Nevis", "Samoa", "Djibouti"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kr", Grade.G6, "🇰🇷 This flag belongs to...", listOf("South Korea", "Portugal", "Denmark", "Yemen"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kw", Grade.G6, "🇰🇼 This flag belongs to...", listOf("South Africa", "Dominica", "Kuwait", "Palau"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_kz", Grade.G6, "🇰🇿 This flag belongs to...", listOf("Dominican Republic", "Zambia", "Kazakhstan", "Paraguay"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_la", Grade.G6, "🇱🇦 This flag belongs to...", listOf("Laos", "Algeria", "Zimbabwe", "Qatar"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lb", Grade.G6, "🇱🇧 This flag belongs to...", listOf("Lebanon", "Romania", "Ecuador", "Andorra"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lc", Grade.G6, "🇱🇨 This flag belongs to...", listOf("Estonia", "Saint Lucia", "Serbia", "United Arab Emirates"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_li", Grade.G6, "🇱🇮 This flag belongs to...", listOf("Egypt", "Liechtenstein", "Russia", "Afghanistan"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lk", Grade.G6, "🇱🇰 This flag belongs to...", listOf("Rwanda", "Eritrea", "Sri Lanka", "Antigua and Barbuda"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lr", Grade.G6, "🇱🇷 This flag belongs to...", listOf("Saudi Arabia", "Albania", "Spain", "Liberia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ls", Grade.G6, "🇱🇸 This flag belongs to...", listOf("Lesotho", "Armenia", "Solomon Islands", "Ethiopia"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lt", Grade.G6, "🇱🇹 This flag belongs to...", listOf("Seychelles", "Angola", "Finland", "Lithuania"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lu", Grade.G6, "🇱🇺 This flag belongs to...", listOf("Sudan", "Fiji", "Argentina", "Luxembourg"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_lv", Grade.G6, "🇱🇻 This flag belongs to...", listOf("Sweden", "Austria", "Latvia", "Micronesia"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ly", Grade.G6, "🇱🇾 This flag belongs to...", listOf("Singapore", "Libya", "France", "Australia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ma", Grade.G6, "🇲🇦 This flag belongs to...", listOf("Gabon", "Slovenia", "Morocco", "Azerbaijan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mc", Grade.G6, "🇲🇨 This flag belongs to...", listOf("Bosnia and Herzegovina", "Monaco", "Slovakia", "United Kingdom"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_md", Grade.G6, "🇲🇩 This flag belongs to...", listOf("Sierra Leone", "Grenada", "Barbados", "Moldova"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_me", Grade.G6, "🇲🇪 This flag belongs to...", listOf("Georgia", "San Marino", "Bangladesh", "Montenegro"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mg", Grade.G6, "🇲🇬 This flag belongs to...", listOf("Belgium", "Ghana", "Senegal", "Madagascar"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mh", Grade.G6, "🇲🇭 This flag belongs to...", listOf("Burkina Faso", "Marshall Islands", "Somalia", "Gambia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mk", Grade.G6, "🇲🇰 This flag belongs to...", listOf("Suriname", "Bulgaria", "North Macedonia", "Guinea"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ml", Grade.G6, "🇲🇱 This flag belongs to...", listOf("South Sudan", "Bahrain", "Equatorial Guinea", "Mali"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mm", Grade.G6, "🇲🇲 This flag belongs to...", listOf("Greece", "Myanmar", "Sao Tome and Principe", "Burundi"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mn", Grade.G6, "🇲🇳 This flag belongs to...", listOf("Guatemala", "El Salvador", "Benin", "Mongolia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mr", Grade.G6, "🇲🇷 This flag belongs to...", listOf("Mauritania", "Brunei", "Guinea-Bissau", "Syria"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mt", Grade.G6, "🇲🇹 This flag belongs to...", listOf("Bolivia", "Malta", "Guyana", "Eswatini"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mu", Grade.G6, "🇲🇺 This flag belongs to...", listOf("Brazil", "Chad", "Mauritius", "Honduras"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mv", Grade.G6, "🇲🇻 This flag belongs to...", listOf("Bahamas", "Maldives", "Croatia", "Togo"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mw", Grade.G6, "🇲🇼 This flag belongs to...", listOf("Bhutan", "Thailand", "Malawi", "Haiti"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mx", Grade.G6, "🇲🇽 This flag belongs to...", listOf("Mexico", "Botswana", "Tajikistan", "Hungary"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_my", Grade.G6, "🇲🇾 This flag belongs to...", listOf("Timor-Leste", "Belarus", "Indonesia", "Malaysia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_mz", Grade.G6, "🇲🇿 This flag belongs to...", listOf("Turkmenistan", "Mozambique", "Ireland", "Belize"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_na", Grade.G6, "🇳🇦 This flag belongs to...", listOf("Namibia", "Canada", "Israel", "Tunisia"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ne", Grade.G6, "🇳🇪 This flag belongs to...", listOf("Tonga", "Niger", "DR Congo", "India"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ng", Grade.G6, "🇳🇬 This flag belongs to...", listOf("Turkey", "Iraq", "Nigeria", "Central African Republic"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ni", Grade.G6, "🇳🇮 This flag belongs to...", listOf("Iran", "Trinidad and Tobago", "Congo", "Nicaragua"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_nl", Grade.G6, "🇳🇱 This flag belongs to...", listOf("Tuvalu", "Netherlands", "Switzerland", "Iceland"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_no", Grade.G6, "🇳🇴 This flag belongs to...", listOf("Italy", "Norway", "Ivory Coast", "Tanzania"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_np", Grade.G6, "🇳🇵 This flag belongs to...", listOf("Jamaica", "Chile", "Ukraine", "Nepal"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_nr", Grade.G6, "🇳🇷 This flag belongs to...", listOf("Nauru", "Jordan", "Uganda", "Cameroon"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_nz", Grade.G6, "🇳🇿 This flag belongs to...", listOf("China", "United States", "New Zealand", "Japan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_om", Grade.G6, "🇴🇲 This flag belongs to...", listOf("Kenya", "Oman", "Colombia", "Uruguay"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pa", Grade.G6, "🇵🇦 This flag belongs to...", listOf("Panama", "Uzbekistan", "Costa Rica", "Kyrgyzstan"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pe", Grade.G6, "🇵🇪 This flag belongs to...", listOf("Peru", "Cambodia", "Cuba", "Vatican City"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pg", Grade.G6, "🇵🇬 This flag belongs to...", listOf("Papua New Guinea", "Saint Vincent and the Grenadines", "Kiribati", "Cabo Verde"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ph", Grade.G6, "🇵🇭 This flag belongs to...", listOf("Philippines", "Comoros", "Venezuela", "Cyprus"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pk", Grade.G6, "🇵🇰 This flag belongs to...", listOf("Pakistan", "Vietnam", "Czechia", "Saint Kitts and Nevis"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pl", Grade.G6, "🇵🇱 This flag belongs to...", listOf("Germany", "Poland", "South Korea", "Vanuatu"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pt", Grade.G6, "🇵🇹 This flag belongs to...", listOf("Portugal", "Samoa", "Djibouti", "Kuwait"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_pw", Grade.G6, "🇵🇼 This flag belongs to...", listOf("Kazakhstan", "Yemen", "Palau", "Denmark"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_py", Grade.G6, "🇵🇾 This flag belongs to...", listOf("South Africa", "Laos", "Dominica", "Paraguay"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_qa", Grade.G6, "🇶🇦 This flag belongs to...", listOf("Lebanon", "Dominican Republic", "Zambia", "Qatar"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ro", Grade.G6, "🇷🇴 This flag belongs to...", listOf("Romania", "Algeria", "Saint Lucia", "Zimbabwe"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_rs", Grade.G6, "🇷🇸 This flag belongs to...", listOf("Andorra", "Ecuador", "Liechtenstein", "Serbia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ru", Grade.G6, "🇷🇺 This flag belongs to...", listOf("United Arab Emirates", "Russia", "Estonia", "Sri Lanka"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_rw", Grade.G6, "🇷🇼 This flag belongs to...", listOf("Liberia", "Egypt", "Rwanda", "Afghanistan"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sa", Grade.G6, "🇸🇦 This flag belongs to...", listOf("Antigua and Barbuda", "Saudi Arabia", "Lesotho", "Eritrea"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sb", Grade.G6, "🇸🇧 This flag belongs to...", listOf("Albania", "Lithuania", "Spain", "Solomon Islands"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sc", Grade.G6, "🇸🇨 This flag belongs to...", listOf("Ethiopia", "Armenia", "Luxembourg", "Seychelles"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sd", Grade.G6, "🇸🇩 This flag belongs to...", listOf("Sudan", "Latvia", "Angola", "Finland"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_se", Grade.G6, "🇸🇪 This flag belongs to...", listOf("Fiji", "Argentina", "Sweden", "Libya"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sg", Grade.G6, "🇸🇬 This flag belongs to...", listOf("Morocco", "Micronesia", "Austria", "Singapore"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_si", Grade.G6, "🇸🇮 This flag belongs to...", listOf("Australia", "Slovenia", "Monaco", "France"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sk", Grade.G6, "🇸🇰 This flag belongs to...", listOf("Gabon", "Azerbaijan", "Slovakia", "Moldova"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sl", Grade.G6, "🇸🇱 This flag belongs to...", listOf("Montenegro", "Bosnia and Herzegovina", "United Kingdom", "Sierra Leone"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sm", Grade.G6, "🇸🇲 This flag belongs to...", listOf("Madagascar", "San Marino", "Barbados", "Grenada"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sn", Grade.G6, "🇸🇳 This flag belongs to...", listOf("Marshall Islands", "Bangladesh", "Georgia", "Senegal"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_so", Grade.G6, "🇸🇴 This flag belongs to...", listOf("North Macedonia", "Somalia", "Belgium", "Ghana"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sr", Grade.G6, "🇸🇷 This flag belongs to...", listOf("Gambia", "Suriname", "Burkina Faso", "Mali"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ss", Grade.G6, "🇸🇸 This flag belongs to...", listOf("South Sudan", "Myanmar", "Guinea", "Bulgaria"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_st", Grade.G6, "🇸🇹 This flag belongs to...", listOf("Equatorial Guinea", "Bahrain", "Mongolia", "Sao Tome and Principe"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sv", Grade.G6, "🇸🇻 This flag belongs to...", listOf("Mauritania", "Burundi", "El Salvador", "Greece"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sy", Grade.G6, "🇸🇾 This flag belongs to...", listOf("Guatemala", "Malta", "Benin", "Syria"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_sz", Grade.G6, "🇸🇿 This flag belongs to...", listOf("Mauritius", "Brunei", "Eswatini", "Guinea-Bissau"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_td", Grade.G6, "🇹🇩 This flag belongs to...", listOf("Maldives", "Guyana", "Bolivia", "Chad"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tg", Grade.G6, "🇹🇬 This flag belongs to...", listOf("Brazil", "Togo", "Malawi", "Honduras"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_th", Grade.G6, "🇹🇭 This flag belongs to...", listOf("Bahamas", "Thailand", "Mexico", "Croatia"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tj", Grade.G6, "🇹🇯 This flag belongs to...", listOf("Bhutan", "Malaysia", "Tajikistan", "Haiti"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tl", Grade.G6, "🇹🇱 This flag belongs to...", listOf("Mozambique", "Botswana", "Hungary", "Timor-Leste"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tm", Grade.G6, "🇹🇲 This flag belongs to...", listOf("Namibia", "Turkmenistan", "Indonesia", "Belarus"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tn", Grade.G6, "🇹🇳 This flag belongs to...", listOf("Belize", "Ireland", "Niger", "Tunisia"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_to", Grade.G6, "🇹🇴 This flag belongs to...", listOf("Tonga", "Canada", "Israel", "Nigeria"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tr", Grade.G6, "🇹🇷 This flag belongs to...", listOf("Nicaragua", "Turkey", "India", "DR Congo"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tt", Grade.G6, "🇹🇹 This flag belongs to...", listOf("Central African Republic", "Iraq", "Netherlands", "Trinidad and Tobago"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tv", Grade.G6, "🇹🇻 This flag belongs to...", listOf("Congo", "Tuvalu", "Norway", "Iran"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_tz", Grade.G6, "🇹🇿 This flag belongs to...", listOf("Iceland", "Tanzania", "Nepal", "Switzerland"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ua", Grade.G6, "🇺🇦 This flag belongs to...", listOf("Nauru", "Ivory Coast", "Italy", "Ukraine"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ug", Grade.G6, "🇺🇬 This flag belongs to...", listOf("Uganda", "Jamaica", "New Zealand", "Chile"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_us", Grade.G6, "🇺🇸 This flag belongs to...", listOf("Cameroon", "Oman", "Jordan", "United States"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_uy", Grade.G6, "🇺🇾 This flag belongs to...", listOf("Uruguay", "China", "Panama", "Japan"), 0, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_uz", Grade.G6, "🇺🇿 This flag belongs to...", listOf("Colombia", "Uzbekistan", "Kenya", "Peru"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_va", Grade.G6, "🇻🇦 This flag belongs to...", listOf("Kyrgyzstan", "Costa Rica", "Vatican City", "Papua New Guinea"), 2, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_vc", Grade.G6, "🇻🇨 This flag belongs to...", listOf("Cuba", "Cambodia", "Philippines", "Saint Vincent and the Grenadines"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ve", Grade.G6, "🇻🇪 This flag belongs to...", listOf("Cabo Verde", "Pakistan", "Kiribati", "Venezuela"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_vn", Grade.G6, "🇻🇳 This flag belongs to...", listOf("Cyprus", "Vietnam", "Comoros", "Poland"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_vu", Grade.G6, "🇻🇺 This flag belongs to...", listOf("Portugal", "Saint Kitts and Nevis", "Czechia", "Vanuatu"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ws", Grade.G6, "🇼🇸 This flag belongs to...", listOf("Palau", "Germany", "South Korea", "Samoa"), 3, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_ye", Grade.G6, "🇾🇪 This flag belongs to...", listOf("Kuwait", "Yemen", "Djibouti", "Paraguay"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_za", Grade.G6, "🇿🇦 This flag belongs to...", listOf("Qatar", "South Africa", "Denmark", "Kazakhstan"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_zm", Grade.G6, "🇿🇲 This flag belongs to...", listOf("Dominica", "Zambia", "Romania", "Laos"), 1, speechText = "Which country does this flag belong to?"),
    TapChoiceItem("flag_zw", Grade.G6, "🇿🇼 This flag belongs to...", listOf("Lebanon", "Zimbabwe", "Dominican Republic", "Serbia"), 1, speechText = "Which country does this flag belong to?")
)
val flagMatchPool: List<TapChoiceItem> = flagMatchPoolImpl()

private fun landmarkMatchPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("land_g7_1", Grade.G7, "The Taj Mahal is located in...", listOf("India", "Pakistan", "Bangladesh", "Nepal"), 0),
    TapChoiceItem("land_g7_2", Grade.G7, "The Eiffel Tower is located in...", listOf("Italy", "France", "Spain", "Germany"), 1),
    TapChoiceItem("land_g7_3", Grade.G7, "The Great Wall is located in...", listOf("Japan", "China", "Mongolia", "Vietnam"), 1),
    TapChoiceItem("land_g7_4", Grade.G7, "The Pyramids of Giza are located in...", listOf("Egypt", "Sudan", "Morocco", "Jordan"), 0),
    TapChoiceItem("land_g7_5", Grade.G7, "The Statue of Liberty is located in...", listOf("Canada", "United States", "United Kingdom", "France"), 1),
    TapChoiceItem("land_g8_1", Grade.G8, "Machu Picchu is located in...", listOf("Peru", "Brazil", "Chile", "Bolivia"), 0),
    TapChoiceItem("land_g8_2", Grade.G8, "The Colosseum is located in...", listOf("Greece", "Italy", "Spain", "Turkey"), 1),
    TapChoiceItem("land_g8_3", Grade.G8, "Burj Khalifa is located in...", listOf("Saudi Arabia", "Qatar", "United Arab Emirates", "Oman"), 2),
    TapChoiceItem("land_g8_4", Grade.G8, "Mount Fuji is located in...", listOf("China", "South Korea", "Japan", "Taiwan"), 2),
    TapChoiceItem("land_g8_5", Grade.G8, "The Sydney Opera House is located in...", listOf("New Zealand", "Australia", "Fiji", "Singapore"), 1),
    TapChoiceItem("land_g9_1", Grade.G9, "Mount Kilimanjaro is located in...", listOf("Kenya", "Tanzania", "Uganda", "Ethiopia"), 1),
    TapChoiceItem("land_g9_2", Grade.G9, "The Amazon Rainforest is mostly located in...", listOf("Peru", "Colombia", "Brazil", "Venezuela"), 2),
    TapChoiceItem("land_g9_3", Grade.G9, "Big Ben is located in...", listOf("United States", "United Kingdom", "Ireland", "Canada"), 1),
    TapChoiceItem("land_g9_4", Grade.G9, "Petra is an ancient city located in...", listOf("Jordan", "Israel", "Lebanon", "Syria"), 0),
    TapChoiceItem("land_g9_5", Grade.G9, "The Grand Canyon is located in...", listOf("Canada", "Mexico", "United States", "Brazil"), 2),
    TapChoiceItem("land_g10_1", Grade.G10, "Angkor Wat is located in...", listOf("Thailand", "Vietnam", "Cambodia", "Laos"), 2),
    TapChoiceItem("land_g10_2", Grade.G10, "The Sahara Desert is mostly located in...", listOf("North Africa", "South Africa", "East Asia", "Central Asia"), 0),
    TapChoiceItem("land_g10_3", Grade.G10, "Mount Everest lies on the border of Nepal and...", listOf("India", "China (Tibet)", "Bhutan", "Pakistan"), 1),
    TapChoiceItem("land_g10_4", Grade.G10, "The Leaning Tower is located in...", listOf("Pisa, Italy", "Rome, Italy", "Athens, Greece", "Madrid, Spain"), 0),
    TapChoiceItem("land_g10_5", Grade.G10, "Niagara Falls lies between Canada and...", listOf("United States", "Mexico", "Greenland", "Iceland"), 0)
)
val landmarkMatchPool: List<TapChoiceItem> = landmarkMatchPoolImpl()

private fun sentenceDoctorPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("sent_g6_1", Grade.G6, "Pick the correctly written sentence.", listOf("She go to school everyday.", "She goes to school every day.", "She going to school every day.", "She gone to school everyday."), 1),
    TapChoiceItem("sent_g6_2", Grade.G6, "Pick the correctly written sentence.", listOf("He don't like apples.", "He doesn't likes apples.", "He doesn't like apples.", "He not like apples."), 2),
    TapChoiceItem("sent_g6_3", Grade.G6, "Pick the correctly written sentence.", listOf("There going to the park.", "They're going to the park.", "Their going to the park.", "There're go to park."), 1),
    TapChoiceItem("sent_g6_4", Grade.G6, "Pick the correctly written sentence.", listOf("The dogs bone is buried.", "The dog's bone is buried.", "The dogs' bone is buried and", "Dogs bone buried is."), 1),
    TapChoiceItem("sent_g6_5", Grade.G6, "Pick the correctly written sentence.", listOf("Me and him went home.", "Him and I went home.", "He and I went home.", "I and he went home."), 2),
    TapChoiceItem("sent_g7_1", Grade.G7, "Pick the correctly written sentence.", listOf("Neither of the boys were late.", "Neither of the boys was late.", "Neither of the boy was late.", "Neither of boys was late."), 1),
    TapChoiceItem("sent_g7_2", Grade.G7, "Pick the correctly written sentence.", listOf("Its a beautiful day.", "It's a beautiful day.", "Its' a beautiful day.", "It' a beautiful day."), 1),
    TapChoiceItem("sent_g7_3", Grade.G7, "Pick the correctly written sentence.", listOf("I have less books than her.", "I have fewer books than her.", "I have less book than her.", "I have fewer book than her."), 1),
    TapChoiceItem("sent_g7_4", Grade.G7, "Pick the correctly written sentence.", listOf("Each of the students have a pen.", "Each of the students has a pen.", "Each of the student have a pen.", "Each of student has pen."), 1),
    TapChoiceItem("sent_g7_5", Grade.G7, "Pick the correctly written sentence.", listOf("Between you and I, it's true.", "Between you and me, it's true.", "Between I and you, it's true.", "Between you and myself, it's true."), 1),
    TapChoiceItem("sent_g8_1", Grade.G8, "Pick the correctly written sentence.", listOf("She is more taller than me.", "She is taller than me.", "She is more tall than me.", "She is tallest than me."), 1),
    TapChoiceItem("sent_g8_2", Grade.G8, "Pick the correctly written sentence.", listOf("If I was you, I would go.", "If I were you, I would go.", "If I am you, I would go.", "If I be you, I would go."), 1),
    TapChoiceItem("sent_g8_3", Grade.G8, "Pick the correctly written sentence.", listOf("He has went to the market.", "He has gone to the market.", "He have gone to the market.", "He has go to the market."), 1),
    TapChoiceItem("sent_g8_4", Grade.G8, "Pick the correctly written sentence.", listOf("Who's book is this?", "Whose book is this?", "Who' book is this?", "Whos book is this?"), 1),
    TapChoiceItem("sent_g8_5", Grade.G8, "Pick the correctly written sentence.", listOf("The news are good today.", "The news is good today.", "The news were good today.", "The news be good today."), 1),
    TapChoiceItem("sent_g9_1", Grade.G9, "Pick the correctly written sentence.", listOf("Neither the teacher nor the students was ready.", "Neither the teacher nor the students were ready.", "Neither the teacher or students were ready.", "Neither teacher nor students was ready."), 1),
    TapChoiceItem("sent_g9_2", Grade.G9, "Pick the correctly written sentence.", listOf("She don't hardly ever complain.", "She hardly ever complains.", "She doesn't hardly never complain.", "She hardly don't complain."), 1),
    TapChoiceItem("sent_g9_3", Grade.G9, "Pick the correctly written sentence.", listOf("Everyone must bring their own lunch.", "Everyone must bring his own lunch.", "Everyone must bring they own lunch.", "Everyone must brought their lunch."), 0),
    TapChoiceItem("sent_g9_4", Grade.G9, "Pick the correctly written sentence.", listOf("I could care less about it.", "I couldn't care less about it.", "I could not cared less about it.", "I could less care about it."), 1),
    TapChoiceItem("sent_g9_5", Grade.G9, "Pick the correctly written sentence.", listOf("The data shows a clear trend.", "The data show a clear trend.", "The datas show a clear trend.", "The data is showing clear trend."), 1),
    TapChoiceItem("sent_g10_1", Grade.G10, "Pick the correctly written sentence.", listOf("Having finished the exam, the bell rang.", "Having finished the exam, she heard the bell ring.", "The bell rang, having finished the exam.", "Finished the exam, the bell rang."), 1),
    TapChoiceItem("sent_g10_2", Grade.G10, "Pick the correctly written sentence.", listOf("He is one of the students who is always late.", "He is one of the students who are always late.", "He is one of the student who are late.", "He one of students always late."), 1),
    TapChoiceItem("sent_g10_3", Grade.G10, "Pick the correctly written sentence.", listOf("Not only she sings but also dances.", "Not only does she sing but she also dances.", "She not only sings but also dance.", "Not only sings she but dances."), 1),
    TapChoiceItem("sent_g10_4", Grade.G10, "Pick the correctly written sentence.", listOf("It is I who is responsible.", "It is I who am responsible.", "It is me who is responsible.", "It is I whom am responsible."), 1),
    TapChoiceItem("sent_g10_5", Grade.G10, "Pick the correctly written sentence.", listOf("The committee have reached its decision.", "The committee has reached its decision.", "The committee has reached their decision.", "The committee have reached their decisions."), 1)
)
val sentenceDoctorPool: List<TapChoiceItem> = sentenceDoctorPoolImpl()

private fun whoAmIPoolImpl(): List<TapChoiceItem> = listOf(
    TapChoiceItem("who_g7_1", Grade.G7, "I united most of India under one empire and later embraced Buddhism after the Kalinga war. Who am I?", listOf("Chandragupta Maurya", "Ashoka", "Akbar", "Harsha"), 1),
    TapChoiceItem("who_g7_2", Grade.G7, "I was the first Mughal emperor and founded the dynasty after the Battle of Panipat. Who am I?", listOf("Babur", "Humayun", "Akbar", "Aurangzeb"), 0),
    TapChoiceItem("who_g7_3", Grade.G7, "I built the Taj Mahal in memory of my wife. Who am I?", listOf("Akbar", "Jahangir", "Shah Jahan", "Aurangzeb"), 2),
    TapChoiceItem("who_g7_4", Grade.G7, "I am known as the 'Bird of Fire' and a warrior queen of Jhansi. Who am I?", listOf("Rani Padmini", "Rani Lakshmibai", "Razia Sultan", "Ahilyabai Holkar"), 1),
    TapChoiceItem("who_g7_5", Grade.G7, "I founded the Maratha empire and resisted the Mughals. Who am I?", listOf("Shivaji", "Baji Rao", "Shahu", "Sambhaji"), 0),
    TapChoiceItem("who_g8_1", Grade.G8, "I led the Salt March to Dandi to protest British salt tax. Who am I?", listOf("Jawaharlal Nehru", "Mahatma Gandhi", "Subhas Chandra Bose", "Sardar Patel"), 1),
    TapChoiceItem("who_g8_2", Grade.G8, "I founded the Indian National Army to fight for independence. Who am I?", listOf("Bhagat Singh", "Subhas Chandra Bose", "Chandrashekhar Azad", "Lala Lajpat Rai"), 1),
    TapChoiceItem("who_g8_3", Grade.G8, "I was the first Governor-General of independent India's successor state's rival. I am the 'Iron Man of India'. Who am I?", listOf("Sardar Vallabhbhai Patel", "Jawaharlal Nehru", "Rajendra Prasad", "C. Rajagopalachari"), 0),
    TapChoiceItem("who_g8_4", Grade.G8, "I invented the printing press in Europe in the 15th century. Who am I?", listOf("Johannes Gutenberg", "Leonardo da Vinci", "Galileo Galilei", "Isaac Newton"), 0),
    TapChoiceItem("who_g8_5", Grade.G8, "I was a Renaissance genius who painted the Mona Lisa. Who am I?", listOf("Michelangelo", "Leonardo da Vinci", "Raphael", "Donatello"), 1),
    TapChoiceItem("who_g9_1", Grade.G9, "I proposed the theory of evolution by natural selection. Who am I?", listOf("Gregor Mendel", "Charles Darwin", "Louis Pasteur", "Alfred Wallace"), 1),
    TapChoiceItem("who_g9_2", Grade.G9, "I led the French Revolution's rise before becoming Emperor of France. Who am I?", listOf("Louis XVI", "Napoleon Bonaparte", "Robespierre", "Louis XIV"), 1),
    TapChoiceItem("who_g9_3", Grade.G9, "I was the first President of the United States. Who am I?", listOf("Abraham Lincoln", "Thomas Jefferson", "George Washington", "John Adams"), 2),
    TapChoiceItem("who_g9_4", Grade.G9, "I wrote the Communist Manifesto with Friedrich Engels. Who am I?", listOf("Karl Marx", "Vladimir Lenin", "Adam Smith", "Otto von Bismarck"), 0),
    TapChoiceItem("who_g9_5", Grade.G9, "I unified Germany in the 19th century through 'blood and iron'. Who am I?", listOf("Kaiser Wilhelm", "Otto von Bismarck", "Adolf Hitler", "Frederick the Great"), 1),
    TapChoiceItem("who_g10_1", Grade.G10, "I was assassinated in Sarajevo in 1914, triggering World War I. Who am I?", listOf("Archduke Franz Ferdinand", "Kaiser Wilhelm II", "Tsar Nicholas II", "King George V"), 0),
    TapChoiceItem("who_g10_2", Grade.G10, "I led the Bolshevik Revolution in Russia in 1917. Who am I?", listOf("Joseph Stalin", "Vladimir Lenin", "Leon Trotsky", "Nicholas II"), 1),
    TapChoiceItem("who_g10_3", Grade.G10, "I became Chancellor of Germany in 1933 and led the Nazi party. Who am I?", listOf("Adolf Hitler", "Otto von Bismarck", "Kaiser Wilhelm II", "Heinrich Himmler"), 0),
    TapChoiceItem("who_g10_4", Grade.G10, "I led India's non-violent freedom struggle and am called the Father of the Nation. Who am I?", listOf("Jawaharlal Nehru", "Mahatma Gandhi", "Subhas Chandra Bose", "B.R. Ambedkar"), 1),
    TapChoiceItem("who_g10_5", Grade.G10, "I chaired the drafting committee of the Indian Constitution. Who am I?", listOf("Jawaharlal Nehru", "Rajendra Prasad", "B.R. Ambedkar", "Sardar Patel"), 2)
)
val whoAmIPool: List<TapChoiceItem> = whoAmIPoolImpl()

/**
 * Math Maze content is generated procedurally rather than curated, so every replay can
 * offer fresh arithmetic without a hand-written pool. Difficulty scales with [grade].
 * Deterministic in structure (same shape of problem per index) but the numbers differ
 * across calls, so repeated plays don't feel identical.
 */
fun generateMathMazeProblems(grade: Grade, count: Int, seed: Int): List<TapChoiceItem> {
    val range = when (grade) {
        Grade.G6, Grade.G7 -> 12..50
        Grade.G8, Grade.G9 -> 15..99
        else -> 20..150
    }
    var state = seed.takeIf { it != 0 } ?: 12345
    fun nextRand(bound: Int): Int {
        state = (state * 1103515245 + 12345) and 0x7fffffff
        return state % bound
    }
    val ops = listOf("+", "-", "×")
    return (1..count).map { idx ->
        val a = range.first + nextRand(range.last - range.first + 1)
        val b = range.first + nextRand(range.last - range.first + 1)
        val op = ops[nextRand(ops.size)]
        val (x, y) = if (op == "-" && b > a) b to a else a to b
        val answer = when (op) {
            "+" -> x + y
            "-" -> x - y
            else -> (x % 12) * (y % 12)
        }
        val displayOp = if (op == "×") "×" else op
        val correctText = answer.toString()
        val distractors = mutableSetOf<String>()
        while (distractors.size < 3) {
            val delta = 1 + nextRand(9)
            val sign = if (nextRand(2) == 0) 1 else -1
            val candidate = answer + sign * delta
            if (candidate != answer) distractors.add(candidate.toString())
        }
        val options = (distractors + correctText).toMutableList()
        val correctPos = nextRand(4)
        val shuffled = MutableList(4) { "" }
        var di = 0
        for (i in 0 until 4) {
            if (i == correctPos) shuffled[i] = correctText
            else {
                shuffled[i] = distractors.elementAt(di)
                di++
            }
        }
        val displayA = if (op == "×") x % 12 else x
        val displayB = if (op == "×") y % 12 else y
        TapChoiceItem(
            id = "mathmaze_${grade.name}_$idx",
            grade = grade,
            prompt = "$displayA $displayOp $displayB = ?",
            options = shuffled,
            correctIndex = correctPos
        )
    }
}
