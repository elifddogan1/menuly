package com.menuly.api.common.qrcode;

public interface QrCodeService {
    byte[] generateQrCodePng(String text, int width, int height);

    String generateQrCodeSvg(String text, int width, int height);
}