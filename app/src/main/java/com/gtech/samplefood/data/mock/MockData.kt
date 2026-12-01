package com.gtech.samplefood.data.mock

import com.gtech.samplefood.R
import com.gtech.samplefood.config.BrandConfig
import com.gtech.samplefood.domain.model.AddOn
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.model.Banner
import com.gtech.samplefood.domain.model.Category
import com.gtech.samplefood.domain.model.Coupon
import com.gtech.samplefood.domain.model.Customer
import com.gtech.samplefood.domain.model.FoodItem
import com.gtech.samplefood.domain.model.FoodTag
import com.gtech.samplefood.domain.model.FoodTag.BESTSELLER
import com.gtech.samplefood.domain.model.FoodTag.CUSTOMER_FAVOURITE
import com.gtech.samplefood.domain.model.FoodTag.POPULAR
import com.gtech.samplefood.domain.model.FoodTag.RECOMMENDED
import com.gtech.samplefood.domain.model.FoodTag.TODAYS_SPECIAL
import com.gtech.samplefood.domain.model.FoodType.NON_VEG
import com.gtech.samplefood.domain.model.FoodType.VEG
import com.gtech.samplefood.domain.model.NotificationType
import com.gtech.samplefood.domain.model.Restaurant
import com.gtech.samplefood.domain.model.SpiceLevel
import com.gtech.samplefood.domain.model.SpiceLevel.HOT
import com.gtech.samplefood.domain.model.SpiceLevel.MEDIUM
import com.gtech.samplefood.domain.model.SpiceLevel.MILD
import com.gtech.samplefood.domain.model.Variant

/**
 * The single source of fictional demo content for the whole app.
 * Every dish, price, customer, coupon and order here is fictional sample data created by G-TECH.
 * Restaurant identity (name, contact, colours) comes from [BrandConfig].
 */
object MockData {

    const val DEMO_LABEL = BrandConfig.DEMO_LABEL
    const val DEMO_DISCLAIMER = BrandConfig.DEMO_DISCLAIMER

    val restaurant = Restaurant(
        name = BrandConfig.APP_NAME,
        tagline = BrandConfig.TAGLINE,
        address = BrandConfig.ADDRESS,
        phone = BrandConfig.PHONE,
        whatsapp = BrandConfig.WHATSAPP,
        email = BrandConfig.EMAIL,
        openingTime = BrandConfig.OPENING_TIME,
        closingTime = BrandConfig.CLOSING_TIME,
        rating = 4.6,
        ratingCount = 2480,
        deliveryEstimate = "30–40 min",
        pickupEstimate = "15–20 min",
        deliveryAvailable = true,
        pickupAvailable = true,
        minimumOrderValue = 149,
        deliveryFee = 40,
        freeDeliveryAbove = 499,
        taxRatePercent = 5,
        isOpen = true,
    )

    val customer = Customer(
        name = "Aarav Sharma",
        phone = "+91 98765 43210",
        email = "aarav.sharma@example.com",
        memberSince = "March 2026",
    )

    val categories = listOf(
        Category("starters", "Starters", R.drawable.food_paneer_tikka, 1),
        Category("main_course", "Main Course", R.drawable.food_paneer_butter_masala, 2),
        Category("biryani", "Biryani", R.drawable.food_chicken_biryani, 3),
        Category("north_indian", "North Indian", R.drawable.food_chole_bhature, 4),
        Category("south_indian", "South Indian", R.drawable.food_masala_dosa, 5),
        Category("breads", "Breads", R.drawable.food_butter_naan, 6),
        Category("chinese", "Chinese", R.drawable.food_hakka_noodles, 7),
        Category("beverages", "Beverages", R.drawable.food_mango_lassi, 8),
        Category("desserts", "Desserts", R.drawable.food_gulab_jamun, 9),
    )

    // ----- Reusable variant & add-on sets -----
    private fun regularLarge(largeDelta: Int, largeNote: String = "Serves 2") = listOf(
        Variant("regular", "Regular", 0, "Serves 1"),
        Variant("large", "Large", largeDelta, largeNote),
    )
    private fun pieces(base: Int, more: Int, delta: Int) = listOf(
        Variant("p$base", "$base pieces", 0),
        Variant("p$more", "$more pieces", delta),
    )
    private val extraCheese = AddOn("cheese", "Extra cheese", 40)
    private val extraSauce = AddOn("sauce", "Extra sauce", 25)
    private val mintChutney = AddOn("chutney", "Mint chutney", 20)
    private val onionSalad = AddOn("salad", "Onion salad", 30)
    private val raita = AddOn("raita", "Boondi raita", 49)
    private val extraPaneer = AddOn("paneer", "Extra paneer", 70)
    private val extraChicken = AddOn("chicken", "Extra chicken", 90)
    private val extraButter = AddOn("butter", "Extra butter", 20)
    private val boiledEgg = AddOn("egg", "Boiled egg", 25)
    private val iceCream = AddOn("icecream", "Vanilla ice cream", 49)
    private val dryFruits = AddOn("dryfruits", "Dry fruit topping", 35)
    private val extraSambar = AddOn("sambar", "Extra sambar", 30)

    val foods: List<FoodItem> = listOf(
        // STARTERS
        FoodItem(
            "paneer_tikka", "Paneer Tikka",
            "Chunks of cottage cheese marinated in hung curd and spices, char-grilled in the tandoor with peppers and onion.",
            249, "starters", R.drawable.food_paneer_tikka, VEG, 4.7, 812, 20,
            ingredients = listOf("Paneer", "Hung curd", "Bell peppers", "Onion", "Kashmiri chilli", "Kasuri methi"),
            spiceLevel = MEDIUM, portion = "6 pieces", variants = pieces(6, 8, 80),
            addOns = listOf(extraCheese, mintChutney, onionSalad), tags = setOf(POPULAR, BESTSELLER), popularity = 940,
        ),
        FoodItem(
            "veg_spring_roll", "Veg Spring Roll",
            "Crisp golden rolls stuffed with stir-fried cabbage, carrot and spring onion, served with sweet chilli sauce.",
            179, "starters", R.drawable.food_veg_spring_roll, VEG, 4.3, 356, 15,
            ingredients = listOf("Cabbage", "Carrot", "Spring onion", "Soy sauce", "Spring roll sheets"),
            spiceLevel = MILD, portion = "6 pieces", variants = pieces(6, 10, 90),
            addOns = listOf(extraSauce), tags = setOf(), popularity = 410,
        ),
        FoodItem(
            "hara_bhara_kebab", "Hara Bhara Kebab",
            "Pan-seared patties of spinach, green peas and potato, lightly spiced and finished with a cashew crown.",
            199, "starters", R.drawable.food_hara_bhara_kebab, VEG, 4.4, 298, 18,
            ingredients = listOf("Spinach", "Green peas", "Potato", "Cashew", "Green chilli", "Ginger"),
            spiceLevel = MILD, portion = "6 pieces", variants = pieces(6, 9, 80),
            addOns = listOf(mintChutney, onionSalad), tags = setOf(RECOMMENDED), popularity = 380,
        ),
        FoodItem(
            "chicken_tikka", "Chicken Tikka",
            "Boneless chicken thigh marinated overnight in yoghurt, ginger-garlic and house spices, roasted in a clay oven.",
            299, "starters", R.drawable.food_chicken_tikka, NON_VEG, 4.8, 1104, 22,
            ingredients = listOf("Chicken thigh", "Yoghurt", "Ginger-garlic", "Garam masala", "Lemon", "Mustard oil"),
            spiceLevel = HOT, portion = "6 pieces", variants = pieces(6, 8, 90),
            addOns = listOf(mintChutney, onionSalad, extraSauce), tags = setOf(POPULAR, BESTSELLER, CUSTOMER_FAVOURITE), popularity = 1210,
        ),
        // BIRYANI
        FoodItem(
            "veg_dum_biryani", "Veg Dum Biryani",
            "Fragrant basmati layered with seasonal vegetables, saffron and fried onions, slow-cooked on dum.",
            229, "biryani", R.drawable.food_veg_biryani, VEG, 4.4, 402, 25,
            ingredients = listOf("Basmati rice", "Mixed vegetables", "Saffron", "Fried onion", "Mint", "Whole spices"),
            spiceLevel = MEDIUM, portion = "Serves 1", variants = regularLarge(110),
            addOns = listOf(raita, onionSalad), tags = setOf(), popularity = 450,
        ),
        FoodItem(
            "chicken_biryani", "Chicken Biryani",
            "Tender chicken and aged basmati cooked together on dum with saffron milk, mint and caramelised onion.",
            279, "biryani", R.drawable.food_chicken_biryani, NON_VEG, 4.8, 1530, 28,
            ingredients = listOf("Chicken", "Basmati rice", "Saffron", "Yoghurt", "Mint", "Fried onion"),
            spiceLevel = MEDIUM, portion = "Serves 1", variants = regularLarge(130),
            addOns = listOf(raita, boiledEgg, extraChicken), tags = setOf(POPULAR, BESTSELLER, CUSTOMER_FAVOURITE), popularity = 1620,
        ),
        FoodItem(
            "paneer_biryani", "Paneer Biryani",
            "Saffron basmati layered with spiced paneer cubes, roasted cashews and a hint of kewra.",
            249, "biryani", R.drawable.food_paneer_biryani, VEG, 4.5, 388, 25,
            ingredients = listOf("Paneer", "Basmati rice", "Cashew", "Saffron", "Kewra", "Fried onion"),
            spiceLevel = MEDIUM, portion = "Serves 1", variants = regularLarge(120),
            addOns = listOf(raita, extraPaneer), tags = setOf(RECOMMENDED), popularity = 520,
        ),
        FoodItem(
            "house_special_biryani", "Chef's Special Biryani",
            "Our signature biryani with slow-cooked mutton, saffron, rose water and a boiled egg — sealed and baked on dum.",
            349, "biryani", R.drawable.food_house_biryani, NON_VEG, 4.9, 968, 35,
            ingredients = listOf("Mutton", "Basmati rice", "Saffron", "Rose water", "Egg", "House biryani masala"),
            spiceLevel = HOT, portion = "Serves 1", variants = regularLarge(150),
            addOns = listOf(raita, boiledEgg, onionSalad), tags = setOf(TODAYS_SPECIAL, BESTSELLER, POPULAR), popularity = 1340,
        ),
        // MAIN COURSE
        FoodItem(
            "paneer_butter_masala", "Paneer Butter Masala",
            "Soft paneer simmered in a velvety tomato, cashew and butter gravy finished with cream and kasuri methi.",
            269, "main_course", R.drawable.food_paneer_butter_masala, VEG, 4.7, 1180, 20,
            ingredients = listOf("Paneer", "Tomato", "Cashew", "Butter", "Cream", "Kasuri methi"),
            spiceLevel = MILD, portion = "Serves 1–2", variants = regularLarge(100),
            addOns = listOf(extraPaneer, extraButter, extraCheese), tags = setOf(POPULAR, CUSTOMER_FAVOURITE), popularity = 1290,
        ),
        FoodItem(
            "dal_makhani", "Dal Makhani",
            "Black lentils and kidney beans slow-cooked overnight on the tandoor with butter and cream.",
            229, "main_course", R.drawable.food_dal_makhani, VEG, 4.8, 1342, 15,
            ingredients = listOf("Black urad dal", "Rajma", "Butter", "Cream", "Tomato", "Ginger"),
            spiceLevel = MILD, portion = "Serves 1–2", variants = regularLarge(90),
            addOns = listOf(extraButter), tags = setOf(BESTSELLER, CUSTOMER_FAVOURITE), popularity = 1150,
        ),
        FoodItem(
            "shahi_paneer", "Shahi Paneer",
            "Royal-style paneer in a rich, mildly sweet gravy of cashew, cream and aromatic whole spices.",
            279, "main_course", R.drawable.food_shahi_paneer, VEG, 4.5, 512, 20,
            ingredients = listOf("Paneer", "Cashew", "Cream", "Onion", "Cardamom", "Saffron"),
            spiceLevel = MILD, portion = "Serves 1–2", variants = regularLarge(100),
            addOns = listOf(extraPaneer, extraCheese), tags = setOf(RECOMMENDED), popularity = 560,
        ),
        FoodItem(
            "butter_chicken", "Butter Chicken",
            "Tandoori chicken tikka simmered in a buttery tomato makhani gravy — the Delhi classic.",
            329, "main_course", R.drawable.food_butter_chicken, NON_VEG, 4.9, 1876, 22,
            ingredients = listOf("Chicken tikka", "Tomato", "Butter", "Cream", "Fenugreek", "Honey"),
            spiceLevel = MILD, portion = "Serves 1–2", variants = regularLarge(120),
            addOns = listOf(extraChicken, extraButter), tags = setOf(POPULAR, BESTSELLER, CUSTOMER_FAVOURITE), popularity = 1780,
        ),
        FoodItem(
            "kadai_paneer", "Kadai Paneer",
            "Paneer tossed with capsicum and onion in a bold, freshly pounded kadai masala.",
            259, "main_course", R.drawable.food_kadai_paneer, VEG, 4.5, 476, 20,
            ingredients = listOf("Paneer", "Capsicum", "Onion", "Tomato", "Coriander seeds", "Red chilli"),
            spiceLevel = HOT, portion = "Serves 1–2", variants = regularLarge(100),
            addOns = listOf(extraPaneer, extraCheese), tags = setOf(RECOMMENDED), popularity = 610,
        ),
        // NORTH INDIAN
        FoodItem(
            "chole_bhature", "Chole Bhature",
            "Spicy Pindi-style chickpea curry served with two fluffy bhature, pickled onion and green chilli.",
            199, "north_indian", R.drawable.food_chole_bhature, VEG, 4.7, 890, 18,
            ingredients = listOf("Chickpeas", "Refined flour", "Tea leaves", "Anardana", "Onion", "Pickle"),
            spiceLevel = MEDIUM, portion = "2 bhature", variants = listOf(Variant("two", "2 bhature"), Variant("three", "3 bhature", 50)),
            addOns = listOf(onionSalad, extraButter), tags = setOf(TODAYS_SPECIAL, POPULAR), popularity = 870,
        ),
        FoodItem(
            "amritsari_kulcha", "Amritsari Kulcha",
            "Crisp, butter-laden kulcha stuffed with spiced potato and onion, served with chole and tangy chutney.",
            189, "north_indian", R.drawable.food_amritsari_kulcha, VEG, 4.6, 540, 20,
            ingredients = listOf("Refined flour", "Potato", "Onion", "Butter", "Pomegranate seeds", "Chole"),
            spiceLevel = MEDIUM, portion = "2 kulchas", variants = listOf(Variant("one", "1 kulcha", -60), Variant("two", "2 kulchas")),
            addOns = listOf(extraButter, mintChutney), tags = setOf(RECOMMENDED), popularity = 520,
        ),
        FoodItem(
            "rajma_chawal", "Rajma Chawal",
            "Home-style red kidney beans in an onion-tomato gravy with steamed basmati rice.",
            199, "north_indian", R.drawable.food_rajma_chawal, VEG, 4.5, 432, 15,
            ingredients = listOf("Rajma", "Basmati rice", "Onion", "Tomato", "Ghee", "Cumin"),
            spiceLevel = MILD, portion = "Serves 1", variants = regularLarge(80),
            addOns = listOf(raita, onionSalad), tags = setOf(CUSTOMER_FAVOURITE), popularity = 470,
        ),
        // SOUTH INDIAN
        FoodItem(
            "masala_dosa", "Masala Dosa",
            "Golden, paper-thin rice and lentil crêpe filled with spiced potato, served with sambar and coconut chutney.",
            169, "south_indian", R.drawable.food_masala_dosa, VEG, 4.6, 705, 15,
            ingredients = listOf("Rice", "Urad dal", "Potato", "Mustard seeds", "Curry leaves", "Coconut"),
            spiceLevel = MILD, portion = "1 dosa", variants = listOf(Variant("plain", "Classic"), Variant("butter", "Butter masala", 30)),
            addOns = listOf(extraSambar, extraCheese), tags = setOf(POPULAR), popularity = 760,
        ),
        FoodItem(
            "idli_sambar", "Idli Sambar",
            "Steamed, cloud-soft rice cakes with piping hot sambar and fresh coconut chutney.",
            129, "south_indian", R.drawable.food_idli_sambar, VEG, 4.4, 366, 12,
            ingredients = listOf("Rice", "Urad dal", "Toor dal", "Vegetables", "Tamarind", "Coconut"),
            spiceLevel = MILD, portion = "4 idlis", variants = pieces(4, 6, 50),
            addOns = listOf(extraSambar), tags = setOf(RECOMMENDED), popularity = 380,
        ),
        FoodItem(
            "medu_vada", "Medu Vada",
            "Crisp lentil doughnuts with peppercorns and curry leaves, served with sambar and chutney.",
            139, "south_indian", R.drawable.food_medu_vada, VEG, 4.3, 290, 15,
            ingredients = listOf("Urad dal", "Black pepper", "Curry leaves", "Ginger", "Green chilli"),
            spiceLevel = MILD, portion = "3 vadas", variants = pieces(3, 5, 60),
            addOns = listOf(extraSambar), tags = setOf(), popularity = 300,
        ),
        // BREADS
        FoodItem(
            "butter_naan", "Butter Naan",
            "Soft leavened bread baked against the tandoor wall and brushed with butter.",
            55, "breads", R.drawable.food_butter_naan, VEG, 4.6, 1620, 8,
            ingredients = listOf("Refined flour", "Yoghurt", "Butter", "Nigella seeds"),
            portion = "1 piece", addOns = listOf(extraButter), tags = setOf(BESTSELLER), popularity = 1900,
        ),
        FoodItem(
            "garlic_naan", "Garlic Naan",
            "Tandoor-baked naan topped with chopped garlic, fresh coriander and butter.",
            75, "breads", R.drawable.food_garlic_naan, VEG, 4.7, 1240, 8,
            ingredients = listOf("Refined flour", "Garlic", "Coriander", "Butter"),
            portion = "1 piece", addOns = listOf(extraButter, extraCheese), tags = setOf(POPULAR), popularity = 1320,
        ),
        FoodItem(
            "tandoori_roti", "Tandoori Roti",
            "Wholewheat flatbread baked in the clay oven — light, smoky and wholesome.",
            30, "breads", R.drawable.food_tandoori_roti, VEG, 4.4, 980, 6,
            ingredients = listOf("Wholewheat flour", "Salt", "Water"),
            portion = "1 piece", addOns = listOf(extraButter), tags = setOf(), popularity = 1100,
        ),
        FoodItem(
            "laccha_paratha", "Laccha Paratha",
            "Flaky, multi-layered wholewheat paratha crisped in the tandoor with ghee.",
            65, "breads", R.drawable.food_laccha_paratha, VEG, 4.5, 640, 10,
            ingredients = listOf("Wholewheat flour", "Ghee", "Ajwain", "Salt"),
            portion = "1 piece", addOns = listOf(extraButter), tags = setOf(), popularity = 690,
        ),
        // CHINESE
        FoodItem(
            "veg_hakka_noodles", "Veg Hakka Noodles",
            "Wok-tossed noodles with crunchy vegetables, soy and a touch of chilli vinegar.",
            199, "chinese", R.drawable.food_hakka_noodles, VEG, 4.4, 620, 15,
            ingredients = listOf("Noodles", "Cabbage", "Carrot", "Capsicum", "Soy sauce", "Spring onion"),
            spiceLevel = MEDIUM, portion = "Serves 1", variants = regularLarge(80),
            addOns = listOf(extraSauce, boiledEgg), tags = setOf(POPULAR), popularity = 700,
        ),
        FoodItem(
            "veg_fried_rice", "Veg Fried Rice",
            "Fluffy wok-fried rice with diced vegetables, spring onion and light soy.",
            189, "chinese", R.drawable.food_veg_fried_rice, VEG, 4.3, 410, 15,
            ingredients = listOf("Rice", "Beans", "Carrot", "Spring onion", "Soy sauce", "Garlic"),
            spiceLevel = MILD, portion = "Serves 1", variants = regularLarge(70),
            addOns = listOf(extraSauce), tags = setOf(), popularity = 430,
        ),
        FoodItem(
            "chilli_paneer", "Chilli Paneer",
            "Crispy paneer tossed with peppers and onion in a glossy, spicy Indo-Chinese chilli sauce.",
            249, "chinese", R.drawable.food_chilli_paneer, VEG, 4.6, 860, 18,
            ingredients = listOf("Paneer", "Capsicum", "Onion", "Green chilli", "Soy sauce", "Garlic"),
            spiceLevel = HOT, portion = "Serves 1–2", variants = listOf(Variant("dry", "Dry"), Variant("gravy", "Gravy", 20)),
            addOns = listOf(extraPaneer, extraSauce), tags = setOf(TODAYS_SPECIAL, CUSTOMER_FAVOURITE), popularity = 910,
        ),
        FoodItem(
            "chicken_fried_rice", "Chicken Fried Rice",
            "Smoky wok-fried rice with shredded chicken, egg and spring onion.",
            249, "chinese", R.drawable.food_chicken_fried_rice, NON_VEG, 4.5, 530, 18,
            ingredients = listOf("Rice", "Chicken", "Egg", "Spring onion", "Soy sauce", "White pepper"),
            spiceLevel = MEDIUM, portion = "Serves 1", variants = regularLarge(90),
            addOns = listOf(extraChicken, boiledEgg), tags = setOf(RECOMMENDED), popularity = 580,
        ),
        // BEVERAGES
        FoodItem(
            "mango_lassi", "Mango Lassi",
            "Thick chilled yoghurt blended with Alphonso mango pulp and a pinch of cardamom.",
            99, "beverages", R.drawable.food_mango_lassi, VEG, 4.8, 940, 5,
            ingredients = listOf("Yoghurt", "Mango pulp", "Sugar", "Cardamom"),
            portion = "300 ml", variants = regularLarge(40, "450 ml"),
            addOns = listOf(dryFruits), tags = setOf(BESTSELLER, CUSTOMER_FAVOURITE), popularity = 990,
        ),
        FoodItem(
            "sweet_lassi", "Sweet Lassi",
            "Classic Punjabi lassi, churned thick and topped with malai.",
            79, "beverages", R.drawable.food_sweet_lassi, VEG, 4.5, 512, 5,
            ingredients = listOf("Yoghurt", "Sugar", "Malai", "Rose water"),
            portion = "300 ml", variants = regularLarge(30, "450 ml"),
            addOns = listOf(dryFruits), tags = setOf(), popularity = 520,
        ),
        FoodItem(
            "cold_coffee", "Cold Coffee",
            "Creamy blended iced coffee with a hint of chocolate.",
            129, "beverages", R.drawable.food_cold_coffee, VEG, 4.5, 610, 5,
            ingredients = listOf("Coffee", "Milk", "Sugar", "Ice", "Cocoa"),
            portion = "350 ml", variants = regularLarge(40, "500 ml"),
            addOns = listOf(iceCream), tags = setOf(RECOMMENDED), popularity = 640,
        ),
        FoodItem(
            "fresh_lime_soda", "Fresh Lime Soda",
            "Freshly squeezed lime with chilled soda — sweet, salted or mixed.",
            79, "beverages", R.drawable.food_lime_soda, VEG, 4.3, 330, 4,
            ingredients = listOf("Lime", "Soda", "Sugar", "Black salt", "Mint"),
            portion = "350 ml",
            variants = listOf(Variant("sweet", "Sweet"), Variant("salted", "Salted"), Variant("mixed", "Sweet & salted")),
            tags = setOf(), popularity = 360,
        ),
        // DESSERTS
        FoodItem(
            "gulab_jamun", "Gulab Jamun",
            "Warm, melt-in-the-mouth khoya dumplings soaked in rose and cardamom syrup.",
            89, "desserts", R.drawable.food_gulab_jamun, VEG, 4.8, 870, 5,
            ingredients = listOf("Khoya", "Sugar syrup", "Cardamom", "Rose water", "Pistachio"),
            portion = "2 pieces", variants = pieces(2, 4, 70),
            addOns = listOf(iceCream), tags = setOf(BESTSELLER, POPULAR), popularity = 880,
        ),
        FoodItem(
            "rasmalai", "Rasmalai",
            "Soft chenna discs soaked in chilled saffron milk with pistachio and almond.",
            119, "desserts", R.drawable.food_rasmalai, VEG, 4.7, 540, 5,
            ingredients = listOf("Chenna", "Milk", "Saffron", "Pistachio", "Almond", "Cardamom"),
            portion = "2 pieces", variants = pieces(2, 4, 100),
            addOns = listOf(dryFruits), tags = setOf(CUSTOMER_FAVOURITE), popularity = 600,
        ),
        FoodItem(
            "brownie", "Chocolate Brownie",
            "Fudgy dark chocolate brownie, served warm. Add a scoop of ice cream for the full sizzler feel.",
            149, "desserts", R.drawable.food_brownie, VEG, 4.6, 420, 8,
            ingredients = listOf("Dark chocolate", "Butter", "Flour", "Sugar", "Walnuts"),
            portion = "1 piece", addOns = listOf(iceCream), tags = setOf(RECOMMENDED), popularity = 470, isAvailable = false,
        ),
    )

    val banners = listOf(
        Banner("welcome", "WELCOME OFFER", "20% off your first order", "Use code WELCOME20 on orders above ₹299", "WELCOME20", R.drawable.hero_thali),
        Banner("biryani", "TODAY'S SPECIAL", "Chef's Special Biryani", "Slow-cooked on dum. Our chef's signature.", null, R.drawable.food_house_biryani, "biryani"),
        Banner("weekend", "WEEKEND DEAL", "Weekend feast, 10% off", "Use WEEKEND10 on orders above ₹399", "WEEKEND10", R.drawable.hero_spread),
        Banner("tandoor", "FRESH FROM THE TANDOOR", "Breads baked to order", "Butter naan, garlic naan and more", null, R.drawable.hero_tandoor, "breads"),
    )

    val coupons = listOf(
        Coupon("WELCOME20", "Welcome offer", "20% off up to ₹150 on orders above ₹299", 20, 150, 299, "31 Dec 2026", true),
        Coupon("WEEKEND10", "Weekend special", "10% off up to ₹100 on orders above ₹399", 10, 100, 399, "31 Dec 2026", true),
        Coupon("FIRSTORDER", "First order treat", "15% off up to ₹120 on orders above ₹249", 15, 120, 249, "31 Dec 2026", true),
        Coupon("FESTIVE50", "Festive offer", "Flat 50% off — offer ended", 50, 200, 499, "31 Oct 2026", false),
    )

    val seedAddresses = listOf(
        Address(
            label = "Home", recipientName = customer.name, phone = customer.phone,
            line1 = "Flat 402, Lotus Residency", line2 = "12 Lotus Lane, Sector 21",
            landmark = "Near Demo Park", city = "Demo City", pincode = "110021", isDefault = true,
        ),
        Address(
            label = "Work", recipientName = customer.name, phone = customer.phone,
            line1 = "4th Floor, Orbit Business Hub", line2 = "Tech Avenue, Phase 2",
            landmark = "Opposite City Metro Station", city = "Demo City", pincode = "110045",
        ),
    )

    data class SeedNotification(val title: String, val body: String, val type: NotificationType, val hoursAgo: Int, val read: Boolean)

    val seedNotifications = listOf(
        SeedNotification("Get 10% off your next order", "Use code WEEKEND10 on orders above ₹399. Valid this weekend only.", NotificationType.OFFER, 2, false),
        SeedNotification("Special weekend offer available", "Our weekend feast is here — try the Chef's Special Biryani.", NotificationType.OFFER, 20, false),
        SeedNotification("Your food is being prepared", "Order ${BrandConfig.ORDER_ID_PREFIX}-2026-1006 is being cooked fresh by our chefs.", NotificationType.ORDER, 26, true),
        SeedNotification("Your order has been accepted", "The restaurant accepted order ${BrandConfig.ORDER_ID_PREFIX}-2026-1006.", NotificationType.ORDER, 27, true),
        SeedNotification("Welcome to ${BrandConfig.APP_NAME}!", "Thanks for joining. Enjoy 20% off your first order with WELCOME20.", NotificationType.WELCOME, 72, true),
    )

    val searchSuggestions = listOf("Biryani", "Paneer", "Butter Chicken", "Naan", "Lassi", "Dosa")

    fun tagged(tag: FoodTag) = foods.filter { tag in it.tags }
    fun spiceDefault(food: FoodItem): SpiceLevel? = food.spiceLevel
}
