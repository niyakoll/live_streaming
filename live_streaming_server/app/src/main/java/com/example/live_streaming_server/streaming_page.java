package com.example.live_streaming_server;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.Camera;
import android.os.Bundle;

import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class streaming_page extends AppCompatActivity {
    TextView logTextView;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private Thread frameCaptureThread;
    private boolean isRunning = false;
    private boolean isCapturingFrames = false;


    private PreviewView previewView;
    private ProcessCameraProvider cameraProvider;
    private final List<OutputStream> connectedClients =
            Collections.synchronizedList(new ArrayList<>());
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_streaming_page);

        logTextView = findViewById(R.id.log_text);
        Button stopStreamingButton = findViewById(R.id.stop_streaming_button);
        previewView = findViewById(R.id.preview_view);


        appendLog("Streaming page opened - ready for server...");

        startServer();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            appendLog("Requesting camera permission...");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST_CODE);
        } else {
            startCameraPreview();   // permission already granted
        }


        stopStreamingButton.setOnClickListener(v -> {
            appendLog("STOP STREAMING clicked - returning to control room");
            stopServer();
            finish();   // closes this activity and returns to previous screen
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                appendLog("Camera permission granted by user");
                startCameraPreview();
            } else {
                appendLog("Camera permission denied by user - preview cannot start");
            }
        }
    }
    private void startCameraPreview() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();

                // Build Preview use case
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Use back camera
                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build();

                // Bind to lifecycle
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(
                        (LifecycleOwner) this,
                        cameraSelector,
                        preview);
                startFrameCapture();

                appendLog("CameraX preview started successfully - live view is now ON");

            } catch (ExecutionException | InterruptedException e) {
                appendLog("CameraX failed to start: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }
    private void startFrameCapture() {
        isCapturingFrames = true;
        frameCaptureThread = new Thread(() -> {
            while (isCapturingFrames && isRunning) {
                try {
                    // Capture bitmap safely on main thread
                    runOnUiThread(() -> {
                        Bitmap bitmap = previewView.getBitmap();
                        if (bitmap != null) {
                            // Compress to JPEG in background thread
                            new Thread(() -> {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);  // 75 = good balance
                                byte[] jpegBytes = baos.toByteArray();
                                sendFrameToAllClients(jpegBytes);

                                appendLog("Captured frame: " + jpegBytes.length + " bytes");
                                // TODO Step 4: send jpegBytes to clients
                            }).start();
                        }
                    });

                    Thread.sleep(66);  // ~15 fps
                } catch (InterruptedException e) {
                    // Normal when stopping
                } catch (Exception e) {
                    appendLog("Frame capture error: " + e.getMessage());
                }
            }
        });
        frameCaptureThread.start();
    }
    private void sendFrameToAllClients(byte[] jpegBytes) {
        synchronized (connectedClients) {
            connectedClients.removeIf(out -> {  // remove dead clients
                try {
                    // Send 4-byte length first (big-endian)
                    byte[] lengthBytes = new byte[4];
                    lengthBytes[0] = (byte) ((jpegBytes.length >> 24) & 0xFF);
                    lengthBytes[1] = (byte) ((jpegBytes.length >> 16) & 0xFF);
                    lengthBytes[2] = (byte) ((jpegBytes.length >> 8) & 0xFF);
                    lengthBytes[3] = (byte) (jpegBytes.length & 0xFF);

                    out.write(lengthBytes);
                    out.write(jpegBytes);
                    out.flush();
                    return false; // keep client
                } catch (IOException e) {
                    return true; // remove dead client
                }
            });
        }
    }
    private void startServer(){
        isRunning = true;
        serverThread = new Thread(()->{
            try{
                serverSocket = new ServerSocket(8080);
                appendLog("Server started on port 8080 - waiting for clients...");
                while (isRunning){
                    Socket clientSocket = serverSocket.accept();
                    String clientIp = clientSocket.getInetAddress().getHostAddress();
                    appendLog("Client connected from " + clientIp);
                }

            }catch(IOException e){
                if (isRunning){
                    appendLog("Server Error: " + e.getMessage());
                }
            }
        });
        serverThread.start();
    }
    private void stopServer(){
        isRunning = false;
        try{
            if(serverSocket != null && !serverSocket.isClosed()){
                serverSocket.close();
                appendLog("Server socket closed");
            }
        }catch (IOException e){
            appendLog("Error closing server: " + e.getMessage());
        }
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
            appendLog("CameraX preview unbound");
        }
    }
    private void appendLog(String message) {
        runOnUiThread(() -> {
            String currentText = logTextView.getText().toString();
            logTextView.setText(currentText + "\n• " + message);
            // logTextView.post(() -> logTextView.scrollTo(0, logTextView.getBottom()));
        });
    }
}