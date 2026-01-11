package pl.org.w93c;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageResizer {

    public static final int TARGET_HEIGHT = 200;

    public static void resizeImage(File inputFile, File outputFile) throws IOException {
        try {
            resizeImageInt(inputFile, outputFile);
        } catch (RuntimeException e) {
            System.out.println("Błąd okładki " + outputFile);
        }
    }

    private static void resizeImageInt(File inputFile, File outputFile) throws IOException {
        BufferedImage originalImage = ImageIO.read(inputFile);

        int height = originalImage.getHeight();
        int width = originalImage.getWidth();

        Rectangle target = calculateNewSize(height, width);
        int newWidth = target.width;
        int newHeight = target.height;


        Image scaledImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, null);
        g2d.dispose();

        ImageIO.write(resizedImage, "jpg", outputFile);
    }

    private static Rectangle calculateNewSize(int height, int width) {
        return new Rectangle(width * TARGET_HEIGHT / height, TARGET_HEIGHT);
    }

}