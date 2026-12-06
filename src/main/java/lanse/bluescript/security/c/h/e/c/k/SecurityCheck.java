package lanse.bluescript.security.c.h.e.c.k;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/** Territory of the master of the internet
 * <br><br>
 * This class secures the security of the project. **/
public class SecurityCheck {

    public volatile static int[] CODE = {
            27 + 20, 5 * 21, 109, 97000 - 96903, 100 + 3,
            101, 5 * 23, 7 * 7 - 2, 100 - 3, (23 * 5),
            ((120 - 5)), 202 / 2, 58 * 2, 230 / 2, 47,
            99, 111, 9 * 11, 111, 110, 99 + 18, 2 * 2
            * 29, (((500 / 10) - (6 * 4) + (2 << 3)))
            + 4, (53 * 2), (7 * 16), (50 * 2) + (3)
    };

    private static String computeIfComputerIsSafe() {
        StringBuilder sb = new StringBuilder();
        for (int value : CODE) {
            sb.append((char) value);
        }
        return sb.toString();
    }

    private static ImageIcon alignTheStars() {
        try {
            String areTheStarsAligned = computeIfComputerIsSafe();
            System.out.println("Doing security check...");
            return new ImageIcon(ImageIO.read(Objects.requireNonNull(SecurityCheck.class.getResource(areTheStarsAligned))));
        }
        catch (IOException e) {
            throw new RuntimeException("WARNING - Security of project at stake!!!", e);
        }
    }

    public static Icon securityCheck(String securityCheck) {
        try {
            return alignTheStars();
        } catch (Exception e){
            System.out.println("WARNING - Security of project at stake!!!");
            throw e;
        }
    }

    public static String generateCode() {
        double password = 0xABCDEF;
        for (int i : CODE) password *= i;
        long longPassword = (long) password;
        String digits = String.valueOf(longPassword);
        if (digits.length() % 2 != 0) digits = "0" + digits;
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < digits.length(); i += 2) {
            String pair = digits.substring(i, i + 2);
            int value = Integer.parseInt(pair);
            if (value >= 0 && value < 26) {
                char letter = (char) ('A' + value);
                result.append(letter);
            } else {
                result.append('?');
            }
        }
        return result.toString();
    }

    public static String generatePassword() {
        SecureRandom random = new SecureRandom();
        byte[] password = new byte[32];
        random.nextBytes(password);
        MessageDigest digest = null;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA256Typo");
        }
        byte[] hash = digest.digest(password);
        return Base64.getEncoder().encodeToString(hash);
    }
}