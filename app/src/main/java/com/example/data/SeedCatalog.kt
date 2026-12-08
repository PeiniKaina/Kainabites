package com.example.data

import com.example.R
import com.example.data.model.AvailabilityStatus
import com.example.data.model.BelizeZone
import com.example.data.model.MealItem
import com.example.data.model.MealTag
import com.example.data.model.ServiceProvider
import com.example.data.model.Vendor

object SeedCatalog {
    val zones: List<BelizeZone> = listOf(
        BelizeZone(
            id = "bze_fort_george",
            name = "Fort George, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            postalHint = "BZ-101 • Harbour & Lighthouse Area",
            latitude = 17.4926,
            longitude = -88.1819
        ),
        BelizeZone(
            id = "bze_kings_park",
            name = "King's Park, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            postalHint = "BZ-104 • Marion Jones & Princess Margaret Dr",
            latitude = 17.5082,
            longitude = -88.1912
        ),
        BelizeZone(
            id = "bze_buttonwood",
            name = "Buttonwood Bay, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            postalHint = "BZ-108 • Philip Goldson Hwy",
            latitude = 17.5230,
            longitude = -88.2045
        ),
        BelizeZone(
            id = "punta_gorda_town",
            name = "Punta Gorda Town (PG)",
            townOrCity = "Punta Gorda Town",
            district = "Toledo District",
            postalHint = "BZ-501 • Front St & PG Central Park",
            latitude = 16.0984,
            longitude = -88.8097
        ),
        BelizeZone(
            id = "dangriga_south",
            name = "Dangriga Waterfront",
            townOrCity = "Dangriga Town",
            district = "Stann Creek District",
            postalHint = "BZ-401 • St. Vincent St & Commerce St",
            latitude = 16.9697,
            longitude = -88.2331
        ),
        BelizeZone(
            id = "placencia_village",
            name = "Placencia Peninsula",
            townOrCity = "Placencia",
            district = "Stann Creek District",
            postalHint = "BZ-405 • Placencia Sidewalk",
            latitude = 16.5142,
            longitude = -88.3665
        ),
        BelizeZone(
            id = "belmopan_central",
            name = "Belmopan Market Plaza",
            townOrCity = "Belmopan City",
            district = "Cayo District",
            postalHint = "BZ-201 • Ring Road & Independence Plaza",
            latitude = 17.2510,
            longitude = -88.7590
        ),
        BelizeZone(
            id = "san_ignacio_town",
            name = "San Ignacio & Santa Elena",
            townOrCity = "San Ignacio Town",
            district = "Cayo District",
            postalHint = "BZ-204 • Burns Ave & Macal River",
            latitude = 17.1588,
            longitude = -89.0696
        ),
        BelizeZone(
            id = "san_pedro_town",
            name = "San Pedro Town, Ambergris Caye",
            townOrCity = "San Pedro Town",
            district = "Belize District",
            postalHint = "BZ-301 • Barrier Reef Dr",
            latitude = 17.9159,
            longitude = -87.9659
        ),
        BelizeZone(
            id = "orange_walk_town",
            name = "Orange Walk Town",
            townOrCity = "Orange Walk Town",
            district = "Orange Walk District",
            postalHint = "BZ-601 • Queen Victoria Ave & Central Park",
            latitude = 18.0812,
            longitude = -88.5633
        ),
        BelizeZone(
            id = "corozal_town",
            name = "Corozal Town Bayfront",
            townOrCity = "Corozal Town",
            district = "Corozal District",
            postalHint = "BZ-701 • 1st Ave Bayfront",
            latitude = 18.3937,
            longitude = -88.3885
        )
    )

    val vendors: List<Vendor> = listOf(
        Vendor(
            id = "v_neries",
            name = "Nerie's Creole Kitchen",
            tagline = "Belize City classic rice & beans, stew chicken & fry jacks",
            zoneId = "bze_fort_george",
            zoneName = "Fort George, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.4958,
            longitude = -88.1865,
            rating = 4.9,
            reviewCount = 412,
            baseDeliveryMinutes = 22,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/NeriesBelizeCity"
        ),
        Vendor(
            id = "v_garifuna_hearth",
            name = "Yurumei Garifuna Hearth",
            tagline = "Authentic hudut, sere, cassava & coastal seafood",
            zoneId = "bze_kings_park",
            zoneName = "King's Park, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.5045,
            longitude = -88.1885,
            rating = 4.8,
            reviewCount = 289,
            baseDeliveryMinutes = 28,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/YurumeiHearthBZ"
        ),
        Vendor(
            id = "v_reef_shack",
            name = "Harbour Conch & Garnaches Shack",
            tagline = "Crispy conch fritters, garnaches, ceviche & salbutes",
            zoneId = "bze_fort_george",
            zoneName = "Fort George, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.4898,
            longitude = -88.1835,
            rating = 4.7,
            reviewCount = 340,
            baseDeliveryMinutes = 18,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/HarbourConchBZ"
        ),
        Vendor(
            id = "v_ital_roots",
            name = "Roots & Reef Ital Kitchen",
            tagline = "Plant-based Belizean vegan stews, gluten-free bowls & smoothies",
            zoneId = "bze_kings_park",
            zoneName = "King's Park, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.5110,
            longitude = -88.1950,
            rating = 4.9,
            reviewCount = 198,
            baseDeliveryMinutes = 24,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = false
        ),
        Vendor(
            id = "v_cayo_tamale",
            name = "Mestizo Masa & Tamales",
            tagline = "Steaming chicken tamales, escabeche, relleno negro & panades",
            zoneId = "bze_buttonwood",
            zoneName = "Buttonwood Bay, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.5190,
            longitude = -88.2010,
            rating = 4.6,
            reviewCount = 224,
            baseDeliveryMinutes = 30,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true
        ),
        Vendor(
            id = "v_dragon_belize",
            name = "Jade Dragon Belizean-Chinese",
            tagline = "Wok-seared Belizean fried chicken, chop suey & spicy chili wontons",
            zoneId = "bze_buttonwood",
            zoneName = "Buttonwood Bay, Belize City",
            townOrCity = "Belize City",
            district = "Belize District",
            latitude = 17.5260,
            longitude = -88.2080,
            rating = 4.7,
            reviewCount = 510,
            baseDeliveryMinutes = 26,
            supportsDelivery = true,
            supportsPickup = false,
            isGraceKennedyPartner = true
        ),
        Vendor(
            id = "v_pg_walagante",
            name = "Walagante Bay Kitchen PG",
            tagline = "Punta Gorda waterfront Garifuna hudut, bundiga & fresh Toledo snapper",
            zoneId = "punta_gorda_town",
            zoneName = "Punta Gorda Town (PG)",
            townOrCity = "Punta Gorda Town",
            district = "Toledo District",
            latitude = 16.0998,
            longitude = -88.8075,
            rating = 4.9,
            reviewCount = 215,
            baseDeliveryMinutes = 18,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/WalaganteKitchenPG"
        ),
        Vendor(
            id = "v_pg_toledo_spice",
            name = "PG Maya Cacao & Creole Grill",
            tagline = "Toledo roasted chicken, organic cacao sauce, fry jacks & spicy habanero plates",
            zoneId = "punta_gorda_town",
            zoneName = "Punta Gorda Town (PG)",
            townOrCity = "Punta Gorda Town",
            district = "Toledo District",
            latitude = 16.0962,
            longitude = -88.8124,
            rating = 4.8,
            reviewCount = 174,
            baseDeliveryMinutes = 20,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/PGToledoGrill"
        ),
        Vendor(
            id = "v_dangriga_gulisi",
            name = "Gulisi Garifuna Hearth & Bakery",
            tagline = "Dangriga's finest bundiga, ereba cassava & spiced sea bass",
            zoneId = "dangriga_south",
            zoneName = "Dangriga Waterfront",
            townOrCity = "Dangriga Town",
            district = "Stann Creek District",
            latitude = 16.9712,
            longitude = -88.2314,
            rating = 4.9,
            reviewCount = 264,
            baseDeliveryMinutes = 20,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/GulisiDangriga"
        ),
        Vendor(
            id = "v_belmopan_grill",
            name = "Capital Courtyard Grill",
            tagline = "Quick Belmopan lunches, tacos & fresh mango desserts",
            zoneId = "belmopan_central",
            zoneName = "Belmopan Market Plaza",
            townOrCity = "Belmopan City",
            district = "Cayo District",
            latitude = 17.2535,
            longitude = -88.7610,
            rating = 4.8,
            reviewCount = 165,
            baseDeliveryMinutes = 20,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true
        ),
        Vendor(
            id = "v_san_ignacio_burns",
            name = "Burns Ave Maya Courtyard",
            tagline = "San Ignacio chaya empanadas, relleno negro & highland coffee",
            zoneId = "san_ignacio_town",
            zoneName = "San Ignacio & Santa Elena",
            townOrCity = "San Ignacio Town",
            district = "Cayo District",
            latitude = 17.1599,
            longitude = -89.0680,
            rating = 4.8,
            reviewCount = 209,
            baseDeliveryMinutes = 22,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true
        ),
        Vendor(
            id = "v_san_pedro_palapa",
            name = "Ambergris Palapa Kitchen",
            tagline = "Island lobster tacos, coconut snapper & lime ceviche",
            zoneId = "san_pedro_town",
            zoneName = "San Pedro Town",
            townOrCity = "San Pedro Town",
            district = "Belize District",
            latitude = 17.9175,
            longitude = -87.9642,
            rating = 4.9,
            reviewCount = 430,
            baseDeliveryMinutes = 22,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true
        ),
        Vendor(
            id = "v_orange_walk_tacos",
            name = "Sugar City Morning Tacos",
            tagline = "Famous Orange Walk style pibil & shredded chicken tacos + crispy salbutes",
            zoneId = "orange_walk_town",
            zoneName = "Orange Walk Town",
            townOrCity = "Orange Walk Town",
            district = "Orange Walk District",
            latitude = 18.0824,
            longitude = -88.5620,
            rating = 4.9,
            reviewCount = 385,
            baseDeliveryMinutes = 15,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = true,
            socialPromoHandle = "fb.com/SugarCityTacosOW"
        ),
        Vendor(
            id = "v_corozal_bay",
            name = "Corozal Bayfront Ceviche & Grill",
            tagline = "Northern bay snapper, lime escabeche & Mestizo panades",
            zoneId = "corozal_town",
            zoneName = "Corozal Town Bayfront",
            townOrCity = "Corozal Town",
            district = "Corozal District",
            latitude = 18.3950,
            longitude = -88.3872,
            rating = 4.7,
            reviewCount = 152,
            baseDeliveryMinutes = 19,
            supportsDelivery = true,
            supportsPickup = true,
            isGraceKennedyPartner = false
        )
    )

    val meals: List<MealItem> = listOf(
        MealItem(
            id = "m_hudut",
            vendorId = "v_garifuna_hearth",
            title = "Traditional Garifuna Hudut",
            description = "Snapper simmered in rich Grace coconut milk with okra, habanero warmth, and velvety mashed green & ripe plantain.",
            priceBzd = 24.0,
            prepMinutes = 22,
            tags = listOf(
                MealTag.GARIFUNA, MealTag.BELIZEAN_LOCAL, MealTag.SEAFOOD,
                MealTag.PESCATARIAN, MealTag.GLUTEN_FREE, MealTag.SAVORY,
                MealTag.LUNCH, MealTag.DINNER
            ),
            localAliases = listOf("hudut", "fish stew", "plantain", "serre", "garifuna", "pescado con coco", "seafood"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Cooked with Grace Coconut Milk",
            imageRes = R.drawable.img_dish_hudut_1796681654022,
            popularityScore = 98
        ),
        MealItem(
            id = "m_pg_hudut_sere",
            vendorId = "v_pg_walagante",
            title = "Punta Gorda Seaside Hudut & Cassava Ereba",
            description = "Fresh Toledo Bay yellowtail snapper cooked in spiced coconut sere broth, paired with mashed plantain & toasted ereba.",
            priceBzd = 22.0,
            prepMinutes = 20,
            tags = listOf(
                MealTag.GARIFUNA, MealTag.BELIZEAN_LOCAL, MealTag.SEAFOOD,
                MealTag.PESCATARIAN, MealTag.GLUTEN_FREE, MealTag.SAVORY,
                MealTag.LUNCH, MealTag.DINNER
            ),
            localAliases = listOf("punta gorda", "pg", "toledo", "hudut", "sere", "ereba", "cassava", "garifuna", "seafood"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Cooked with Grace Coconut Milk",
            imageRes = R.drawable.img_dish_hudut_1796681654022,
            popularityScore = 97
        ),
        MealItem(
            id = "m_pg_cacao_chicken",
            vendorId = "v_pg_toledo_spice",
            title = "Toledo Cacao-Glazed Chicken & Coconut Rice",
            description = "Char-roasted chicken finished in Toledo organic cacao-habanero glaze over coconut rice and red kidney beans.",
            priceBzd = 15.5,
            prepMinutes = 16,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.MAYA,
                MealTag.SPICY, MealTag.SAVORY, MealTag.BUDGET,
                MealTag.LUNCH, MealTag.DINNER
            ),
            localAliases = listOf("punta gorda", "pg", "toledo", "cacao", "chicken", "rice and beans", "spicy"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Paired with Grace Habanero & Beans",
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 95
        ),
        MealItem(
            id = "m_dangriga_bundiga",
            vendorId = "v_dangriga_gulisi",
            title = "Dangriga Bundiga & Crisp Snapper Fillet",
            description = "Silky grated green banana coconut stew topped with crispy coastal snapper and pickled pepper-onion relish.",
            priceBzd = 23.0,
            prepMinutes = 21,
            tags = listOf(
                MealTag.GARIFUNA, MealTag.BELIZEAN_LOCAL, MealTag.SEAFOOD,
                MealTag.GLUTEN_FREE, MealTag.SAVORY, MealTag.LUNCH, MealTag.DINNER
            ),
            localAliases = listOf("dangriga", "stann creek", "bundiga", "garifuna", "hudut", "snapper"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Prepared with Grace Coconut Cream",
            imageRes = R.drawable.img_dish_hudut_1796681654022,
            popularityScore = 94
        ),
        MealItem(
            id = "m_conch_fritters",
            vendorId = "v_reef_shack",
            title = "Crispy Conch Fritters & Habanero Aioli",
            description = "Golden crunchy Belizean conch fritters seasoned with sweet pepper, onion, and Scotch Bonnet citrus dip.",
            priceBzd = 18.5,
            prepMinutes = 14,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.SEAFOOD,
                MealTag.PESCATARIAN, MealTag.CRISPY, MealTag.SPICY,
                MealTag.SNACK, MealTag.LUNCH, MealTag.QUICK_PREP
            ),
            localAliases = listOf("conch fritters", "caracol", "crunchy", "crispy", "fried", "seafood", "spicy", "bocadillo"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Spiced with Grace Scotch Bonnet Sauce",
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 96
        ),
        MealItem(
            id = "m_stew_chicken",
            vendorId = "v_neries",
            title = "Belizean Stew Chicken, Rice & Beans",
            description = "Recado-glazed stew chicken over coconut rice and red kidney beans with creamy potato salad & baked plantain.",
            priceBzd = 15.0,
            prepMinutes = 15,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.SAVORY,
                MealTag.LUNCH, MealTag.DINNER, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("rice and beans", "stew chicken", "chicken stew", "pollo guisado", "arroz con frijoles", "belizean"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Made with Grace Red Kidney Beans",
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 99
        ),
        MealItem(
            id = "m_fry_jacks",
            vendorId = "v_neries",
            title = "Hot Fluffy Fry Jacks & Refried Beans",
            description = "Golden puffed Belizean fry jacks served warm with seasoned stewed beans, Dutch cheese, and scrambled eggs.",
            priceBzd = 11.5,
            prepMinutes = 10,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.VEGETARIAN,
                MealTag.CRISPY, MealTag.SAVORY, MealTag.BREAKFAST,
                MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("fry jacks", "fryjack", "breakfast", "desayuno", "crunchy", "crispy", "fried", "beans"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 95
        ),
        MealItem(
            id = "m_garnaches",
            vendorId = "v_reef_shack",
            title = "Crunchy Belizean Garnaches (6 pcs)",
            description = "Crisp fried corn tortillas layered with smooth black beans, pickled habanero cabbage, and aged grated cheese.",
            priceBzd = 12.0,
            prepMinutes = 11,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.MESTIZO, MealTag.VEGETARIAN,
                MealTag.GLUTEN_FREE, MealTag.CRISPY, MealTag.SPICY,
                MealTag.SNACK, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("garnaches", "tostadas", "crunchy", "crispy", "fried", "vegetarian", "gluten free", "tacos"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 91
        ),
        MealItem(
            id = "m_vegan_ital",
            vendorId = "v_ital_roots",
            title = "Vegan Ital Coconut Vegetable Stew",
            description = "Hearty cassava, sweet potato, callaloo greens, and chickpeas simmered in pure coconut milk & ginger.",
            priceBzd = 15.5,
            prepMinutes = 16,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.VEGAN, MealTag.VEGETARIAN,
                MealTag.GLUTEN_FREE, MealTag.HEALTHY, MealTag.SAVORY,
                MealTag.LUNCH, MealTag.DINNER, MealTag.BUDGET
            ),
            localAliases = listOf("vegan stew", "ital", "vegan", "plant based", "comida vegana", "vegetariano", "healthy", "gluten free"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Prepared with Grace Organic Coconut Cream",
            imageRes = R.drawable.img_dish_hudut_1796681654022,
            popularityScore = 92
        ),
        MealItem(
            id = "m_pork_tamales",
            vendorId = "v_cayo_tamale",
            title = "Maya Banana-Leaf Pork & Recado Tamales",
            description = "Slow-braised spiced pork folded in soft corn masa, steamed in fragrant plantain leaves with red recado.",
            priceBzd = 14.0,
            prepMinutes = 18,
            tags = listOf(
                MealTag.MAYA, MealTag.MESTIZO, MealTag.BELIZEAN_LOCAL,
                MealTag.GLUTEN_FREE, MealTag.SAVORY, MealTag.LUNCH,
                MealTag.DINNER, MealTag.BUDGET
            ),
            localAliases = listOf("tamales", "bollos", "pork", "cerdo", "maya", "gluten free"),
            containsPork = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 88
        ),
        MealItem(
            id = "m_ceviche_mixto",
            vendorId = "v_reef_shack",
            title = "Barrier Reef Conch & Shrimp Ceviche",
            description = "Fresh diced conch and Gulf shrimp cured in key lime with cilantro, cucumber, habanero, and crisp corn chips.",
            priceBzd = 22.0,
            prepMinutes = 12,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.SEAFOOD, MealTag.PESCATARIAN,
                MealTag.GLUTEN_FREE, MealTag.HEALTHY, MealTag.TANGY,
                MealTag.SPICY, MealTag.LUNCH, MealTag.QUICK_PREP
            ),
            localAliases = listOf("ceviche", "shrimp", "conch", "mariscos", "seafood", "healthy", "lime", "picante"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 94
        ),
        MealItem(
            id = "m_spicy_wok_chicken",
            vendorId = "v_dragon_belize",
            title = "Belizean-Chinese Spicy Chili Chicken & Chow Mein",
            description = "Crispy wok-tossed chicken glazed in fiery Grace chili garlic sauce over Belizean-style veggie chow mein.",
            priceBzd = 19.0,
            prepMinutes = 17,
            tags = listOf(
                MealTag.CHINESE_BELIZEAN, MealTag.SPICY, MealTag.CRISPY,
                MealTag.SAVORY, MealTag.DINNER, MealTag.FAMILY_SIZED
            ),
            localAliases = listOf("chinese", "chow mein", "spicy chicken", "crispy", "fried", "picante", "family"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Glazed with Grace Tropical Rhythm Chili",
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 90
        ),
        MealItem(
            id = "m_coconut_tart",
            vendorId = "v_ital_roots",
            title = "Warm Sweet Coconut Crustless Tart (GF)",
            description = "Baked grated Caribbean coconut infused with nutmeg, cane sugar, and vanilla — naturally gluten-free & vegan.",
            priceBzd = 9.5,
            prepMinutes = 10,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.VEGAN, MealTag.VEGETARIAN,
                MealTag.GLUTEN_FREE, MealTag.SWEET, MealTag.DESSERT,
                MealTag.SNACK, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("coconut tart", "dessert", "sweet", "gluten free desserts", "postre", "dulce", "vegan"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_grace_kennedy_banner_1796681656310,
            popularityScore = 87
        ),
        MealItem(
            id = "m_weekend_cowfoot",
            vendorId = "v_neries",
            title = "Saturday Special: Creole Cowfoot & Coconut Dumplings",
            description = "Slow-simmered traditional Belizean weekend soup with root veggies, black pepper, and flour dumplings.",
            priceBzd = 20.0,
            prepMinutes = 25,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.SAVORY,
                MealTag.LUNCH, MealTag.FAMILY_SIZED
            ),
            localAliases = listOf("cowfoot", "soup", "weekend", "saturday", "creole"),
            defaultAvailability = AvailabilityStatus.ONLY_WEEKENDS,
            defaultDailySpecial = true,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 89
        ),
        MealItem(
            id = "m_belmopan_tacos",
            vendorId = "v_belmopan_grill",
            title = "Belmopan Morning Chicken Tacos (4 pcs)",
            description = "Warm handmade corn tortillas filled with shredded spiced chicken, fresh onion, cilantro, and habanero salsa.",
            priceBzd = 10.0,
            prepMinutes = 9,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.MESTIZO, MealTag.GLUTEN_FREE,
                MealTag.SPICY, MealTag.BREAKFAST, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("tacos", "tacos near me", "breakfast", "belmopan", "cayo", "quick", "budget"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Served with Grace Habanero Pepper Sauce",
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 93
        ),
        MealItem(
            id = "m_san_ignacio_chaya",
            vendorId = "v_san_ignacio_burns",
            title = "San Ignacio Chaya Empanadas & Escabeche",
            description = "Crisp organic corn empanadas stuffed with Cayo chaya spinach & black beans, served with onion escabeche.",
            priceBzd = 13.5,
            prepMinutes = 14,
            tags = listOf(
                MealTag.MAYA, MealTag.BELIZEAN_LOCAL, MealTag.VEGETARIAN,
                MealTag.GLUTEN_FREE, MealTag.CRISPY, MealTag.BUDGET, MealTag.LUNCH
            ),
            localAliases = listOf("san ignacio", "santa elena", "cayo", "chaya", "empanadas", "maya", "escabeche"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Seasoned with Grace Garlic & Herbs",
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 91
        ),
        MealItem(
            id = "m_san_pedro_lobster",
            vendorId = "v_san_pedro_palapa",
            title = "Ambergris Grilled Lobster & Mango Tacos",
            description = "Char-grilled Caribbean spiny lobster with sweet mango salsa, cilantro crema, and toasted corn tortillas.",
            priceBzd = 29.0,
            prepMinutes = 18,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.SEAFOOD, MealTag.PESCATARIAN,
                MealTag.GLUTEN_FREE, MealTag.TANGY, MealTag.DINNER, MealTag.LUNCH
            ),
            localAliases = listOf("lobster", "tacos", "seafood", "san pedro", "ambergris", "mango", "langosta"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Paired with Grace Tropical Mango Nectar",
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 97
        ),
        MealItem(
            id = "m_ow_tacos",
            vendorId = "v_orange_walk_tacos",
            title = "Orange Walk Classic Street Tacos (5 pcs)",
            description = "World-famous northern Belize rolled corn tacos with slow-simmered recado chicken, pickled cabbage & habanero.",
            priceBzd = 8.0,
            prepMinutes = 8,
            tags = listOf(
                MealTag.MESTIZO, MealTag.BELIZEAN_LOCAL, MealTag.GLUTEN_FREE,
                MealTag.SPICY, MealTag.BREAKFAST, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("orange walk", "tacos", "breakfast", "budget", "spicy", "salbutes"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Served with Grace Pepper Sauce",
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 98
        ),
        MealItem(
            id = "m_corozal_panades",
            vendorId = "v_corozal_bay",
            title = "Corozal Crispy Fish Panades & Onion Sauce",
            description = "Hand-pressed fried masa turnovers stuffed with spiced coastal snapper and topped with zesty habanero cabbage.",
            priceBzd = 11.0,
            prepMinutes = 13,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.MESTIZO, MealTag.SEAFOOD,
                MealTag.CRISPY, MealTag.SPICY, MealTag.BUDGET, MealTag.SNACK
            ),
            localAliases = listOf("corozal", "panades", "fish", "seafood", "crispy", "crunchy"),
            isSeafood = true,
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_dish_conch_fritters_1796681656505,
            popularityScore = 89
        ),
        MealItem(
            id = "m_sorrel_cooler",
            vendorId = "v_neries",
            title = "Belizean Sorrel & Ginger Cooler",
            description = "Chilled ruby hibiscus blossom drink steeped with fresh crushed Belizean ginger, clove, and raw cane sugar.",
            priceBzd = 6.5,
            prepMinutes = 5,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.DRINKS,
                MealTag.VEGAN, MealTag.VEGETARIAN, MealTag.GLUTEN_FREE,
                MealTag.SWEET, MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("sorrel", "drink", "drinks", "hibiscus", "ginger", "cooler", "juice", "beverage", "bebida"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_grace_kennedy_banner_1796681656310,
            popularityScore = 92
        ),
        MealItem(
            id = "m_seaweed_shake",
            vendorId = "v_garifuna_hearth",
            title = "Caribbean Seaweed & Nutmeg Milkshake",
            description = "Creamy Belizean coastal seaweed blended with Grace condensed milk, cinnamon, vanilla, and grated nutmeg.",
            priceBzd = 9.0,
            prepMinutes = 6,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.GARIFUNA, MealTag.DRINKS,
                MealTag.VEGETARIAN, MealTag.GLUTEN_FREE, MealTag.SWEET,
                MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("seaweed", "seaweed shake", "drink", "drinks", "milkshake", "beverage", "garifuna", "healthy"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Blended with Grace Sweetened Milk",
            imageRes = R.drawable.img_grace_kennedy_banner_1796681656310,
            popularityScore = 93
        ),
        MealItem(
            id = "m_johnny_cakes",
            vendorId = "v_neries",
            title = "Warm Johnny Cakes & Creole Stew Beans",
            description = "Fluffy baked coconut-butter Belizean johnny cakes split warm with slow-cooked red kidney beans and Dutch cheese.",
            priceBzd = 10.5,
            prepMinutes = 9,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.CREOLE, MealTag.VEGETARIAN,
                MealTag.BREAKFAST, MealTag.SNACK, MealTag.SAVORY,
                MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("johnny cakes", "johnny cake", "journey cakes", "creole bread", "beans", "breakfast", "snack"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = true,
            graceKennedyProductTag = "Served with Grace Red Kidney Beans",
            imageRes = R.drawable.img_hero_belize_feast_1796681655421,
            popularityScore = 94
        ),
        MealItem(
            id = "m_toledo_cacao_latte",
            vendorId = "v_pg_toledo_spice",
            title = "Toledo Stone-Ground Cacao & Cashew Brittle",
            description = "Rich hot or iced Toledo Maya stone-ground cacao drink paired with roasted Belizean cashew brittle.",
            priceBzd = 12.0,
            prepMinutes = 8,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.MAYA, MealTag.DRINKS,
                MealTag.DESSERT, MealTag.SNACK, MealTag.VEGAN,
                MealTag.GLUTEN_FREE, MealTag.SWEET, MealTag.BUDGET
            ),
            localAliases = listOf("cacao", "chocolate", "cocoa", "cashew", "drink", "drinks", "punta gorda", "pg", "toledo"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = true,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_grace_kennedy_banner_1796681656310,
            popularityScore = 94
        ),
        MealItem(
            id = "m_stann_creek_coconut_water",
            vendorId = "v_dangriga_gulisi",
            title = "Chilled Coastal Green Coconut Water",
            description = "Ice-cold freshly cracked Stann Creek green coconut water packed with natural electrolytes.",
            priceBzd = 5.5,
            prepMinutes = 4,
            tags = listOf(
                MealTag.BELIZEAN_LOCAL, MealTag.GARIFUNA, MealTag.DRINKS,
                MealTag.VEGAN, MealTag.GLUTEN_FREE, MealTag.HEALTHY,
                MealTag.BUDGET, MealTag.QUICK_PREP
            ),
            localAliases = listOf("coconut water", "coconut", "drink", "drinks", "juice", "healthy", "dangriga", "stann creek"),
            defaultAvailability = AvailabilityStatus.AVAILABLE_TODAY,
            defaultDailySpecial = false,
            isGraceKennedySponsored = false,
            imageRes = R.drawable.img_grace_kennedy_banner_1796681656310,
            popularityScore = 90
        )
    )

    val serviceProviders: List<ServiceProvider> = listOf(
        ServiceProvider(
            id = "srv_1",
            name = "ReefLine Plumbing & Pipeworks",
            trade = "Certified Plumber",
            zoneName = "Fort George, Belize City",
            latitude = 17.4980,
            longitude = -88.1870,
            rating = 4.9,
            responseMinutes = 35,
            hourlyRateBzd = 65.0,
            certifications = listOf("BWS Licensed", "Emergency Leak Repair", "Solar Water Heater"),
            weekendAvailable = true,
            keywords = listOf("plumber", "plumbing", "pipe", "leak", "water", "plomero", "weekend", "belize city")
        ),
        ServiceProvider(
            id = "srv_2",
            name = "SunCoast Electrical & Solar BZ",
            trade = "Master Electrician",
            zoneName = "King's Park, Belize City",
            latitude = 17.5095,
            longitude = -88.1930,
            rating = 4.8,
            responseMinutes = 40,
            hourlyRateBzd = 75.0,
            certifications = listOf("PUC Certified", "220V Panel Upgrade", "Inverter & Backup"),
            weekendAvailable = true,
            keywords = listOf("electrician", "electrical", "wiring", "power", "solar", "electricista", "weekend", "belize city")
        ),
        ServiceProvider(
            id = "srv_3",
            name = "Belize Bay Rapid Drain & Fix",
            trade = "Certified Plumber",
            zoneName = "Buttonwood Bay, Belize City",
            latitude = 17.5210,
            longitude = -88.2020,
            rating = 4.7,
            responseMinutes = 45,
            hourlyRateBzd = 55.0,
            certifications = listOf("Residential & Commercial", "Pump Diagnostics"),
            weekendAvailable = false,
            keywords = listOf("plumber", "drain", "sink", "toilet", "plomero", "belize city")
        ),
        ServiceProvider(
            id = "srv_4",
            name = "Toledo South Coast Electrical & Plumbing",
            trade = "Certified Electrician & Plumber",
            zoneName = "Punta Gorda Town (PG)",
            latitude = 16.0990,
            longitude = -88.8105,
            rating = 4.9,
            responseMinutes = 28,
            hourlyRateBzd = 60.0,
            certifications = listOf("PUC Licensed", "Solar Off-Grid", "Rainwater Pump Service"),
            weekendAvailable = true,
            keywords = listOf("punta gorda", "toledo", "pg", "plumber", "electrician", "solar", "weekend")
        )
    )
}
