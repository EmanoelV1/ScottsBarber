package com.example.scottsbarber.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseModule {
    val client = createSupabaseClient(
        supabaseUrl = "https://deacrcdnhepibznopwph.supabase.co",
        supabaseKey = "sb_publishable_irU_iQnPFNR5Xl6ymrpj2w_NnjDBV3C"
    ) {
        install(Auth)
        install(Postgrest)
    }
}