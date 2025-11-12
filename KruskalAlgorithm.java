import java.util.*;

// Lớp biểu diễn một Cạnh trong đồ thị
class Edge implements Comparable<Edge> {
    int src, dest, weight;

    public Edge(int src, int dest, int weight) {
        this.src = src;
        this.dest = dest;
        this.weight = weight;
    }

    // Sắp xếp các cạnh theo trọng số (W) tăng dần
    @Override
    public int compareTo(Edge other) {
        return this.weight - other.weight;
    }
}

// Lớp Disjoint Set Union (Tập hợp không giao nhau) để quản lý các cây con
class DisjointSet {
    private int[] parent; // Tương đương với mảng Father[] của bạn

    public DisjointSet(int n) {
        // Khởi tạo: mỗi phần tử là gốc của chính nó (parent[i] = i)
        // (Tương đương với Father[i] = -1 hoặc Father[i] = i)
        parent = new int[n + 1]; // Sử dụng 1-based index (từ 1 đến n)
        for (int i = 1; i <= n; i++) {
            parent[i] = i;
        }
    }

    /**
     * Hàm Find: Tìm gốc (root) của tập hợp chứa i.
     * Sử dụng nén đường đi (Path Compression) để tối ưu.
     */
    public int find(int i) {
        if (parent[i] == i)
            return i;
        // Nén đường đi: gán trực tiếp i vào gốc
        return parent[i] = find(parent[i]);
    }

    /**
     * Hàm Union: Hợp nhất hai tập hợp chứa x và y.
     * Trả về true nếu hợp nhất thành công (không có chu trình), false nếu đã cùng một tập.
     */
    public boolean union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);

        // Nếu hai nút chưa cùng một cây con (r1 <> r2)
        if (rootX != rootY) {
            // Hợp nhất: đặt rootY làm cha của rootX (hoặc ngược lại)
            parent[rootX] = rootY;
            return true; // Hợp nhất thành công
        }
        return false; // Đã cùng một cây con (tạo chu trình)
    }
}

public class KruskalAlgorithm {
    private List<Edge> allEdges;
    private int numNodes;

    public KruskalAlgorithm(int numNodes) {
        this.numNodes = numNodes;
        this.allEdges = new ArrayList<>();
    }

    public void addEdge(int src, int dest, int weight) {
        allEdges.add(new Edge(src, dest, weight));
    }

    /**
     * Thực thi thuật toán Kruskal
     * @return Danh sách các cạnh tạo nên Cây khung nhỏ nhất (MST)
     */
    public List<Edge> kruskal() {
        // 1. Sắp xếp tất cả các cạnh theo trọng số tăng dần (W)
        Collections.sort(allEdges); // Thao tác này tương đương với giả định "mảng cạnh đã được sắp xếp"

        // 2. Khởi tạo cấu trúc Disjoint Set
        DisjointSet ds = new DisjointSet(numNodes);

        List<Edge> mst = new ArrayList<>();
        int Ndinh = 0;
        long MinL = 0;

        // Biến Ncanh trong code Pascal tương đương với việc lặp qua list allEdges
        for (Edge edge : allEdges) {
            int u = edge.src;
            int v = edge.dest;

            // Nếu đã tìm đủ N-1 cạnh, dừng lại
            if (Ndinh == numNodes - 1) {
                break;
            }

            // 3. Kiểm tra xem u và v có thuộc cùng một cây con? (r1 <> r2)
            if (ds.union(u, v)) {
                // Kết nạp cạnh (u,v) vào cây khung
                Ndinh++;
                mst.add(edge);
                MinL += edge.weight;
            }
        }

        // Kiểm tra tính liên thông: Nếu Ndinh < n-1, đồ thị không liên thông
        if (Ndinh < numNodes - 1) {
            // Tương đương với Connect := false trong Pascal nếu bạn muốn kiểm tra
            System.out.println("Cảnh báo: Đồ thị không liên thông. Không tìm được cây khung.");
        }

        System.out.println("Tổng trọng số nhỏ nhất của cây khung (MinL): " + MinL);
        return mst;
    }

    // --- Phương thức main để kiểm tra ---
    public static void main(String[] args) {
        int N = 7; // Số lượng đỉnh (1..7)
        KruskalAlgorithm solver = new KruskalAlgorithm(N);

        // Thêm các cạnh: (u, v, W)
        solver.addEdge(1, 2, 7);
        solver.addEdge(1, 4, 5);
        solver.addEdge(2, 3, 8);
        solver.addEdge(2, 4, 9);
        solver.addEdge(2, 5, 7);
        solver.addEdge(3, 5, 5);
        solver.addEdge(4, 5, 15);
        solver.addEdge(4, 6, 6);
        solver.addEdge(5, 6, 8);
        solver.addEdge(5, 7, 9);
        solver.addEdge(6, 7, 11);

        List<Edge> mstEdges = solver.kruskal();

        System.out.println("\nCác cạnh trong Cây khung nhỏ nhất (MST):");
        for (Edge e : mstEdges) {
            System.out.println("(" + e.src + ", " + e.dest + ") - Trọng số: " + e.weight);
        }
    }
}