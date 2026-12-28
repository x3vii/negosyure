package com.negosyure.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One saved product costing. Money and percent fields are stored as already
 * computed results; this table does not recalculate them.
 *
 * [targetValue] is the markup percent when [isMarkup] is true, and the gross-margin
 * percent when [isMarkup] is false. [createdAt] is epoch milliseconds.
 */
@Entity(tableName = "product_costs")
data class ProductCostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productName: String,
    val overheadPercent: Double,
    val targetValue: Double,
    val isMarkup: Boolean,
    val totalVariableCost: Double,
    val allocatedOverhead: Double,
    val totalCost: Double,
    val suggestedPrice: Double,
    val breakEvenPrice: Double,
    val createdAt: Long = System.currentTimeMillis()
)
