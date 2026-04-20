package com.ims.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.ims.data.models.Exam
import com.ims.data.models.Student

object SmsNotifier {
    fun canSendSms(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun sendExamScheduled(
        context: Context,
        recipients: List<Student>,
        exam: Exam
    ): Int {
        if (!canSendSms(context)) return 0
        val smsManager = context.getSystemService(SmsManager::class.java) ?: return 0
        val message =
            "Exam scheduled: ${exam.name}\nDate: ${exam.date} ${exam.startTime}-${exam.endTime}\nBatch: ${exam.batchName}"

        var sent = 0
        recipients
            .map { it.phone.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { phone ->
                try {
                    smsManager.sendTextMessage(phone, null, message, null, null)
                    sent++
                } catch (_: Exception) {
                    // best-effort; skip failures
                }
            }
        return sent
    }

    fun sendResultsPublished(
        context: Context,
        student: Student,
        exam: Exam
    ): Boolean {
        if (!canSendSms(context)) return false
        val phone = student.phone.trim()
        if (phone.isBlank()) return false
        val smsManager = context.getSystemService(SmsManager::class.java) ?: return false
        val message =
            "Results updated: ${exam.name}\nPlease check with your instructor/portal for details."
        return try {
            smsManager.sendTextMessage(phone, null, message, null, null)
            true
        } catch (_: Exception) {
            false
        }
    }
}

