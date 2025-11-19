package ubi;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import utils.DigestUtils;

public class Test {
    public Test() {
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        // Cipher options
        System.out.println("Choose a hashing algorithm:");
        System.out.println("1. SHA-256");
        System.out.println("2. SHA-512");
        System.out.println("3. MD5");
        System.out.println("4. MurmurHash3");
        System.out.print("Enter algorithm choice (1-4): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        String algorithm;
        switch (choice) {
            case 1:
                algorithm = "sha256";
                break;
            case 2:
                algorithm = "sha512";
                break;
            case 3:
                algorithm = "md5";
                break;
            case 4:
                algorithm = "murmur";
                break;
            default:
                System.out.println("Invalid choice. Defaulting to SHA-256.");
                algorithm = "sha256";
        }

        DigestUtils digestUtils = new DigestUtils(algorithm);

        System.out.println("\nChoose a number n to raise to the power: ");
        int n = scanner.nextInt();
        ArrayList<String> transactions = new ArrayList<>();

        for (int i = 0; i < Math.pow(2.0, n); i++) {
            transactions.add("tx" + (i + 1));
        }

        MerkleTree merkleTree = new MerkleTree(transactions, digestUtils);
        System.out.println("\nMerkle Tree:");
        merkleTree.printTree();

        String targetTx = transactions.get(0);
        List<String> proof = merkleTree.getMerkleProof(targetTx);

        System.out.println("Proof for: " + targetTx);
        boolean isValid = merkleTree.verifyProof(targetTx, proof, merkleTree.root.hash);

        System.out.print("\n" + targetTx + " [ ");
        for (String p : proof) {
            System.out.print(p.substring(0, 8) + " ");
        }

        PrintStream out = System.out;
        String rootPrefix = merkleTree.root.hash.substring(0, 8);
        out.print("] " + rootPrefix + " ");
        System.out.println(isValid ? "Validated" : "False");

        // Test with a tampered proof
        ArrayList<String> tampered = new ArrayList<>(proof);
        if (!tampered.isEmpty()) {
            tampered.set(0, "00000000");
        }

        boolean tamperedValid = merkleTree.verifyProof(targetTx, tampered, merkleTree.root.hash);
        System.out.print(targetTx + " [ ");
        for (String p : tampered) {
            System.out.print(p.substring(0, 8) + " ");
        }
        out.print("] " + rootPrefix + " ");
        System.out.println(tamperedValid ? "Validated" : "False");
    }
}
