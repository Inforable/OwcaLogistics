package com.owca.logistics.service;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class CameraService {
    private Webcam webcam;
    private boolean isCapturing = false;
    private Consumer<String> barcodeCallback;
    private Task<Void> cameraTask;
    
    public CameraService() {
        // Initialize webcam
        initializeWebcam();
    }
    
    private void initializeWebcam() {
        try {
            webcam = Webcam.getDefault();
            if (webcam != null) {
                webcam.setViewSize(WebcamResolution.VGA.getSize()); // 640x480
            }
        } catch (Exception e) {
            System.err.println("Failed to initialize webcam: " + e.getMessage());
        }
    }
    
    public boolean startCamera(ImageView imageView, Consumer<String> onBarcodeDetected) {
        this.barcodeCallback = onBarcodeDetected;
        
        if (webcam == null) {
            return false;
        }
        
        try {
            webcam.open();
            isCapturing = true;
            
            cameraTask = new Task<Void>() {
                @Override
                protected Void call() throws Exception {
                    while (isCapturing && !isCancelled()) {
                        try {
                            BufferedImage bufferedImage = webcam.getImage();
                            
                            if (bufferedImage != null) {
                                // Convert BufferedImage to JavaFX Image
                                Image fxImage = convertToFXImage(bufferedImage);
                                
                                Platform.runLater(() -> {
                                    imageView.setImage(fxImage);
                                    
                                    // Try to decode barcode
                                    String barcode = decodeBarcode(bufferedImage);
                                    if (barcode != null && barcodeCallback != null) {
                                        barcodeCallback.accept(barcode);
                                    }
                                });
                            }
                            
                            Thread.sleep(200); // 5 FPS to reduce CPU usage
                            
                        } catch (Exception e) {
                            System.err.println("Camera frame error: " + e.getMessage());
                        }
                    }
                    return null;
                }
            };
            
            Thread cameraThread = new Thread(cameraTask);
            cameraThread.setDaemon(true);
            cameraThread.start();
            
            return true;
            
        } catch (Exception e) {
            System.err.println("Failed to start camera: " + e.getMessage());
            return false;
        }
    }
    
    public void stopCamera() {
        isCapturing = false;
        
        if (cameraTask != null) {
            cameraTask.cancel();
        }
        
        if (webcam != null && webcam.isOpen()) {
            try {
                webcam.close();
            } catch (Exception e) {
                System.err.println("Error stopping camera: " + e.getMessage());
            }
        }
    }
    
    private Image convertToFXImage(BufferedImage bufferedImage) {
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();
        
        WritableImage fxImage = new WritableImage(width, height);
        var pixelWriter = fxImage.getPixelWriter();
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = bufferedImage.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                
                Color color = Color.rgb(r, g, b, a / 255.0);
                pixelWriter.setColor(x, y, color);
            }
        }
        
        return fxImage;
    }
    
    private String decodeBarcode(BufferedImage image) {
        try {
            // Create luminance source from BufferedImage
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            
            // Try to decode multiple barcode formats
            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(bitmap);
            
            String barcodeText = result.getText();
            
            // Validate if it's EAN-13 format
            if (barcodeText != null && barcodeText.matches("\\d{13}")) {
                return barcodeText;
            }
            
        } catch (Exception e) {
            // No barcode found or decoding failed
        }
        
        return null;
    }
    
    public boolean isCameraRunning() {
        return isCapturing;
    }
    
    public boolean isCameraAvailable() {
        return webcam != null;
    }
}

// Helper class for BufferedImage to LuminanceSource conversion
class BufferedImageLuminanceSource extends LuminanceSource {
    private final BufferedImage image;
    private final int left;
    private final int top;

    public BufferedImageLuminanceSource(BufferedImage image) {
        this(image, 0, 0, image.getWidth(), image.getHeight());
    }

    public BufferedImageLuminanceSource(BufferedImage image, int left, int top, int width, int height) {
        super(width, height);
        
        int sourceWidth = image.getWidth();
        int sourceHeight = image.getHeight();
        if (left + width > sourceWidth || top + height > sourceHeight) {
            throw new IllegalArgumentException("Crop rectangle does not fit within image data.");
        }
        
        this.image = image;
        this.left = left;
        this.top = top;
    }

    @Override
    public byte[] getRow(int y, byte[] row) {
        if (y < 0 || y >= getHeight()) {
            throw new IllegalArgumentException("Requested row is outside the image: " + y);
        }
        int width = getWidth();
        if (row == null || row.length < width) {
            row = new byte[width];
        }
        
        int offset = (top + y) * image.getWidth() + left;
        for (int x = 0; x < width; x++) {
            int pixel = image.getRGB(left + x, top + y);
            int luminance = (306 * ((pixel >> 16) & 0xFF) +
                           601 * ((pixel >> 8) & 0xFF) +
                           117 * (pixel & 0xFF)) >> 10;
            row[x] = (byte) luminance;
        }
        return row;
    }

    @Override
    public byte[] getMatrix() {
        int width = getWidth();
        int height = getHeight();
        int area = width * height;
        byte[] matrix = new byte[area];
        
        for (int y = 0; y < height; y++) {
            int offset = y * width;
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(left + x, top + y);
                int luminance = (306 * ((pixel >> 16) & 0xFF) +
                               601 * ((pixel >> 8) & 0xFF) +
                               117 * (pixel & 0xFF)) >> 10;
                matrix[offset + x] = (byte) luminance;
            }
        }
        return matrix;
    }

    @Override
    public boolean isCropSupported() {
        return true;
    }

    @Override
    public LuminanceSource crop(int left, int top, int width, int height) {
        return new BufferedImageLuminanceSource(image, this.left + left, this.top + top, width, height);
    }

    @Override
    public boolean isRotateSupported() {
        return true;
    }

    @Override
    public LuminanceSource rotateCounterClockwise() {
        int sourceWidth = image.getWidth();
        int sourceHeight = image.getHeight();
        
        BufferedImage rotatedImage = new BufferedImage(sourceHeight, sourceWidth, BufferedImage.TYPE_BYTE_GRAY);
        
        for (int y = 0; y < sourceHeight; y++) {
            for (int x = 0; x < sourceWidth; x++) {
                rotatedImage.setRGB(y, sourceWidth - 1 - x, image.getRGB(x, y));
            }
        }
        
        return new BufferedImageLuminanceSource(rotatedImage);
    }
}