package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_meal_items")
data class CustomMealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = CATEGORY_MAIN, // CATEGORY_MAIN, CATEGORY_SIDE or CATEGORY_DESSERT
    val photoUri: String? = null,
    val dishStyleKey: String = MealPlanEntity.STYLE_COUSCOUS,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val CATEGORY_MAIN = "MAIN"
        const val CATEGORY_SIDE = "SIDE"
        const val CATEGORY_DESSERT = "DESSERT"
    }
}
