import java.security.*;
import java.security.spec.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;

public class CipherMachine {
    static String[] generateKeys() throws Exception {
        KeyPair pair = KeyPairGenerator.getInstance("X25519").generateKeyPair();
        return new String[]{b64(pair.getPrivate().getEncoded()), b64(pair.getPublic().getEncoded())};
    }
    static PrivateKey privateKey(String s) throws Exception {
        return KeyFactory.getInstance("X25519").generatePrivate(new PKCS8EncodedKeySpec(unb64(s)));
    }
    static PublicKey publicKey(String s) throws Exception {
        return KeyFactory.getInstance("X25519").generatePublic(new X509EncodedKeySpec(unb64(s)));
    }
    static SecretKeySpec deriveKey(String myPrivate, String theirPublic) throws Exception {
        KeyAgreement ka = KeyAgreement.getInstance("X25519");
        ka.init(privateKey(myPrivate));
        ka.doPhase(publicKey(theirPublic), true);
        return new SecretKeySpec(ka.generateSecret(), "AES");
    }
    static String encrypt(String text, String myPrivate, String theirPublic) throws Exception {
        Cipher c = Cipher.getInstance("AES");
        c.init(Cipher.ENCRYPT_MODE, deriveKey(myPrivate, theirPublic));
        return b64(c.doFinal(text.getBytes("UTF-8")));
    }
    static String decrypt(String message, String myPrivate, String theirPublic) throws Exception {
        Cipher c = Cipher.getInstance("AES");
        c.init(Cipher.DECRYPT_MODE, deriveKey(myPrivate, theirPublic));
        return new String(c.doFinal(unb64(message)), "UTF-8");
    }
    static String b64(byte[] b) { return Base64.getEncoder().encodeToString(b); }
    static byte[] unb64(String s) { return Base64.getDecoder().decode(s.trim()); }

    static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n1. Создать ключи\n2. Зашифровать\n3. Расшифровать\n0. Выход");
            switch (ask(in, "> ").trim()) {
                case "1": {
                    String[] k = generateKeys();
                    System.out.println("Приватный: " + k[0]);
                    System.out.println("Публичный: " + k[1]);
                    break;
                }
                case "2": {
                    String priv = ask(in, "Твой приватный ключ: ");
                    String pub = ask(in, "Публичный ключ получателя: ");
                    System.out.println("Шифр: " + encrypt(ask(in, "Сообщение: "), priv, pub));
                    break;
                }
                case "3": {
                    String priv = ask(in, "Твой приватный ключ: ");
                    String pub = ask(in, "Публичный ключ отправителя: ");
                    System.out.println("Сообщение: " + decrypt(ask(in, "Шифр: "), priv, pub));
                    break;
                }
                case "0": return;
            }
        }
    }
}
