package me.zhj.ds.trees;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class BTreeTest {

    private BTree<Integer> btree;

    @BeforeEach
    public void setUp() {
        // 创建阶数为3的B树（每个节点最多2个键）
        btree = new BTree<>(3);
    }

    @Test
    public void testInsertSingleElement() {
        btree.insert(10);
        assertTrue(btree.contains(10));
        assertFalse(btree.isEmpty());
    }

    @Test
    public void testInsertMultipleElements() {
        // 插入一些元素
        int[] elements = {10, 20, 5, 15, 25, 8, 12, 9};

        for (int elem : elements) {
            btree.insert(elem);
        }

        // 验证所有元素都存在
        for (int elem : elements) {
            assertTrue(btree.contains(elem), "元素 " + elem + " 应该存在于B树中");
        }

        // 验证不存在的元素
        assertFalse(btree.contains(100));
        assertFalse(btree.contains(0));
    }

    @Test
    public void testInsertDuplicateElements() {
        btree.insert(10);
        btree.insert(10); // 重复插入
        assertTrue(btree.contains(10));
    }

    @Test
    public void testEmptyTree() {
        assertTrue(btree.isEmpty());
        assertFalse(btree.contains(10));
    }

    @Test
    public void testOrderProperty() {
        assertEquals(3, btree.getOrder());
    }

    @Test
    public void testLargeInsertions() {
        // 测试大量插入，这会触发多次分裂
        for (int i = 1; i <= 20; i++) {
            btree.insert(i);
        }

        // 验证所有元素都存在
        for (int i = 1; i <= 20; i++) {
            assertTrue(btree.contains(i), "元素 " + i + " 应该存在于B树中");
        }

        // 打印树结构以便观察
        System.out.println("B树结构（插入1-20后）：");
        // btree.printTree();
    }

    @Test
    public void testSequentialInsertions() {
        // 测试顺序插入大量数据
        int size = 100;
        for (int i = 1; i <= size; i++) {
            btree.insert(i);
            assertTrue(btree.contains(i), "顺序插入后元素 " + i + " 应该存在");
        }

        // 验证所有元素都存在
        for (int i = 1; i <= size; i++) {
            assertTrue(btree.contains(i), "元素 " + i + " 应该存在于B树中");
        }

        // 验证不存在的元素
        assertFalse(btree.contains(0));
        assertFalse(btree.contains(size + 1));
        assertFalse(btree.contains(-1));
    }

    @Test
    public void testReverseInsertions() {
        // 测试逆序插入大量数据
        int size = 100;
        for (int i = size; i >= 1; i--) {
            btree.insert(i);
            assertTrue(btree.contains(i), "逆序插入后元素 " + i + " 应该存在");
        }

        // 验证所有元素都存在
        for (int i = 1; i <= size; i++) {
            assertTrue(btree.contains(i), "元素 " + i + " 应该存在于B树中");
        }
    }

    @Test
    public void testRandomInsertions() {
        // 测试随机顺序插入
        java.util.Random random = new java.util.Random(42); // 使用固定种子确保可重现
        java.util.Set<Integer> insertedElements = new java.util.HashSet<>();
        int size = 200;

        // 生成随机数据并插入
        for (int i = 0; i < size; i++) {
            int value = random.nextInt(1000); // 0-999的随机数
            if (!insertedElements.contains(value)) {
                btree.insert(value);
                insertedElements.add(value);
                assertTrue(btree.contains(value), "随机插入后元素 " + value + " 应该存在");
            }
        }

        // 验证所有插入的元素都存在
        for (Integer element : insertedElements) {
            assertTrue(btree.contains(element), "元素 " + element + " 应该存在于B树中");
        }

        System.out.println("随机插入测试完成，共插入 " + insertedElements.size() + " 个不同元素");
    }

    @Test
    public void testMixedInsertions() {
        // 测试混合插入模式
        java.util.Set<Integer> allElements = new java.util.HashSet<>();

        // 先插入一些顺序数据
        for (int i = 1; i <= 50; i++) {
            btree.insert(i);
            allElements.add(i);
        }

        // 再插入一些逆序数据
        for (int i = 100; i >= 51; i--) {
            btree.insert(i);
            allElements.add(i);
        }

        // 最后插入一些随机数据
        java.util.Random random = new java.util.Random(123);
        for (int i = 0; i < 50; i++) {
            int value = random.nextInt(500) + 101; // 101-600的随机数
            if (!allElements.contains(value)) {
                btree.insert(value);
                allElements.add(value);
            }
        }

        // 验证所有元素都存在
        for (Integer element : allElements) {
            assertTrue(btree.contains(element), "元素 " + element + " 应该存在于B树中");
        }

        System.out.println("混合插入测试完成，共插入 " + allElements.size() + " 个元素");
    }

    @Test
    public void testLargeScaleInsertions() {
        // 测试大规模插入（1000个元素）
        int size = 1000;
        long startTime = System.currentTimeMillis();

        for (int i = 1; i <= size; i++) {
            btree.insert(i);
        }

        long insertTime = System.currentTimeMillis() - startTime;

        // 验证所有元素都存在
        startTime = System.currentTimeMillis();
        for (int i = 1; i <= size; i++) {
            assertTrue(btree.contains(i), "元素 " + i + " 应该存在于B树中");
        }
        long searchTime = System.currentTimeMillis() - startTime;

        // 验证一些不存在的元素
        assertFalse(btree.contains(0));
        assertFalse(btree.contains(size + 1));
        assertFalse(btree.contains(-100));

        System.out.println("大规模插入测试完成：");
        System.out.println("- 插入 " + size + " 个元素耗时: " + insertTime + "ms");
        System.out.println("- 查找 " + size + " 个元素耗时: " + searchTime + "ms");
    }

    @Test
    public void testDuplicateHandling() {
        // 测试重复元素的处理
        java.util.Set<Integer> uniqueElements = new java.util.HashSet<>();
        
        // 插入一些元素，包括重复的
        int[] elements = {5, 10, 5, 15, 10, 20, 5, 25, 15, 30};
        
        for (int elem : elements) {
            btree.insert(elem);
            uniqueElements.add(elem);
        }

        // 验证所有唯一元素都存在
        for (Integer element : uniqueElements) {
            assertTrue(btree.contains(element), "元素 " + element + " 应该存在于B树中");
        }

        System.out.println("重复元素处理测试完成，唯一元素数量: " + uniqueElements.size());
    }

    @Test
    public void testDifferentOrders() {
        // 测试不同阶数的B树
        int[] orders = {3, 4, 5, 10};
        int testSize = 50;

        for (int order : orders) {
            BTree<Integer> testTree = new BTree<>(order);
            
            // 插入测试数据
            for (int i = 1; i <= testSize; i++) {
                testTree.insert(i);
            }

            // 验证所有元素都存在
            for (int i = 1; i <= testSize; i++) {
                assertTrue(testTree.contains(i), 
                    "阶数为 " + order + " 的B树中，元素 " + i + " 应该存在");
            }

            assertEquals(order, testTree.getOrder(), "B树的阶数应该正确");
            assertFalse(testTree.isEmpty(), "插入数据后B树不应该为空");
        }
    }

    @Test
    public void testEdgeCases() {
        // 测试边界情况
        
        // 测试插入Integer的边界值
        btree.insert(Integer.MAX_VALUE);
        btree.insert(Integer.MIN_VALUE);
        
        assertTrue(btree.contains(Integer.MAX_VALUE), "应该包含最大整数值");
        assertTrue(btree.contains(Integer.MIN_VALUE), "应该包含最小整数值");

        // 测试插入0
        btree.insert(0);
        assertTrue(btree.contains(0), "应该包含0");

        // 测试负数
        for (int i = -10; i < 0; i++) {
            btree.insert(i);
            assertTrue(btree.contains(i), "应该包含负数 " + i);
        }
    }

    @Test
    public void testMassiveInsertions() {
        // 测试超大规模插入，验证O(log n)复杂度
        System.out.println("\n=== 大规模插入性能测试 ===");
        
        int[] testSizes = {10000, 50000, 100000, 200000, 500000};
        
        for (int size : testSizes) {
            BTree<Integer> testTree = new BTree<>(10); // 使用更高的阶数来优化性能
            
            long startTime = System.nanoTime();
            
            // 顺序插入
            for (int i = 1; i <= size; i++) {
                testTree.insert(i);
            }
            
            long insertTime = System.nanoTime() - startTime;
            double insertTimeMs = insertTime / 1_000_000.0;
            
            // 验证一些关键元素
            assertTrue(testTree.contains(1), "应该包含第一个元素");
            assertTrue(testTree.contains(size / 2), "应该包含中间元素");
            assertTrue(testTree.contains(size), "应该包含最后一个元素");
            
            // 测试查找性能
            startTime = System.nanoTime();
            java.util.Random random = new java.util.Random(42);
            for (int i = 0; i < 1000; i++) {
                int searchValue = random.nextInt(size) + 1;
                assertTrue(testTree.contains(searchValue), "随机查找应该成功");
            }
            long searchTime = System.nanoTime() - startTime;
            double searchTimeMs = searchTime / 1_000_000.0;
            
            System.out.printf("规模: %,7d | 插入耗时: %8.2fms | 查找1000次: %6.2fms | 平均插入: %.4fμs%n", 
                size, insertTimeMs, searchTimeMs, (insertTime / 1000.0) / size);
        }
    }

    @Test
    public void testComplexityAnalysis() {
        // 复杂度分析测试 - 比较不同规模下的性能增长
        System.out.println("\n=== 时间复杂度分析 ===");
        
        int[] sizes = {1000, 2000, 4000, 8000, 16000, 32000, 64000};
        double[] insertTimes = new double[sizes.length];
        double[] searchTimes = new double[sizes.length];
        
        for (int idx = 0; idx < sizes.length; idx++) {
            int size = sizes[idx];
            BTree<Integer> testTree = new BTree<>(20); // 使用高阶数
            
            // 测试插入时间
            long startTime = System.nanoTime();
            for (int i = 1; i <= size; i++) {
                testTree.insert(i);
            }
            long totalInsertTime = System.nanoTime() - startTime;
            insertTimes[idx] = (double) totalInsertTime / size; // 平均每次插入时间
            
            // 测试查找时间
            java.util.Random random = new java.util.Random(123);
            startTime = System.nanoTime();
            for (int i = 0; i < 1000; i++) {
                int searchValue = random.nextInt(size) + 1;
                testTree.contains(searchValue);
            }
            long totalSearchTime = System.nanoTime() - startTime;
            searchTimes[idx] = (double) totalSearchTime / 1000; // 平均每次查找时间
            
            double logN = Math.log(size) / Math.log(2); // log2(n)
            
            System.out.printf("n=%,6d | log₂(n)=%5.1f | 插入/log(n)=%6.1f | 查找/log(n)=%6.1f%n",
                size, logN, insertTimes[idx] / logN, searchTimes[idx] / logN);
        }
        
        // 分析时间复杂度增长率
        System.out.println("\n=== 增长率分析 ===");
        for (int i = 1; i < sizes.length; i++) {
            double sizeRatio = (double) sizes[i] / sizes[i-1];
            double insertRatio = insertTimes[i] / insertTimes[i-1];
            double searchRatio = searchTimes[i] / searchTimes[i-1];
            double logRatio = (Math.log(sizes[i]) / Math.log(2)) / (Math.log(sizes[i-1]) / Math.log(2));
            
            System.out.printf("规模增长%.1fx | 插入时间增长%.2fx | 查找时间增长%.2fx | log(n)增长%.2fx%n",
                sizeRatio, insertRatio, searchRatio, logRatio);
        }
    }

    @Test
    public void testRandomMassiveInsertions() {
        // 测试随机顺序的大规模插入
        System.out.println("\n=== 随机大规模插入测试 ===");
        
        int size = 100000;
        BTree<Integer> testTree = new BTree<>(50); // 使用很高的阶数
        
        // 生成随机数序列
        java.util.List<Integer> numbers = new java.util.ArrayList<>();
        for (int i = 1; i <= size; i++) {
            numbers.add(i);
        }
        java.util.Collections.shuffle(numbers, new java.util.Random(456));
        
        long startTime = System.nanoTime();
        
        // 随机顺序插入
        for (Integer num : numbers) {
            testTree.insert(num);
        }
        
        long insertTime = System.nanoTime() - startTime;
        double insertTimeMs = insertTime / 1_000_000.0;
        
        // 验证所有元素都存在
        startTime = System.nanoTime();
        for (int i = 1; i <= size; i++) {
            assertTrue(testTree.contains(i), "元素 " + i + " 应该存在");
        }
        long verifyTime = System.nanoTime() - startTime;
        double verifyTimeMs = verifyTime / 1_000_000.0;
        
        System.out.printf("随机插入 %,d 个元素: %.2fms (平均%.3fμs/次)%n", 
            size, insertTimeMs, (insertTime / 1000.0) / size);
        System.out.printf("验证 %,d 个元素: %.2fms (平均%.3fμs/次)%n", 
            size, verifyTimeMs, (verifyTime / 1000.0) / size);
    }

    @Test
    public void testDifferentOrdersPerformance() {
        // 测试不同阶数对性能的影响
        System.out.println("\n=== 不同阶数性能对比 ===");
        
        int[] orders = {3, 5, 10, 20, 50, 100};
        int testSize = 50000;
        
        for (int order : orders) {
            BTree<Integer> testTree = new BTree<>(order);
            
            long startTime = System.nanoTime();
            
            for (int i = 1; i <= testSize; i++) {
                testTree.insert(i);
            }
            
            long insertTime = System.nanoTime() - startTime;
            double insertTimeMs = insertTime / 1_000_000.0;
            
            // 测试查找性能
            startTime = System.nanoTime();
            java.util.Random random = new java.util.Random(789);
            for (int i = 0; i < 1000; i++) {
                int searchValue = random.nextInt(testSize) + 1;
                testTree.contains(searchValue);
            }
            long searchTime = System.nanoTime() - startTime;
            double searchTimeMs = searchTime / 1_000_000.0;
            
            System.out.printf("阶数: %3d | 插入%,d个: %7.2fms | 查找1000次: %6.2fms%n",
                order, testSize, insertTimeMs, searchTimeMs);
        }
    }

    @Test
    public void testWorstCaseScenario() {
        // 测试最坏情况 - 可能导致频繁分裂的插入模式
        System.out.println("\n=== 最坏情况测试 ===");
        
        int size = 50000;
        BTree<Integer> testTree = new BTree<>(3); // 使用最小阶数增加分裂频率
        
        // 构造可能导致频繁分裂的插入序列
        java.util.List<Integer> worstCaseSequence = new java.util.ArrayList<>();
        
        // 先插入中等值，然后插入极值，这样可能导致更多的分裂
        for (int i = size/4; i <= 3*size/4; i++) {
            worstCaseSequence.add(i);
        }
        for (int i = 1; i < size/4; i++) {
            worstCaseSequence.add(i);
        }
        for (int i = 3*size/4 + 1; i <= size; i++) {
            worstCaseSequence.add(i);
        }
        
        long startTime = System.nanoTime();
        
        for (Integer num : worstCaseSequence) {
            testTree.insert(num);
        }
        
        long insertTime = System.nanoTime() - startTime;
        double insertTimeMs = insertTime / 1_000_000.0;
        
        // 验证正确性
        for (int i = 1; i <= size; i++) {
            assertTrue(testTree.contains(i), "最坏情况下元素 " + i + " 应该存在");
        }
        
        System.out.printf("最坏情况插入 %,d 个元素: %.2fms (平均%.3fμs/次)%n", 
            size, insertTimeMs, (insertTime / 1000.0) / size);
        
        // 与顺序插入对比
        BTree<Integer> normalTree = new BTree<>(3);
        startTime = System.nanoTime();
        for (int i = 1; i <= size; i++) {
            normalTree.insert(i);
        }
        long normalTime = System.nanoTime() - startTime;
        double normalTimeMs = normalTime / 1_000_000.0;
        
        System.out.printf("顺序插入 %,d 个元素: %.2fms (平均%.3fμs/次)%n", 
            size, normalTimeMs, (normalTime / 1000.0) / size);
        System.out.printf("性能差异: %.2fx%n", insertTimeMs / normalTimeMs);
    }

    @Test
    public void testMemoryEfficiency() {
        // 测试内存效率 - 插入大量数据后检查基本功能
        System.out.println("\n=== 内存效率测试 ===");
        
        int size = 1000000; // 100万个元素
        BTree<Integer> testTree = new BTree<>(100); // 使用高阶数减少内存开销
        
        System.out.println("开始插入 " + String.format("%,d", size) + " 个元素...");
        
        long startTime = System.nanoTime();
        
        // 批量插入
        for (int i = 1; i <= size; i++) {
            testTree.insert(i);
            
            // 每10万个元素打印一次进度
            if (i % 100000 == 0) {
                long currentTime = System.nanoTime();
                double elapsedMs = (currentTime - startTime) / 1_000_000.0;
                System.out.printf("已插入 %,7d 个元素，耗时: %8.2fms%n", i, elapsedMs);
            }
        }
        
        long totalTime = System.nanoTime() - startTime;
        double totalTimeMs = totalTime / 1_000_000.0;
        
        System.out.printf("总插入时间: %.2fms (平均%.3fμs/次)%n", 
            totalTimeMs, (totalTime / 1000.0) / size);
        
        // 随机验证一些元素
        java.util.Random random = new java.util.Random(999);
        startTime = System.nanoTime();
        
        for (int i = 0; i < 10000; i++) {
            int searchValue = random.nextInt(size) + 1;
            assertTrue(testTree.contains(searchValue), "随机查找失败: " + searchValue);
        }
        
        long searchTime = System.nanoTime() - startTime;
        double searchTimeMs = searchTime / 1_000_000.0;
        
        System.out.printf("随机查找10000次耗时: %.2fms (平均%.3fμs/次)%n", 
            searchTimeMs, (searchTime / 1000.0) / 10000);
        
        // 验证边界元素
        assertTrue(testTree.contains(1), "应该包含最小元素");
        assertTrue(testTree.contains(size), "应该包含最大元素");
        assertTrue(testTree.contains(size / 2), "应该包含中间元素");
        
        System.out.println("内存效率测试完成！");
    }
}
