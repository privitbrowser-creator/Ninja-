package com.system.sync.modules;

import android.content.Context;
import android.graphics.ImageFormat;
import android.hardware.camera2.*;
import android.media.Image;
import android.media.ImageReader;
import android.os.Handler;
import android.os.HandlerThread;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

public class CameraModule {
    public interface CamCallback { void onPhoto(byte[] data); }
    private final Context ctx;
    public CameraModule(Context c) { ctx = c; }

    public void capture(final boolean isFront, final CamCallback cb) {
        new Thread(() -> {
            HandlerThread ht = new HandlerThread("cam");
            ht.start();
            Handler h = new Handler(ht.getLooper());
            CameraDevice[] dev = new CameraDevice[1];
            ImageReader[] rdr = new ImageReader[1];
            final CountDownLatch latch = new CountDownLatch(1);
            final byte[][] result = new byte[1][];

            try {
                CameraManager cm = (CameraManager) ctx.getSystemService(Context.CAMERA_SERVICE);
                String camId = null;
                int target = isFront ? CameraCharacteristics.LENS_FACING_FRONT : CameraCharacteristics.LENS_FACING_BACK;
                
                for (String id : cm.getCameraIdList()) {
                    Integer f = cm.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING);
                    if (f != null && f == target) { camId = id; break; }
                }
                if (camId == null) { cb.onPhoto(null); return; }

                android.util.Size sz = null;
                for (android.util.Size s : cm.getCameraCharacteristics(camId).get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP).getOutputSizes(ImageFormat.JPEG)) {
                    if (sz == null || (s.getWidth() * s.getHeight() > sz.getWidth() * sz.getHeight())) sz = s;
                }

                rdr[0] = ImageReader.newInstance(sz.getWidth(), sz.getHeight(), ImageFormat.JPEG, 2);
                rdr[0].setOnImageAvailableListener(r -> {
                    Image img = r.acquireNextImage();
                    if (img != null) {
                        ByteBuffer buf = img.getPlanes()[0].getBuffer();
                        result[0] = new byte[buf.remaining()];
                        buf.get(result[0]);
                        img.close();
                    }
                    latch.countDown();
                }, h);

                cm.openCamera(camId, new CameraDevice.StateCallback() {
                    @Override public void onOpened(CameraDevice camera) {
                        dev[0] = camera;
                        try {
                            camera.createCaptureSession(Arrays.asList(rdr[0].getSurface()), new CameraCaptureSession.StateCallback() {
                                @Override public void onConfigured(CameraCaptureSession s) {
                                    try {
                                        CaptureRequest.Builder b = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                                        b.addTarget(rdr[0].getSurface());
                                        s.capture(b.build(), null, h);
                                    } catch (Exception e) { latch.countDown(); }
                                }
                                @Override public void onConfigureFailed(CameraCaptureSession s) { latch.countDown(); }
                            }, h);
                        } catch (Exception e) { latch.countDown(); }
                    }
                    @Override public void onDisconnected(CameraDevice camera) { latch.countDown(); }
                    @Override public void onError(CameraDevice camera, int err) { latch.countDown(); }
                }, h);

                latch.await();
                if (dev[0] != null) dev[0].close();
                cb.onPhoto(result[0]);
            } catch (Exception e) {
                cb.onPhoto(null);
            } finally {
                if (rdr[0] != null) rdr[0].close();
                ht.quitSafely();
            }
        }).start();
    }
}