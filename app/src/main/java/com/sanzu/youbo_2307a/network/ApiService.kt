package com.sanzu.youbo_2307a.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API服务接口定义
 */
interface ApiService {

    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }

    /**
     * 获取用户列表
     */
    @GET("users")
    suspend fun getUsers(): Response<List<UserResponse>>

    /**
     * 获取单个用户
     */
    @GET("users/{id}")
    suspend fun getUser(@Query("id") userId: Int): Response<UserResponse>

    /**
     * 获取帖子列表
     */
    @GET("posts")
    suspend fun getPosts(): Response<List<PostResponse>>
}

/**
 * 用户响应数据类
 */
data class UserResponse(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String
)

/**
 * 帖子响应数据类
 */
data class PostResponse(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)