package com.example.posapplication;

import android.content.Context;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class BackupManager {

    private static SecretKeySpec deriveKey(String passphrase) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = digest.digest(passphrase.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String exportEncryptedBackup(Context context, DatabaseHelper db, String passphrase) {
        try {
            JSONObject backupJson = new JSONObject();
            backupJson.put("timestamp", System.currentTimeMillis());
            backupJson.put("app", "Smart POS");

            // Products
            ArrayList<Product> products = db.getAllProducts();
            JSONArray productsArray = new JSONArray();
            for (Product p : products) {
                JSONObject obj = new JSONObject();
                obj.put("id", p.id);
                obj.put("name", p.name);
                obj.put("category", p.category);
                obj.put("emoji", p.emoji);
                obj.put("price", p.price);
                obj.put("stock", p.stock);
                obj.put("imageUri", p.imageUri);
                productsArray.put(obj);
            }
            backupJson.put("products", productsArray);

            // Encrypt using AES-256
            SecretKeySpec secretKey = deriveKey(passphrase);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(backupJson.toString().getBytes(StandardCharsets.UTF_8));

            return Base64.encodeToString(encrypted, Base64.DEFAULT);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean restoreEncryptedBackup(Context context, DatabaseHelper db, String encryptedBase64, String passphrase) {
        try {
            SecretKeySpec secretKey = deriveKey(passphrase);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.decode(encryptedBase64, Base64.DEFAULT);
            byte[] decrypted = cipher.doFinal(decoded);

            JSONObject json = new JSONObject(new String(decrypted, StandardCharsets.UTF_8));
            JSONArray productsArray = json.optJSONArray("products");

            if (productsArray != null) {
                for (int i = 0; i < productsArray.length(); i++) {
                    JSONObject obj = productsArray.getJSONObject(i);
                    db.addProduct(
                            obj.getString("name"),
                            obj.getString("category"),
                            obj.getString("emoji"),
                            obj.getDouble("price"),
                            obj.getInt("stock"),
                            obj.optString("imageUri", "")
                    );
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
