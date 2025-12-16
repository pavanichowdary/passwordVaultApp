import java.io.*;
import java.util.HashMap;
import java.util.Scanner;

// Class to store site name and password
class PasswordEntry implements Serializable {
    private String site;
    private String password;

    public PasswordEntry(String site, String password) {
        this.site = site;
        this.password = password;
    }

    public String getSite() {
        return site;
    }

    public String getPassword() {
        return password;
    }
}

// Simple XOR encryption class
class XorCipher {
    private static final char KEY = 'K'; // simple key

    public String encrypt(String input) {
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            chars[i] ^= KEY; // XOR each character with key
        }
        return new String(chars);
    }

    public String decrypt(String input) {
        return encrypt(input); // XOR is symmetric
    }
}

// Main Password Vault AppliPasswordVaultAppcation
public class  PasswordVaultApp{
    private static HashMap<String, PasswordEntry> vault = new HashMap<>();
    private static XorCipher cipher = new XorCipher();
    private static final String EXPORT_FILE = "vault.dat";
    private static final String AUDIT_LOG = "audit_log.txt";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Simple Password Vault (Local Encrypted) ===");

        while (true) {
            System.out.println("\nOptions: Add | Retrieve | Delete | Export | Exit");
            System.out.print("Enter option: ");
            String option = sc.nextLine().trim();

            switch (option.toLowerCase()) {
                case "add":
                    System.out.print("Enter Site Name: ");
                    String siteAdd = sc.nextLine().trim();
                    System.out.print("Enter Password: ");
                    String passAdd = sc.nextLine().trim();
                    vault.put(siteAdd.toLowerCase(), new PasswordEntry(siteAdd, cipher.encrypt(passAdd)));
                    System.out.println("Password added successfully for site: " + siteAdd);
                    break;

                case "retrieve":
                    System.out.print("Enter Site Name: ");
                    String siteRetrieve = sc.nextLine().trim();
                    PasswordEntry entry = vault.get(siteRetrieve.toLowerCase());
                    if (entry != null) {
                        System.out.println("Decrypted Password for " + entry.getSite() + ": " +
                                cipher.decrypt(entry.getPassword()));
                    } else {
                        System.out.println("No entry found for site: " + siteRetrieve);
                    }
                    break;

                case "delete":
                    System.out.print("Enter Site Name: ");
                    String siteDelete = sc.nextLine().trim();
                    if (vault.remove(siteDelete.toLowerCase()) != null) {
                        System.out.println("Password entry for " + siteDelete + " deleted successfully.");
                    } else {
                        System.out.println("No entry found for site: " + siteDelete);
                    }
                    break;

                case "export":
                    exportVault();
                    break;

                case "exit":
                    System.out.println("Exiting Password Vault. Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid option! Please choose again.");
            }
        }
    }

    // Method to export vault to file and write audit log
    private static void exportVault() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(EXPORT_FILE));
             FileWriter logWriter = new FileWriter(AUDIT_LOG, true)) {

            oos.writeObject(vault);
            logWriter.write("Vault exported at: " + java.time.LocalDateTime.now() + "\n");

            System.out.println("Passwords exported to " + EXPORT_FILE + " (encrypted file).");
            System.out.println("Audit log updated: " + AUDIT_LOG);

        } catch (IOException e) {
            System.out.println("Error exporting vault: " + e.getMessage());
        }
    }
}