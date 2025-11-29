package com.inventrack.data.api

import com.inventrack.data.models.*
import retrofit2.http.*

interface InvenTrackApi {
    
    // Authentication
    @POST("token")
    @FormUrlEncoded
    suspend fun login(
        @Field("username") email: String,
        @Field("password") password: String
    ): LoginResponse

    // Products
    @GET("products/")
    suspend fun getProducts(): List<Product>

    @GET("products/barcode/{barcode}")
    suspend fun getProductByBarcode(@Path("barcode") barcode: String): Product

    @POST("products/")
    suspend fun createProduct(@Body product: ProductCreate): Product

    @PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") productId: Int,
        @Body product: ProductCreate
    ): Product

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") productId: Int)

    // Warehouses
    @GET("warehouses/")
    suspend fun getWarehouses(): List<Warehouse>

    @POST("warehouses/")
    suspend fun createWarehouse(@Body warehouse: WarehouseCreate): Warehouse

    @PUT("warehouses/{id}")
    suspend fun updateWarehouse(
        @Path("id") warehouseId: Int,
        @Body warehouse: WarehouseCreate
    ): Warehouse

    // Stock
    @GET("inventory/stock")
    suspend fun getStock(): List<Stock>

    @POST("inventory/stock")
    suspend fun createStock(@Body stock: StockCreate): Stock

    @DELETE("inventory/stock/{id}")
    suspend fun deleteStock(@Path("id") stockId: Int)

    // Movements
    @POST("inventory/entry")
    suspend fun createEntry(@Body entry: EntryCreate): Entry

    @POST("inventory/exit")
    suspend fun createExit(@Body exit: ExitCreate): Exit

    @GET("inventory/movements/entries")
    suspend fun getEntries(): List<Entry>

    @GET("inventory/movements/exits")
    suspend fun getExits(): List<Exit>

    // User Profile
    @GET("users/me")
    suspend fun getMe(): User

    @GET("users/")
    suspend fun getUsers(): List<User>

    @POST("users/")
    suspend fun createUser(@Body user: UserCreate): User

    @PUT("users/{user_id}")
    suspend fun updateUser(@Path("user_id") userId: Int, @Body user: UserUpdate): User

    @PUT("users/me")
    suspend fun updateProfile(@Body user: UserUpdate): User
}
