package com.inls.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.inls.MainActivity
import com.inls.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import timber.log.Timber

/**
 * Service for handling all notifications in the INLS app.
 * Supports OTP notifications with modern Material design.
 */
@Singleton
class NotificationService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID_OTP = "inls_otp_channel"
        const val NOTIFICATION_ID_OTP = 1001
    }

    init {
        createNotificationChannels()
    }

    /**
     * Create notification channels for Android O and above
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val otpChannel = NotificationChannel(
                CHANNEL_ID_OTP,
                "OTP Verification",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for OTP verification notifications"
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(otpChannel)
        }
    }

    /**
     * Send an OTP notification with the given code
     * @param phoneNumber The phone number the OTP is sent to
     * @param otpCode The OTP code to display in the notification
     */
    fun sendOtpNotification(phoneNumber: String, otpCode: String) {
        // Send the actual notification to the user
        sendOtpNotificationToUser(phoneNumber, otpCode)
        
        // For testing: Also send a broadcast with the OTP message format that SMS Retriever expects
        // In production, this would be sent via SMS from your server
        simulateSmsRetrieverMessage(phoneNumber, otpCode)
    }
    
    /**
     * Send the actual OTP notification to the user
     */
    private fun sendOtpNotificationToUser(phoneNumber: String, otpCode: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("OTP_CODE", otpCode)
            putExtra("PHONE_NUMBER", phoneNumber)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_OTP)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("INLS OTP Verification")
            .setContentText("Your OTP code is: $otpCode")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Your one-time password (OTP) for INLS app is: $otpCode\n\nThis code will expire in 5 minutes."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_OTP, notification)
        } catch (e: SecurityException) {
            // Handle notification permission not granted
            Timber.e(e, "Failed to show OTP notification")
        }
    }
    
    /**
     * Simulate receiving an SMS with the OTP in the correct format for SMS Retriever API
     * In production, this would be sent via SMS from your server
     */
    private fun simulateSmsRetrieverMessage(phoneNumber: String, otpCode: String) {
        // In a real app, you would get this hash from your server
        // For testing, we'll use a placeholder
        val appHash = "ABCD1234" // Replace with your actual app hash
        
        // Format the message as required by SMS Retriever API
        val message = "<#> Your INLS verification code is: $otpCode $appHash"
        
        // Simulate receiving the SMS
        val intent = Intent(SmsRetriever.SMS_RETRIEVED_ACTION).apply {
            putExtra(SmsRetriever.EXTRA_STATUS, Status(CommonStatusCodes.SUCCESS))
            putExtra(SmsRetriever.EXTRA_SMS_MESSAGE, message)
        }
        
        // Send a broadcast that the SMS was received
        context.sendBroadcast(intent)
        
        Timber.d("Simulated SMS Retriever message: $message")
    }
}
