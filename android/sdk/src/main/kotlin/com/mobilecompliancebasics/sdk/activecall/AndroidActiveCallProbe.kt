package com.mobilecompliancebasics.sdk.activecall

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

class AndroidActiveCallProbe(
    private val context: Context,
    private val permissionChecker: () -> Boolean = {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
    },
    private val telecomInCall: () -> Boolean? = {
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        telecomManager?.isInCall
    },
    private val telephonyCallState: () -> Int? = {
        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        telephonyManager?.callState
    },
) : ActiveCallProbe {
    override fun probe(): ActiveCallProbeOutcome {
        return try {
            if (permissionChecker()) {
                val inCall = telecomInCall() ?: return ActiveCallProbeOutcome.ERROR
                return if (inCall) {
                    ActiveCallProbeOutcome.CALL_ACTIVE
                } else {
                    ActiveCallProbeOutcome.NO_CALL
                }
            }

            evaluateCallState(telephonyCallState())
        } catch (_: SecurityException) {
            ActiveCallProbeOutcome.ERROR
        } catch (_: RuntimeException) {
            ActiveCallProbeOutcome.ERROR
        }
    }

    internal companion object {
        fun evaluateCallState(callState: Int?): ActiveCallProbeOutcome {
            return when (callState) {
                null -> ActiveCallProbeOutcome.ERROR
                TelephonyManager.CALL_STATE_IDLE -> ActiveCallProbeOutcome.NO_CALL
                TelephonyManager.CALL_STATE_RINGING,
                TelephonyManager.CALL_STATE_OFFHOOK,
                -> ActiveCallProbeOutcome.CALL_ACTIVE
                else -> ActiveCallProbeOutcome.ERROR
            }
        }
    }
}
