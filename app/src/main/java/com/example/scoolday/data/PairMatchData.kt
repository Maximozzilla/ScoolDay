package com.example.scoolday.data

/**
 * Content pools for the newer "PairMatchScreen" mini-games (Diagram Label for Science,
 * Climate Match for Geography). Reuses the existing MatchingSet/MatchPair model from
 * GradeModels.kt so PairMatchScreen can share MatchingGameScreen's proven tap-to-match
 * interaction, but keeps its own dedicated pools (and its own anti-repeat history) rather
 * than mixing into QuestionBank's subject-wide "Match the Pairs" pool.
 */
private fun diagramLabelPoolImpl(): List<MatchingSet> = listOf(
    MatchingSet("diaglabel_g6_1", Grade.G6, Subject.SCIENCE, "Plant parts and their job", listOf(
        MatchPair("Root", "Absorbs water and minerals"),
        MatchPair("Stem", "Transports water and food"),
        MatchPair("Leaf", "Makes food by photosynthesis"),
        MatchPair("Flower", "Helps in reproduction"),
        MatchPair("Fruit", "Protects and disperses seeds")
    )),
    MatchingSet("diaglabel_g7_1", Grade.G7, Subject.SCIENCE, "Human digestive system", listOf(
        MatchPair("Mouth", "Chews and mixes food with saliva"),
        MatchPair("Stomach", "Mixes food with acid and enzymes"),
        MatchPair("Small intestine", "Absorbs digested nutrients"),
        MatchPair("Large intestine", "Absorbs water from waste"),
        MatchPair("Liver", "Produces bile for fat digestion")
    )),
    MatchingSet("diaglabel_g8_1", Grade.G8, Subject.SCIENCE, "Human respiratory system", listOf(
        MatchPair("Nose", "Filters and warms incoming air"),
        MatchPair("Trachea", "Carries air to the lungs"),
        MatchPair("Lungs", "Exchange oxygen and carbon dioxide"),
        MatchPair("Diaphragm", "Muscle that helps breathing"),
        MatchPair("Alveoli", "Tiny air sacs for gas exchange")
    )),
    MatchingSet("diaglabel_g9_1", Grade.G9, Subject.SCIENCE, "Animal and plant cell parts", listOf(
        MatchPair("Nucleus", "Controls cell activities"),
        MatchPair("Mitochondria", "Powerhouse of the cell"),
        MatchPair("Cell wall", "Rigid outer layer in plant cells"),
        MatchPair("Chloroplast", "Site of photosynthesis"),
        MatchPair("Cell membrane", "Controls what enters and exits")
    )),
    MatchingSet("diaglabel_g10_1", Grade.G10, Subject.SCIENCE, "Human eye parts", listOf(
        MatchPair("Cornea", "Bends light entering the eye"),
        MatchPair("Iris", "Controls pupil size"),
        MatchPair("Retina", "Forms the image using light"),
        MatchPair("Optic nerve", "Carries signals to the brain"),
        MatchPair("Lens", "Focuses light onto the retina")
    ))
)
val diagramLabelPool: List<MatchingSet> = diagramLabelPoolImpl()

private fun climateMatchPoolImpl(): List<MatchingSet> = listOf(
    MatchingSet("climate_g7_1", Grade.G7, Subject.GEOGRAPHY, "Climate zones and their features", listOf(
        MatchPair("Tropical", "Hot and wet all year"),
        MatchPair("Desert", "Very hot days, very little rain"),
        MatchPair("Polar", "Extremely cold, ice-covered"),
        MatchPair("Temperate", "Mild summers and cool winters"),
        MatchPair("Mediterranean", "Hot dry summers, mild wet winters")
    )),
    MatchingSet("climate_g8_1", Grade.G8, Subject.GEOGRAPHY, "Weather instruments and what they measure", listOf(
        MatchPair("Thermometer", "Measures temperature"),
        MatchPair("Barometer", "Measures air pressure"),
        MatchPair("Rain gauge", "Measures rainfall"),
        MatchPair("Anemometer", "Measures wind speed"),
        MatchPair("Wind vane", "Shows wind direction")
    )),
    MatchingSet("climate_g9_1", Grade.G9, Subject.GEOGRAPHY, "Winds and their nature", listOf(
        MatchPair("Monsoon winds", "Seasonal, reverse direction each year"),
        MatchPair("Trade winds", "Blow steadily toward the equator"),
        MatchPair("Westerlies", "Blow from west in mid-latitudes"),
        MatchPair("Local land breeze", "Blows from land to sea at night"),
        MatchPair("Local sea breeze", "Blows from sea to land in daytime")
    )),
    MatchingSet("climate_g10_1", Grade.G10, Subject.GEOGRAPHY, "Natural vegetation and climate", listOf(
        MatchPair("Tropical rainforest", "Dense evergreen trees, heavy rain"),
        MatchPair("Savanna", "Grassland with scattered trees"),
        MatchPair("Tundra", "Low shrubs and mosses, very cold"),
        MatchPair("Taiga", "Coniferous forest, cold winters"),
        MatchPair("Steppe", "Dry grassland with few trees")
    ))
)
val climateMatchPool: List<MatchingSet> = climateMatchPoolImpl()
