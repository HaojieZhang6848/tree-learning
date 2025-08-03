package me.zhj;

import me.zhj.ds.trees.BTree;
import me.zhj.ds.trees.BpTree;

public class PrintTreeDemo {
    public static void main(String[] args) {
        System.out.println("=== B Tree Demo ===");
        BTree<Integer> btree = new BTree<>(3);
        
        // 插入一些数据到B树
        int[] btreeValues = {10, 20, 5, 6, 12, 30, 7, 17};
        for (int value : btreeValues) {
            btree.insert(value);
            System.out.println("After inserting " + value + ":");
            btree.printTree();
            System.out.println();
        }
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        System.out.println("=== B+ Tree Demo ===");
        BpTree<Integer> bpTree = new BpTree<>(3);
        
        // 插入一些数据到B+树
        int[] bpTreeValues = {10, 20, 5, 6, 12, 30, 7, 17};
        for (int value : bpTreeValues) {
            bpTree.insert(value);
            System.out.println("After inserting " + value + ":");
            bpTree.printTree();
            System.out.println();
        }
    }
}
