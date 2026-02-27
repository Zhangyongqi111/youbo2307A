package com.sanzu.youbo_2307a.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 基础Repository类，提供网络请求的通用处理
 */
abstract class BaseRepository {

    /**
     * 安全执行网络请求
     */
    protected suspend fun <T> safeApiCall(apiCall: suspend () -> T): Resource<T> {
        return withContext(Dispatchers.IO) {
            try {
                Resource.Success(apiCall.invoke())
            } catch (exception: Exception) {
                Resource.Error(
                    message = exception.message ?: "网络请求失败",
                    exception = exception
                )
            }
        }
    }

    /**
     * 模拟网络延迟（用于测试）
     */
    protected suspend fun simulateNetworkDelay(milliseconds: Long = 1000) {
        withContext(Dispatchers.IO) {
            Thread.sleep(milliseconds)
        }
    }
}