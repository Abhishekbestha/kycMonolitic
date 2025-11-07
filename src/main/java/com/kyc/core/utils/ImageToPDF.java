package com.kyc.core.utils;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ImageToPDF {

    public static byte[] convertImageToPdf(InputStream imageFile) {
        try {
            byte[] imageBytes = CommonUtils.inputStreamToByteArray(imageFile);
            Image image = Image.getInstance(imageBytes);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Document document = new Document(image);
            PdfWriter writer = PdfWriter.getInstance(document, byteArrayOutputStream);
            document.open();
            image.setAbsolutePosition(0, 0);
            writer.getDirectContent().addImage(image);
            document.close();
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {

            return null;
        }
    }
}
