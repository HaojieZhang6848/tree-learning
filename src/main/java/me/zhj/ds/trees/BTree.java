package me.zhj.ds.trees;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class BTree<T extends Comparable<T>> {

    private final int order; // B树的阶
    private BTreeNode<T> root; // B树的根节点
    private final HashMap<BTreeNode<T>, BTreeNode<T>> parents = new HashMap<>(); // 用于存储节点的父节点关系

    public BTree(int order) {
        this.order = order;
        this.root = new BTreeNode<>(order); // 初始化时创建根节点
    }

    static class BTreeNode<T extends Comparable<T>> {
        private final List<T> keys; // 存储关键字
        private final List<BTreeNode<T>> children; // 存储子节点
        private final int order; // 节点的阶

        public BTreeNode(int order) {
            this.keys = new ArrayList<>();
            this.children = new ArrayList<>();
            this.order = order;
        }

        // 检查节点是否为叶子节点
        public boolean isLeaf() {
            return children.isEmpty();
        }

        // 检查节点是否已满
        public boolean isFull() {
            return keys.size() == order - 1; // 节点的键数达到阶数-1时为满
        }

        // 检查节点是否已溢出
        public boolean isOverflow() {
            return keys.size() > order - 1; // 节点的键数超过阶数-1时为溢出
        }

        @Override
        public String toString() {
            return keys.toString();
        }
    }

    // 分裂结果内部类
    private static class SplitResult<T extends Comparable<T>> {
        final T midElement;
        final BTreeNode<T> leftNode;
        final BTreeNode<T> rightNode;

        SplitResult(T midElement, BTreeNode<T> leftNode, BTreeNode<T> rightNode) {
            this.midElement = midElement;
            this.leftNode = leftNode;
            this.rightNode = rightNode;
        }
    }

    // 搜索结果内部类
    private static class SearchResult<T extends Comparable<T>> {
        final BTreeNode<T> leafNode;
        final boolean foundInInternal;

        SearchResult(BTreeNode<T> leafNode, boolean foundInInternal) {
            this.leafNode = leafNode;
            this.foundInInternal = foundInInternal;
        }
    }

    public int getOrder() {
        return order;
    }

    public boolean isEmpty() {
        return root == null || root.keys.isEmpty(); // 如果根节点为空或没有键，则树为空
    }

    /**
     * 查找指定键值并返回其所在的叶子节点
     * 在查找过程中，如果在非叶子节点中找到目标键，则直接返回包含该键的特殊结果
     */
    private SearchResult<T> findLeafNode(T target) {
        if (root.keys.isEmpty()) {
            return new SearchResult<>(root, false); // 如果树为空，直接返回根节点
        }
        
        BTreeNode<T> ptr = root; // 从根节点开始查找

        // 查找非叶子节点
        while (!ptr.isLeaf()) {
            int nKeys = ptr.keys.size();
            boolean flag = false;
            for (int i = 0; i < nKeys; i++) {
                if (Objects.equals(target, ptr.keys.get(i))) {
                    return new SearchResult<>(ptr, true); // 在非叶子节点中找到
                }
                if (target.compareTo(ptr.keys.get(i)) < 0) {
                    // 本节点中第一个大于target的键
                    ptr = ptr.children.get(i);
                    flag = true; // 标记为找到子节点
                    break; // 跳出当前循环，进入下一个子节点
                }
            }
            if (!flag) {
                // 如果没有找到大于target的键，则用最后一个子节点继续查找
                ptr = ptr.children.get(nKeys); // 最后一个子节点
            }
        }

        return new SearchResult<>(ptr, false); // 返回叶子节点，标记未在非叶子节点中找到
    }

    public boolean contains(T target) {
        SearchResult<T> result = findLeafNode(target);
        
        // 如果在非叶子节点中找到，直接返回true
        if (result.foundInInternal) {
            return true;
        }
        
        // 如果是空树，返回false
        if (result.leafNode.keys.isEmpty()) {
            return false;
        }
        
        // 否则在叶子节点中查找目标键
        return result.leafNode.keys.contains(target);
    }

    public void insert(T elem) {
        if (this.contains(elem)) {
            return; // 如果元素已存在，则不插入
        }

        // 找到要插入的叶子节点
        SearchResult<T> result = findLeafNode(elem);
        BTreeNode<T> ptr = result.leafNode;

        if (!ptr.isFull()) {
            // 叶子节点未满，可以直接插入的情况
            int nKeys = ptr.keys.size();
            for (int i = 0; i < nKeys; i++) {
                if (elem.compareTo(ptr.keys.get(i)) < 0) {
                    ptr.keys.add(i, elem);
                    return;
                }
            }
            ptr.keys.add(elem);
            return;
        }

        // 要插入的那个叶子节点满了，需要分裂的情况；或非叶子节点已经溢出了，需要继续分裂的情况
        while ((ptr.isLeaf() && ptr.isFull()) || (!ptr.isLeaf() && ptr.isOverflow())) {
            SplitResult<T> splitResult = splitNode(ptr, elem);
            
            BTreeNode<T> parent = parents.get(ptr);
            if (parent == null) {
                // 创建新的根节点
                createNewRoot(splitResult);
                return;
            } else {
                // 将中间元素插入到父节点
                insertIntoParent(parent, splitResult, ptr);
                ptr = parent; // 继续向上处理可能的分裂
                elem = null; // 只在叶子节点分裂时需要插入元素
            }
        }
    }

    /**
     * 分裂节点
     */
    private SplitResult<T> splitNode(BTreeNode<T> node, T elemToInsert) {
        if (node.isLeaf()) {
            return splitLeafNode(node, elemToInsert);
        } else {
            return splitInternalNode(node);
        }
    }

    /**
     * 分裂叶子节点
     */
    private SplitResult<T> splitLeafNode(BTreeNode<T> node, T elemToInsert) {
        List<T> keys = new ArrayList<>(node.keys);
        keys.add(elemToInsert);
        keys.sort(T::compareTo);
        
        int mid = keys.size() / 2;
        BTreeNode<T> newLeft = new BTreeNode<>(order);
        BTreeNode<T> newRight = new BTreeNode<>(order);

        // 左半部分
        for (int i = 0; i < mid; i++) {
            newLeft.keys.add(keys.get(i));
        }
        
        // 右半部分
        for (int i = mid + 1; i < keys.size(); i++) {
            newRight.keys.add(keys.get(i));
        }

        return new SplitResult<>(keys.get(mid), newLeft, newRight);
    }

    /**
     * 分裂内部节点
     */
    private SplitResult<T> splitInternalNode(BTreeNode<T> node) {
        int mid = node.keys.size() / 2;
        BTreeNode<T> newLeft = new BTreeNode<>(order);
        BTreeNode<T> newRight = new BTreeNode<>(order);

        // 左半部分的键和子节点
        for (int i = 0; i < mid; i++) {
            newLeft.keys.add(node.keys.get(i));
            newLeft.children.add(node.children.get(i));
            updateParent(node.children.get(i), newLeft);
        }
        newLeft.children.add(node.children.get(mid));
        updateParent(node.children.get(mid), newLeft);

        // 右半部分的键和子节点  
        for (int i = mid + 1; i < node.keys.size(); i++) {
            newRight.keys.add(node.keys.get(i));
            newRight.children.add(node.children.get(i));
            updateParent(node.children.get(i), newRight);
        }
        newRight.children.add(node.children.get(node.keys.size()));
        updateParent(node.children.get(node.keys.size()), newRight);

        return new SplitResult<>(node.keys.get(mid), newLeft, newRight);
    }

    /**
     * 创建新的根节点
     */
    private void createNewRoot(SplitResult<T> splitResult) {
        BTreeNode<T> newRoot = new BTreeNode<>(order);
        newRoot.keys.add(splitResult.midElement);
        newRoot.children.add(splitResult.leftNode);
        newRoot.children.add(splitResult.rightNode);
        
        root = newRoot;
        parents.put(splitResult.leftNode, newRoot);
        parents.put(splitResult.rightNode, newRoot);
    }

    /**
     * 将分裂结果插入到父节点
     */
    private void insertIntoParent(BTreeNode<T> parent, SplitResult<T> splitResult, BTreeNode<T> oldNode) {
        int insertIndex = findInsertIndex(parent, splitResult.midElement);
        
        parent.keys.add(insertIndex, splitResult.midElement);
        parent.children.set(insertIndex, splitResult.leftNode);
        parent.children.add(insertIndex + 1, splitResult.rightNode);
        
        parents.put(splitResult.leftNode, parent);
        parents.put(splitResult.rightNode, parent);
        parents.remove(oldNode);
    }

    /**
     * 找到在父节点中插入元素的位置
     */
    private int findInsertIndex(BTreeNode<T> parent, T element) {
        int nKeys = parent.keys.size();
        for (int i = 0; i < nKeys; i++) {
            if (element.compareTo(parent.keys.get(i)) < 0) {
                return i;
            }
        }
        return nKeys; // 插入到最后
    }

    /**
     * 更新子节点的父节点关系
     */
    private void updateParent(BTreeNode<T> child, BTreeNode<T> newParent) {
        parents.put(child, newParent);
    }

    /**
     * 打印B树的结构
     */
    public void printTree() {
        if (root == null || root.keys.isEmpty()) {
            System.out.println("Empty B Tree");
            return;
        }
        System.out.println("B Tree Structure (Order: " + order + "):");
        printTreeHelper(root, "", true);
    }

    /**
     * 递归辅助方法打印树结构
     */
    private void printTreeHelper(BTreeNode<T> node, String prefix, boolean isLast) {
        if (node == null) return;

        System.out.println(prefix + (isLast ? "└── " : "├── ") + 
                          node.keys + (node.isLeaf() ? " (leaf)" : " (internal)"));

        if (!node.isLeaf()) {
            for (int i = 0; i < node.children.size(); i++) {
                boolean isLastChild = (i == node.children.size() - 1);
                printTreeHelper(node.children.get(i), 
                              prefix + (isLast ? "    " : "│   "), 
                              isLastChild);
            }
        }
    }
}