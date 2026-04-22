package com.icsfl.rfsmart.honeywell;

import android.content.Context;
import android.util.Log;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.PluginResult;

import org.json.JSONArray;
import org.json.JSONException;

import com.honeywell.aidc.AidcManager;
import com.honeywell.aidc.AidcManager.CreatedCallback;
import com.honeywell.aidc.BarcodeFailureEvent;
import com.honeywell.aidc.BarcodeReadEvent;
import com.honeywell.aidc.BarcodeReader;
import com.honeywell.aidc.ScannerUnavailableException;
import com.honeywell.aidc.ScannerNotClaimedException;

import java.util.HashMap;
import java.util.Map;

public class HoneywellScannerPlugin extends CordovaPlugin implements BarcodeReader.BarcodeListener {
    private static final String TAG = "HoneywellScanner";
    private BarcodeReader barcodeReader;
    private AidcManager manager;
    private CallbackContext callbackContext;

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {

        super.initialize(cordova, webView);

        Context context = cordova.getActivity().getApplicationContext();
        AidcManager.create(context, new CreatedCallback() {
            @Override
            public void onCreated(AidcManager aidcManager) {
                manager = aidcManager;
                barcodeReader = manager.createBarcodeReader();
                if (barcodeReader != null) {
                    Map<String, Object> properties = new HashMap<>();
                    // Set Symbologies On/Off
                    properties.put(BarcodeReader.PROPERTY_CODE_128_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_GS1_128_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_QR_CODE_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_CODE_39_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_DATAMATRIX_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_UPC_A_ENABLE, true);
                    properties.put(BarcodeReader.PROPERTY_EAN_13_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_EAN_8_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_AZTEC_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_CODABAR_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_INTERLEAVED_25_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_PDF_417_ENABLED, true);
                    // Set Max Code 39 barcode length
                    properties.put(BarcodeReader.PROPERTY_CODE_39_MAXIMUM_LENGTH, 10);
                    // Turn on center decoding
                    properties.put(BarcodeReader.PROPERTY_CENTER_DECODE, false);
                    // Disable bad read response, handle in onFailureEvent
                    properties.put(BarcodeReader.PROPERTY_NOTIFICATION_BAD_READ_ENABLED, false);

                    // Also send the EAN-13 and EAN-8 check digit within the payload.
                    properties.put(BarcodeReader.PROPERTY_EAN_13_CHECK_DIGIT_TRANSMIT_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_EAN_8_CHECK_DIGIT_TRANSMIT_ENABLED, true);
                    properties.put(BarcodeReader.PROPERTY_UPC_A_CHECK_DIGIT_TRANSMIT_ENABLED, true);

                    // If this is not set to true, an EAN-13 starting with 00 will have the first zero removed.
                    properties.put(BarcodeReader.PROPERTY_UPC_A_TRANSLATE_EAN13, true);

                    // Apply the settings
                    barcodeReader.setProperties(properties);
                    barcodeReader.addBarcodeListener(HoneywellScannerPlugin.this);
                    try {
                        barcodeReader.claim();
                    } catch (ScannerUnavailableException e) {
                        Log.e(TAG, "Scanner unavailable during initialization", e);
                    }
                }
            }
        });
    }

    @Override
    public boolean execute(String action, final JSONArray args, final CallbackContext callbackContext)
    throws JSONException {
        if (action.equals("softwareTriggerStart")) {
            if (barcodeReader != null) {
                try {
                    barcodeReader.softwareTrigger(true);
                } catch (ScannerNotClaimedException e) {
                    Log.e(TAG, "Scanner not claimed during softwareTriggerStart", e);
                    NotifyError("ScannerNotClaimedException");
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during softwareTriggerStart", e);
                 NotifyError("ScannerUnavailableException");
                }
            }
        } else if (action.equals("softwareTriggerStop")) {
            if (barcodeReader != null) {
                try {
                    barcodeReader.softwareTrigger(false);
                } catch (ScannerNotClaimedException e) {
                    Log.e(TAG, "Scanner not claimed during softwareTriggerStop", e);
                    NotifyError("ScannerNotClaimedException");
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during softwareTriggerStop", e);
                 NotifyError("ScannerUnavailableException");
                }
            }
        } else if (action.equals("listen") ) {
            this.callbackContext = callbackContext;
            PluginResult result = new PluginResult(PluginResult.Status.NO_RESULT);
            result.setKeepCallback(true);
            this.callbackContext.sendPluginResult(result);
            if (barcodeReader != null) {
                try {
                   barcodeReader.softwareTrigger(false);
                } catch (ScannerNotClaimedException e) {
                    Log.e(TAG, "Scanner not claimed during listen", e);
                    NotifyError("ScannerNotClaimedException2");
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during listen", e);
                     NotifyError("ScannerUnavailableException2");
                }
            }
        } else if (action.equals("claim")) {
            if (barcodeReader != null) {
                try {
                    barcodeReader.claim();
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during claim", e);
                    NotifyError("Scanner unavailable");
                }
            }
            if (barcodeReader != null) {
                try {
                   barcodeReader.softwareTrigger(false);
                } catch (ScannerNotClaimedException e) {
                    Log.e(TAG, "Scanner not claimed during claim", e);
                    NotifyError("ScannerNotClaimedException2");
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during claim softwareTrigger", e);
                     NotifyError("ScannerUnavailableException2");
                }
            }
        } else if (action.equals("release")) {
            if (barcodeReader != null) {
                barcodeReader.release();
            }
            if (barcodeReader != null) {
                try {
                   barcodeReader.softwareTrigger(false);
                } catch (ScannerNotClaimedException e) {
                    Log.e(TAG, "Scanner not claimed during release", e);
                    NotifyError("ScannerNotClaimedException2");
                } catch (ScannerUnavailableException e) {
                    Log.e(TAG, "Scanner unavailable during release", e);
                     NotifyError("ScannerUnavailableException2");
                }
            }
         } else {
            callbackContext.error("Unknown action: " + action);
            return false;
        }
        return true;
    }

    @Override
    public void onBarcodeEvent(BarcodeReadEvent barcodeReadEvent) {
        if (this.callbackContext != null) {
            PluginResult result = new PluginResult(PluginResult.Status.OK, barcodeReadEvent.getBarcodeData());
            result.setKeepCallback(true);
            this.callbackContext.sendPluginResult(result);
        }
        if (barcodeReader != null) {
            try {
                barcodeReader.softwareTrigger(false);
            } catch (ScannerNotClaimedException e) {
                Log.e(TAG, "Scanner not claimed during onBarcodeEvent", e);
                NotifyError("ScannerNotClaimedException2");
            } catch (ScannerUnavailableException e) {
                Log.e(TAG, "Scanner unavailable during onBarcodeEvent", e);
                    NotifyError("ScannerUnavailableException2");
            }
        }
    }

    @Override
    public void onFailureEvent(BarcodeFailureEvent barcodeFailureEvent) {
        NotifyError("Scan has failed");
        if (barcodeReader != null) {
            try {
                barcodeReader.softwareTrigger(false);
            } catch (ScannerNotClaimedException e) {
                Log.e(TAG, "Scanner not claimed during onFailureEvent", e);
                NotifyError("ScannerNotClaimedException2");
            } catch (ScannerUnavailableException e) {
                Log.e(TAG, "Scanner unavailable during onFailureEvent", e);
                    NotifyError("ScannerUnavailableException2");
            }
        }
    }

    @Override
    public void onResume(boolean multitasking) {
        super.onResume(multitasking);
        if (barcodeReader != null) {
            try {
                barcodeReader.claim();
            } catch (ScannerUnavailableException e) {
                Log.e(TAG, "Scanner unavailable during onResume claim", e);
                NotifyError("The scanner is unavailable");
            }
        }
        if (barcodeReader != null) {
            try {
                barcodeReader.softwareTrigger(false);
            } catch (ScannerNotClaimedException e) {
                Log.e(TAG, "Scanner not claimed during onResume", e);
                NotifyError("ScannerNotClaimedException2");
            } catch (ScannerUnavailableException e) {
                Log.e(TAG, "Scanner unavailable during onResume softwareTrigger", e);
                    NotifyError("ScannerUnavailableException2");
            }
        }
    }

    @Override
    public void onPause(boolean multitasking) {
        super.onPause(multitasking);
        if (barcodeReader != null) {
            barcodeReader.release();
        }
        if (barcodeReader != null) {
            try {
                barcodeReader.softwareTrigger(false);
            } catch (ScannerNotClaimedException e) {
                Log.e(TAG, "Scanner not claimed during onPause", e);
                NotifyError("ScannerNotClaimedException2");
            } catch (ScannerUnavailableException e) {
                Log.e(TAG, "Scanner unavailable during onPause", e);
                    NotifyError("ScannerUnavailableException2");
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (barcodeReader != null) {
            barcodeReader.close();
            barcodeReader = null;
        }

        if (manager != null) {
            manager.close();
        }
    }

    private void NotifyError(String error) {
        if (this.callbackContext != null) {
            PluginResult result = new PluginResult(PluginResult.Status.ERROR, error);
            result.setKeepCallback(true);
            this.callbackContext.sendPluginResult(result);
        }
    }
}