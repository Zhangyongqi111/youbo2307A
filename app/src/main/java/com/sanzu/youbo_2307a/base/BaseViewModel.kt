package com.sanzu.youbo_2307a.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * 基础ViewModel类，提供通用的功能
 */
abstract class BaseViewModel : ViewModel() {

    // 加载状态
    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    // 错误信息
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    // 成功消息
    private val _successMessage = MutableLiveData<String>()
    val successMessage: LiveData<String> = _successMessage

    /**
     * 显示加载状态
     */
    protected fun showLoading() {
        _loading.value = true
    }

    /**
     * 隐藏加载状态
     */
    protected fun hideLoading() {
        _loading.value = false
    }

    /**
     * 显示错误信息
     */
    protected fun showError(message: String) {
        _errorMessage.value = message
        hideLoading()
    }

    /**
     * 显示成功信息
     */
    protected fun showSuccess(message: String) {
        _successMessage.value = message
        hideLoading()
    }

    /**
     * 安全地执行协程操作
     */
    protected fun safeLaunch(
        onError: ((Throwable) -> Unit)? = null,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch(
            CoroutineExceptionHandler { _, throwable ->
                onError?.invoke(throwable) ?: showError(throwable.message ?: "未知错误")
            }
        ) {
            try {
                block()
            } catch (e: Exception) {
                onError?.invoke(e) ?: showError(e.message ?: "操作失败")
            }
        }
    }
}