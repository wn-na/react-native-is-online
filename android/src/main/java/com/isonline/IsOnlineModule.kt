package com.isonline

import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.facebook.react.bridge.*
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.WritableMap
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.modules.core.DeviceEventManagerModule
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.util.concurrent.Executors

@ReactModule(name = IsOnlineModule.NAME)
class IsOnlineModule(reactContext: ReactApplicationContext) : NativeIsOnlineSpec(reactContext) {

    private var timerHandler: Handler? = null
    private var isRunning = false

    override fun getName(): String {
        return NAME
    }

    private fun log(message: String) {
        println("[react-native-is-online] $message")
    }

    @ReactMethod(isBlockingSynchronousMethod = true)
    override fun start(url: String, timer: Double) {
        stop()
        val safeInterval = if (timer <= 0) 60 else timer.toInt()

        log("start, url: $url, timer: $timer, safeInterval: $safeInterval")
        isRunning = true

        // Initial check
        checkStatus(url) { result -> sendEvent("reportEvent", result) }

        // Start periodic checks
        timerHandler = Handler(Looper.getMainLooper())
        timerHandler?.post(
                object : Runnable {
                    override fun run() {
                        if (isRunning) {
                            checkStatus(url) { result -> sendEvent("reportEvent", result) }
                            timerHandler?.postDelayed(this, (safeInterval * 1000).toLong())
                        }
                    }
                }
        )
    }

    @ReactMethod(isBlockingSynchronousMethod = true)
    override fun stop() {
        log("stop")
        isRunning = false
        timerHandler?.removeCallbacksAndMessages(null)
        timerHandler = null
    }

    @ReactMethod
    override fun getReport(url: String, promise: Promise) {
        checkStatus(url) { result ->
            log("getReport. url: $url, result: $result")
            promise.resolve(result)
        }
    }

    private fun dnsCheck(host: String): Boolean {
        return try {
            val address = InetAddress.getByName(host)
            log("dnsCheck success. host: $host")
            true
        } catch (e: Exception) {
            log("dnsCheck failed. host: $host, Error: ${e.message}")
            false
        }
    }

    private fun checkStatus(urlString: String, callback: (WritableMap) -> Unit) {
        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val uri = Uri.parse(urlString)
                val host = uri.host ?: ""
                val checkDNS = dnsCheck(host)

                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 20000
                connection.readTimeout = 20000
                connection.requestMethod = "GET"

                val result =
                        Arguments.createMap().apply {
                            putBoolean("checkDNS", checkDNS)
                            putBoolean("connected", false)
                        }

                val responseCode = connection.responseCode
                result.putInt("statusCode", responseCode)

                if (responseCode in 200..399) {
                    result.putBoolean("connected", true)
                }

                connection.disconnect()

                log("checkStatus. url: $urlString, result: $result")
                callback(result)
            } catch (e: Exception) {
                val result =
                        Arguments.createMap().apply {
                            putBoolean("checkDNS", false)
                            putBoolean("connected", false)
                            putInt("statusCode", 0)
                            putInt("errorCode", -1)
                            putString("error", e.message ?: "Unknown error")
                            putString("errorName", e.javaClass.name)
                        }
                log("checkStatus error. url: $urlString, error: ${e.message}")
                callback(result)
            }
        }
    }

    @ReactMethod fun addListener(eventName: String) {}

    @ReactMethod fun removeListeners(count: Double) {}

    private fun sendEvent(eventName: String, params: WritableMap?) {
        log("sendEvent. eventName: $eventName, params: $params")
        reactApplicationContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                .emit(eventName, params)
    }

    companion object {
        const val NAME = "IsOnline"
    }
}
