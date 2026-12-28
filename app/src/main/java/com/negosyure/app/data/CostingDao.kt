package com.negosyure.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Offline access to saved costings. Call these functions from a coroutine
 * (`viewModelScope` or `lifecycleScope`); do not call them with `runBlocking`.
 */
@Dao
interface CostingDao {

    @Insert
    suspend fun insertProduct(product: ProductCostEntity): Long

    @Insert
    suspend fun insertIngredients(ingredients: List<IngredientEntity>): List<Long>

    /**
     * Inserts the product, then its ingredients with [ProductCostEntity.id] assigned.
     * Returns the new product row id.
     */
    @Transaction
    suspend fun insertProductWithIngredients(
        product: ProductCostEntity,
        ingredients: List<IngredientEntity>
    ): Long {
        val productId = insertProduct(product)
        if (ingredients.isNotEmpty()) {
            insertIngredients(ingredients.map { it.copy(productId = productId) })
        }
        return productId
    }

    @Update
    suspend fun updateProduct(product: ProductCostEntity): Int

    @Update
    suspend fun updateIngredient(ingredient: IngredientEntity): Int

    /**
     * Updates the product row and replaces its ingredient lines.
     * Ingredient ids are reset so Room inserts new child rows.
     */
    @Transaction
    suspend fun updateProductWithIngredients(
        product: ProductCostEntity,
        ingredients: List<IngredientEntity>
    ) {
        updateProduct(product)
        deleteIngredientsForProduct(product.id)
        if (ingredients.isNotEmpty()) {
            insertIngredients(ingredients.map { it.copy(id = 0, productId = product.id) })
        }
    }

    @Delete
    suspend fun deleteProduct(product: ProductCostEntity): Int

    @Delete
    suspend fun deleteIngredient(ingredient: IngredientEntity): Int

    @Query("DELETE FROM product_costs WHERE id = :productId")
    suspend fun deleteProductById(productId: Long): Int

    @Query("DELETE FROM ingredients WHERE productId = :productId")
    suspend fun deleteIngredientsForProduct(productId: Long): Int

    @Transaction
    @Query("SELECT * FROM product_costs ORDER BY createdAt DESC")
    fun getAllProductsWithIngredients(): Flow<List<ProductWithIngredients>>

    @Transaction
    @Query("SELECT * FROM product_costs WHERE id = :productId")
    fun getProductWithIngredients(productId: Long): Flow<ProductWithIngredients?>
}
