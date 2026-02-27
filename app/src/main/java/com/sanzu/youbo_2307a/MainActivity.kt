package com.sanzu.youbo_2307a

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.BounceInterpolator
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.sanzu.youbo_2307a.R
import com.sanzu.youbo_2307a.dialog.UserAgreementDialog
import com.sanzu.youbo_2307a.base.onSuccess
import com.sanzu.youbo_2307a.base.onError
import com.sanzu.youbo_2307a.base.onLoading
import com.sanzu.youbo_2307a.databinding.ActivityMainBinding
import com.sanzu.youbo_2307a.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import java.util.Random


class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: UserViewModel by viewModels()
    private val random = Random()
    private lateinit var sharedPreferences: android.content.SharedPreferences
    
    companion object {
        private const val PREF_NAME = "app_preferences"
        private const val KEY_AGREEMENT_ACCEPTED = "agreement_accepted"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // 初始化SharedPreferences
        sharedPreferences = getSharedPreferences(PREF_NAME, android.content.Context.MODE_PRIVATE)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        // 检查用户是否已同意协议
        if (sharedPreferences.getBoolean(KEY_AGREEMENT_ACCEPTED, false)) {
            // 已同意，直接初始化应用
            initializeApp()
        } else {
            // 未同意，显示用户协议弹框
            showUserAgreementDialog()
        }
    }
    
    private fun setupUI() {
        // 设置按钮点击事件
        binding.btnLoadUsers.setOnClickListener {
            viewModel.loadUsers()
            animateButtonClick(binding.btnLoadUsers)
        }
        
        binding.btnRefresh.setOnClickListener {
            viewModel.refreshUsers()
            animateButtonClick(binding.btnRefresh)
        }
        
        binding.btnShowParticles.setOnClickListener {
            createConfettiEffect()
            animateButtonClick(binding.btnShowParticles)
        }
        
        // 新增的进入主页按钮（暂无后续逻辑）
        binding.btnGoHome.setOnClickListener {
            animateButtonClick(binding.btnGoHome)
            // TODO: 后续添加进入主页的逻辑
        }
        
        // 添加用户协议弹框按钮
        binding.btnShowParticles.setOnLongClickListener {
            showUserAgreementDialog()
            true
        }
        
        // 设置彩虹文字效果
        startRainbowTextAnimation()
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.userListState.collect { resource ->
                resource.onLoading {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.tvResult.text = "正在加载数据..."
                }.onSuccess { users ->
                    binding.progressBar.visibility = View.GONE
                    binding.tvResult.text = "加载成功！共${users.size}个用户"
                    animateSuccessResult()
                }.onError { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.tvResult.text = "加载失败: $error"
                    animateErrorResult()
                }
            }
        }
    }
    
    private fun startAnimations() {
        // 标题入场动画
        binding.tvTitle.apply {
            alpha = 0f
            translationY = -100f
            scaleX = 0.8f
            scaleY = 0.8f
            
            animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1500)
                .setInterpolator(BounceInterpolator())
                .start()
        }
        
        // 按钮依次入场
        val buttons = listOf(
            binding.btnLoadUsers,
            binding.btnRefresh,
            binding.btnShowParticles,
            binding.btnGoHome
        )
        
        buttons.forEachIndexed { index, button ->
            button.alpha = 0f
            button.translationX = if (index % 2 == 0) -200f else 200f
            
            Handler(Looper.getMainLooper()).postDelayed({
                button.animate()
                    .alpha(1f)
                    .translationX(0f)
                    .setDuration(800)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .start()
            }, (index * 200).toLong())
        }
    }
    
    private fun animateButtonClick(view: View) {
        view.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }
    
    private fun animateSuccessResult() {
        binding.tvResult.apply {
            setTextColor(Color.parseColor("#4CAF50"))
            
            val scaleUp = ObjectAnimator.ofFloat(this, "scaleX", 1f, 1.2f, 1f)
            val scaleDown = ObjectAnimator.ofFloat(this, "scaleY", 1f, 1.2f, 1f)
            val animatorSet = AnimatorSet()
            animatorSet.playTogether(scaleUp, scaleDown)
            animatorSet.duration = 500
            animatorSet.start()
        }
    }
    
    private fun animateErrorResult() {
        binding.tvResult.apply {
            setTextColor(Color.parseColor("#F44336"))
            
            val shake = ObjectAnimator.ofFloat(this, "translationX", 0f, -10f, 10f, -10f, 10f, 0f)
            shake.duration = 500
            shake.start()
        }
    }
    
    private fun startRainbowTextAnimation() {
        val rainbowColors = intArrayOf(
            Color.RED, Color.MAGENTA, Color.BLUE, 
            Color.CYAN, Color.GREEN, Color.YELLOW
        )
        
        var colorIndex = 0
        val colorAnimator = ValueAnimator.ofFloat(0f, 1f)
        colorAnimator.duration = 2000
        colorAnimator.repeatCount = ValueAnimator.INFINITE
        colorAnimator.addUpdateListener { animator ->
            val fraction = animator.animatedFraction
            val color = blendColors(
                rainbowColors[colorIndex], 
                rainbowColors[(colorIndex + 1) % rainbowColors.size], 
                fraction
            )
            binding.tvTitle.setTextColor(color)
            binding.tvSubtitle.setTextColor(color)
            
            if (fraction >= 1f) {
                colorIndex = (colorIndex + 1) % rainbowColors.size
            }
        }
        colorAnimator.start()
    }
    
    private fun blendColors(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val r = Color.red(color1) * inverseRatio + Color.red(color2) * ratio
        val g = Color.green(color1) * inverseRatio + Color.green(color2) * ratio
        val b = Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio
        return Color.rgb(r.toInt(), g.toInt(), b.toInt())
    }
    
    private fun createConfettiEffect() {
        Toast.makeText(this, "🎉 炫酷粒子效果启动！", Toast.LENGTH_SHORT).show()
        
        // 创建彩色圆点作为简单粒子效果
        for (i in 0..20) {
            Handler(Looper.getMainLooper()).postDelayed({
                createFloatingDot()
            }, (i * 100).toLong())
        }
    }
    
    private fun createFloatingDot() {
        val dot = View(this).apply {
            setBackgroundResource(R.drawable.circle_gradient_1)
            layoutParams = ViewGroup.LayoutParams(30, 30)
        }
        
        binding.root.addView(dot)
        
        // 随机起始位置
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        
        dot.x = random.nextInt(screenWidth).toFloat()
        dot.y = screenHeight.toFloat()
        
        // 浮动动画
        dot.animate()
            .translationY(-screenHeight / 2f)
            .alpha(0f)
            .setDuration(3000)
            .withEndAction {
                binding.root.removeView(dot)
            }
            .start()
    }
    
    private fun showUserAgreementDialog() {
        val dialog = UserAgreementDialog(this)
        dialog.shouldExitOnDisagree = true // 拒绝时退出应用
        dialog.onAgreeListener = {
            Toast.makeText(this, "🎉 感谢您同意用户协议！", Toast.LENGTH_LONG).show()
            createCelebrationEffect()
            // 保存用户同意状态
            sharedPreferences.edit().putBoolean(KEY_AGREEMENT_ACCEPTED, true).apply()
            // 用户同意后初始化应用
            initializeApp()
        }
        dialog.onDisagreeListener = {
            Toast.makeText(this, "应用将退出", Toast.LENGTH_SHORT).show()
        }
        dialog.setCancelable(false) // 不允许点击外部关闭
        dialog.show()
    }
    
    private fun initializeApp() {
        // 初始化应用的所有功能
        setupUI()
        observeViewModel()
        startAnimations()
    }
    
    private fun createCelebrationEffect() {
        // 创建庆祝粒子效果
        for (i in 0..50) {
            Handler(Looper.getMainLooper()).postDelayed({
                createCelebrationParticle()
            }, (i * 50).toLong())
        }
    }
    
    private fun createCelebrationParticle() {
        val particle = View(this).apply {
            setBackgroundResource(getRandomParticleDrawable())
            layoutParams = ViewGroup.LayoutParams(40, 40)
        }
        
        binding.root.addView(particle)
        
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        
        particle.x = random.nextInt(screenWidth).toFloat()
        particle.y = random.nextInt(screenHeight).toFloat()
        
        val animators = mutableListOf<android.animation.Animator>()
        
        val translateX = ObjectAnimator.ofFloat(
            particle, "translationX", 
            particle.x, particle.x + random.nextInt(200) - 100
        )
        val translateY = ObjectAnimator.ofFloat(
            particle, "translationY", 
            particle.y, particle.y - random.nextInt(300) - 200
        )
        val alpha = ObjectAnimator.ofFloat(particle, "alpha", 1f, 0f)
        val rotation = ObjectAnimator.ofFloat(particle, "rotation", 0f, 360f)
        
        animators.addAll(listOf(translateX, translateY, alpha, rotation))
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(animators)
        animatorSet.duration = 2000
        animatorSet.interpolator = android.view.animation.AccelerateInterpolator()
        animatorSet.start()
        
        Handler(Looper.getMainLooper()).postDelayed({
            binding.root.removeView(particle)
        }, 2000L)
    }
    
    private fun getRandomParticleDrawable(): Int {
        val drawables = arrayOf(
            R.drawable.circle_gradient_1,
            R.drawable.circle_gradient_2,
            R.drawable.circle_gradient_3,
            R.drawable.star_icon
        )
        return drawables[random.nextInt(drawables.size)]
    }
}