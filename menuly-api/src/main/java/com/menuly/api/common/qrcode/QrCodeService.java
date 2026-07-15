package com.menuly.api.common.qrcode;

public interface QrCodeService {
    /**
     * Generates a QR Code as a PNG image byte array.
     *
     * @param text   the text/URL to encode in the QR Code
     * @param width  the width of the QR Code image in pixels
     * @param height the height of the QR Code image in pixels
     * @return byte array representing the PNG image
     */
    byte[] generateQrCodePng(String text, int width, int height);

    /**
     * Generates a QR Code as a vector SVG string.
     *
     * @param text   the text/URL to encode in the QR Code
     * @param width  the width of the QR Code in SVG units
     * @param height the height of the QR Code in SVG units
     * @return the XML string representing the SVG image
     */
    String generateQrCodeSvg(String text, int width, int height);
}
