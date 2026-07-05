package com.flowapproval.app

import android.app.Application
import com.flowapproval.app.data.repository.SupabaseConfig

class FlowApprovalApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Supabase 控制台 -> Settings -> API
        // 替换为你的 Project URL 和 anon key
        SupabaseConfig.supabaseUrl = "https://gdxyqehauwdpkdpfjyiw.supabase.co"
        SupabaseConfig.anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdkeHlxZWhhdXdkcGtkcGZqeWl3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzk4ODM1NTYsImV4cCI6MjA5NTQ1OTU1Nn0.q5u7n66Wab6CHy4s6jCYycINnyaNHPZKOwbpLRByjwA"
    }
}
