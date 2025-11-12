import java.util.*;

public class MaxFlowEdmondsKarp {
    private int V; // Số lượng nút (vertices)
    private int[][] capacity; // Ma trận dung lượng c[u][v]
    private int[][] flow;     // Ma trận luồng f[u][v]

    // Nút s (nguồn) và t (đích)
    private int source;
    private int sink;

    /**
     * Khởi tạo mạng lưới
     * @param V Số lượng nút
     * @param source Nút nguồn
     * @param sink Nút đích
     */
    public MaxFlowEdmondsKarp(int V, int source, int sink) {
        this.V = V;
        this.source = source;
        this.sink = sink;
        this.capacity = new int[V][V];
        this.flow = new int[V][V]; // Khởi tạo: Luồng f[u,v] = 0
    }

    /**
     * Thêm cạnh và dung lượng của nó vào mạng
     */
    public void addEdge(int u, int v, int cap) {
        capacity[u][v] = cap;
    }

    /**
     * Hàm Find_Path: Tìm đường tăng luồng từ source đến sink bằng BFS
     * @param parent Mảng lưu trữ nút trước đó để tái tạo đường đi
     * @return Luồng có thể tăng thêm được dọc theo đường đi (pathFlow), hoặc 0 nếu không tìm thấy
     */
    private int findAugmentingPathBFS(int[] parent) {
        Arrays.fill(parent, -1);
        parent[source] = -2; // Đánh dấu nút nguồn đã được thăm

        // Hàng đợi cho BFS: lưu trữ (nút, luồng_tối_đa_có_thể_chuyển_đến_nút_này)
        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{source, Integer.MAX_VALUE});

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int u = current[0];
            int flow_capacity = current[1];

            for (int v = 0; v < V; v++) {
                // Điều kiện: v chưa được thăm VÀ còn dung lượng thặng dư
                // Dung lượng thặng dư = capacity[u][v] - flow[u][v]
                int residual_capacity = capacity[u][v] - flow[u][v];

                if (parent[v] == -1 && residual_capacity > 0) {
                    parent[v] = u;
                    int new_path_flow = Math.min(flow_capacity, residual_capacity);

                    if (v == sink)
                        return new_path_flow; // Đã tìm thấy đường tăng luồng đến đích

                    queue.offer(new int[]{v, new_path_flow});
                }
            }
        }
        return 0; // Không tìm thấy đường tăng luồng (PathFound = false)
    }

    /**
     * Thực thi thuật toán Ford-Fulkerson (dùng Edmonds-Karp)
     * @return Giá trị Luồng Cực Đại
     */
    public int maxFlow() {
        int maxFlow = 0;
        int[] parent = new int[V]; // Lưu trữ đường đi
        int pathFlow; // Tương đương với luồng tăng thêm sau mỗi vòng lặp

        // while not Stop do (Lặp cho đến khi không tìm thấy đường tăng luồng)
        while ((pathFlow = findAugmentingPathBFS(parent)) > 0) {
            // Inc_Flow: Tăng luồng theo đường P
            maxFlow += pathFlow;
            int v = sink;

            // Cập nhật luồng trên đường đi P
            while (v != source) {
                int u = parent[v];

                // 1. Tăng luồng trên cạnh thuận (u -> v)
                flow[u][v] += pathFlow;

                // 2. Giảm luồng trên cạnh nghịch (v -> u):
                // Điều này làm tăng dung lượng thặng dư của cạnh ngược
                flow[v][u] -= pathFlow;

                v = u;
            }
        }

        return maxFlow;
    }

    // --- Phương thức main để kiểm tra ---
    public static void main(String[] args) {
        // Ví dụ: Mạng lưới 6 nút (0 đến 5)
        int V = 6;
        int s = 0; // Nguồn (source)
        int t = 5; // Đích (sink)

        MaxFlowEdmondsKarp network = new MaxFlowEdmondsKarp(V, s, t);

        // addEdge(từ, đến, dung lượng)
        network.addEdge(0, 1, 10); // 0 -> 1: cap 10
        network.addEdge(0, 2, 10); // 0 -> 2: cap 10
        network.addEdge(1, 3, 25); // 1 -> 3: cap 25
        network.addEdge(2, 4, 15); // 2 -> 4: cap 15
        network.addEdge(3, 5, 10); // 3 -> 5: cap 10
        network.addEdge(4, 5, 10); // 4 -> 5: cap 10
        network.addEdge(2, 3, 5);  // 2 -> 3: cap 5 (cạnh phụ)

        int maxFlow = network.maxFlow();

        // Kết quả sẽ là 20 (vì tổng dung lượng đầu ra của s là 20, và các lát cắt khác cũng có dung lượng 20)
        System.out.println("Luồng Cực Đại (Max Flow) trong mạng lưới là: " + maxFlow);
    }
}