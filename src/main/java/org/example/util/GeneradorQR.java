package org.example.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javafx.scene.image.Image;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class GeneradorQR {

    /**
     * Genera un código QR y lo devuelve como un objeto Image de JavaFX.
     * @param contenido El texto o datos a codificar (ej. el Codigo único del QR).
     * @param ancho El ancho deseado.
     * @param alto El alto deseado.
     * @return Un objeto Image de JavaFX.
     */
    public static Image generarQRImage(String contenido, int ancho, int alto) {
        if (contenido == null || contenido.trim().isEmpty()) {
            return null;
        }
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // Alto nivel de corrección

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(contenido, BarcodeFormat.QR_CODE, ancho, alto, hints);

            // Convertir BitMatrix a BufferedImage (AWT)
            BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);

            // Convertir BufferedImage de AWT a Image de JavaFX a través de un Stream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(bufferedImage, "png", outputStream);

            return new Image(new java.io.ByteArrayInputStream(outputStream.toByteArray()));

        } catch (WriterException e) {
            System.err.println("Error al codificar el QR: " + e.getMessage());
            return null;
        } catch (IOException e) {
            System.err.println("Error al procesar la imagen del QR: " + e.getMessage());
            return null;
        }
    }
}