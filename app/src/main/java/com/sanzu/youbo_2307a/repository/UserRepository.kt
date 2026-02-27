package com.sanzu.youbo_2307a.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.sanzu.youbo_2307a.base.BaseRepository
import com.sanzu.youbo_2307a.base.Resource
import com.sanzu.youbo_2307a.network.ApiService
import com.sanzu.youbo_2307a.network.RetrofitClient
import com.sanzu.youbo_2307a.network.UserResponse

/**
 * 用户数据仓库
 */
class UserRepository(private val apiService: ApiService = RetrofitClient.apiService) : BaseRepository() {

    private val _users = MutableLiveData<Resource<List<UserResponse>>>()
    val users: LiveData<Resource<List<UserResponse>>> = _users

    private val _userDetail = MutableLiveData<Resource<UserResponse>>()
    val userDetail: LiveData<Resource<UserResponse>> = _userDetail

    /**
     * 获取用户列表
     */
    suspend fun fetchUsers() {
        _users.postValue(Resource.Loading)
        
        val result = safeApiCall {
            apiService.getUsers()
        }
        
        when (result) {
            is Resource.Success -> {
                if (result.data.isSuccessful) {
                    _users.postValue(Resource.Success(result.data.body() ?: emptyList()))
                } else {
                    _users.postValue(Resource.Error("获取用户列表失败: ${result.data.message()}"))
                }
            }
            is Resource.Error -> {
                _users.postValue(result)
            }
            Resource.Loading -> {}
        }
    }

    /**
     * 获取用户详情
     */
    suspend fun fetchUser(userId: Int) {
        _userDetail.postValue(Resource.Loading)
        
        val result = safeApiCall {
            apiService.getUser(userId)
        }
        
        when (result) {
            is Resource.Success -> {
                if (result.data.isSuccessful) {
                    result.data.body()?.let { user ->
                        _userDetail.postValue(Resource.Success(user))
                    } ?: run {
                        _userDetail.postValue(Resource.Error("用户不存在"))
                    }
                } else {
                    _userDetail.postValue(Resource.Error("获取用户详情失败: ${result.data.message()}"))
                }
            }
            is Resource.Error -> {
                _userDetail.postValue(result)
            }
            Resource.Loading -> {}
        }
    }
}