package com.snapbite.app.data

/**
 * Curated offline food catalog with Indian and everyday global staples.
 * All nutrition values are realistic estimates per default serving unit so
 * users can log manually with thumbnails and live portion scaling.
 */
object FoodDatabase {

    val items: List<FoodCatalogItem> = listOf(
        // ── South Indian ────────────────────────────────────────────────
        FoodCatalogItem(
            id = "idli", name = "Steamed Idli", emoji = "⚪",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "idli", unitPlural = "idlis", gramsPerUnit = 45,
            caloriesPerUnit = 58, proteinPerUnit = 2.0, carbsPerUnit = 11.6, fatPerUnit = 0.4,
            fiberPerUnit = 0.8, sugarPerUnit = 0.2, sodiumMgPerUnit = 110,
            healthTag = "Light & Fresh", tip = "Steamed & gentle on the stomach. Pair with sambar for extra protein!",
            keywords = listOf("rice cake", "breakfast", "south")
        ),
        FoodCatalogItem(
            id = "plain_dosa", name = "Plain Dosa", emoji = "🥞",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "dosa", unitPlural = "dosas", gramsPerUnit = 100,
            caloriesPerUnit = 168, proteinPerUnit = 4.0, carbsPerUnit = 28.0, fatPerUnit = 4.2,
            fiberPerUnit = 1.4, sugarPerUnit = 0.5, sodiumMgPerUnit = 240,
            healthTag = "Balanced", tip = "Crisp fermented batter — keep oil light to stay leaner."
        ),
        FoodCatalogItem(
            id = "masala_dosa", name = "Masala Dosa", emoji = "🌯",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "dosa", unitPlural = "dosas", gramsPerUnit = 180,
            caloriesPerUnit = 320, proteinPerUnit = 6.5, carbsPerUnit = 48.0, fatPerUnit = 11.0,
            fiberPerUnit = 3.5, sugarPerUnit = 1.5, sodiumMgPerUnit = 460,
            healthTag = "Carb-Rich", tip = "Potato filling makes it hearty — great before a busy day.",
            keywords = listOf("potato", "breakfast")
        ),
        FoodCatalogItem(
            id = "sambar", name = "Vegetable Sambar", emoji = "🍲",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 150,
            caloriesPerUnit = 95, proteinPerUnit = 4.5, carbsPerUnit = 14.0, fatPerUnit = 2.2,
            fiberPerUnit = 4.0, sugarPerUnit = 2.1, sodiumMgPerUnit = 390,
            healthTag = "High Fiber", tip = "Packed with lentils & veggies — great volume for very few calories."
        ),
        FoodCatalogItem(
            id = "coconut_chutney", name = "Coconut Chutney", emoji = "🥥",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "tbsp", unitPlural = "tbsp", gramsPerUnit = 18,
            caloriesPerUnit = 36, proteinPerUnit = 0.5, carbsPerUnit = 1.5, fatPerUnit = 3.1,
            fiberPerUnit = 0.8, sugarPerUnit = 0.4, sodiumMgPerUnit = 85,
            healthTag = "Healthy Fats", tip = "Flavorful in small spoons — watch portions if trimming calories."
        ),
        FoodCatalogItem(
            id = "medu_vada", name = "Medu Vada", emoji = "🍩",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "vada", unitPlural = "vadas", gramsPerUnit = 65,
            caloriesPerUnit = 175, proteinPerUnit = 4.6, carbsPerUnit = 19.0, fatPerUnit = 9.0,
            fiberPerUnit = 2.0, sugarPerUnit = 0.3, sodiumMgPerUnit = 220,
            healthTag = "Treat", tip = "Enjoy occasionally with extra sambar to balance the fried crisp."
        ),
        FoodCatalogItem(
            id = "upma", name = "Rava Upma", emoji = "🥣",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 180,
            caloriesPerUnit = 210, proteinPerUnit = 5.4, carbsPerUnit = 32.0, fatPerUnit = 6.5,
            fiberPerUnit = 2.5, sugarPerUnit = 1.2, sodiumMgPerUnit = 340,
            healthTag = "Balanced", tip = "Add peas, peanuts, or roasted chana for extra crunch & protein.",
            keywords = listOf("suji", "semolina", "breakfast")
        ),
        FoodCatalogItem(
            id = "pongal", name = "Ven Pongal", emoji = "🍚",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 200,
            caloriesPerUnit = 285, proteinPerUnit = 8.2, carbsPerUnit = 38.0, fatPerUnit = 11.0,
            fiberPerUnit = 3.0, sugarPerUnit = 0.5, sodiumMgPerUnit = 320,
            healthTag = "Comfort", tip = "Warm rice & moong dal combo — great recovery fuel on active days."
        ),
        FoodCatalogItem(
            id = "uttapam", name = "Onion Tomato Uttapam", emoji = "🫓",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "uttapam", unitPlural = "uttapams", gramsPerUnit = 140,
            caloriesPerUnit = 195, proteinPerUnit = 5.2, carbsPerUnit = 33.0, fatPerUnit = 4.6,
            fiberPerUnit = 2.4, sugarPerUnit = 2.0, sodiumMgPerUnit = 280,
            healthTag = "Balanced", tip = "Loaded with fresh onions & tomatoes — satisfying and filling."
        ),
        FoodCatalogItem(
            id = "curd_rice", name = "Curd Rice", emoji = "🥛",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 200,
            caloriesPerUnit = 240, proteinPerUnit = 6.5, carbsPerUnit = 38.0, fatPerUnit = 6.8,
            fiberPerUnit = 0.9, sugarPerUnit = 3.8, sodiumMgPerUnit = 290,
            healthTag = "Cooling", tip = "Great gut-friendly probiotics for hot afternoons."
        ),
        FoodCatalogItem(
            id = "ragi_dosa", name = "Ragi Dosa", emoji = "🌾",
            category = FoodCategory.SOUTH_INDIAN, dietType = DietType.VEG,
            unitName = "dosa", unitPlural = "dosas", gramsPerUnit = 100,
            caloriesPerUnit = 145, proteinPerUnit = 4.4, carbsPerUnit = 24.5, fatPerUnit = 3.2,
            fiberPerUnit = 3.4, sugarPerUnit = 0.3, sodiumMgPerUnit = 210,
            healthTag = "High Fiber", tip = "Calcium- & fiber-rich millet swap that keeps energy steady."
        ),

        // ── North Indian ────────────────────────────────────────────────
        FoodCatalogItem(
            id = "roti", name = "Whole Wheat Roti", emoji = "🫓",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "roti", unitPlural = "rotis", gramsPerUnit = 40,
            caloriesPerUnit = 105, proteinPerUnit = 3.4, carbsPerUnit = 19.5, fatPerUnit = 1.0,
            fiberPerUnit = 2.6, sugarPerUnit = 0.2, sodiumMgPerUnit = 90,
            healthTag = "Everyday Staple", tip = "Skip extra ghee on top to save ~45 kcal per roti.",
            keywords = listOf("chapati", "phulka", "wheat")
        ),
        FoodCatalogItem(
            id = "paratha_aloo", name = "Aloo Paratha", emoji = "🧈",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "paratha", unitPlural = "parathas", gramsPerUnit = 120,
            caloriesPerUnit = 290, proteinPerUnit = 6.2, carbsPerUnit = 41.0, fatPerUnit = 11.2,
            fiberPerUnit = 3.4, sugarPerUnit = 0.8, sodiumMgPerUnit = 370,
            healthTag = "Hearty", tip = "Pair with plain curd instead of butter for a balanced plate."
        ),
        FoodCatalogItem(
            id = "dal_tadka", name = "Yellow Dal Tadka", emoji = "🍛",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 150,
            caloriesPerUnit = 158, proteinPerUnit = 8.6, carbsPerUnit = 20.3, fatPerUnit = 4.6,
            fiberPerUnit = 4.9, sugarPerUnit = 1.1, sodiumMgPerUnit = 350,
            healthTag = "High Fiber", tip = "Classic everyday protein & fiber base for lunch or dinner.",
            keywords = listOf("lentils", "toor", "moong", "tadka")
        ),
        FoodCatalogItem(
            id = "rajma", name = "Rajma Masala", emoji = "🫘",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 160,
            caloriesPerUnit = 195, proteinPerUnit = 9.5, carbsPerUnit = 27.5, fatPerUnit = 5.0,
            fiberPerUnit = 6.2, sugarPerUnit = 2.0, sodiumMgPerUnit = 410,
            healthTag = "High Fiber", tip = "Kidney beans keep you full for hours — awesome with modest rice."
        ),
        FoodCatalogItem(
            id = "chole", name = "Chole Masala", emoji = "🥘",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 160,
            caloriesPerUnit = 215, proteinPerUnit = 8.8, carbsPerUnit = 29.0, fatPerUnit = 7.0,
            fiberPerUnit = 6.0, sugarPerUnit = 2.5, sodiumMgPerUnit = 440,
            healthTag = "High Fiber", tip = "Chickpeas deliver steady energy and solid plant protein.",
            keywords = listOf("chickpea", "chana")
        ),
        FoodCatalogItem(
            id = "paneer_bhurji", name = "Paneer Bhurji", emoji = "🧀",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 130,
            caloriesPerUnit = 245, proteinPerUnit = 16.5, carbsPerUnit = 5.8, fatPerUnit = 17.5,
            fiberPerUnit = 1.2, sugarPerUnit = 2.4, sodiumMgPerUnit = 310,
            healthTag = "High Protein", tip = "Use low-fat paneer if you want the same protein with fewer calories."
        ),
        FoodCatalogItem(
            id = "paneer_tikka", name = "Grilled Paneer Tikka", emoji = "🍢",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "piece", unitPlural = "pieces", gramsPerUnit = 30,
            caloriesPerUnit = 62, proteinPerUnit = 4.8, carbsPerUnit = 1.2, fatPerUnit = 4.2,
            fiberPerUnit = 0.2, sugarPerUnit = 0.4, sodiumMgPerUnit = 115,
            healthTag = "High Protein", tip = "Char-grilled goodness — easy protein starter or wrap filling."
        ),
        FoodCatalogItem(
            id = "palak_paneer", name = "Palak Paneer", emoji = "🥬",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 160,
            caloriesPerUnit = 235, proteinPerUnit = 12.2, carbsPerUnit = 8.4, fatPerUnit = 17.0,
            fiberPerUnit = 2.8, sugarPerUnit = 1.8, sodiumMgPerUnit = 380,
            healthTag = "Iron + Protein", tip = "Spinach adds iron, calcium & fiber alongside creamy paneer."
        ),
        FoodCatalogItem(
            id = "poha", name = "Kanda Poha", emoji = "🍋",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 180,
            caloriesPerUnit = 230, proteinPerUnit = 5.2, carbsPerUnit = 38.0, fatPerUnit = 6.2,
            fiberPerUnit = 2.8, sugarPerUnit = 2.2, sodiumMgPerUnit = 310,
            healthTag = "Light & Fresh", tip = "Light flattened rice — squeeze lemon & add sprouts for protein."
        ),
        FoodCatalogItem(
            id = "besan_chilla", name = "Besan Chilla", emoji = "🥞",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "chilla", unitPlural = "chillas", gramsPerUnit = 90,
            caloriesPerUnit = 148, proteinPerUnit = 7.4, carbsPerUnit = 18.5, fatPerUnit = 4.8,
            fiberPerUnit = 3.2, sugarPerUnit = 1.6, sodiumMgPerUnit = 210,
            healthTag = "High Protein", tip = "Savory chickpea pancake — one of the best weight-loss breakfasts!",
            keywords = listOf("gram flour", "pancake")
        ),
        FoodCatalogItem(
            id = "veg_biryani", name = "Veg Biryani", emoji = "🍲",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "plate", unitPlural = "plates", gramsPerUnit = 280,
            caloriesPerUnit = 420, proteinPerUnit = 9.5, carbsPerUnit = 64.0, fatPerUnit = 13.8,
            fiberPerUnit = 4.2, sugarPerUnit = 2.0, sodiumMgPerUnit = 560,
            healthTag = "Carb-Rich", tip = "Add plain raita or extra paneer/eggs for a more balanced meal."
        ),
        FoodCatalogItem(
            id = "chicken_biryani", name = "Chicken Biryani", emoji = "🍗",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.NON_VEG,
            unitName = "plate", unitPlural = "plates", gramsPerUnit = 300,
            caloriesPerUnit = 490, proteinPerUnit = 26.0, carbsPerUnit = 58.0, fatPerUnit = 16.5,
            fiberPerUnit = 2.6, sugarPerUnit = 2.0, sodiumMgPerUnit = 620,
            healthTag = "High Protein", tip = "Satisfying one-plate meal — ask for extra chicken pieces & lighter rice."
        ),
        FoodCatalogItem(
            id = "butter_chicken", name = "Butter Chicken", emoji = "🍗",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.NON_VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 170,
            caloriesPerUnit = 295, proteinPerUnit = 21.0, carbsPerUnit = 8.5, fatPerUnit = 19.5,
            fiberPerUnit = 1.4, sugarPerUnit = 4.5, sodiumMgPerUnit = 540,
            healthTag = "Rich & Savory", tip = "Great protein! Balance the creamy gravy with 1–2 plain rotis & salad."
        ),
        FoodCatalogItem(
            id = "naan", name = "Tandoori Naan", emoji = "🥖",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "naan", unitPlural = "naans", gramsPerUnit = 90,
            caloriesPerUnit = 260, proteinPerUnit = 8.2, carbsPerUnit = 45.0, fatPerUnit = 5.2,
            fiberPerUnit = 2.0, sugarPerUnit = 2.4, sodiumMgPerUnit = 410,
            healthTag = "Carb-Rich", tip = "Swapping naan for tandoori roti saves ~120 kcal easily."
        ),
        FoodCatalogItem(
            id = "raita", name = "Cucumber Raita", emoji = "🥣",
            category = FoodCategory.NORTH_INDIAN, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 100,
            caloriesPerUnit = 58, proteinPerUnit = 3.2, carbsPerUnit = 4.8, fatPerUnit = 2.8,
            fiberPerUnit = 0.6, sugarPerUnit = 3.6, sodiumMgPerUnit = 120,
            healthTag = "Light & Fresh", tip = "Cooling probiotic side that adds freshness for minimal calories."
        ),

        // ── High Protein ────────────────────────────────────────────────
        FoodCatalogItem(
            id = "boiled_egg", name = "Boiled Egg", emoji = "🥚",
            category = FoodCategory.PROTEIN, dietType = DietType.EGG,
            unitName = "egg", unitPlural = "eggs", gramsPerUnit = 50,
            caloriesPerUnit = 78, proteinPerUnit = 6.3, carbsPerUnit = 0.6, fatPerUnit = 5.3,
            fiberPerUnit = 0.0, sugarPerUnit = 0.6, sodiumMgPerUnit = 62,
            healthTag = "High Protein", tip = "Nature's easiest complete protein — ideal snack or breakfast add-on."
        ),
        FoodCatalogItem(
            id = "egg_white", name = "Boiled Egg White", emoji = "🍳",
            category = FoodCategory.PROTEIN, dietType = DietType.EGG,
            unitName = "white", unitPlural = "whites", gramsPerUnit = 33,
            caloriesPerUnit = 17, proteinPerUnit = 3.6, carbsPerUnit = 0.2, fatPerUnit = 0.1,
            fiberPerUnit = 0.0, sugarPerUnit = 0.2, sodiumMgPerUnit = 55,
            healthTag = "Pure Protein", tip = "Ultra-lean protein booster for cutting phases."
        ),
        FoodCatalogItem(
            id = "omelette", name = "Masala Omelette (2 Eggs)", emoji = "🍳",
            category = FoodCategory.PROTEIN, dietType = DietType.EGG,
            unitName = "omelette", unitPlural = "omelettes", gramsPerUnit = 130,
            caloriesPerUnit = 210, proteinPerUnit = 13.0, carbsPerUnit = 3.5, fatPerUnit = 16.0,
            fiberPerUnit = 0.8, sugarPerUnit = 1.4, sodiumMgPerUnit = 290,
            healthTag = "High Protein", tip = "Toss in spinach, tomatoes & onions for extra volume & vitamins."
        ),
        FoodCatalogItem(
            id = "chicken_breast", name = "Grilled Chicken Breast", emoji = "🍗",
            category = FoodCategory.PROTEIN, dietType = DietType.NON_VEG,
            unitName = "serving", unitPlural = "servings", gramsPerUnit = 100,
            caloriesPerUnit = 165, proteinPerUnit = 31.0, carbsPerUnit = 0.0, fatPerUnit = 3.6,
            fiberPerUnit = 0.0, sugarPerUnit = 0.0, sodiumMgPerUnit = 74,
            healthTag = "Lean Protein", tip = "Highest protein per calorie — staple for fat loss or muscle gain."
        ),
        FoodCatalogItem(
            id = "fish_grilled", name = "Grilled Fish Fillet", emoji = "🐟",
            category = FoodCategory.PROTEIN, dietType = DietType.NON_VEG,
            unitName = "fillet", unitPlural = "fillets", gramsPerUnit = 120,
            caloriesPerUnit = 178, proteinPerUnit = 26.5, carbsPerUnit = 0.0, fatPerUnit = 7.5,
            fiberPerUnit = 0.0, sugarPerUnit = 0.0, sodiumMgPerUnit = 180,
            healthTag = "Omega-3 Protein", tip = "Rich in lean protein and heart-healthy omega-3 fats."
        ),
        FoodCatalogItem(
            id = "paneer_raw", name = "Fresh Paneer (Raw)", emoji = "🧈",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "serving", unitPlural = "servings", gramsPerUnit = 50,
            caloriesPerUnit = 132, proteinPerUnit = 9.0, carbsPerUnit = 1.5, fatPerUnit = 10.0,
            fiberPerUnit = 0.0, sugarPerUnit = 1.2, sodiumMgPerUnit = 22,
            healthTag = "High Protein", tip = "Slow-digesting casein protein — great for dinner or post-workout."
        ),
        FoodCatalogItem(
            id = "soya_chunks", name = "Cooked Soya Chunks", emoji = "🧆",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 100,
            caloriesPerUnit = 172, proteinPerUnit = 26.0, carbsPerUnit = 15.0, fatPerUnit = 0.5,
            fiberPerUnit = 6.0, sugarPerUnit = 1.0, sodiumMgPerUnit = 140,
            healthTag = "Mega Protein", tip = "Top vegetarian protein powerhouse with almost zero fat."
        ),
        FoodCatalogItem(
            id = "whey_protein", name = "Whey Protein Scoop", emoji = "🥤",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "scoop", unitPlural = "scoops", gramsPerUnit = 32,
            caloriesPerUnit = 122, proteinPerUnit = 24.0, carbsPerUnit = 2.8, fatPerUnit = 1.6,
            fiberPerUnit = 0.4, sugarPerUnit = 1.5, sodiumMgPerUnit = 110,
            healthTag = "Pure Protein", tip = "Fastest way to close a protein gap after workouts."
        ),
        FoodCatalogItem(
            id = "greek_yogurt", name = "Plain Greek Yogurt / Hung Curd", emoji = "🥣",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 120,
            caloriesPerUnit = 96, proteinPerUnit = 12.0, carbsPerUnit = 4.5, fatPerUnit = 3.2,
            fiberPerUnit = 0.0, sugarPerUnit = 4.0, sodiumMgPerUnit = 45,
            healthTag = "High Protein", tip = "Creamy snack — top with berries or chia seeds."
        ),
        FoodCatalogItem(
            id = "tofu", name = "Firm Tofu", emoji = "🧊",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "serving", unitPlural = "servings", gramsPerUnit = 100,
            caloriesPerUnit = 94, proteinPerUnit = 10.0, carbsPerUnit = 2.0, fatPerUnit = 5.3,
            fiberPerUnit = 1.0, sugarPerUnit = 0.5, sodiumMgPerUnit = 14,
            healthTag = "Plant Protein", tip = "Lower-calorie swap for paneer in curries & stir-fries."
        ),
        FoodCatalogItem(
            id = "sprouts_salad", name = "Moong Sprouts Chaat", emoji = "🥗",
            category = FoodCategory.PROTEIN, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 150,
            caloriesPerUnit = 135, proteinPerUnit = 9.2, carbsPerUnit = 22.0, fatPerUnit = 1.2,
            fiberPerUnit = 5.4, sugarPerUnit = 2.6, sodiumMgPerUnit = 165,
            healthTag = "Light & Fresh", tip = "Crunchy high-fiber snack with lemon, tomato & cucumber."
        ),

        // ── Everyday Staples ────────────────────────────────────────────
        FoodCatalogItem(
            id = "white_rice", name = "Steamed White Rice", emoji = "🍚",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 150,
            caloriesPerUnit = 195, proteinPerUnit = 4.0, carbsPerUnit = 42.0, fatPerUnit = 0.4,
            fiberPerUnit = 0.6, sugarPerUnit = 0.1, sodiumMgPerUnit = 5,
            healthTag = "Energy Carbs", tip = "Easy to digest — pair with dal, curd, veggies or chicken."
        ),
        FoodCatalogItem(
            id = "brown_rice", name = "Cooked Brown Rice", emoji = "🌾",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 150,
            caloriesPerUnit = 178, proteinPerUnit = 3.9, carbsPerUnit = 37.0, fatPerUnit = 1.4,
            fiberPerUnit = 2.8, sugarPerUnit = 0.3, sodiumMgPerUnit = 8,
            healthTag = "Whole Grain", tip = "Extra fiber slows digestion and keeps hunger quieter."
        ),
        FoodCatalogItem(
            id = "oats", name = "Cooked Oats (in Water/Milk)", emoji = "🥣",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 220,
            caloriesPerUnit = 185, proteinPerUnit = 6.5, carbsPerUnit = 30.0, fatPerUnit = 4.0,
            fiberPerUnit = 4.5, sugarPerUnit = 2.8, sodiumMgPerUnit = 60,
            healthTag = "High Fiber", tip = "Add banana, peanut butter, or whey to customize for lose vs gain!"
        ),
        FoodCatalogItem(
            id = "bread_wheat", name = "Whole Wheat Bread", emoji = "🍞",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "slice", unitPlural = "slices", gramsPerUnit = 32,
            caloriesPerUnit = 82, proteinPerUnit = 3.2, carbsPerUnit = 14.5, fatPerUnit = 1.2,
            fiberPerUnit = 2.0, sugarPerUnit = 1.4, sodiumMgPerUnit = 145,
            healthTag = "Whole Grain", tip = "Great base for eggs, peanut butter, or grilled veggies."
        ),
        FoodCatalogItem(
            id = "peanut_butter", name = "Peanut Butter", emoji = "🥜",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "tbsp", unitPlural = "tbsp", gramsPerUnit = 16,
            caloriesPerUnit = 95, proteinPerUnit = 4.0, carbsPerUnit = 3.2, fatPerUnit = 8.0,
            fiberPerUnit = 1.0, sugarPerUnit = 1.4, sodiumMgPerUnit = 65,
            healthTag = "Healthy Fats", tip = "Calorie-dense hero — awesome for weight gain, measure carefully for loss."
        ),
        FoodCatalogItem(
            id = "curd", name = "Plain Curd (Dahi)", emoji = "🥛",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "katori", unitPlural = "katoris", gramsPerUnit = 100,
            caloriesPerUnit = 62, proteinPerUnit = 3.5, carbsPerUnit = 4.7, fatPerUnit = 3.3,
            fiberPerUnit = 0.0, sugarPerUnit = 4.5, sodiumMgPerUnit = 46,
            healthTag = "Probiotic", tip = "Cooling everyday side that supports digestion and calcium."
        ),
        FoodCatalogItem(
            id = "ghee", name = "Desi Ghee", emoji = "🧈",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "tsp", unitPlural = "tsp", gramsPerUnit = 5,
            caloriesPerUnit = 45, proteinPerUnit = 0.0, carbsPerUnit = 0.0, fatPerUnit = 5.0,
            fiberPerUnit = 0.0, sugarPerUnit = 0.0, sodiumMgPerUnit = 0,
            healthTag = "Cooking Fat", tip = "Great flavor & aroma — tracking teaspoons keeps calorie math accurate!"
        ),
        FoodCatalogItem(
            id = "avocado", name = "Avocado", emoji = "🥑",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "half", unitPlural = "halves", gramsPerUnit = 75,
            caloriesPerUnit = 120, proteinPerUnit = 1.5, carbsPerUnit = 6.4, fatPerUnit = 11.0,
            fiberPerUnit = 5.0, sugarPerUnit = 0.5, sodiumMgPerUnit = 5,
            healthTag = "Healthy Fats", tip = "Creamy monounsaturated fats + fiber to keep cravings away."
        ),
        FoodCatalogItem(
            id = "mixed_salad", name = "Fresh Cucumber Tomato Salad", emoji = "🥗",
            category = FoodCategory.EVERYDAY, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 120,
            caloriesPerUnit = 34, proteinPerUnit = 1.4, carbsPerUnit = 6.5, fatPerUnit = 0.3,
            fiberPerUnit = 2.1, sugarPerUnit = 3.2, sodiumMgPerUnit = 15,
            healthTag = "Low Calorie", tip = "Add a big bowl before meals to naturally feel fuller sooner."
        ),

        // ── Fruits ──────────────────────────────────────────────────────
        FoodCatalogItem(
            id = "banana", name = "Banana", emoji = "🍌",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "banana", unitPlural = "bananas", gramsPerUnit = 118,
            caloriesPerUnit = 105, proteinPerUnit = 1.3, carbsPerUnit = 27.0, fatPerUnit = 0.4,
            fiberPerUnit = 3.1, sugarPerUnit = 14.4, sodiumMgPerUnit = 1,
            healthTag = "Quick Energy", tip = "Best natural pre-workout snack with potassium."
        ),
        FoodCatalogItem(
            id = "apple", name = "Apple", emoji = "🍎",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "apple", unitPlural = "apples", gramsPerUnit = 180,
            caloriesPerUnit = 95, proteinPerUnit = 0.5, carbsPerUnit = 25.0, fatPerUnit = 0.3,
            fiberPerUnit = 4.4, sugarPerUnit = 19.0, sodiumMgPerUnit = 2,
            healthTag = "High Fiber", tip = "Crunchy & filling evening snack for under 100 kcal."
        ),
        FoodCatalogItem(
            id = "mango", name = "Ripe Mango", emoji = "🥭",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "cup", unitPlural = "cups", gramsPerUnit = 165,
            caloriesPerUnit = 99, proteinPerUnit = 1.4, carbsPerUnit = 24.8, fatPerUnit = 0.6,
            fiberPerUnit = 2.6, sugarPerUnit = 22.5, sodiumMgPerUnit = 2,
            healthTag = "Vitamin C", tip = "Sweet seasonal favorite — fits easily in any daily plan!"
        ),
        FoodCatalogItem(
            id = "papaya", name = "Fresh Papaya Cubes", emoji = "🍈",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 150,
            caloriesPerUnit = 64, proteinPerUnit = 0.7, carbsPerUnit = 16.0, fatPerUnit = 0.4,
            fiberPerUnit = 2.6, sugarPerUnit = 11.7, sodiumMgPerUnit = 12,
            healthTag = "Low Calorie", tip = "Great digestive enzymes and very light on calories."
        ),
        FoodCatalogItem(
            id = "guava", name = "Guava (Amrood)", emoji = "🍐",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "guava", unitPlural = "guavas", gramsPerUnit = 100,
            caloriesPerUnit = 68, proteinPerUnit = 2.6, carbsPerUnit = 14.3, fatPerUnit = 1.0,
            fiberPerUnit = 5.4, sugarPerUnit = 8.9, sodiumMgPerUnit = 2,
            healthTag = "High Fiber", tip = "Super low glycemic & packed with Vitamin C + fiber."
        ),
        FoodCatalogItem(
            id = "almonds", name = "Roasted Almonds", emoji = "🌰",
            category = FoodCategory.FRUITS, dietType = DietType.VEG,
            unitName = "handful", unitPlural = "handfuls", gramsPerUnit = 28,
            caloriesPerUnit = 164, proteinPerUnit = 6.0, carbsPerUnit = 6.1, fatPerUnit = 14.2,
            fiberPerUnit = 3.5, sugarPerUnit = 1.2, sodiumMgPerUnit = 1,
            healthTag = "Healthy Fats", tip = "About 23 almonds — brain & heart healthy crunch.",
            keywords = listOf("nuts", "badam", "dry fruit")
        ),

        // ── Snacks & Drinks ─────────────────────────────────────────────
        FoodCatalogItem(
            id = "masala_chai", name = "Masala Chai (Milk + Sugar)", emoji = "☕",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "cup", unitPlural = "cups", gramsPerUnit = 150,
            caloriesPerUnit = 88, proteinPerUnit = 2.4, carbsPerUnit = 12.2, fatPerUnit = 3.2,
            fiberPerUnit = 0.0, sugarPerUnit = 9.0, sodiumMgPerUnit = 35,
            healthTag = "Daily Drink", tip = "Skipping 2 tsp sugar drops ~32 kcal per cup — adds up over a week!",
            keywords = listOf("tea", "chai")
        ),
        FoodCatalogItem(
            id = "black_coffee", name = "Black Coffee (Unsweetened)", emoji = "☕",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "cup", unitPlural = "cups", gramsPerUnit = 200,
            caloriesPerUnit = 5, proteinPerUnit = 0.3, carbsPerUnit = 0.0, fatPerUnit = 0.0,
            fiberPerUnit = 0.0, sugarPerUnit = 0.0, sodiumMgPerUnit = 5,
            healthTag = "Zero Cal", tip = "Great focus boost with almost zero calories."
        ),
        FoodCatalogItem(
            id = "milk_toned", name = "Toned Milk", emoji = "🥛",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "glass", unitPlural = "glasses", gramsPerUnit = 250,
            caloriesPerUnit = 148, proteinPerUnit = 7.8, carbsPerUnit = 12.0, fatPerUnit = 7.5,
            fiberPerUnit = 0.0, sugarPerUnit = 12.0, sodiumMgPerUnit = 105,
            healthTag = "Calcium + Protein", tip = "Solid protein & calcium base for shakes or bedtime."
        ),
        FoodCatalogItem(
            id = "buttermilk", name = "Spiced Buttermilk (Chaas)", emoji = "🥤",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "glass", unitPlural = "glasses", gramsPerUnit = 220,
            caloriesPerUnit = 42, proteinPerUnit = 2.2, carbsPerUnit = 3.8, fatPerUnit = 1.8,
            fiberPerUnit = 0.2, sugarPerUnit = 3.4, sodiumMgPerUnit = 260,
            healthTag = "Low Calorie", tip = "Refreshing probiotic cooler that keeps you hydrated."
        ),
        FoodCatalogItem(
            id = "makhana", name = "Roasted Makhana (Fox Nuts)", emoji = "🍿",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "bowl", unitPlural = "bowls", gramsPerUnit = 30,
            caloriesPerUnit = 108, proteinPerUnit = 2.9, carbsPerUnit = 22.0, fatPerUnit = 0.5,
            fiberPerUnit = 2.2, sugarPerUnit = 0.3, sodiumMgPerUnit = 120,
            healthTag = "Smart Snack", tip = "Crunchy guilt-free movie snack vs chips or namkeen!"
        ),
        FoodCatalogItem(
            id = "samosa", name = "Vegetable Samosa", emoji = "🥟",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "samosa", unitPlural = "samosas", gramsPerUnit = 100,
            caloriesPerUnit = 262, proteinPerUnit = 4.6, carbsPerUnit = 28.0, fatPerUnit = 14.5,
            fiberPerUnit = 2.8, sugarPerUnit = 1.5, sodiumMgPerUnit = 380,
            healthTag = "Treat", tip = "Enjoy mindfully! A 20-min brisk walk balances one nicely."
        ),
        FoodCatalogItem(
            id = "roasted_chana", name = "Roasted Chana", emoji = "🫘",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "handful", unitPlural = "handfuls", gramsPerUnit = 35,
            caloriesPerUnit = 128, proteinPerUnit = 6.8, carbsPerUnit = 20.5, fatPerUnit = 2.0,
            fiberPerUnit = 4.6, sugarPerUnit = 1.8, sodiumMgPerUnit = 40,
            healthTag = "High Protein", tip = "Cheap, portable, crunchy protein & fiber snack anywhere."
        ),
        FoodCatalogItem(
            id = "banana_smoothie", name = "Banana Peanut Smoothie", emoji = "🥤",
            category = FoodCategory.SNACKS_DRINKS, dietType = DietType.VEG,
            unitName = "glass", unitPlural = "glasses", gramsPerUnit = 350,
            caloriesPerUnit = 379, proteinPerUnit = 15.6, carbsPerUnit = 45.3, fatPerUnit = 17.2,
            fiberPerUnit = 4.7, sugarPerUnit = 25.0, sodiumMgPerUnit = 150,
            healthTag = "Energy Boost", tip = "Easy post-workout recovery or clean calorie boost for weight gain."
        )
    )

    fun search(query: String, category: FoodCategory? = null): List<FoodCatalogItem> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val catOk = category == null || item.category == category
            val queryOk = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q) ||
                item.healthTag.lowercase().contains(q) ||
                item.keywords.any { it.lowercase().contains(q) }
            catOk && queryOk
        }
    }

    fun findByNameHint(name: String): FoodCatalogItem? {
        val q = name.trim().lowercase()
        return items.firstOrNull { it.name.lowercase().contains(q) || q.contains(it.name.lowercase()) }
    }
}
