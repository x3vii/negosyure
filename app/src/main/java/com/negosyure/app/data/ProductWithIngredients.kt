package com.negosyure.app.data

import androidx.room.Embedded
import androidx.room.Relation

/**
 * A saved product costing and every ingredient row that belongs to it.
 */
data class ProductWithIngredients(
    @Embedded val product: ProductCostEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val ingredients: List<IngredientEntity>
)
