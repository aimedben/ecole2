package com.example.cast

import android.content.Context
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider

class HorizonCastOptionsProvider : OptionsProvider {

    override fun getCastOptions(context: Context): CastOptions {
        return CastOptions.Builder()
            .setReceiverApplicationId(DEFAULT_CAST_APP_ID)
            .build()
    }

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? {
        return null
    }

    companion object {
        // Default Cast receiver ID for standard discovery & testing; replace with custom Cast Console ID when published
        val DEFAULT_CAST_APP_ID: String =
            CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID
        const val HORIZON_CAST_NAMESPACE = "urn:x-cast:com.ecolehorizon.canteen"
    }
}
