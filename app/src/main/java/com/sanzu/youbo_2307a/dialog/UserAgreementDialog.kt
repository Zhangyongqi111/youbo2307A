package com.sanzu.youbo_2307a.dialog

import android.animation.*
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.*
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.sanzu.youbo_2307a.R
import java.util.*

class UserAgreementDialog(context: Context) : Dialog(context, R.style.CustomDialogTheme) {
    
    private lateinit var tvDialogTitle: TextView
    private lateinit var tvAgreementContent: TextView
    private lateinit var btnAccept: Button
    private lateinit var btnReject: Button
    private lateinit var particleContainer: FrameLayout
    
    private val random = Random()
    private var isAnimating = false
    private val handler = Handler(Looper.getMainLooper())
    
    var onAgreeListener: (() -> Unit)? = null
    var onDisagreeListener: (() -> Unit)? = null
    var shouldExitOnDisagree: Boolean = true
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_user_agreement)
        
        // 设置对话框属性
        window?.apply {
            setLayout(
                (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            attributes?.windowAnimations = R.style.DialogAnimation
        }
        
        initViews()
        setupAnimations()
        setupClickListeners()
    }
    
    private fun initViews() {
        tvDialogTitle = findViewById(R.id.tvDialogTitle)
        tvAgreementContent = findViewById(R.id.tvAgreementContent)
        btnAccept = findViewById(R.id.btnAccept)
        btnReject = findViewById(R.id.btnReject)
        particleContainer = findViewById(R.id.particleContainer)
    }
    
    private fun setupClickListeners() {
        btnAccept.setOnClickListener {
            animateButtonClick(btnAccept)
            handler.postDelayed({
                onAgreeListener?.invoke()
                dismiss()
            }, 300)
        }
        
        btnReject.setOnClickListener {
            animateButtonClick(btnReject)
            handler.postDelayed({
                onDisagreeListener?.invoke()
                if (shouldExitOnDisagree) {
                    dismiss()
                    (context as? android.app.Activity)?.finish()
                    android.os.Process.killProcess(android.os.Process.myPid())
                } else {
                    dismiss()
                }
            }, 300)
        }
    }
    
    private fun setupAnimations() {
        // 入场动画
        startEntranceAnimation()
        
        // 标题彩虹效果
        startTitleRainbowAnimation()
        
        // 粒子效果
        startParticleEffects()
        
        // 按钮闪烁效果
        startButtonBlinking()
        
        // 背景渐变动画
        startBackgroundGradientAnimation()
    }
    
    private fun startEntranceAnimation() {
        window?.decorView?.apply {
            alpha = 0f
            scaleX = 0.8f
            scaleY = 0.8f
            
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(OvershootInterpolator(1.5f))
                .start()
        }
    }
    
    private fun startTitleRainbowAnimation() {
        val rainbowColors = intArrayOf(
            Color.RED, Color.MAGENTA, Color.BLUE,
            Color.CYAN, Color.GREEN, Color.YELLOW, Color.parseColor("#FF6B6B")
        )
        
        var colorIndex = 0
        val colorAnimator = ValueAnimator.ofFloat(0f, 1f)
        colorAnimator.duration = 1500
        colorAnimator.repeatCount = ValueAnimator.INFINITE
        colorAnimator.addUpdateListener { animator ->
            val fraction = animator.animatedFraction
            val color = blendColors(
                rainbowColors[colorIndex],
                rainbowColors[(colorIndex + 1) % rainbowColors.size],
                fraction
            )
            tvDialogTitle.setTextColor(color)
            
            if (fraction >= 1f) {
                colorIndex = (colorIndex + 1) % rainbowColors.size
            }
        }
        colorAnimator.start()
    }
    
    private fun startParticleEffects() {
        // 创建随机粒子
        for (i in 0..15) {
            handler.postDelayed({
                if (isShowing) {
                    createParticle()
                }
            }, (i * 200).toLong())
        }
        
        // 循环创建粒子
        val particleRunnable = object : Runnable {
            override fun run() {
                if (isShowing) {
                    createParticle()
                    handler.postDelayed(this, 800)
                }
            }
        }
        handler.postDelayed(particleRunnable, 3000)
    }
    
    private fun createParticle() {
        val particle = View(context).apply {
            setBackgroundResource(getRandomParticleDrawable())
            layoutParams = ViewGroup.LayoutParams(
                random.nextInt(20) + 15,
                random.nextInt(20) + 15
            )
        }
        
        particleContainer.addView(particle)
        
        // 随机起始位置
        particle.x = random.nextInt(particleContainer.width).toFloat()
        particle.y = particleContainer.height.toFloat()
        
        // 粒子动画
        val animators = mutableListOf<android.animation.Animator>()
        
        // 上升动画
        val translateY = ObjectAnimator.ofFloat(particle, "translationY", 0f, -particleContainer.height.toFloat())
        translateY.duration = (random.nextInt(2000) + 3000).toLong()
        
        // 透明度动画
        val alpha = ObjectAnimator.ofFloat(particle, "alpha", 1f, 0f)
        alpha.duration = translateY.duration
        
        // 缩放动画
        val scaleX = ObjectAnimator.ofFloat(particle, "scaleX", 1f, 0f)
        val scaleY = ObjectAnimator.ofFloat(particle, "scaleY", 1f, 0f)
        scaleX.duration = translateY.duration
        scaleY.duration = translateY.duration
        
        // 旋转动画
        val rotation = ObjectAnimator.ofFloat(particle, "rotation", 0f, random.nextInt(360).toFloat())
        rotation.duration = translateY.duration
        
        animators.addAll(listOf(translateY, alpha, scaleX, scaleY, rotation))
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(animators)
        animatorSet.interpolator = android.view.animation.AccelerateInterpolator()
        animatorSet.start()
        
        // 动画结束后移除粒子
        handler.postDelayed({
            particleContainer.removeView(particle)
        }, translateY.duration.toLong())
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
    
    private fun startButtonBlinking() {
        val acceptBlink = ObjectAnimator.ofFloat(btnAccept, "alpha", 1f, 0.7f, 1f)
        acceptBlink.duration = 2000
        acceptBlink.repeatCount = ValueAnimator.INFINITE
        acceptBlink.interpolator = AccelerateDecelerateInterpolator()
        acceptBlink.start()
        
        val rejectBlink = ObjectAnimator.ofFloat(btnReject, "alpha", 1f, 0.7f, 1f)
        rejectBlink.duration = 2000
        rejectBlink.startDelay = 1000
        rejectBlink.repeatCount = ValueAnimator.INFINITE
        rejectBlink.interpolator = AccelerateDecelerateInterpolator()
        rejectBlink.start()
    }
    
    private fun startBackgroundGradientAnimation() {
        val background = window?.decorView?.background as? GradientDrawable
        // 这里可以添加更复杂的背景动画逻辑
    }
    
    private fun animateButtonClick(button: Button) {
        val scaleDown = ObjectAnimator.ofFloat(button, "scaleX", 1f, 0.9f)
        val scaleUp = ObjectAnimator.ofFloat(button, "scaleX", 0.9f, 1f)
        val scaleYDown = ObjectAnimator.ofFloat(button, "scaleY", 1f, 0.9f)
        val scaleYUp = ObjectAnimator.ofFloat(button, "scaleY", 0.9f, 1f)
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleDown, scaleYDown)
        animatorSet.duration = 100
        
        val animatorSet2 = AnimatorSet()
        animatorSet2.playTogether(scaleUp, scaleYUp)
        animatorSet2.duration = 100
        animatorSet2.startDelay = 100
        
        AnimatorSet().apply {
            playSequentially(animatorSet, animatorSet2)
            start()
        }
    }
    
    private fun blendColors(color1: Int, color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val r = Color.red(color1) * inverseRatio + Color.red(color2) * ratio
        val g = Color.green(color1) * inverseRatio + Color.green(color2) * ratio
        val b = Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio
        return Color.rgb(r.toInt(), g.toInt(), b.toInt())
    }
    
    override fun show() {
        isAnimating = true
        super.show()
    }
    
    override fun dismiss() {
        isAnimating = false
        handler.removeCallbacksAndMessages(null)
        super.dismiss()
    }
}