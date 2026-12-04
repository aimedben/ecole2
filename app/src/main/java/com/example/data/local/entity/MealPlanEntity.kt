package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "canteen_meals")
data class MealPlanEntity(
    @PrimaryKey val dayIndex: Int, // 0 = Dimanche, 1 = Lundi, 2 = Mardi, 3 = Mercredi, 4 = Jeudi
    val mainDish: String,
    val sideDish: String,
    val dessert: String,
    val dishStyleKey: String = STYLE_COUSCOUS,
    val mainPhotoUri: String? = null,
    val sidePhotoUri: String? = null,
    val dessertPhotoUri: String? = null,
    val isLastMinuteModified: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val DEFAULT_SIDE_DISH = "Salade fraîche"

        const val STYLE_COUSCOUS = "COUSCOUS"
        const val STYLE_TLITLI = "TLITLI"
        const val STYLE_RIZ = "RIZ"
        const val STYLE_LOUBIA_LENTILLES = "LOUBIA_LENTILLES"
        const val STYLE_PUREE = "PUREE"

        val ALL_STYLES = listOf(
            STYLE_COUSCOUS,
            STYLE_TLITLI,
            STYLE_RIZ,
            STYLE_LOUBIA_LENTILLES,
            STYLE_PUREE
        )

        const val DESSERT_YAOURT = "YAOURT"
        const val DESSERT_BANANE = "BANANE"
        const val DESSERT_POMME = "POMME"
        const val DESSERT_PECHE = "PECHE"
        const val DESSERT_FROMAGE = "FROMAGE"
        const val DESSERT_JUS = "JUS"

        val ALL_DESSERT_KEYS = listOf(
            DESSERT_YAOURT,
            DESSERT_BANANE,
            DESSERT_POMME,
            DESSERT_PECHE,
            DESSERT_FROMAGE,
            DESSERT_JUS
        )

        const val SIDE_SALADE = "SALADE"
        val ALL_SIDE_KEYS = listOf(SIDE_SALADE)

        val SCHOOL_DAY_INDICES = listOf(0, 1, 2, 3, 4)

        fun defaultWeekMeals(now: Long = System.currentTimeMillis()): List<MealPlanEntity> = listOf(
            MealPlanEntity(
                dayIndex = 0,
                mainDish = "Couscous algérien aux légumes & poulet",
                sideDish = DEFAULT_SIDE_DISH,
                dessert = "Pomme",
                dishStyleKey = STYLE_COUSCOUS,
                isLastMinuteModified = false,
                updatedAtMillis = now
            ),
            MealPlanEntity(
                dayIndex = 1,
                mainDish = "Tlitli sauce blanche au poulet",
                sideDish = DEFAULT_SIDE_DISH,
                dessert = "Yaourt",
                dishStyleKey = STYLE_TLITLI,
                isLastMinuteModified = false,
                updatedAtMillis = now
            ),
            MealPlanEntity(
                dayIndex = 2,
                mainDish = "Riz safrané aux petits pois & poulet",
                sideDish = DEFAULT_SIDE_DISH,
                dessert = "Banane",
                dishStyleKey = STYLE_RIZ,
                isLastMinuteModified = false,
                updatedAtMillis = now
            ),
            MealPlanEntity(
                dayIndex = 3,
                mainDish = "Loubia ou Lentilles mijotées",
                sideDish = DEFAULT_SIDE_DISH,
                dessert = "Pêche",
                dishStyleKey = STYLE_LOUBIA_LENTILLES,
                isLastMinuteModified = false,
                updatedAtMillis = now
            ),
            MealPlanEntity(
                dayIndex = 4,
                mainDish = "Purée maison & escalope dorée",
                sideDish = DEFAULT_SIDE_DISH,
                dessert = "Jus (brique 33cl)",
                dishStyleKey = STYLE_PUREE,
                isLastMinuteModified = false,
                updatedAtMillis = now
            )
        )

        fun inferDessertKey(dessertName: String): String? {
            val normalized = dessertName.trim().lowercase()
            if (normalized.isEmpty()) return null
            return when {
                normalized.contains("yaourt") || normalized.contains("yogurt") || normalized.contains("yogourt") ||
                    normalized.contains("ياغورت") || normalized.contains("زبادي") -> DESSERT_YAOURT
                normalized.contains("banane") || normalized.contains("banana") || normalized.contains("موز") -> DESSERT_BANANE
                normalized.contains("pomme") || normalized.contains("apple") || normalized.contains("تفاح") -> DESSERT_POMME
                normalized.contains("pêche") || normalized.contains("peche") || normalized.contains("peach") ||
                    normalized.contains("خوخ") -> DESSERT_PECHE
                normalized.contains("fromage") || normalized.contains("cheese") || normalized.contains("جبن") -> DESSERT_FROMAGE
                normalized.contains("jus") || normalized.contains("juice") || normalized.contains("brique") ||
                    normalized.contains("33cl") || normalized.contains("عصير") -> DESSERT_JUS
                else -> null
            }
        }

        fun inferSideKey(sideName: String): String? {
            val normalized = sideName.trim().lowercase()
            if (normalized.isEmpty()) return null
            return when {
                normalized.contains("salade") || normalized.contains("salad") ||
                    normalized.contains("سلطة") -> SIDE_SALADE
                else -> null
            }
        }

        fun inferStyleKeyFromDish(dishName: String, fallbackDayIndex: Int = 0): String {
            val normalized = dishName.trim().lowercase()
            return when {
                normalized.contains("couscous") || normalized.contains("كسكس") || normalized.contains("seksou") -> STYLE_COUSCOUS
                normalized.contains("tlitli") || normalized.contains("تليتلي") || normalized.contains("rechta") -> STYLE_TLITLI
                normalized.contains("riz") || normalized.contains("rice") || normalized.contains("أرز") || normalized.contains("روز") -> STYLE_RIZ
                normalized.contains("loubia") || normalized.contains("lentille") || normalized.contains("لوبيا") ||
                    normalized.contains("عدس") || normalized.contains("lentil") || normalized.contains("beans") -> STYLE_LOUBIA_LENTILLES
                normalized.contains("purée") || normalized.contains("puree") || normalized.contains("بطاطا") ||
                    normalized.contains("mashed") -> STYLE_PUREE
                else -> styleForDefaultDay(fallbackDayIndex)
            }
        }

        fun styleForDefaultDay(dayIndex: Int): String = when (dayIndex) {
            0 -> STYLE_COUSCOUS
            1 -> STYLE_TLITLI
            2 -> STYLE_RIZ
            3 -> STYLE_LOUBIA_LENTILLES
            4 -> STYLE_PUREE
            else -> STYLE_COUSCOUS
        }

        fun currentSchoolDayIndex(calendar: Calendar = Calendar.getInstance()): Int =
            when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> 0
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                else -> 0 // Friday/Saturday preview defaults to Sunday (start of Algerian school week)
            }
    }
}
