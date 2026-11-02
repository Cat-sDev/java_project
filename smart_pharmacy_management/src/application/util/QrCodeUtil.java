package application.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public final class QrCodeUtil {

    private QrCodeUtil() {}

    public static File genererPng(String contenu, int taille) throws IOException {
        if (contenu == null || contenu.isBlank()) {
            throw new IOException("Contenu du QR code vide.");
        }
        int dimension = Math.max(120, taille);
        Map<EncodeHintType, Object> options = new EnumMap<>(EncodeHintType.class);
        options.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        options.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        options.put(EncodeHintType.MARGIN, 2);

        try {
            BitMatrix matrice = new QRCodeWriter().encode(
                    contenu, BarcodeFormat.QR_CODE, dimension, dimension, options);
            BufferedImage image = new BufferedImage(
                    matrice.getWidth(), matrice.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < matrice.getHeight(); y++) {
                for (int x = 0; x < matrice.getWidth(); x++) {
                    image.setRGB(x, y, matrice.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            File fichier = File.createTempFile("paiement-qr-", ".png");
            fichier.deleteOnExit();
            if (!ImageIO.write(image, "png", fichier)) {
                throw new IOException("Format PNG indisponible.");
            }
            return fichier;
        } catch (WriterException e) {
            throw new IOException("Impossible de générer le QR code.", e);
        }
    }
}
