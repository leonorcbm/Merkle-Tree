package ubi;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import utils.DigestUtils;
import utils.Utils;

public class MerkleTree {
    public List<String> transactions;
    public MerkleNode root;
    DigestUtils digestUtils;
    int levels;

    public MerkleTree(List<String> transactions, DigestUtils digestUtils) {
        this.transactions = transactions;
        this.digestUtils = digestUtils;
        System.out.println("Initialize");
        transactions = Utils.extendTillPowerOf2(transactions, "");
        levels = (int) (Math.log(transactions.size()) / Math.log(2));
        System.out.println("Num. Transaction levels " + levels + "  transactions " + transactions.size());
        buildMerkleTree(transactions);
    }

    final void buildMerkleTree(List<String> transactions) {

        // build tree from the bottom up
        List<MerkleNode> nodes = MerkleNode.getLeafNodes(transactions, digestUtils);

        while (nodes.size() > 1) {
            List<MerkleNode> newNodes = new ArrayList<>();
            for (int i = 0; i < nodes.size(); i += 2) {
                newNodes.add(new MerkleNode(nodes.get(i), nodes.get(i + 1), digestUtils));
            }
            nodes = newNodes;
        }

        this.root = nodes.get(0); // the root node
    }
    public void printTree() {
        if (root == null) return;

        int depth = levels + 1; // total levels including root
        List<MerkleNode> currentLevel = new ArrayList<>();
        currentLevel.add(root);

        int maxWidth = (int) Math.pow(2, depth) * 4; // width based on leaf count, 4 chars per hash

        for (int level = 0; level < depth; level++) {
            int nodesInLevel = currentLevel.size();
            int spaceBetween = maxWidth / nodesInLevel;

            // Print node hashes centered
            for (MerkleNode node : currentLevel) {
                int leftPadding = spaceBetween / 2 - 2; // center the node
                printWhitespaces(leftPadding);
                if (node != null)
                    System.out.print(node.hash.substring(0, 4)); // shorten hash
                else
                    System.out.print("    "); // empty space for missing nodes
                printWhitespaces(leftPadding);
            }
            System.out.println();

            // Prepare next level
            List<MerkleNode> nextLevel = new ArrayList<>();
            for (MerkleNode node : currentLevel) {
                if (node != null) {
                    nextLevel.add(node.left);
                    nextLevel.add(node.right);
                } else {
                    nextLevel.add(null);
                    nextLevel.add(null);
                }
            }
            currentLevel = nextLevel;
        }
    }

    private void printWhitespaces(int count) {
        for (int i = 0; i < count; i++) System.out.print(" ");
    }



    public List<String> getMerkleProof(String tx) {
        List<MerkleNode> nodes = MerkleNode.getLeafNodes(transactions, digestUtils);
        List<String> proof = new ArrayList<>();

        // Find the index of the transaction
        int index = transactions.indexOf(tx);
        if (index == -1)
            return proof;

        // Work up levels
        while (nodes.size() > 1) {
            List<MerkleNode> newNodes = new ArrayList<>();
            for (int i = 0; i < nodes.size(); i += 2) {
                MerkleNode left = nodes.get(i);
                MerkleNode right = nodes.get(i + 1);
                MerkleNode parent = new MerkleNode(left, right, digestUtils);

                if (i == index || i + 1 == index) {
                    // add sibling hash to proof
                    if (i == index)
                        proof.add(right.hash);
                    else
                        proof.add(left.hash);
                    index = newNodes.size(); // update index to parent
                }
                newNodes.add(parent);
            }
            nodes = newNodes;
        }
        return proof;
    }

   public boolean verifyProof(String tx, List<String> proof, String rootHash) {
    // hash transaction
    String computedHash = digestUtils.getHash(tx);

    // combine with each sibling in the proof
    for (String sibling : proof) {
        if (Utils.compare(computedHash, sibling))
            computedHash = digestUtils.getHash(computedHash + sibling);
        else
            computedHash = digestUtils.getHash(sibling + computedHash);
    }

    // Step 3: check if result matches root
    return computedHash.equals(rootHash);
}


}
