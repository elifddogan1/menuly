package com.menuly.api.common.qrcode;

import java.io.ByteArrayOutputStream;



import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

@Service
public class ZxingQrCodeService implements QrCodeService {

    @Override
    public byte[] generateQrCodePng(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();

            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();

            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

            return pngOutputStream.toByteArray();


        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR Code PNG", e);
        }
    }

    

    @Override
    public String generateQrCodeSvg(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

            int matrixWidth = bitMatrix.getWidth();
            int matrixHeight = bitMatrix.getHeight();

            double moduleWidth = (double) width / matrixWidth;
            double moduleHeight = (double) height / matrixHeight;

            StringBuilder sb = new StringBuilder();
            sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" ")
              .append("width=\"").append(width).append("\" ")
              .append("height=\"").append(height).append("\" ")
              .append("viewBox=\"0 0 ").append(width).append(" ").append(height).append("\">");

            // Add background rectangle
            sb.append("<rect width=\"").append(width).append("\" height=\"").append(height).append("\" fill=\"#ffffff\"/>");

            // Draw dark modules as rectangles
            for (int y = 0; y < matrixHeight; y++) {
                for (int x = 0; x < matrixWidth; x++) {
                    if (bitMatrix.get(x, y)) {
                        double posX = x * moduleWidth;
                        double posY = y * moduleHeight;
                        sb.append("<rect x=\"").append(posX)
                          .append("\" y=\"").append(posY)
                          .append("\" width=\"").append(moduleWidth)
                          .append("\" height=\"").append(moduleHeight)
                          .append("\" fill=\"#000000\"/>");
                    }
                }
            }

            sb.append("</svg>");
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR Code SVG", e);
        }
    }
}
