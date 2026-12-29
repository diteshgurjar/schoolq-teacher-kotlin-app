package com.educore.teacher.ui.face

import android.annotation.SuppressLint
import android.content.Context
import android.util.Base64
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

sealed class FaceExtractOutcome {
    data class Success(val descriptor: List<Double>) : FaceExtractOutcome()
    data class Failure(val reason: String) : FaceExtractOutcome()
}

/**
 * Extracts exact 128-D @vladmandic/face-api descriptors locally from APK-bundled models
 * (`assets/faceapi/`), matching the School ERP's `face_descriptors` table with zero external API keys.
 */
class FaceDescriptorEngine(private val appContext: Context) {

    private var webView: WebView? = null
    private var readyDeferred = CompletableDeferred<Boolean>()
    private val pendingCalls = ConcurrentHashMap<String, CompletableDeferred<FaceExtractOutcome>>()

    @Volatile
    private var initStarted = false

    @Volatile
    private var lastEngineError: String = ""

    fun acquireHostWebView(hostContext: Context): WebView {
        val existing = webView
        if (existing != null) return existing
        val created = createConfiguredWebView(hostContext)
        webView = created
        return created
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createConfiguredWebView(hostContext: Context): WebView {
        if (initStarted) {
            webView?.let { return it }
        }
        initStarted = true
        lastEngineError = ""
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(appContext))
            .build()

        return WebView(hostContext).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            layout(0, 0, 512, 512)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            addJavascriptInterface(
                object {
                    @JavascriptInterface
                    fun onEngineReady(ok: Boolean, errMsg: String) {
                        if (!ok && errMsg.isNotBlank()) {
                            lastEngineError = errMsg
                        }
                        if (!readyDeferred.isCompleted) readyDeferred.complete(ok)
                    }

                    @JavascriptInterface
                    fun onDescriptorResult(callId: String, jsonArrayOrEmpty: String, errMsg: String) {
                        val def = pendingCalls.remove(callId) ?: return
                        if (jsonArrayOrEmpty.isBlank()) {
                            val msg = errMsg.ifBlank {
                                "No clear face detected in frame. Look straight into bright light and retry."
                            }
                            def.complete(FaceExtractOutcome.Failure(msg))
                            return
                        }
                        val parsed = runCatching {
                            val arr = JSONArray(jsonArrayOrEmpty)
                            if (arr.length() == 128) List(128) { i -> arr.getDouble(i) } else null
                        }.getOrNull()
                        if (parsed != null) {
                            def.complete(FaceExtractOutcome.Success(parsed))
                        } else {
                            def.complete(FaceExtractOutcome.Failure("Invalid 128-D face vector returned by scanner."))
                        }
                    }
                },
                "FaceBridge"
            )
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                    if (consoleMessage?.messageLevel() == ConsoleMessage.MessageLevel.ERROR) {
                        val txt = consoleMessage.message().orEmpty()
                        if (txt.isNotBlank() && lastEngineError.isBlank()) {
                            lastEngineError = txt.take(180)
                        }
                    }
                    return super.onConsoleMessage(consoleMessage)
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url ?: return null
                    if (url.host != WebViewAssetLoader.DEFAULT_DOMAIN) {
                        return super.shouldInterceptRequest(view, request)
                    }
                    val path = url.path.orEmpty()
                    if (path == "/assets/faceapi/extractor.html") {
                        return WebResourceResponse(
                            "text/html",
                            "UTF-8",
                            200,
                            "OK",
                            mapOf("Access-Control-Allow-Origin" to "*", "Cache-Control" to "no-store"),
                            ByteArrayInputStream(EXTRACTOR_HTML.toByteArray(StandardCharsets.UTF_8))
                        )
                    }
                    val assetResp = assetLoader.shouldInterceptRequest(url) ?: return null
                    val forcedMime = when {
                        path.endsWith(".js", ignoreCase = true) -> "application/javascript"
                        path.endsWith(".json", ignoreCase = true) -> "application/json"
                        path.endsWith(".bin", ignoreCase = true) -> "application/octet-stream"
                        else -> assetResp.mimeType ?: "application/octet-stream"
                    }
                    val headers = HashMap(assetResp.responseHeaders ?: emptyMap())
                    headers["Access-Control-Allow-Origin"] = "*"
                    headers["Cache-Control"] = "no-store"
                    return WebResourceResponse(
                        forcedMime,
                        assetResp.encoding ?: "UTF-8",
                        assetResp.statusCode.takeIf { it > 0 } ?: 200,
                        assetResp.reasonPhrase ?: "OK",
                        headers,
                        assetResp.data
                    )
                }
            }
            onResume()
            resumeTimers()
            loadUrl(EXTRACTOR_URL)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    suspend fun ensureInitialized(): Boolean = withContext(Dispatchers.Main) {
        if (readyDeferred.isCompleted) {
            val prev = readyDeferred.await()
            if (prev) return@withContext true
            readyDeferred = CompletableDeferred()
            initStarted = false
            webView?.destroy()
            webView = null
        }
        if (webView == null) {
            webView = createConfiguredWebView(appContext.applicationContext)
        }
        val ok = withTimeoutOrNull(30_000L) { readyDeferred.await() } ?: false
        if (!ok && lastEngineError.isBlank()) {
            lastEngineError = "Offline face model engine timed out while initializing."
        }
        ok
    }

    suspend fun extractDescriptorDetailed(imageBytes: ByteArray): FaceExtractOutcome {
        val b64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        return extractDescriptorFromDataUri("data:image/jpeg;base64,$b64")
    }

    private suspend fun extractDescriptorFromDataUri(dataUri: String): FaceExtractOutcome {
        if (!ensureInitialized()) {
            val err = lastEngineError.ifBlank { "Offline biometric face models could not initialize." }
            return FaceExtractOutcome.Failure("Face scanner error: $err")
        }
        val callId = java.util.UUID.randomUUID().toString()
        val deferred = CompletableDeferred<FaceExtractOutcome>()
        pendingCalls[callId] = deferred

        withContext(Dispatchers.Main) {
            val wv = webView
            if (wv == null) {
                pendingCalls.remove(callId)?.complete(FaceExtractOutcome.Failure("Face scanner WebView unavailable."))
            } else {
                val qId = JSONObject.quote(callId)
                val qUri = JSONObject.quote(dataUri)
                wv.evaluateJavascript("window.extractFace128($qId, $qUri);", null)
            }
        }
        val out = withTimeoutOrNull(25_000L) { deferred.await() }
            ?: FaceExtractOutcome.Failure("Face scan timed out on device. Hold steady in good lighting and retry.")
        pendingCalls.remove(callId)
        return out
    }

    fun destroy() {
        pendingCalls.values.forEach {
            it.complete(FaceExtractOutcome.Failure("Scanner closed."))
        }
        pendingCalls.clear()
        webView?.stopLoading()
        webView?.destroy()
        webView = null
    }

    private companion object {
        const val EXTRACTOR_URL = "https://appassets.androidplatform.net/assets/faceapi/extractor.html"

        val EXTRACTOR_HTML = """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8"/>
<script src="https://appassets.androidplatform.net/assets/faceapi/face-api.js"></script>
</head>
<body>
<script>
(async function(){
  const MODEL_URL = 'https://appassets.androidplatform.net/assets/faceapi/model';
  let modelsOk = false;
  let initErr = '';
  try {
    if (typeof faceapi === 'undefined') {
      throw new Error('face-api.js script did not load');
    }
    if (faceapi.tf && typeof faceapi.tf.setBackend === 'function') {
      try {
        await faceapi.tf.setBackend('webgl');
        await faceapi.tf.ready();
      } catch (_wgErr) {
        try {
          await faceapi.tf.setBackend('cpu');
          await faceapi.tf.ready();
        } catch (_cpuErr) {}
      }
    }
    await Promise.all([
      faceapi.nets.tinyFaceDetector.loadFromUri(MODEL_URL),
      faceapi.nets.faceLandmark68Net.loadFromUri(MODEL_URL),
      faceapi.nets.faceRecognitionNet.loadFromUri(MODEL_URL)
    ]);
    try {
      const warm = document.createElement('canvas');
      warm.width = 160;
      warm.height = 160;
      const wCtx = warm.getContext('2d');
      wCtx.fillStyle = '#ddd';
      wCtx.fillRect(0, 0, 160, 160);
      await faceapi.detectSingleFace(warm, new faceapi.TinyFaceDetectorOptions({ inputSize: 160, scoreThreshold: 0.9 }));
      await faceapi.computeFaceDescriptor(warm);
    } catch (_w) {}
    modelsOk = true;
  } catch (e) {
    modelsOk = false;
    initErr = (e && e.message) ? String(e.message) : String(e);
  }
  if (window.FaceBridge) window.FaceBridge.onEngineReady(modelsOk, initErr);

  function isValidVec(desc) {
    if (!desc || desc.length !== 128) return false;
    let normSq = 0;
    for (let i = 0; i < 128; i++) {
      const v = desc[i];
      if (!Number.isFinite(v)) return false;
      normSq += v * v;
    }
    return normSq > 0.05;
  }

  async function runDetectPass(canvas, img, isPreCropped) {
    if (isPreCropped) {
      let det = await faceapi.detectSingleFace(
        img,
        new faceapi.TinyFaceDetectorOptions({ inputSize: 160, scoreThreshold: 0.20 })
      ).withFaceLandmarks().withFaceDescriptor();
      if (det && isValidVec(det.descriptor)) return det;

      det = await faceapi.detectSingleFace(
        canvas,
        new faceapi.TinyFaceDetectorOptions({ inputSize: 224, scoreThreshold: 0.14 })
      ).withFaceLandmarks().withFaceDescriptor();
      if (det && isValidVec(det.descriptor)) return det;
      return null;
    }

    let det = await faceapi.detectSingleFace(
      canvas,
      new faceapi.TinyFaceDetectorOptions({ inputSize: 320, scoreThreshold: 0.20 })
    ).withFaceLandmarks().withFaceDescriptor();
    if (det && isValidVec(det.descriptor)) return det;

    det = await faceapi.detectSingleFace(
      img,
      new faceapi.TinyFaceDetectorOptions({ inputSize: 416, scoreThreshold: 0.15 })
    ).withFaceLandmarks().withFaceDescriptor();
    return (det && isValidVec(det.descriptor)) ? det : null;
  }

  window.extractFace128 = async function(callId, dataUri) {
    try {
      if (!modelsOk) {
        window.FaceBridge.onDescriptorResult(callId, '', initErr || 'Models not loaded');
        return;
      }
      const img = new Image();
      await new Promise((res, rej) => {
        img.onload = res;
        img.onerror = () => rej(new Error('Failed to decode face image'));
        img.src = dataUri;
      });
      const isPreCropped = Math.max(img.width || 0, img.height || 0) <= 260;
      const scale = Math.min(1, 480 / Math.max(img.width || 1, img.height || 1));
      const drawW = Math.max(120, Math.round((img.width || 224) * scale));
      const drawH = Math.max(120, Math.round((img.height || 224) * scale));
      const margin = isPreCropped ? 1.24 : 1.40;
      const canvas = document.createElement('canvas');
      canvas.width = Math.max(200, Math.round(drawW * margin));
      canvas.height = Math.max(200, Math.round(drawH * margin));
      const ctx = canvas.getContext('2d');
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(0, 0, canvas.width, canvas.height);
      ctx.drawImage(img, (canvas.width - drawW) / 2, (canvas.height - drawH) / 2, drawW, drawH);

      let det = await runDetectPass(canvas, img, isPreCropped);
      if ((!det || !isValidVec(det.descriptor)) && faceapi.tf && typeof faceapi.tf.getBackend === 'function' && faceapi.tf.getBackend() !== 'cpu') {
        await faceapi.tf.setBackend('cpu');
        await faceapi.tf.ready();
        det = await runDetectPass(canvas, img, isPreCropped);
      }

      if (!det || !isValidVec(det.descriptor)) {
        window.FaceBridge.onDescriptorResult(callId, '', 'Could not extract facial landmarks from capture. Keep face centered in bright light.');
        return;
      }
      const arr = Array.from(det.descriptor).map(v => Number(v.toFixed(6)));
      window.FaceBridge.onDescriptorResult(callId, JSON.stringify(arr), '');
    } catch (e) {
      const msg = (e && e.message) ? String(e.message) : String(e);
      window.FaceBridge.onDescriptorResult(callId, '', msg);
    }
  };
})();
</script>
</body>
</html>
""".trimIndent()
    }
}
