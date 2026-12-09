package com.erd.ai;

import android.net.Uri;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

/**
 * WebView integration for ERD AI.
 *
 * Only microphone capture is requested by the current application. The
 * Activity checks the Android runtime permission before granting it to WebView.
 * File chooser requests are forwarded to the Activity Result API in Kotlin.
 */
public final class ErdChromeClient extends WebChromeClient {

    public interface Host {
        void onAudioPermissionRequest(PermissionRequest request);

        void onChooseFile(
                ValueCallback<Uri[]> callback,
                FileChooserParams chooserParams
        );
    }

    private final Host host;

    public ErdChromeClient(Host host) {
        this.host = host;
    }

    @Override
    public void onPermissionRequest(PermissionRequest request) {
        if (host == null || request == null) {
            if (request != null) request.deny();
            return;
        }

        boolean requestsAudio = false;
        for (String resource : request.getResources()) {
            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                requestsAudio = true;
                break;
            }
        }

        if (requestsAudio) {
            host.onAudioPermissionRequest(request);
        } else {
            // Do not automatically grant camera, screen-capture, or other
            // WebView permissions that the current app does not need.
            request.deny();
        }
    }

    @Override
    public boolean onShowFileChooser(
            WebView webView,
            ValueCallback<Uri[]> filePathCallback,
            FileChooserParams fileChooserParams
    ) {
        if (host == null) {
            filePathCallback.onReceiveValue(null);
            return true;
        }

        host.onChooseFile(filePathCallback, fileChooserParams);
        return true;
    }
}
