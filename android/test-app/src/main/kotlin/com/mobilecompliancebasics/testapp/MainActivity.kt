package com.mobilecompliancebasics.testapp

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.mobilecompliancebasics.sdk.MCBResult
import com.mobilecompliancebasics.sdk.MobileComplianceBasics

class MainActivity : AppCompatActivity() {
    private lateinit var continuousBanner: TextView
    private lateinit var vpnOneTimeResult: TextView
    private lateinit var vpnContinuousButton: Button

    private var vpnContinuousRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MobileComplianceBasics.init(applicationContext)

        continuousBanner = findViewById(R.id.continuousBanner)
        vpnOneTimeResult = findViewById(R.id.vpnOneTimeResult)
        vpnContinuousButton = findViewById(R.id.vpnContinuousButton)

        findViewById<Button>(R.id.vpnOneTimeButton).setOnClickListener {
            val result = MobileComplianceBasics.checkVpn()
            applyOneTimeResult(result)
        }

        vpnContinuousButton.setOnClickListener {
            if (vpnContinuousRunning) {
                stopVpnContinuous()
            } else {
                startVpnContinuous()
            }
        }
    }

    override fun onDestroy() {
        if (vpnContinuousRunning) {
            MobileComplianceBasics.stopVpnCheck()
        }
        super.onDestroy()
    }

    private fun startVpnContinuous() {
        vpnContinuousRunning = true
        vpnContinuousButton.isSelected = true
        vpnContinuousButton.alpha = 0.7f
        continuousBanner.visibility = View.VISIBLE

        MobileComplianceBasics.startVpnCheck({ result ->
            applyContinuousResult(result)
        })
    }

    private fun stopVpnContinuous() {
        MobileComplianceBasics.stopVpnCheck()
        vpnContinuousRunning = false
        vpnContinuousButton.isSelected = false
        vpnContinuousButton.alpha = 1.0f
        continuousBanner.visibility = View.GONE
    }

    private fun applyOneTimeResult(result: Int) {
        vpnOneTimeResult.text = resultLabel(result)
        vpnOneTimeResult.setTextColor(resultColor(result))
    }

    private fun applyContinuousResult(result: Int) {
        continuousBanner.text = resultLabel(result)
        continuousBanner.setTextColor(resultColor(result))
        continuousBanner.setBackgroundColor(resultBackgroundColor(result))
    }

    private fun resultLabel(result: Int): String =
        when (result) {
            MCBResult.MCB_COMPLIANT -> getString(R.string.result_compliant)
            MCBResult.MCB_NON_COMPLIANT -> getString(R.string.result_non_compliant)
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
}
