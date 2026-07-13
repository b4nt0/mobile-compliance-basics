package com.mobilecompliancebasics.testapp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.mobilecompliancebasics.sdk.MCBResult
import com.mobilecompliancebasics.sdk.MobileComplianceBasics

class MainActivity : AppCompatActivity() {
    private lateinit var continuousBanner: TextView
    private lateinit var vpnOneTimeResult: TextView
    private lateinit var vpnContinuousButton: Button
    private lateinit var activeCallOneTimeResult: TextView
    private lateinit var activeCallContinuousButton: Button

    private var vpnContinuousRunning = false
    private var activeCallContinuousRunning = false
    private var continuousCheckType: ContinuousCheckType? = null

    private val requestPhoneStatePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // Permission result is reflected on the next check invocation.
    }

    private enum class ContinuousCheckType {
        VPN,
        ACTIVE_CALL,
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MobileComplianceBasics.init(applicationContext)
        requestPhoneStatePermissionIfNeeded()

        continuousBanner = findViewById(R.id.continuousBanner)
        vpnOneTimeResult = findViewById(R.id.vpnOneTimeResult)
        vpnContinuousButton = findViewById(R.id.vpnContinuousButton)
        activeCallOneTimeResult = findViewById(R.id.activeCallOneTimeResult)
        activeCallContinuousButton = findViewById(R.id.activeCallContinuousButton)

        findViewById<Button>(R.id.vpnOneTimeButton).setOnClickListener {
            val result = MobileComplianceBasics.checkVpn()
            applyOneTimeResult(vpnOneTimeResult, result, ResultLabels.VPN)
        }

        vpnContinuousButton.setOnClickListener {
            if (vpnContinuousRunning) {
                stopVpnContinuous()
            } else {
                startVpnContinuous()
            }
        }

        findViewById<Button>(R.id.activeCallOneTimeButton).setOnClickListener {
            requestPhoneStatePermissionIfNeeded()
            val result = MobileComplianceBasics.checkActiveCall()
            applyOneTimeResult(activeCallOneTimeResult, result, ResultLabels.ACTIVE_CALL)
        }

        activeCallContinuousButton.setOnClickListener {
            if (activeCallContinuousRunning) {
                stopActiveCallContinuous()
            } else {
                requestPhoneStatePermissionIfNeeded()
                startActiveCallContinuous()
            }
        }
    }

    override fun onDestroy() {
        if (vpnContinuousRunning) {
            MobileComplianceBasics.stopVpnCheck()
        }
        if (activeCallContinuousRunning) {
            MobileComplianceBasics.stopActiveCallCheck()
        }
        super.onDestroy()
    }

    private fun requestPhoneStatePermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPhoneStatePermission.launch(Manifest.permission.READ_PHONE_STATE)
        }
    }

    private fun startVpnContinuous() {
        stopActiveCallContinuousIfRunning()
        vpnContinuousRunning = true
        continuousCheckType = ContinuousCheckType.VPN
        vpnContinuousButton.isSelected = true
        vpnContinuousButton.alpha = 0.7f
        continuousBanner.visibility = View.VISIBLE

        MobileComplianceBasics.startVpnCheck({ result ->
            applyContinuousResult(result, ResultLabels.VPN)
        })
    }

    private fun stopVpnContinuous() {
        MobileComplianceBasics.stopVpnCheck()
        vpnContinuousRunning = false
        if (continuousCheckType == ContinuousCheckType.VPN) {
            continuousCheckType = null
            continuousBanner.visibility = View.GONE
        }
        vpnContinuousButton.isSelected = false
        vpnContinuousButton.alpha = 1.0f
    }

    private fun startActiveCallContinuous() {
        stopVpnContinuousIfRunning()
        activeCallContinuousRunning = true
        continuousCheckType = ContinuousCheckType.ACTIVE_CALL
        activeCallContinuousButton.isSelected = true
        activeCallContinuousButton.alpha = 0.7f
        continuousBanner.visibility = View.VISIBLE

        MobileComplianceBasics.startActiveCallCheck({ result ->
            applyContinuousResult(result, ResultLabels.ACTIVE_CALL)
        })
    }

    private fun stopActiveCallContinuous() {
        MobileComplianceBasics.stopActiveCallCheck()
        activeCallContinuousRunning = false
        if (continuousCheckType == ContinuousCheckType.ACTIVE_CALL) {
            continuousCheckType = null
            continuousBanner.visibility = View.GONE
        }
        activeCallContinuousButton.isSelected = false
        activeCallContinuousButton.alpha = 1.0f
    }

    private fun stopVpnContinuousIfRunning() {
        if (vpnContinuousRunning) {
            stopVpnContinuous()
        }
    }

    private fun stopActiveCallContinuousIfRunning() {
        if (activeCallContinuousRunning) {
            stopActiveCallContinuous()
        }
    }

    private fun applyOneTimeResult(textView: TextView, result: Int, labels: ResultLabels) {
        textView.text = resultLabel(result, labels)
        textView.setTextColor(resultColor(result))
    }

    private fun applyContinuousResult(result: Int, labels: ResultLabels) {
        continuousBanner.text = resultLabel(result, labels)
        continuousBanner.setTextColor(resultColor(result))
        continuousBanner.setBackgroundColor(resultBackgroundColor(result))
    }

    private fun resultLabel(result: Int, labels: ResultLabels): String =
        when (result) {
            MCBResult.MCB_COMPLIANT -> getString(labels.compliant)
            MCBResult.MCB_NON_COMPLIANT -> getString(labels.nonCompliant)
            else -> getString(R.string.result_undefined)
        }

    private fun resultColor(result: Int): Int =
        when (result) {
            MCBResult.MCB_COMPLIANT -> Color.parseColor("#1B5E20")
            MCBResult.MCB_NON_COMPLIANT -> Color.parseColor("#B71C1C")
            else -> Color.parseColor("#616161")
        }

    private fun resultBackgroundColor(result: Int): Int =
        when (result) {
            MCBResult.MCB_COMPLIANT -> Color.parseColor("#C8E6C9")
            MCBResult.MCB_NON_COMPLIANT -> Color.parseColor("#FFCDD2")
            else -> Color.parseColor("#EEEEEE")
        }

    private enum class ResultLabels(val compliant: Int, val nonCompliant: Int) {
        VPN(R.string.result_compliant, R.string.result_non_compliant),
        ACTIVE_CALL(R.string.result_active_call_compliant, R.string.result_active_call_non_compliant),
    }
}
