/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package HelperClasses;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Random;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;

/**
 *
 * @author Admin
 */
public class Helper {

    static public String shortDisProvider(String dis) {
        if (dis == null) {
            return "";
        }
        String shortDisArr[] = dis.split(" ");
        String shortDis = "";
        if (shortDisArr.length > 10) {
            for (int i = 0; i < 10; i++) {
                shortDis += " " + shortDisArr[i];
            }
            return shortDis + " ...";
        } else {
            return dis + "...";
        }

    }

    /**
     * Escapes a string so it can be safely inserted into HTML output.
     * Prevents stored XSS (house names, descriptions, user data, ...).
     */
    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&':
                    escaped.append("&amp;");
                    break;
                case '<':
                    escaped.append("&lt;");
                    break;
                case '>':
                    escaped.append("&gt;");
                    break;
                case '"':
                    escaped.append("&quot;");
                    break;
                case '\'':
                    escaped.append("&#39;");
                    break;
                default:
                    escaped.append(c);
            }
        }
        return escaped.toString();
    }

    /**
     * Returns the real file-system path of a directory inside the web
     * application (e.g. "files/images/UserImg").
     *
     * The old code used hard-coded Windows paths (D:\TODO\web\...) which
     * do not exist on any real deployment. The directory is created when
     * it does not exist yet. Falls back to the servlet's real path and
     * finally to the working directory so the app also runs in embedded
     * containers where getRealPath() returns null.
     */
    public static String getWebImagePath(HttpServletRequest req, String relativeDir) {
        String realPath = null;
        try {
            if (req.getServletContext() != null) {
                realPath = req.getServletContext().getRealPath(relativeDir);
            }
            if (realPath == null) {
                realPath = req.getRealPath("/" + relativeDir);
            }
        } catch (Exception e) {
            System.out.println("!!!!! cannot resolve web path for : " + relativeDir);
        }
        if (realPath == null) {
            // embedded container fallback: relative to the working directory
            realPath = System.getProperty("user.dir") + File.separator
                    + relativeDir.replace('/', File.separator.charAt(0));
        }
        File dir = new File(realPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir.getAbsolutePath();
    }

    /**
     * Saves an uploaded file (servlet Part) to the given path.
     *
     * The old version used is.available() which is not guaranteed to
     * report the full stream length and never closed the input stream.
     * A buffered copy loop is used instead and streams are closed with
     * try-with-resources.
     */
    public static void saveTheImageToFolder(String path, Part part) {
        try (InputStream is = part.getInputStream();
                OutputStream fos = new FileOutputStream(path)) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
            }
            fos.flush();
        } catch (IOException e) {
            System.out.println("!!!!! opps image not saved !!!!!");
            e.printStackTrace();
        }
    }

    public static int getRandomeNumber(int range) {
        Random rand = new Random();
        return rand.nextInt(range);
    }

    /**
     * Reads a configuration value from system properties first, then
     * environment variables. Used for secrets (SMTP password, Razorpay
     * keys) that must never be hard-coded in the source.
     */
    public static String getConfig(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isEmpty()) {
            value = System.getenv(key);
        }
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }

    /**
     * Generates a unique, positive file name for uploaded images.
     * rand.nextInt() without a bound can return negative values which
     * produced broken names like "user--12345.jpg".
     */
    public static String getUniqueImageName(String prefix) {
        return prefix + "-" + getRandomeNumber(1000000) + ".jpg";
    }

}
