package com.example.scoolday.data

/**
 * A single item for a tap-to-classify Chemistry game (Metals vs Non-metals, Conductors
 * vs Non-conductors). [isCategoryA] is true when the item belongs to the "true" category
 * passed to ClassificationGameScreen (Metal / Conductor) and false for the other one
 * (Non-metal / Non-conductor).
 */
data class ClassificationItem(
    val id: String,
    val label: String,
    val emoji: String,
    val isCategoryA: Boolean
)

/**
 * CBSE Class 8/10 "Metals and Non-metals" chapter: common everyday and lab examples of
 * each, mixing pure elements with familiar objects made mostly of one so it stays
 * relatable rather than purely textbook-abstract.
 */
val metalsNonMetalsPool: List<ClassificationItem> = listOf(
    ClassificationItem("metal_iron", "Iron", "🔩", true),
    ClassificationItem("metal_copper", "Copper", "🔶", true),
    ClassificationItem("metal_aluminium", "Aluminium", "✈️", true),
    ClassificationItem("metal_gold", "Gold", "🥇", true),
    ClassificationItem("metal_silver", "Silver", "🥈", true),
    ClassificationItem("metal_zinc", "Zinc", "🪣", true),
    ClassificationItem("metal_sodium", "Sodium", "🧂", true),
    ClassificationItem("metal_calcium", "Calcium", "🦴", true),
    ClassificationItem("metal_magnesium", "Magnesium", "💡", true),
    ClassificationItem("metal_potassium", "Potassium", "🍌", true),
    ClassificationItem("metal_tin", "Tin", "🥫", true),
    ClassificationItem("metal_lead", "Lead", "🔋", true),
    ClassificationItem("metal_nickel", "Nickel", "🪙", true),
    ClassificationItem("metal_platinum", "Platinum", "💍", true),
    ClassificationItem("metal_mercury", "Mercury", "🌡️", true),
    ClassificationItem("nonmetal_oxygen", "Oxygen", "🫁", false),
    ClassificationItem("nonmetal_hydrogen", "Hydrogen", "🎈", false),
    ClassificationItem("nonmetal_nitrogen", "Nitrogen", "🌬️", false),
    ClassificationItem("nonmetal_carbon", "Carbon", "⚫", false),
    ClassificationItem("nonmetal_sulphur", "Sulphur", "🟡", false),
    ClassificationItem("nonmetal_phosphorus", "Phosphorus", "🔥", false),
    ClassificationItem("nonmetal_chlorine", "Chlorine", "🟢", false),
    ClassificationItem("nonmetal_iodine", "Iodine", "🟣", false),
    ClassificationItem("nonmetal_helium", "Helium", "🎈", false),
    ClassificationItem("nonmetal_neon", "Neon", "💡", false),
    ClassificationItem("nonmetal_bromine", "Bromine", "🧪", false),
    ClassificationItem("nonmetal_silicon", "Silicon", "💻", false),
    ClassificationItem("nonmetal_diamond", "Diamond (carbon)", "💎", false),
    ClassificationItem("nonmetal_graphite", "Graphite (pencil lead)", "✏️", false),
    ClassificationItem("nonmetal_sulphurdust", "Sulphur powder", "🟡", false)
)

/**
 * A conductor/non-conductor sort mixing metals (all conductors) with common non-metals
 * and household materials -- covers the CBSE Class 6/8 "Electric current" chapter idea
 * that metals conduct electricity while most non-metals (with the notable exception of
 * graphite) do not.
 */
val conductorsPool: List<ClassificationItem> = listOf(
    ClassificationItem("cond_copper_wire", "Copper wire", "🔌", true),
    ClassificationItem("cond_iron_nail", "Iron nail", "🔩", true),
    ClassificationItem("cond_aluminium_foil", "Aluminium foil", "🧯", true),
    ClassificationItem("cond_silver_spoon", "Silver spoon", "🥄", true),
    ClassificationItem("cond_steel_key", "Steel key", "🔑", true),
    ClassificationItem("cond_gold_ring", "Gold ring", "💍", true),
    ClassificationItem("cond_graphite_pencil", "Graphite (pencil lead)", "✏️", true),
    ClassificationItem("cond_saltwater", "Salt water", "🧂", true),
    ClassificationItem("cond_human_body", "Human body", "🧍", true),
    ClassificationItem("cond_zinc_plate", "Zinc plate", "🪣", true),
    ClassificationItem("cond_brass_handle", "Brass door handle", "🚪", true),
    ClassificationItem("cond_tin_can", "Tin can", "🥫", true),
    ClassificationItem("noncond_rubber_band", "Rubber band", "🏳️", false),
    ClassificationItem("noncond_wood_ruler", "Wooden ruler", "📏", false),
    ClassificationItem("noncond_plastic_comb", "Plastic comb", "🪥", false),
    ClassificationItem("noncond_glass_cup", "Glass cup", "🥛", false),
    ClassificationItem("noncond_paper", "Paper", "📄", false),
    ClassificationItem("noncond_cotton_cloth", "Cotton cloth", "🧵", false),
    ClassificationItem("noncond_dry_air", "Dry air", "💨", false),
    ClassificationItem("noncond_chalk", "Chalk", "🟢", false),
    ClassificationItem("noncond_diamond", "Diamond", "💎", false),
    ClassificationItem("noncond_sulphur", "Sulphur powder", "🟡", false),
    ClassificationItem("noncond_distilled_water", "Distilled water", "💧", false),
    ClassificationItem("noncond_plastic_ruler", "Plastic ruler", "📏", false),
    ClassificationItem("noncond_wax_candle", "Wax candle", "🕯️", false),
    ClassificationItem("noncond_rubber_gloves", "Rubber gloves", "🧤", false)
)

/**
 * "Lab Sort" (Science, Living vs Non-living) -- CBSE Class 6 "Components of food" /
 * "Living and Non-living things" style sort mixing organisms with everyday non-living
 * objects, some deliberately tricky (e.g. a seed, a candle flame) to make students think
 * rather than just pattern-match "animal = living".
 */
val livingNonLivingPool: List<ClassificationItem> = listOf(
    ClassificationItem("living_dog", "Dog", "🐶", true),
    ClassificationItem("living_tree", "Tree", "🌳", true),
    ClassificationItem("living_fish", "Fish", "🐟", true),
    ClassificationItem("living_butterfly", "Butterfly", "🦋", true),
    ClassificationItem("living_seed", "Germinating seed", "🌱", true),
    ClassificationItem("living_mushroom", "Mushroom", "🍄", true),
    ClassificationItem("living_bacteria", "Bacteria", "🦠", true),
    ClassificationItem("living_bird", "Bird", "🐦", true),
    ClassificationItem("living_frog", "Frog", "🐸", true),
    ClassificationItem("living_cat", "Cat", "🐱", true),
    ClassificationItem("living_ant", "Ant", "🐜", true),
    ClassificationItem("living_grass", "Grass", "🌾", true),
    ClassificationItem("nonliving_rock", "Rock", "🪨", false),
    ClassificationItem("nonliving_chair", "Chair", "🪑", false),
    ClassificationItem("nonliving_car", "Car", "🚗", false),
    ClassificationItem("nonliving_cloud", "Cloud", "☁️", false),
    ClassificationItem("nonliving_river", "River water", "🏞️", false),
    ClassificationItem("nonliving_candle", "Candle flame", "🕯️", false),
    ClassificationItem("nonliving_robot", "Toy robot", "🤖", false),
    ClassificationItem("nonliving_book", "Book", "📖", false),
    ClassificationItem("nonliving_mountain", "Mountain", "⛰️", false),
    ClassificationItem("nonliving_plastic_bottle", "Plastic bottle", "🧴", false),
    ClassificationItem("nonliving_bicycle", "Bicycle", "🚲", false),
    ClassificationItem("nonliving_umbrella", "Umbrella", "☂️", false)
)

/**
 * "Lab Sort" second theme (Science, Physical vs Chemical Change) for older grades --
 * CBSE Class 7/10 "Physical and Chemical Changes" chapter: everyday examples where a
 * physical change alters form/shape without a new substance, versus a chemical change
 * that produces a genuinely new substance.
 */
val physicalChemicalChangePool: List<ClassificationItem> = listOf(
    ClassificationItem("phys_ice_melting", "Ice melting", "🧊", true),
    ClassificationItem("phys_paper_tearing", "Tearing paper", "📄", true),
    ClassificationItem("phys_water_boiling", "Water boiling to steam", "💨", true),
    ClassificationItem("phys_sugar_dissolving", "Sugar dissolving in water", "🥤", true),
    ClassificationItem("phys_stretching_rubber", "Stretching a rubber band", "🎗️", true),
    ClassificationItem("phys_folding_paper", "Folding paper", "📃", true),
    ClassificationItem("phys_breaking_glass", "Breaking a glass", "🥛", true),
    ClassificationItem("phys_bending_wire", "Bending a wire", "🔧", true),
    ClassificationItem("phys_freezing_juice", "Freezing juice into ice pops", "🍧", true),
    ClassificationItem("phys_grinding_chalk", "Grinding chalk to powder", "⚪", true),
    ClassificationItem("chem_iron_rusting", "Iron rusting", "🔩", false),
    ClassificationItem("chem_wood_burning", "Burning wood", "🔥", false),
    ClassificationItem("chem_milk_curdling", "Milk turning sour (curdling)", "🥛", false),
    ClassificationItem("chem_cooking_egg", "Cooking an egg", "🍳", false),
    ClassificationItem("chem_digesting_food", "Digesting food", "🍽️", false),
    ClassificationItem("chem_baking_cake", "Baking a cake", "🎂", false),
    ClassificationItem("chem_photosynthesis", "Photosynthesis in leaves", "🍃", false),
    ClassificationItem("chem_fireworks", "Fireworks exploding", "🎆", false),
    ClassificationItem("chem_battery_reaction", "A battery producing current", "🔋", false),
    ClassificationItem("chem_baking_soda_vinegar", "Baking soda + vinegar fizzing", "🧪", false)
)
