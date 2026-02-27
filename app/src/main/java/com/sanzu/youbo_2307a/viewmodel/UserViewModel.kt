package com.sanzu.youbo_2307a.viewmodel

import androidx.lifecycle.LiveData
import com.sanzu.youbo_2307a.base.BaseViewModel
import com.sanzu.youbo_2307a.base.Resource
import com.sanzu.youbo_2307a.network.UserResponse
import com.sanzu.youbo_2307a.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest

/**
 * 用户ViewModel
 */
class UserViewModel(private val repository: UserRepository = UserRepository()) : BaseViewModel() {

    // 用户列表状态流
    private val _userListState = MutableStateFlow<Resource<List<UserResponse>>>(Resource.Loading)
    val userListState: StateFlow<Resource<List<UserResponse>>> = _userListState

    // 用户详情状态流
    private val _userDetailState = MutableStateFlow<Resource<UserResponse>>(Resource.Loading)
    val userDetailState: StateFlow<Resource<UserResponse>> = _userDetailState

    init {
        loadUsers()
    }

    /**
     * 加载用户列表
     */
    fun loadUsers() {
        safeLaunch(
            onError = { exception ->
                _userListState.value = Resource.Error(exception.message ?: "加载失败")
            }
        ) {
            repository.fetchUsers()
            repository.users.observeForever { resource ->
                _userListState.value = resource
            }
        }
    }

    /**
     * 加载用户详情
     */
    fun loadUserDetail(userId: Int) {
        safeLaunch(
            onError = { exception ->
                _userDetailState.value = Resource.Error(exception.message ?: "加载失败")
            }
        ) {
            repository.fetchUser(userId)
            repository.userDetail.observeForever { resource ->
                _userDetailState.value = resource
            }
        }
    }

    /**
     * 刷新用户列表
     */
    fun refreshUsers() {
        loadUsers()
    }
}