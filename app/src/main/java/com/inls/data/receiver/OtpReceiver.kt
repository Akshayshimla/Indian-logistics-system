package com.inls.data.receiver

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import timber.log.Timber
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Broadcast receiver for automatically reading OTP codes from SMS messages.
 * Uses the SMS Retriever API from Google Play Services.
 */
@Singleton
class OtpReceiver @Inject constructor() : BroadcastReceiver() {

    private var otpListener: OtpRetrievalListener? = null

    /**
     * Interface for notifying when an OTP code is retrieved
     */
    /**
     * Interface for OTP retrieval callbacks
     */
    interface OtpRetrievalListener {
        /**
         * Called when OTP is received
         * @return Boolean indicating if the OTP was handled (auto-verified)
         */
        fun onOtpReceived(otp: String): Boolean

        /**
         * Called when OTP retrieval times out
         */
        fun onOtpTimeout()

        /**
         * Called when there's an error in OTP retrieval
         */
        fun onOtpError()
    }

    /**
     * Start listening for OTP messages
     * @param context The context to register the broadcast receiver
     * @param listener The listener to notify when an OTP code is retrieved
     */
    fun startOtpListener(context: Context, listener: OtpRetrievalListener) {
        this.otpListener = listener

        // Register broadcast receiver with RECEIVER_NOT_EXPORTED flag for Android 13+
        val intentFilter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(this, intentFilter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                ContextCompat.registerReceiver(
                    context,
                    this,
                    intentFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
            }

            // Start SMS retriever
            val client = SmsRetriever.getClient(context)
            val task = client.startSmsRetriever()

            task.addOnSuccessListener {
                Timber.d("OtpReceiver", "SMS retriever started successfully")
            }

            task.addOnFailureListener {
                Timber.e("OtpReceiver", "Failed to start SMS retriever", it)
                otpListener?.onOtpError()
            }
        } catch (e: Exception) {
            Timber.e("OtpReceiver", "Error in startOtpListener", e)
            otpListener?.onOtpError()
        }
    }

    /**
     * Stop listening for OTP messages
     */
    fun stopOtpListener(context: Context) {
        try {
            context.unregisterReceiver(this)
        } catch (e: IllegalArgumentException) {
            // Receiver not registered
        }
        otpListener = null
    }

    /**
     * Extract OTP from the message using regex pattern
     * Handles both standard OTP formats and SMS Retriever API format
     */
    private fun extractOtpFromMessage(message: String): String? {
        Timber.d("Extracting OTP from message: $message")
        
        // Try to match SMS Retriever API format first: "<#> Your AppName code is: 123456 ABC123"
        val smsRetrieverPattern = Pattern.compile("""<#>.+?(\d{4,8})\s+[A-Za-z0-9]+""")
        val smsRetrieverMatcher = smsRetrieverPattern.matcher(message)
        if (smsRetrieverMatcher.find()) {
            val otp = smsRetrieverMatcher.group(1)
            Timber.d("Extracted OTP from SMS Retriever format: $otp")
            return otp
        }
        
        // Fallback: Match any 4-8 digit OTP in the message
        val otpPattern = Pattern.compile("(?<!\\d)(\\d{4,8})(?!\\d)")
        val otpMatcher = otpPattern.matcher(message)
        if (otpMatcher.find()) {
            val otp = otpMatcher.group(1)
            Timber.d("Extracted OTP using fallback pattern: $otp")
            return otp
        }
        
        Timber.d("No OTP found in message")
        return null
    }

    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    override fun onReceive(context: Context, intent: Intent) {
        Timber.d("Received broadcast: ${intent.action}")

        if (SmsRetriever.SMS_RETRIEVED_ACTION == intent.action) {
            val extras = intent.extras ?: run {
                Timber.e("No extras in broadcast")
                otpListener?.onOtpError()
                return
            }

            @Suppress("DEPRECATION")
            val status = extras.get(SmsRetriever.EXTRA_STATUS) as? Status ?: run {
                Timber.e("No status in broadcast")
                otpListener?.onOtpError()
                return
            }

            when (status.statusCode) {
                CommonStatusCodes.SUCCESS -> {
                    val message = extras.getString(SmsRetriever.EXTRA_SMS_MESSAGE)
                    Timber.d("SMS message received: $message")
                    
                    if (message.isNullOrBlank()) {
                        Timber.e("Empty SMS message")
                        otpListener?.onOtpError()
                        return
                    }

                    // Extract OTP from the message
                    val otp = extractOtpFromMessage(message)
                    
                    if (otp != null) {
                        Timber.d("OTP extracted: $otp")
                        val wasHandled = otpListener?.onOtpReceived(otp) ?: false
                        if (!wasHandled) {
                            Timber.d("OTP was not auto-verified, waiting for manual input")
                        }
                    } else {
                        Timber.e("Failed to extract OTP from message")
                        otpListener?.onOtpError()
                    }
                }

                CommonStatusCodes.TIMEOUT -> {
                    // Timeout in reading OTP
                    otpListener?.onOtpTimeout()
                }

                else -> {
                    // Error in reading OTP
                    otpListener?.onOtpError()
                }
            }
        }
    }
}
