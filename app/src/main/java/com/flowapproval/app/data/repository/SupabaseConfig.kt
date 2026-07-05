package com.flowapproval.app.data.repository

object SupabaseConfig {
    // Supabase 控制台 -> Settings -> API -> Project URL
    var supabaseUrl: String = ""

    // Supabase 控制台 -> Settings -> API -> anon public key
    var anonKey: String = ""

    // 登录/注册后设置
    var accessToken: String? = null
}
